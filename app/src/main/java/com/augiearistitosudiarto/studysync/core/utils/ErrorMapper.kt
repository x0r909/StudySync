package com.augiearistitosudiarto.studysync.core.utils

import com.google.firebase.auth.FirebaseAuthException

fun mapError(message: String?, throwable: Throwable? = null, fallback: String = "Terjadi kesalahan"): String {
    if (throwable is FirebaseAuthException) {
        return mapFirebaseAuthException(throwable, fallback)
    }
    mapGoogleSignInError(message, throwable)?.let { return it }
    val combined = buildAuthMessage(message, throwable)
    return when {
        combined == null -> fallback
        isAuthError(combined) -> mapFirebaseAuthError(combined)
        isFirestoreError(combined, throwable) -> mapFirestoreError(message, throwable)
        isStorageError(combined, throwable) -> mapStorageError(message, throwable)
        isNetworkError(message, throwable) -> "Tidak ada koneksi internet"
        else -> fallback
    }
}

fun Throwable?.toUserMessage(fallback: String = "Terjadi kesalahan"): String =
    mapError(message = this?.message, throwable = this, fallback = fallback)

fun Resource.Error.userMessage(fallback: String = "Terjadi kesalahan"): String =
    mapError(message, throwable, fallback)

private fun isAuthError(message: String): Boolean =
    message.contains("password", true) ||
        message.contains("email", true) ||
        message.contains("credential", true) ||
        message.contains("user record", true) ||
        message.contains("CONFIGURATION_NOT_FOUND", true) ||
        message.contains("identitytoolkit", true) ||
        message.contains("FirebaseAuth", true) ||
        message.contains("ERROR_", true)

private fun buildAuthMessage(message: String?, throwable: Throwable?): String? {
    val parts = listOfNotNull(message, throwable?.message).filter { it.isNotBlank() }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" ")
}

private fun buildCombinedErrorMessage(message: String?, throwable: Throwable?): String {
    val parts = mutableListOf<String>()
    if (!message.isNullOrBlank()) parts.add(message)
    var cause: Throwable? = throwable
    while (cause != null) {
        cause.message?.takeIf { it.isNotBlank() }?.let { parts.add(it) }
        parts.add(cause.javaClass.simpleName)
        cause = cause.cause
    }
    return parts.joinToString(" ")
}

private fun mapGoogleSignInError(message: String?, throwable: Throwable?): String? {
    val combined = buildCombinedErrorMessage(message, throwable)
    return when {
        combined.contains("28444", true) ||
            combined.contains("Developer console is not set up correctly", true) ->
            "Google Sign-In belum dikonfigurasi. Rebuild app setelah update google-services.json, atau cek SHA-1 di Firebase Console."
        isGoogleDeveloperMisconfiguration(combined) ->
            "Konfigurasi Google Sign-In belum lengkap. Tambahkan SHA-1 debug ke Firebase Console, aktifkan Google di Authentication, lalu unduh ulang google-services.json."
        combined.contains("NoCredentialException", true) ->
            "Tidak ada akun Google di perangkat ini"
        else -> null
    }
}

private fun isGoogleDeveloperMisconfiguration(combined: String): Boolean =
    combined.contains("DEVELOPER_ERROR", true) ||
        combined.contains("Error code: 10", true) ||
        combined.contains("ApiException: 10", true) ||
        combined.contains("statusCode=10", true)

fun mapFirebaseAuthException(exception: FirebaseAuthException, fallback: String): String =
    when (exception.errorCode) {
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_WRONG_PASSWORD",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        -> "Email atau password salah"
        "ERROR_USER_NOT_FOUND" -> "Akun tidak ditemukan"
        "ERROR_EMAIL_ALREADY_IN_USE" -> "Email sudah terdaftar"
        "ERROR_INVALID_EMAIL" -> "Format email tidak valid"
        "ERROR_WEAK_PASSWORD" -> "Password terlalu lemah (min. 6 karakter)"
        "ERROR_NETWORK_REQUEST_FAILED" -> "Tidak ada koneksi internet"
        "ERROR_TOO_MANY_REQUESTS" -> "Terlalu banyak percobaan. Coba lagi nanti."
        "ERROR_USER_DISABLED" -> "Akun ini dinonaktifkan"
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
            "Email sudah terdaftar dengan metode login lain. Gunakan email/password."
        else -> mapFirebaseAuthError(exception.message).takeUnless { it == exception.message } ?: fallback
    }

fun mapFirebaseAuthError(message: String?): String = when {
    message == null -> "Terjadi kesalahan"
    message.contains("supplied auth credential", true) ||
        message.contains("invalid credential", true) ||
        message.contains("INVALID_LOGIN_CREDENTIALS", true) ||
        message.contains("ERROR_INVALID_CREDENTIAL", true) ||
        message.contains("ERROR_WRONG_PASSWORD", true) ||
        message.contains("ERROR_INVALID_LOGIN_CREDENTIALS", true) ->
        "Email atau password salah"
    message.contains("email address is badly formatted", true) ||
        message.contains("ERROR_INVALID_EMAIL", true) ->
        "Format email tidak valid"
    message.contains("password is invalid", true) -> "Password salah"
    message.contains("no user record", true) ||
        message.contains("ERROR_USER_NOT_FOUND", true) ->
        "Akun tidak ditemukan"
    message.contains("email address is already in use", true) ||
        message.contains("ERROR_EMAIL_ALREADY_IN_USE", true) ->
        "Email sudah terdaftar"
    message.contains("weak password", true) ||
        message.contains("too weak", true) ||
        message.contains("ERROR_WEAK_PASSWORD", true) ->
        "Password terlalu lemah (min. 6 karakter)"
    message.contains("network error", true) ||
        message.contains("ERROR_NETWORK_REQUEST_FAILED", true) ->
        "Tidak ada koneksi internet"
    message.contains("ERROR_TOO_MANY_REQUESTS", true) ->
        "Terlalu banyak percobaan. Coba lagi nanti."
    message.contains("ERROR_USER_DISABLED", true) ->
        "Akun ini dinonaktifkan"
    message.contains("CONFIGURATION_NOT_FOUND", true) ->
        "Konfigurasi Auth belum siap. Tunggu 5 menit lalu coba lagi, atau pastikan SHA-1 debug sudah ditambahkan di Firebase Console."
    else -> "Terjadi kesalahan saat autentikasi"
}

private fun isFirestoreError(message: String, throwable: Throwable?): Boolean {
    val combined = "$message ${throwable?.message.orEmpty()}"
    return combined.contains("PERMISSION_DENIED", true) ||
        combined.contains("NOT_FOUND", true) ||
        combined.contains("UNAVAILABLE", true) ||
        combined.contains("firestore", true) ||
        combined.contains("FirebaseFirestoreException", true)
}

fun mapFirestoreError(message: String?, throwable: Throwable? = null): String {
    val combined = "${message.orEmpty()} ${throwable?.message.orEmpty()}"
    return when {
        combined.contains("PERMISSION_DENIED", true) -> "Anda tidak memiliki izin untuk aksi ini"
        combined.contains("NOT_FOUND", true) -> "Data tidak ditemukan"
        combined.contains("UNAVAILABLE", true) -> "Layanan sementara tidak tersedia. Coba lagi."
        isNetworkError(message, throwable) -> "Tidak ada koneksi internet"
        !message.isNullOrBlank() -> message
        else -> "Gagal mengakses data"
    }
}

private fun isStorageError(message: String, throwable: Throwable?): Boolean {
    val combined = "$message ${throwable?.message.orEmpty()}"
    return combined.contains("storage", true) ||
        combined.contains("object does not exist", true) ||
        combined.contains("quota", true)
}

fun mapStorageError(message: String?, throwable: Throwable? = null): String {
    val combined = "${message.orEmpty()} ${throwable?.message.orEmpty()}"
    return when {
        combined.contains("unauthorized", true) ||
        combined.contains("not authorized", true) ||
        combined.contains("PERMISSION_DENIED", true) ->
            "Anda tidak memiliki izin untuk mengunggah file"
        combined.contains("quota", true) -> "Penyimpanan penuh"
        isNetworkError(message, throwable) -> "Tidak ada koneksi internet"
        !message.isNullOrBlank() -> message
        else -> "Gagal mengunggah file"
    }
}

private fun isNetworkError(message: String?, throwable: Throwable?): Boolean {
    val combined = "${message.orEmpty()} ${throwable?.message.orEmpty()}"
    return combined.contains("network", true) ||
        combined.contains("Unable to resolve host", true) ||
        combined.contains("timeout", true) ||
        combined.contains("UNAVAILABLE", true)
}

fun resourceError(fallback: String, throwable: Throwable? = null, message: String? = throwable?.message): Resource.Error =
    Resource.Error(mapError(message, throwable, fallback), throwable)
