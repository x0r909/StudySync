package com.augiearistitosudiarto.studysync.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Service FCM bawaan Firebase. Menerima push notification dari Cloud Functions
 * dan menampilkannya lewat [NotificationHelper].
 *
 * Terdaftar di AndroidManifest dengan action `com.google.firebase.MESSAGING_EVENT`.
 */
@AndroidEntryPoint
class StudySyncMessagingService : FirebaseMessagingService() {

    @Inject lateinit var fcmTokenManager: FcmTokenManager

    /** Dipanggil saat FCM menerbitkan token baru; delegasi penyimpanan ke [FcmTokenManager]. */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        fcmTokenManager.onNewToken(token)
    }

    /**
     * Dipanggil saat pesan diterima (foreground, atau data-only di background).
     * Payload dari Cloud Functions berisi `notification` + `data` (groupId, columnId, taskId).
     */
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "StudySync"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        NotificationHelper.showNotification(this, title, body, message.data)
    }
}
