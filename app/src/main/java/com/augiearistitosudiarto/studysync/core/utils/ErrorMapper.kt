package com.augiearistitosudiarto.studysync.core.utils

fun mapError(message: String?, throwable: Throwable? = null, fallback: String = "Terjadi kesalahan"): String {
    val raw = message ?: throwable?.message
    return when {
        raw == null -> fallback
        isAuthError(raw) -> mapFirebaseAuthError(raw)
        isFirestoreError(raw, throwable) -> mapFirestoreError(raw, throwable)
        isStorageError(raw, throwable) -> mapStorageError(raw, throwable)
        isNetworkError(raw, throwable) -> "Tidak ada koneksi internet"
        else -> raw
    }
}

fun Throwable?.toUserMessage(fallback: String = "Terjadi kesalahan"): String =
    mapError(message = this?.message, throwable = this, fallback = fallback)

fun Resource.Error.userMessage(fallback: String = "Terjadi kesalahan"): String =
    mapError(message, throwable, fallback)

private fun isAuthError(message: String): Boolean =
    message.contains("password", true) ||
        message.contains("email", true) ||
        message.contains("user record", true) ||
        message.contains("CONFIGURATION_NOT_FOUND", true) ||
        message.contains("identitytoolkit", true)

fun mapFirebaseAuthError(message: String?): String = when {
    message == null -> "Terjadi kesalahan"
    message.contains("email address is badly formatted", true) -> "Format email tidak valid"
    message.contains("password is invalid", true) -> "Password salah"
    message.contains("no user record", true) -> "Akun tidak ditemukan"
    message.contains("email address is already in use", true) -> "Email sudah terdaftar"
    message.contains("weak password", true) -> "Password terlalu lemah (min. 6 karakter)"
    message.contains("network error", true) -> "Tidak ada koneksi internet"
    message.contains("CONFIGURATION_NOT_FOUND", true) ->
        "Konfigurasi Auth belum siap. Tunggu 5 menit lalu coba lagi, atau pastikan SHA-1 debug sudah ditambahkan di Firebase Console."
    else -> message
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
        combined.contains("unauthorized", true) || combined.contains("PERMISSION_DENIED", true) ->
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
