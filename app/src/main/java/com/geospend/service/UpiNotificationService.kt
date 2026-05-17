package com.geospend.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.geospend.R
import com.geospend.db.GeoSpendDatabase
import com.geospend.model.PaymentLocation
import com.geospend.util.UpiParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Core service — listens to all notifications, filters UPI payments,
 * then fires LocationFetchService to grab the current GPS location.
 *
 * This service runs automatically once the user grants Notification Access
 * in Android Settings. It does NOT require a foreground notification of its own.
 */
class UpiNotificationService : NotificationListenerService() {

    private val TAG = "GeoSpend:NotifService"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Dedup: track recently processed notification keys (avoid duplicates from updates)
    private val recentKeys = ArrayDeque<String>()

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "UPI Notification Listener started")
        createStatusChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return

        // Fast path: skip if not from a UPI app AND we haven't checked text yet
        // (We still check text below for bank SMS apps etc.)
        val notification = sbn.notification ?: return
        val extras = notification.extras

        val title  = extras.getString("android.title") ?: ""
        val body   = extras.getString("android.text") ?: ""
        val ticker = notification.tickerText?.toString() ?: ""

        // Dedup check
        val dedupKey = "$pkg:${title.take(40)}:${body.take(40)}"
        if (recentKeys.contains(dedupKey)) return
        if (recentKeys.size >= 50) recentKeys.removeFirst()
        recentKeys.addLast(dedupKey)

        // Parse
        val payment = UpiParser.parse(pkg, title, body, ticker) ?: return

        Log.i(TAG, "UPI payment detected: ${payment.amount} from ${payment.sourceApp}")

        // Save entry immediately with empty location (will be filled by LocationFetchService)
        scope.launch {
            try {
                val db = GeoSpendDatabase.get(applicationContext)
                val entry = PaymentLocation(
                    amount          = payment.amount,
                    merchant        = payment.merchant,
                    sourceApp       = payment.sourceApp,
                    rawNotification = "$title | $body".take(500),
                    locationResolved = false
                )
                val rowId = db.paymentLocationDao().insert(entry)
                Log.i(TAG, "Saved payment entry id=$rowId, now fetching location...")

                // Fire location service with the row id so it can update the record
                val intent = Intent(applicationContext, LocationFetchService::class.java)
                intent.putExtra(LocationFetchService.EXTRA_ENTRY_ID, rowId)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    applicationContext.startForegroundService(intent)
                } else {
                    applicationContext.startService(intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error saving payment", e)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Not needed
    }

    // Channel for the LocationFetchService status notification
    private fun createStatusChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                LocationFetchService.CHANNEL_ID,
                "GeoSpend Location Fetch",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Briefly shown while fetching location after a UPI payment"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
}
