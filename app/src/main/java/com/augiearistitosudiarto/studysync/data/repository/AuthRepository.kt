package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun login(email: String, password: String): Flow<Resource<FirebaseUser>>
    fun register(email: String, password: String, name: String): Flow<Resource<FirebaseUser>>
    fun signInWithGoogle(idToken: String): Flow<Resource<FirebaseUser>>
    fun logout()
    fun currentUser(): FirebaseUser?
    fun authStateFlow(): Flow<FirebaseUser?>
}
