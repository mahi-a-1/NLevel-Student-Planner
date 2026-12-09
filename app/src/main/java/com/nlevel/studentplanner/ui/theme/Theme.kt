package com.nlevel.studentplanner.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SoftPeach = Color(0xFFFAD6A5)
private val WarmGold = Color(0xFFDAA06D)
private val White = Color(0xFFFFFFFF)
private val DarkBrown = Color(0xFF493626)

private val NLevelColorScheme = lightColorScheme(
    primary = WarmGold,
    onPrimary = White,

    primaryContainer = SoftPeach,
    onPrimaryContainer = DarkBrown,

    secondary = WarmGold,
    onSecondary = White,

    secondaryContainer = SoftPeach,
    onSecondaryContainer = DarkBrown,

    tertiary = WarmGold,
    onTertiary = White,

    background = White,
    onBackground = DarkBrown,

    surface = White,
    onSurface = DarkBrown,

    surfaceVariant = SoftPeach,
    onSurfaceVariant = DarkBrown,

    outline = WarmGold,

    error = Color(0xFFB3261E),
    onError = White
)

private val NLevelShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NLevelTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NLevelColorScheme,
        typography = androidx.compose.material3.Typography(),
        shapes = NLevelShapes,
        content = content
    )
}