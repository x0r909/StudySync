package com.augiearistitosudiarto.studysync.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.augiearistitosudiarto.studysync.MainActivity
import com.augiearistitosudiarto.studysync.R

/**
 * Utilitas tampilan notifikasi lokal untuk push notification FCM.
 *
 * Channel `studysync_tasks` wajib dibuat sebelum menampilkan notifikasi (Android 8+).
 */
object NotificationHelper {

    /** ID channel notifikasi; harus sama dengan yang dipakai di [showNotification]. */
    const val CHANNEL_ID = "studysync_tasks"
    private const val CHANNEL_NAME = "Tugas StudySync"

    /** Membuat notification channel saat app pertama kali dijalankan. */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifikasi tugas dan grup"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Menampilkan notifikasi di system tray.
     *
     * @param data Payload FCM (mis. groupId, columnId, taskId) diteruskan ke [MainActivity]
     *             sebagai Intent extras saat user tap notifikasi.
     */
    fun showNotification(
        context: Context,
        title: String,
        body: String,
        data: Map<String, String> = emptyMap(),
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            data.forEach { (key, value) -> putExtra(key, value) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
