package com.os2027.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Identité visuelle : « lagon malgache ». Encre bleu-nuit, eau turquoise, latérite rouge pour l'urgent,
 * aloès pour la réussite. Les chiffres et titres sont en serif, le reste en sans-serif.
 */
enum class AccentChoice(val label: String, val light: Color, val dark: Color) {
    Lagon("Lagon", Color(0xFF0E7C8B), Color(0xFF4FC3D1)),
    Indigo("Indigo", Color(0xFF4A55C8), Color(0xFF9AA3FF)),
    Laterite("Latérite", Color(0xFFB84A32), Color(0xFFFF8F73)),
    Prune("Prune", Color(0xFF8A3B7A), Color(0xFFE59BD6)),
    Aloes("Aloès", Color(0xFF2E7D5B), Color(0xFF6FD3A3))
}

@Immutable
class OsPalette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val ink: Color,
    val inkSoft: Color,
    val accent: Color,
    val onAccent: Color,
    val good: Color,
    val warn: Color,
    val bad: Color
)

val LocalOs = staticCompositionLocalOf<OsPalette> { error("OsTheme manquant") }
val LocalDateFmt = compositionLocalOf { "dd/MM/yyyy" }
val LocalCurrency = compositionLocalOf { "MGA" }
val LocalHide = compositionLocalOf { false }

object Os {
    val c: OsPalette
        @Composable @ReadOnlyComposable get() = LocalOs.current
}

private val Serif = FontFamily.Serif

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 56.sp, lineHeight = 60.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 38.sp),
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 27.sp, lineHeight = 33.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OsTheme(dark: Boolean, accent: AccentChoice, content: @Composable () -> Unit) {
    val a = if (dark) accent.dark else accent.light
    val p = if (dark) {
        OsPalette(
            dark = true, bg = Color(0xFF0B1620), surface = Color(0xFF132230), surfaceHigh = Color(0xFF1B2E3F),
            outline = Color(0xFF2A3F52), ink = Color(0xFFEAF1F6), inkSoft = Color(0xFF93A7B6),
            accent = a, onAccent = Color(0xFF071822),
            good = Color(0xFF5CCB8F), warn = Color(0xFFF0B84A), bad = Color(0xFFFF7A62)
        )
    } else {
        OsPalette(
            dark = false, bg = Color(0xFFF1F4F6), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFE7ECEF),
            outline = Color(0xFFD5DDE2), ink = Color(0xFF0F1B26), inkSoft = Color(0xFF5A6B79),
            accent = a, onAccent = Color(0xFFFFFFFF),
            good = Color(0xFF2E8B57), warn = Color(0xFFB87A0A), bad = Color(0xFFC4412B)
        )
    }
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = lerp(p.surface, p.accent, 0.22f), onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = lerp(p.surface, p.accent, 0.25f), onSecondaryContainer = p.ink,
            background = p.bg, onBackground = p.ink,
            surface = p.surface, onSurface = p.ink,
            surfaceVariant = p.surfaceHigh, onSurfaceVariant = p.inkSoft,
            outline = p.outline, outlineVariant = p.outline,
            error = p.bad, surfaceTint = p.accent
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = lerp(p.surface, p.accent, 0.16f), onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = lerp(p.surface, p.accent, 0.18f), onSecondaryContainer = p.ink,
            background = p.bg, onBackground = p.ink,
            surface = p.surface, onSurface = p.ink,
            surfaceVariant = p.surfaceHigh, onSurfaceVariant = p.inkSoft,
            outline = p.outline, outlineVariant = p.outline,
            error = p.bad, surfaceTint = p.accent
        )
    }
    CompositionLocalProvider(LocalOs provides p) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}
