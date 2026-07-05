package com.augiearistitosudiarto.studysync.domain.usecase.profile

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(uid: String): Flow<Resource<User>> = userRepository.getUser(uid)
}

class UpdateUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(user: User): Flow<Resource<Unit>> = userRepository.updateUser(user)
}

/** Menyimpan FCM registration token ke Firestore `userPrivate/{uid}`. */
class UpdateFcmTokenUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(uid: String, token: String) {
        userRepository.updateFcmToken(uid, token)
    }
}

/** Menghapus FCM token saat logout agar device tidak menerima notif akun lama. */
class ClearFcmTokenUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(uid: String) {
        userRepository.clearFcmToken(uid)
    }
}
