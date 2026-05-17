package com.geospend.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.geospend.model.PaymentLocation

@Database(entities = [PaymentLocation::class], version = 1, exportSchema = false)
abstract class GeoSpendDatabase : RoomDatabase() {

    abstract fun paymentLocationDao(): PaymentLocationDao

    companion object {
        @Volatile private var INSTANCE: GeoSpendDatabase? = null

        fun get(context: Context): GeoSpendDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GeoSpendDatabase::class.java,
                    "geospend.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
