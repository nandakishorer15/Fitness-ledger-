package com.nandakishore.fitnessledger.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LedgerColors = darkColorScheme(
    primary = Color(0xFFB6F36B),
    onPrimary = Color(0xFF14200C),
    secondary = Color(0xFF83D8C8),
    onSecondary = Color(0xFF0F201C),
    background = Color(0xFF0E1511),
    onBackground = Color(0xFFEFF4EC),
    surface = Color(0xFF1A241D),
    onSurface = Color(0xFFEFF4EC),
    surfaceVariant = Color(0xFF243128),
    onSurfaceVariant = Color(0xFFA9BBA8),
    error = Color(0xFFFFB4AB),
)

private val LedgerTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp),
)

@Composable
fun FitnessLedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LedgerColors, typography = LedgerTypography, content = content)
}
