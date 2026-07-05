package com.augiearistitosudiarto.studysync.ui.auth

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.AuthField
import com.augiearistitosudiarto.studysync.core.utils.AuthFieldErrors
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.toUserMessage
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.core.utils.validateLogin
import com.augiearistitosudiarto.studysync.core.utils.validateRegister
import com.augiearistitosudiarto.studysync.domain.usecase.auth.GetAuthStateUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.auth.GoogleSignInUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.auth.LoginUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.auth.LogoutUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.auth.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val authResolved: Boolean = false,
    val isRegistered: Boolean = false,
    val error: String? = null,
    val fieldErrors: AuthFieldErrors = AuthFieldErrors(),
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getAuthStateUseCase: GetAuthStateUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val googleSignInHelper: GoogleSignInHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getAuthStateUseCase().collect { user ->
                _uiState.update {
                    it.copy(
                        isLoggedIn = user != null,
                        authResolved = true,
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        val fieldErrors = validateLogin(email, password)
        if (fieldErrors.hasErrors()) {
            _uiState.update { it.copy(fieldErrors = fieldErrors) }
            return
        }
        viewModelScope.launch {
            loginUseCase(email.trim(), password).collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> {
                        _uiState.update { it.copy(isLoading = false, isLoggedIn = true, error = null) }
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, error = result.userMessage("Gagal masuk"))
                    }
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String = password) {
        val fieldErrors = validateRegister(name, email, password, confirmPassword)
        if (fieldErrors.hasErrors()) {
            _uiState.update { it.copy(fieldErrors = fieldErrors) }
            return
        }
        viewModelScope.launch {
            registerUseCase(email.trim(), password, name.trim()).collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, isLoggedIn = true, isRegistered = true, error = null)
                        }
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, error = result.userMessage("Gagal mendaftar"))
                    }
                }
            }
        }
    }

    fun signInWithGoogleAccount(activity: ComponentActivity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            googleSignInHelper.signIn(activity)
                .onSuccess { idToken ->
                    googleSignInUseCase(idToken).collect { result ->
                        when (result) {
                            is Resource.Loading -> Unit
                            is Resource.Success -> {
                                _uiState.update {
                                    it.copy(isLoading = false, isLoggedIn = true, error = null)
                                }
                            }
                            is Resource.Error -> {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        error = result.userMessage("Gagal masuk dengan Google"),
                                    )
                                }
                            }
                        }
                    }
                }
                .onFailure { error ->
                    if (error is GetCredentialCancellationException) {
                        _uiState.update { it.copy(isLoading = false) }
                        return@launch
                    }
                    Log.w("AuthViewModel", "Google sign-in failed", error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.toUserMessage("Gagal masuk dengan Google"),
                        )
                    }
                }
        }
    }

    fun logout() {
        logoutUseCase()
        _uiState.update { AuthUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearFieldError(field: AuthField) {
        _uiState.update { state ->
            val errors = state.fieldErrors
            val updated = when (field) {
                AuthField.Name -> errors.copy(name = null)
                AuthField.Email -> errors.copy(email = null)
                AuthField.Password -> errors.copy(password = null)
                AuthField.ConfirmPassword -> errors.copy(confirmPassword = null)
            }
            state.copy(fieldErrors = updated)
        }
    }
}
