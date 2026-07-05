package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.source.firebase.FirestoreUserSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserRepository {
    fun getUser(uid: String): Flow<Resource<User>>
    fun updateUser(user: User): Flow<Resource<Unit>>

    /** Menulis token FCM ke koleksi privat; dibaca Cloud Functions saat kirim push. */
    suspend fun updateFcmToken(uid: String, token: String)

    /** Menghapus data privat (termasuk token) saat user logout. */
    suspend fun clearFcmToken(uid: String)
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userSource: FirestoreUserSource,
) : UserRepository {

    override fun getUser(uid: String): Flow<Resource<User>> = userSource.getUser(uid)

    override fun updateUser(user: User): Flow<Resource<Unit>> = userSource.updateUser(user)

    override suspend fun updateFcmToken(uid: String, token: String) {
        userSource.updateFcmToken(uid, token)
    }

    override suspend fun clearFcmToken(uid: String) {
        userSource.clearFcmToken(uid)
    }
}
