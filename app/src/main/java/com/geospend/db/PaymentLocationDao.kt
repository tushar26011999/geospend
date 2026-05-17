package com.geospend.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.geospend.model.PaymentLocation

@Dao
interface PaymentLocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: PaymentLocation): Long

    @Update
    suspend fun update(entry: PaymentLocation)

    @Delete
    suspend fun delete(entry: PaymentLocation)

    @Query("SELECT * FROM payment_locations ORDER BY timestamp DESC")
    fun getAllLive(): LiveData<List<PaymentLocation>>

    @Query("SELECT * FROM payment_locations ORDER BY timestamp DESC")
    suspend fun getAll(): List<PaymentLocation>

    @Query("SELECT * FROM payment_locations WHERE id = :id")
    suspend fun getById(id: Long): PaymentLocation?

    @Query("SELECT * FROM payment_locations WHERE locationResolved = 0")
    suspend fun getPendingLocationResolution(): List<PaymentLocation>

    @Query("SELECT * FROM payment_locations WHERE " +
           "merchant LIKE '%' || :query || '%' OR " +
           "area LIKE '%' || :query || '%' OR " +
           "city LIKE '%' || :query || '%' OR " +
           "rawNotification LIKE '%' || :query || '%' " +
           "ORDER BY timestamp DESC")
    fun search(query: String): LiveData<List<PaymentLocation>>

    @Query("DELETE FROM payment_locations WHERE id = :id")
    suspend fun deleteById(id: Long)
}
