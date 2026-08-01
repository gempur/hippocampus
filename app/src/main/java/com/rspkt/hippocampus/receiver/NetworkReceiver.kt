package com.rspkt.hippocampus.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import com.rspkt.hippocampus.TodoApplication
import com.rspkt.hippocampus.data.ConnectionLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NetworkReceiver : BroadcastReceiver() {
    // Fungsi yang dipanggil otomatis pas ada perubahan sinyal/koneksi
    override fun onReceive(context: Context, intent: Intent) {
        val isConnected = isConnected(context)
        val event = if (isConnected) "Koneksi Tersedia" else "Koneksi Terputus"
        
        Toast.makeText(context, event, Toast.LENGTH_SHORT).show()
        
        // Simpan log ke database pake Coroutine biar gak ganggu UI thread
        val repository = (context.applicationContext as TodoApplication).container.todoRepository
        CoroutineScope(Dispatchers.IO).launch {
            repository.insertConnectionLog(ConnectionLog(event = event))
        }
    }


    // Cek status internet pake cara modern (NetworkCapabilities)
    private fun isConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}
