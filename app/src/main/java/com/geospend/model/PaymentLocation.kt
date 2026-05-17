package com.geospend.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_locations")
data class PaymentLocation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // When
    val timestamp: Long = System.currentTimeMillis(),

    // Payment info extracted from notification
    val amount: String = "",          // e.g. "₹120"
    val merchant: String = "",        // e.g. "Swiggy" or "UPI Payment"
    val sourceApp: String = "",       // e.g. "Google Pay"
    val rawNotification: String = "", // full notification text for reference

    // Where
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val area: String = "",            // reverse-geocoded area name
    val city: String = "",            // city
    val address: String = "",         // full readable address

    // State
    val locationResolved: Boolean = false
)
