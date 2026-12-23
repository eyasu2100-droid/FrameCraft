package com.framecraft.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BlueprintNavy = Color(0xFF0F2D4A)
val BlueprintSteel = Color(0xFF1E6091)
val DraftingAmber = Color(0xFFD97706)
val DraftingAmberSoft = Color(0xFFFEF3C7)
val EmeraldAccent = Color(0xFF059669)
val EmeraldSoft = Color(0xFFD1FAE5)
val SlateBorder = Color(0xFFDCE3EC)
val DraftingCanvasBg = Color(0xFFF3F6FA)

private val LightColorScheme = lightColorScheme(
    primary = BlueprintNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E6F5),
    onPrimaryContainer = Color(0xFF082038),
    secondary = BlueprintSteel,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDAEBF9),
    onSecondaryContainer = Color(0xFF0D2F4A),
    tertiary = DraftingAmber,
    onTertiary = Color.White,
    tertiaryContainer = DraftingAmberSoft,
    onTertiaryContainer = Color(0xFF6B3700),
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFEDF1F7),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7BB7F0),
    onPrimary = Color(0xFF082038),
    primaryContainer = Color(0xFF133859),
    onPrimaryContainer = Color(0xFFD6E9FC),
    secondary = Color(0xFF64B5F6),
    onSecondary = Color(0xFF0B253A),
    secondaryContainer = Color(0xFF173D5C),
    onSecondaryContainer = Color(0xFFD1E9FF),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = Color(0xFF5C3500),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0B121B),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131D2A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1C293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF233246),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp),
    titleSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
)

@Composable
fun FrameCraftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        content = content,
    )
}
