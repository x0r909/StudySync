package com.augiearistitosudiarto.studysync.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorsTest {

    @Test
    fun validateLogin_emptyEmail() {
        val errors = validateLogin("", "password123")
        assertEquals("Email wajib diisi", errors.email)
        assertNull(errors.password)
        assertTrue(errors.hasErrors())
    }

    @Test
    fun validateLogin_invalidEmail() {
        val errors = validateLogin("not-an-email", "password123")
        assertEquals("Format email tidak valid", errors.email)
        assertNull(errors.password)
    }

    @Test
    fun validateLogin_emptyPassword() {
        val errors = validateLogin("user@example.com", "")
        assertNull(errors.email)
        assertEquals("Password wajib diisi", errors.password)
    }

    @Test
    fun validateLogin_shortPassword() {
        val errors = validateLogin("user@example.com", "12345")
        assertEquals("Password terlalu lemah (min. 6 karakter)", errors.password)
    }

    @Test
    fun validateLogin_valid() {
        val errors = validateLogin("user@example.com", "password123")
        assertFalse(errors.hasErrors())
        assertNull(errors.email)
        assertNull(errors.password)
    }

    @Test
    fun validateRegister_emptyName() {
        val errors = validateRegister("", "user@example.com", "password123", "password123")
        assertEquals("Nama wajib diisi", errors.name)
    }

    @Test
    fun validateRegister_confirmPasswordMismatch() {
        val errors = validateRegister("Augie", "user@example.com", "password123", "different")
        assertEquals("Konfirmasi password tidak cocok", errors.confirmPassword)
    }

    @Test
    fun validateRegister_emptyConfirmPassword() {
        val errors = validateRegister("Augie", "user@example.com", "password123", "")
        assertEquals("Konfirmasi password wajib diisi", errors.confirmPassword)
    }

    @Test
    fun validateRegister_valid() {
        val errors = validateRegister("Augie", "user@example.com", "password123", "password123")
        assertFalse(errors.hasErrors())
        assertNull(errors.name)
        assertNull(errors.email)
        assertNull(errors.password)
        assertNull(errors.confirmPassword)
    }
}
