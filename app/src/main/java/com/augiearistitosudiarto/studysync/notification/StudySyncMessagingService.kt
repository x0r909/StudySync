package com.augiearistitosudiarto.studysync.notification

import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.domain.usecase.profile.UpdateFcmTokenUseCase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Cloud Function outline (implement in Firebase Functions, not Android):
 *
 * exports.onTaskAssigned = functions.firestore
 *   .document('groups/{groupId}/columns/{columnId}/tasks/{taskId}')
 *   .onUpdate(async (change, context) => {
 *     const before = change.before.data();
 *     const after = change.after.data();
 *     if (before.assignedTo !== after.assignedTo && after.assignedTo) {
 *       const userDoc = await admin.firestore().doc(`users/${after.assignedTo}`).get();
 *       const token = userDoc.data()?.fcmToken;
 *       if (token) {
 *         await admin.messaging().send({
 *           token,
 *           notification: { title: 'Tugas baru untukmu', body: after.title },
 *           data: {
 *             groupId: context.params.groupId,
 *             columnId: context.params.columnId,
 *             taskId: context.params.taskId,
 *           },
 *         });
 *       }
 *     }
 *   });
 */

@AndroidEntryPoint
class StudySyncMessagingService : FirebaseMessagingService() {

    @Inject lateinit var authRepository: AuthRepository
    @Inject lateinit var updateFcmTokenUseCase: UpdateFcmTokenUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = authRepository.currentUser()?.uid ?: return
        serviceScope.launch {
            updateFcmTokenUseCase(uid, token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "StudySync"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        NotificationHelper.showNotification(this, title, body, message.data)
    }
}
