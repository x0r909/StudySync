package com.augiearistitosudiarto.studysync

import android.app.Application
import android.util.Log
import com.augiearistitosudiarto.studysync.notification.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StudySyncApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        FirebaseAuth.getInstance().initializeRecaptchaConfig()
            .addOnFailureListener { e ->
                Log.w(TAG, "reCAPTCHA belum siap (tunggu provisioning backend): ${e.message}")
            }
    }

    companion object {
        private const val TAG = "StudySyncApp"
    }
}
