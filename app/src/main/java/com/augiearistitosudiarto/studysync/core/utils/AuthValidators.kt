package com.augiearistitosudiarto.studysync.core.utils

enum class AuthField {
    Name,
    Email,
    Password,
    ConfirmPassword,
}

data class AuthFieldErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null,
) {
    fun hasErrors(): Boolean =
        name != null || email != null || password != null || confirmPassword != null
}

private val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private const val MIN_PASSWORD_LENGTH = 6

fun validateLogin(email: String, password: String): AuthFieldErrors {
    val emailError = validateEmail(email)
    val passwordError = validatePassword(password)
    return AuthFieldErrors(email = emailError, password = passwordError)
}

fun validateRegister(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
): AuthFieldErrors {
    val trimmedName = name.trim()
    val nameError = when {
        trimmedName.isEmpty() -> "Nama wajib diisi"
        else -> null
    }
    val emailError = validateEmail(email)
    val passwordError = validatePassword(password)
    val confirmPasswordError = when {
        confirmPassword.isEmpty() -> "Konfirmasi password wajib diisi"
        confirmPassword != password -> "Konfirmasi password tidak cocok"
        else -> null
    }
    return AuthFieldErrors(
        name = nameError,
        email = emailError,
        password = passwordError,
        confirmPassword = confirmPasswordError,
    )
}

private fun validateEmail(email: String): String? = when {
    email.isBlank() -> "Email wajib diisi"
    !EMAIL_PATTERN.matches(email.trim()) -> "Format email tidak valid"
    else -> null
}

private fun validatePassword(password: String): String? = when {
    password.isEmpty() -> "Password wajib diisi"
    password.length < MIN_PASSWORD_LENGTH -> "Password terlalu lemah (min. 6 karakter)"
    else -> null
}
