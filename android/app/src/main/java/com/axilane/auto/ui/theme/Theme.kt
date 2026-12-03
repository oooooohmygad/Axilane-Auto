package com.axilane.auto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Resolved theme values a screen reads. Kept separate from MaterialTheme because
 * several Axilane roles (hairline, muted text, connected/fault) have no Material slot.
 */
data class AxilanePalette(
    val canvas: Color,
    val panel: Color,
    val panelRaised: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val connected: Color,
    val warning: Color,
    val fault: Color,
    val isDark: Boolean,
)

private val DarkPalette = AxilanePalette(
    canvas = AxilaneColor.Graphite,
    panel = AxilaneColor.Panel,
    panelRaised = AxilaneColor.PanelRaised,
    hairline = AxilaneColor.Hairline,
    textPrimary = AxilaneColor.TextPrimary,
    textSecondary = AxilaneColor.TextSecondary,
    textMuted = AxilaneColor.TextMuted,
    accent = AxilaneColor.ElectricBlue,
    accentSoft = AxilaneColor.SoftCyan,
    connected = AxilaneColor.Connected,
    warning = AxilaneColor.Warning,
    fault = AxilaneColor.Fault,
    isDark = true,
)

private val LightPalette = AxilanePalette(
    canvas = AxilaneColor.DayCanvas,
    panel = AxilaneColor.DayPanel,
    panelRaised = AxilaneColor.DayPanelRaised,
    hairline = AxilaneColor.DayHairline,
    textPrimary = AxilaneColor.DayTextPrimary,
    textSecondary = AxilaneColor.DayTextSecondary,
    textMuted = AxilaneColor.DayTextMuted,
    accent = AxilaneColor.ElectricBlue,
    accentSoft = Color(0xFF0FA8C4),
    connected = Color(0xFF12855C),
    warning = Color(0xFF9A5B00),
    fault = Color(0xFFC62828),
    isDark = false,
)

private fun paletteFor(dark: Boolean) = if (dark) DarkPalette else LightPalette

val LocalAxilanePalette = staticCompositionLocalOf { DarkPalette }

private val AxilaneMaterialDark = darkColorScheme(
    primary = AxilaneColor.ElectricBlue,
    onPrimary = AxilaneColor.Paper,
    primaryContainer = AxilaneColor.PanelRaised,
    onPrimaryContainer = AxilaneColor.SoftCyan,
    secondary = AxilaneColor.SoftCyan,
    onSecondary = AxilaneColor.Graphite,
    background = AxilaneColor.Graphite,
    onBackground = AxilaneColor.TextPrimary,
    surface = AxilaneColor.Panel,
    onSurface = AxilaneColor.TextPrimary,
    surfaceVariant = AxilaneColor.PanelRaised,
    onSurfaceVariant = AxilaneColor.TextSecondary,
    outline = AxilaneColor.Hairline,
    error = AxilaneColor.Fault,
)

private val AxilaneMaterialLight = lightColorScheme(
    primary = AxilaneColor.ElectricBlue,
    onPrimary = AxilaneColor.Paper,
    primaryContainer = AxilaneColor.DayPanelRaised,
    onPrimaryContainer = AxilaneColor.Graphite,
    secondary = Color(0xFF0FA8C4),
    onSecondary = AxilaneColor.Paper,
    background = AxilaneColor.DayCanvas,
    onBackground = AxilaneColor.DayTextPrimary,
    surface = AxilaneColor.DayPanel,
    onSurface = AxilaneColor.DayTextPrimary,
    surfaceVariant = AxilaneColor.DayPanelRaised,
    onSurfaceVariant = AxilaneColor.DayTextSecondary,
    outline = AxilaneColor.DayHairline,
    error = Color(0xFFC62828),
)

/** System sans throughout: head units vary, so the app never ships a display face. */
private val AxilaneTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold,
        fontSize = AxilaneType.displaySize.sp, lineHeight = 50.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold,
        fontSize = AxilaneType.titleSize.sp, lineHeight = 36.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold,
        fontSize = AxilaneType.headingSize.sp, lineHeight = 28.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal,
        fontSize = AxilaneType.bodySize.sp, lineHeight = 24.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium,
        fontSize = AxilaneType.labelSize.sp, lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal,
        fontSize = AxilaneType.captionSize.sp, lineHeight = 18.sp,
    ),
)

@Composable
fun AxilaneAutoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(darkTheme)
    CompositionLocalProvider(LocalAxilanePalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) AxilaneMaterialDark else AxilaneMaterialLight,
            typography = AxilaneTypography,
            content = content,
        )
    }
}

/** Shorthand so screens can write `Axilane.palette` rather than the long local name. */
object Axilane {
    val palette: AxilanePalette
        @Composable get() = LocalAxilanePalette.current
}
