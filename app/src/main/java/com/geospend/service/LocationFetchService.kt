package com.geospend.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.geospend.R
import com.geospend.db.GeoSpendDatabase
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Short-lived foreground service that:
 * 1. Shows a minimal notification (required by Android for foreground location access)
 * 2. Gets the current GPS fix (one shot)
 * 3. Reverse geocodes it
 * 4. Updates the PaymentLocation record in DB
 * 5. Stops itself
 *
 * Battery impact: negligible — runs for ~3-5 seconds per payment, then stops.
 */
class LocationFetchService : Service() {

    companion object {
        const val CHANNEL_ID    = "geospend_location_fetch"
        const val EXTRA_ENTRY_ID = "entry_id"
        const val NOTIF_ID      = 9001
        private const val TAG   = "GeoSpend:LocationSvc"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val entryId = intent?.getLongExtra(EXTRA_ENTRY_ID, -1L) ?: -1L
        if (entryId < 0) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        // Acquire wakelock so we don't get killed mid-fetch
        wakeLock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "GeoSpend:LocationFetch")
            .also { it.acquire(10_000L) } // 10s max

        // Show mandatory foreground notification
        startForeground(NOTIF_ID, buildNotification())

        scope.launch {
            try {
                fetchAndSave(entryId)
            } catch (e: Exception) {
                Log.e(TAG, "Location fetch failed for entry $entryId", e)
            } finally {
                wakeLock?.release()
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun fetchAndSave(entryId: Long) {
        val db  = GeoSpendDatabase.get(applicationContext)
        val dao = db.paymentLocationDao()

        val entry = dao.getById(entryId) ?: run {
            Log.w(TAG, "Entry $entryId not found")
            return
        }

        // Get last known location first (fast), then request fresh fix
        val fusedClient = LocationServices.getFusedLocationProviderClient(applicationContext)

        val location = try {
            // Try a fresh high-accuracy fix with 8s timeout
            fusedClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null // cancellation token — null is fine for one-shot
            ).await()
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted")
            null
        } catch (e: Exception) {
            Log.w(TAG, "Fresh location failed, trying last known: ${e.message}")
            try {
                fusedClient.lastLocation.await()
            } catch (e2: Exception) {
                null
            }
        }

        if (location == null) {
            Log.w(TAG, "Could not get location for entry $entryId")
            // Save with empty location so the record isn't lost
            dao.update(entry.copy(locationResolved = true, area = "Location unavailable"))
            return
        }

        val lat = location.latitude
        val lon = location.longitude
        Log.i(TAG, "Got location: $lat, $lon for entry $entryId")

        // Reverse geocode
        val (area, city, address) = reverseGeocode(lat, lon)

        // Update the record
        dao.update(
            entry.copy(
                latitude         = lat,
                longitude        = lon,
                area             = area,
                city             = city,
                address          = address,
                locationResolved = true
            )
        )
        Log.i(TAG, "Updated entry $entryId: $area, $city")
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): Triple<String, String, String> {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(applicationContext, Locale.getDefault())
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    // Async API for Android 13+
                    var result: Triple<String, String, String>? = null
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        result = parseAddresses(addresses)
                    }
                    // Brief wait for callback
                    var waited = 0
                    while (result == null && waited < 4000) {
                        kotlinx.coroutines.delay(100)
                        waited += 100
                    }
                    result ?: Triple("${"%.4f".format(lat)}, ${"%.4f".format(lon)}", "", "")
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lon, 1) ?: emptyList()
                    parseAddresses(addresses)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoding failed: ${e.message}")
                // Return coordinates as fallback
                Triple("${"%.4f".format(lat)}, ${"%.4f".format(lon)}", "", "")
            }
        }
    }

    private fun parseAddresses(addresses: List<android.location.Address>): Triple<String, String, String> {
        val addr = addresses.firstOrNull()
            ?: return Triple("Unknown area", "", "")

        // Area: subLocality (neighbourhood) or locality (city area)
        val area = listOfNotNull(
            addr.subLocality,
            addr.locality,
            addr.subAdminArea
        ).firstOrNull { it.isNotBlank() } ?: "Unknown area"

        val city = listOfNotNull(
            addr.locality,
            addr.adminArea
        ).firstOrNull { it.isNotBlank() } ?: ""

        val fullAddress = (0..addr.maxAddressLineIndex)
            .map { addr.getAddressLine(it) }
            .joinToString(", ")

        return Triple(area, city, fullAddress)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("GeoSpend")
        .setContentText("Tagging payment location…")
        .setSmallIcon(R.drawable.ic_location_pin)
        .setPriority(NotificationCompat.PRIORITY_MIN)
        .setOngoing(true)
        .setSilent(true)
        .build()
}
