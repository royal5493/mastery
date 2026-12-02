package com.mastery.workout.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object MasteryPalette {
    val Obsidian = Color(0xFF0B0E14)
    val CardDark = Color(0xFF141923)
    val SurfaceElevated = Color(0xFF1C2433)
    val BorderDark = Color(0xFF263042)

    val LightBg = Color(0xFFF3F6FA)
    val CardLight = Color(0xFFFFFFFF)
    val SurfaceLightAlt = Color(0xFFE7EDF5)

    val ElectricBlue = Color(0xFF3B82F6)
    val ElectricBlueDark = Color(0xFF2563EB)
    val Emerald = Color(0xFF10B981)
    val Amber = Color(0xFFF59E0B)
    val Coral = Color(0xFFEF4444)
    val Purple = Color(0xFF8B5CF6)
    val Cyan = Color(0xFF06B6D4)
    val Pink = Color(0xFFEC4899)
}

private val DarkColorScheme = darkColorScheme(
    primary = MasteryPalette.ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1D3461),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = MasteryPalette.Emerald,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = MasteryPalette.Amber,
    background = MasteryPalette.Obsidian,
    onBackground = Color(0xFFF8FAFC),
    surface = MasteryPalette.CardDark,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = MasteryPalette.SurfaceElevated,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = MasteryPalette.BorderDark,
    error = MasteryPalette.Coral,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = MasteryPalette.ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = MasteryPalette.Emerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = MasteryPalette.Amber,
    background = MasteryPalette.LightBg,
    onBackground = Color(0xFF0F172A),
    surface = MasteryPalette.CardLight,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = MasteryPalette.SurfaceLightAlt,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = MasteryPalette.Coral,
    onError = Color.White
)

private val MasteryTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

fun muscleGroupColor(muscleGroup: String): Color = when (muscleGroup) {
    "Chest" -> Color(0xFF3B82F6)
    "Back" -> Color(0xFF10B981)
    "Shoulders" -> Color(0xFF8B5CF6)
    "Upper Arms" -> Color(0xFF06B6D4)
    "Forearms" -> Color(0xFF14B8A6)
    "Core" -> Color(0xFFF59E0B)
    "Thighs" -> Color(0xFFEF4444)
    "Glutes & Hips" -> Color(0xFFEC4899)
    "Calves" -> Color(0xFFF97316)
    "Cardio" -> Color(0xFF22C55E)
    "Plyometrics" -> Color(0xFFEAB308)
    "Full Body" -> Color(0xFF6366F1)
    "Neck" -> Color(0xFF64748B)
    "Stretching" -> Color(0xFF38BDF8)
    else -> Color(0xFF64748B)
}

@Composable
fun MasteryTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = MasteryTypography,
        content = content
    )
}
