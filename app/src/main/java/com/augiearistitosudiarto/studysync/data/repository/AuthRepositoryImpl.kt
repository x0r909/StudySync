package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.source.firebase.FirebaseAuthSource
import com.augiearistitosudiarto.studysync.data.source.firebase.FirestoreUserSource
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authSource: FirebaseAuthSource,
    private val userSource: FirestoreUserSource,
) : AuthRepository {

    override fun login(email: String, password: String): Flow<Resource<FirebaseUser>> =
        authSource.login(email, password)

    override fun register(
        email: String,
        password: String,
        name: String,
    ): Flow<Resource<FirebaseUser>> = flow {
        authSource.register(email, password).collect { result ->
            when (result) {
                is Resource.Loading -> emit(Resource.Loading)
                is Resource.Error -> emit(Resource.Error(result.message, result.throwable))
                is Resource.Success -> {
                    val user = result.data
                    val firestoreUser = User(
                        uid = user.uid,
                        name = name,
                        email = email,
                        createdAt = Timestamp.now(),
                    )
                    userSource.createUser(firestoreUser).collect { createResult ->
                        when (createResult) {
                            is Resource.Loading -> emit(Resource.Loading)
                            is Resource.Success -> emit(Resource.Success(user))
                            is Resource.Error -> {
                                runCatching { authSource.deleteCurrentUser() }
                                emit(Resource.Error(createResult.message, createResult.throwable))
                            }
                        }
                    }
                }
            }
        }
    }

    override fun signInWithGoogle(idToken: String): Flow<Resource<FirebaseUser>> = flow {
        authSource.signInWithGoogle(idToken).collect { result ->
            when (result) {
                is Resource.Loading -> emit(Resource.Loading)
                is Resource.Error -> emit(Resource.Error(result.message, result.throwable))
                is Resource.Success -> {
                    val user = result.data
                    val firestoreUser = User(
                        uid = user.uid,
                        name = user.displayName.orEmpty(),
                        email = user.email.orEmpty(),
                        photoUrl = user.photoUrl?.toString(),
                        createdAt = Timestamp.now(),
                    )
                    userSource.createUserIfAbsent(firestoreUser).collect { createResult ->
                        when (createResult) {
                            is Resource.Loading -> emit(Resource.Loading)
                            is Resource.Success -> emit(Resource.Success(user))
                            is Resource.Error -> emit(Resource.Error(createResult.message, createResult.throwable))
                        }
                    }
                }
            }
        }
    }

    override fun logout() = authSource.logout()

    override fun currentUser(): FirebaseUser? = authSource.currentUser()

    override fun authStateFlow(): Flow<FirebaseUser?> = authSource.authStateFlow()
}
