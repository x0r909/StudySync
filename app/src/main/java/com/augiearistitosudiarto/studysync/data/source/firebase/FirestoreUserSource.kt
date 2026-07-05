package com.augiearistitosudiarto.studysync.data.source.firebase

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.resourceError
import com.augiearistitosudiarto.studysync.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreUserSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private val usersCollection get() = firestore.collection("users")

    fun createUserIfAbsent(user: User): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = usersCollection.document(user.uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                docRef.set(user.toMap()).await()
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat profil", e))
        }
    }

    fun createUser(user: User): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            usersCollection.document(user.uid).set(user.toMap()).await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat profil", e))
        }
    }

    fun getUser(uid: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading)
        try {
            val snapshot = usersCollection.document(uid).get().await()
            if (snapshot.exists()) {
                emit(Resource.Success(snapshot.toUser()))
            } else {
                emit(Resource.Error("Pengguna tidak ditemukan"))
            }
        } catch (e: Exception) {
            emit(resourceError("Gagal memuat profil", e))
        }
    }

    suspend fun updateFcmToken(uid: String, token: String) {
        usersCollection.document(uid).update("fcmToken", token).await()
    }

    fun updateUser(user: User): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            usersCollection.document(user.uid).set(user.toMap(), SetOptions.merge()).await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal memperbarui profil", e))
        }
    }

    fun getUsersByIds(uids: List<String>): Flow<Resource<List<User>>> = flow {
        emit(Resource.Loading)
        try {
            if (uids.isEmpty()) {
                emit(Resource.Success(emptyList()))
                return@flow
            }
            val users = uids.mapNotNull { uid ->
                val snapshot = usersCollection.document(uid).get().await()
                if (snapshot.exists()) snapshot.toUser() else null
            }
            emit(Resource.Success(users))
        } catch (e: Exception) {
            emit(resourceError("Gagal memuat anggota", e))
        }
    }
}
