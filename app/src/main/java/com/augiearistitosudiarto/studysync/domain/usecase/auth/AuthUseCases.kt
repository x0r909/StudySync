package com.augiearistitosudiarto.studysync.domain.usecase.auth

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(email: String, password: String): Flow<Resource<FirebaseUser>> =
        authRepository.login(email, password)
}

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(
        email: String,
        password: String,
        name: String,
    ): Flow<Resource<FirebaseUser>> = authRepository.register(email, password, name)
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke() = authRepository.logout()
}

class GetAuthStateUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<FirebaseUser?> = authRepository.authStateFlow()
}

class GoogleSignInUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(idToken: String): Flow<Resource<FirebaseUser>> =
        authRepository.signInWithGoogle(idToken)
}
