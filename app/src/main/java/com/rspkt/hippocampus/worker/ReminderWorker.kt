package com.rspkt.hippocampus.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rspkt.hippocampus.R
import com.rspkt.hippocampus.TodoApplication

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    // Tugas utama worker: ambil data todo terus tampilin notifikasi
    override suspend fun doWork(): Result {
        val todoTitle = inputData.getString("todo_title") ?: "Reminder"
        val todoId = inputData.getInt("todo_id", 0)

        showNotification(todoTitle, todoId)

        return Result.success()
    }

    // Fungsi buat rakit dan tembakin notifikasi ke layar user
    private fun showNotification(title: String, id: Int) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "todo_reminders"

        // Setup tampilan notifikasi (ikon, judul, isi, prioritas)
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_app_icon_flat)
            .setContentTitle("Ingat Tugas!")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(id, builder.build())
    }
}
