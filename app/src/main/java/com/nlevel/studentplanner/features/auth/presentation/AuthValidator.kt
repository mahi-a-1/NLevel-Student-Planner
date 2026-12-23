package com.nlevel.studentplanner.features.auth.presentation

import androidx.compose.ui.graphics.Color
import java.util.regex.Pattern

enum class PasswordStrength(
    val label: String,
    val color: Color,
    val score: Int
) {
    WEAK("Weak", Color(0xFFE53935), 1),
    MEDIUM("Medium", Color(0xFFFB8C00), 2),
    STRONG("Strong", Color(0xFF43A047), 3),
    VERY_STRONG("Very Strong", Color(0xFF1E88E5), 4);

    companion object {
        fun evaluate(password: String): PasswordStrength {
            if (password.isBlank()) return WEAK

            var score = 0
            if (password.length >= 8) score++
            if (password.any { it.isUpperCase() }) score++
            if (password.any { it.isDigit() }) score++
            if (password.any { !it.isLetterOrDigit() }) score++

            return when (score) {
                0, 1 -> WEAK
                2 -> MEDIUM
                3 -> STRONG
                else -> VERY_STRONG
            }
        }
    }
}

object EmailValidator {
    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    )

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotEmpty() && EMAIL_PATTERN.matcher(trimmed).matches()
    }
}
