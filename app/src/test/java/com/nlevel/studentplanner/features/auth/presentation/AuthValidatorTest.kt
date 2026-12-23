package com.nlevel.studentplanner.features.auth.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun emailValidator_correctlyValidatesEmailFormats() {
        assertTrue(EmailValidator.isValidEmail("student@nlevel.com"))
        assertTrue(EmailValidator.isValidEmail("user.name+test@domain.co.uk"))
        assertFalse(EmailValidator.isValidEmail("invalid-email"))
        assertFalse(EmailValidator.isValidEmail("student@"))
        assertFalse(EmailValidator.isValidEmail("@domain.com"))
        assertFalse(EmailValidator.isValidEmail(""))
    }

    @Test
    fun passwordStrength_evaluatesWeakMediumStrongVeryStrong() {
        assertEquals(PasswordStrength.WEAK, PasswordStrength.evaluate("short"))
        assertEquals(PasswordStrength.MEDIUM, PasswordStrength.evaluate("password8"))
        assertEquals(PasswordStrength.STRONG, PasswordStrength.evaluate("Password8"))
        assertEquals(PasswordStrength.VERY_STRONG, PasswordStrength.evaluate("Password8!"))
    }
}
