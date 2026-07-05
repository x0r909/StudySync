package com.augiearistitosudiarto.studysync.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.utils.AuthField
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.AuthBranding
import com.augiearistitosudiarto.studysync.core.ui.components.AuthFormLayout
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onRegisterSuccess()
    }

    AuthFormLayout(
        isLoading = uiState.isLoading,
        errorMessage = uiState.error,
        onErrorDismiss = viewModel::clearError,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AuthBranding(subtitle = "Buat akun baru")

            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))

            AppTextField(
                value = name,
                onValueChange = {
                    name = it
                    viewModel.clearFieldError(AuthField.Name)
                },
                label = "Nama",
                error = uiState.fieldErrors.name,
            )

            Spacer(modifier = Modifier.height(Dimens.sectionGap))

            AppTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.clearFieldError(AuthField.Email)
                },
                label = "Email",
                error = uiState.fieldErrors.email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(Dimens.sectionGap))

            AppTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.clearFieldError(AuthField.Password)
                },
                label = "Password",
                error = uiState.fieldErrors.password,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(
                            text = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(Dimens.sectionGap))

            AppTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    viewModel.clearFieldError(AuthField.ConfirmPassword)
                },
                label = "Konfirmasi Password",
                error = uiState.fieldErrors.confirmPassword,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
            )

            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))

            AppButton(
                text = "Daftar",
                onClick = { viewModel.register(name, email, password, confirmPassword) },
            )

            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))

            TextButton(onClick = onNavigateToLogin) {
                Text(
                    text = "Sudah punya akun? Masuk",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
