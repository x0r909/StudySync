package com.augiearistitosudiarto.studysync.notification

import android.util.Log
import com.augiearistitosudiarto.studysync.domain.usecase.profile.ClearFcmTokenUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.profile.UpdateFcmTokenUseCase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mengelola siklus hidup FCM token di luar ViewModel agar sinkronisasi tidak
 * terbatalkan saat navigasi (mis. Splash/Login → GroupList).
 *
 * Token disimpan di Firestore `userPrivate/{uid}.fcmToken` dan dibaca oleh
 * Cloud Functions saat mengirim push notification.
 */
@Singleton
class FcmTokenManager @Inject constructor(
    private val updateFcmTokenUseCase: UpdateFcmTokenUseCase,
    private val clearFcmTokenUseCase: ClearFcmTokenUseCase,
) {
    /** Scope aplikasi; tidak terikat lifecycle Activity/ViewModel. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** UID terakhir yang login; dipakai untuk clear token saat logout. */
    private var lastUid: String? = null

    /**
     * Memulai listener auth Firebase. Panggil sekali dari [StudySyncApp.onCreate].
     *
     * - Login  → fetch token dari FCM SDK, simpan ke Firestore
     * - Logout → hapus dokumen `userPrivate/{uid}` agar device lama tidak menerima notif
     */
    fun start() {
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            val user = auth.currentUser
            scope.launch {
                if (user != null) {
                    lastUid = user.uid
                    syncTokenForUser(user.uid)
                } else {
                    lastUid?.let { uid ->
                        clearTokenForUser(uid)
                    }
                    lastUid = null
                }
            }
        }
    }

    /**
     * Sinkronisasi ulang token untuk user yang sedang login.
     * Dipanggil setelah user memberikan izin [android.Manifest.permission.POST_NOTIFICATIONS].
     */
    fun syncTokenForCurrentUser() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        scope.launch {
            syncTokenForUser(uid)
        }
    }

    /**
     * Menyimpan token baru dari [StudySyncMessagingService.onNewToken].
     * FCM dapat memperbarui token kapan saja (reinstall, clear data, dll.).
     */
    fun onNewToken(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        scope.launch {
            runCatching {
                updateFcmTokenUseCase(uid, token)
            }.onFailure { error ->
                Log.w(TAG, "FCM token update failed", error)
            }
        }
    }

    /** Mengambil token dari FCM SDK lalu menulis ke Firestore. */
    private suspend fun syncTokenForUser(uid: String) {
        runCatching {
            val token = FirebaseMessaging.getInstance().token.await()
            updateFcmTokenUseCase(uid, token)
            Log.d(TAG, "FCM token synced for uid=$uid")
        }.onFailure { error ->
            Log.w(TAG, "FCM token sync failed for uid=$uid", error)
        }
    }

    /** Menghapus token dari Firestore saat user logout. */
    private suspend fun clearTokenForUser(uid: String) {
        runCatching {
            clearFcmTokenUseCase(uid)
            Log.d(TAG, "FCM token cleared for uid=$uid")
        }.onFailure { error ->
            Log.w(TAG, "FCM token clear failed for uid=$uid", error)
        }
    }

    private companion object {
        const val TAG = "FcmTokenManager"
    }
}
