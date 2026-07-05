package com.augiearistitosudiarto.studysync.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.domain.usecase.auth.LogoutUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.profile.GetUserUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.profile.UpdateUserUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.storage.UploadAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    authRepository: AuthRepository,
    getUserUseCase: GetUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
) : ViewModel() {

    private val uid = authRepository.currentUser()?.uid.orEmpty()

    private val refreshKey = MutableStateFlow(0)

    val user: StateFlow<Resource<User>> = refreshKey
        .flatMapLatest { getUserUseCase(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun updateProfile(name: String, photoUri: Uri?) {
        val current = (user.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            _isSaving.value = true
            var photoUrl = current.photoUrl
            if (photoUri != null) {
                var uploadFailed = false
                uploadAvatarUseCase(uid, photoUri).collect { result ->
                    when (result) {
                        is Resource.Success -> photoUrl = result.data
                        is Resource.Error -> {
                            _error.value = result.userMessage("Gagal mengunggah foto")
                            uploadFailed = true
                        }
                        is Resource.Loading -> Unit
                    }
                }
                if (uploadFailed) {
                    _isSaving.value = false
                    return@launch
                }
            }
            updateUserUseCase(current.copy(name = name.trim(), photoUrl = photoUrl)).collect { result ->
                _isSaving.value = false
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal memperbarui profil")
                }
            }
        }
    }

    fun logout() {
        logoutUseCase()
        viewModelScope.launch { _loggedOut.emit(Unit) }
    }

    fun clearError() {
        _error.value = null
    }

    fun reload() {
        refreshKey.update { it + 1 }
    }
}
