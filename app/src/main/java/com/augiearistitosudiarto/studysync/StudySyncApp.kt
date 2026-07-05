package com.augiearistitosudiarto.studysync

import android.app.Application
import android.util.Log
import com.augiearistitosudiarto.studysync.notification.FcmTokenManager
import com.augiearistitosudiarto.studysync.notification.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class StudySyncApp : Application() {

    /** Mengelola sinkronisasi FCM token sepanjang siklus hidup aplikasi. */
    @Inject lateinit var fcmTokenManager: FcmTokenManager

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        // Listener auth + sync token; harus jalan sebelum user membuka layar mana pun.
        fcmTokenManager.start()
        FirebaseAuth.getInstance().initializeRecaptchaConfig()
            .addOnFailureListener { e ->
                Log.w(TAG, "reCAPTCHA belum siap (tunggu provisioning backend): ${e.message}")
            }
    }

    companion object {
        private const val TAG = "StudySyncApp"
    }
}
