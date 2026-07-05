package com.augiearistitosudiarto.studysync.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorMapperTest {

    @Test
    fun mapFirebaseAuthError_invalidCredential() {
        assertEquals(
            "Email atau password salah",
            mapFirebaseAuthError("The supplied auth credential is incorrect, malformed or has expired."),
        )
    }

    @Test
    fun mapError_invalidCredentialFromThrowable() {
        val message = mapError(
            message = "Gagal masuk",
            throwable = Exception("The supplied auth credential is incorrect, malformed or has expired."),
            fallback = "Gagal masuk",
        )
        assertEquals("Email atau password salah", message)
    }

    @Test
    fun mapError_googleDeveloperMisconfiguration() {
        val message = mapError(
            message = "Gagal masuk dengan Google",
            throwable = Exception("10: DEVELOPER_ERROR"),
            fallback = "Gagal masuk dengan Google",
        )
        assertTrue(message.contains("SHA-1"))
    }

    @Test
    fun mapFirebaseAuthError_weakPassword() {
        assertEquals(
            "Password terlalu lemah (min. 6 karakter)",
            mapFirebaseAuthError("The password is too weak"),
        )
    }

    @Test
    fun mapFirestoreError_permissionDenied() {
        assertEquals(
            "Anda tidak memiliki izin untuk aksi ini",
            mapFirestoreError("PERMISSION_DENIED: missing permission"),
        )
    }

    @Test
    fun mapStorageError_unauthorized() {
        assertEquals(
            "Anda tidak memiliki izin untuk mengunggah file",
            mapStorageError("User is not authorized"),
        )
    }

    @Test
    fun sanitizeStorageFilename_stripsUnsafeCharacters() {
        val sanitized = sanitizeStorageFilename("../../evil.exe")
        assertTrue(sanitized.matches(Regex("^[a-zA-Z0-9._-]+$")))
        assertTrue(!sanitized.contains("/"))
    }
}
