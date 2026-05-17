package com.geospend.ui

import android.app.Application
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.geospend.db.GeoSpendDatabase
import com.geospend.model.PaymentLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = GeoSpendDatabase.get(app).paymentLocationDao()

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    // Live list: either search results or all
    val entries: LiveData<List<PaymentLocation>> = _searchQuery.switchMap { q ->
        if (q.isNullOrBlank()) dao.getAllLive() else dao.search(q)
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun delete(entry: PaymentLocation) = viewModelScope.launch {
        dao.delete(entry)
    }

    fun exportCsv() = viewModelScope.launch(Dispatchers.IO) {
        val all = dao.getAll()
        val dateSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeSdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val sb = StringBuilder()
        sb.appendLine("Date,Time,Amount,Merchant,App,Area,City,Lat,Lon,Full Address")
        for (e in all) {
            val d = Date(e.timestamp)
            val dateStr = dateSdf.format(d)
            val timeStr = timeSdf.format(d)
            sb.appendLine("\"$dateStr\",\"$timeStr\",\"${e.amount}\",\"${e.merchant}\",\"${e.sourceApp}\"," +
                          "\"${e.area}\",\"${e.city}\",${e.latitude},${e.longitude}," +
                          "\"${e.address}\"")
        }

        val fileName = "geospend_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())}.csv"
        val resolver = getApplication<Application>().contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/csv")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        uri?.let {
            resolver.openOutputStream(it)?.use { out ->
                out.write(sb.toString().toByteArray())
            }
            contentValues.clear()
            contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(it, contentValues, null, null)
        }
    }
}
