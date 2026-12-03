package com.axilane.auto.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Axilane-Auto design tokens.
 *
 * Inherits the Axilane brand palette unchanged so the car screen and the
 * phone app read as one product: deep graphite ground, electric blue for the
 * primary signal, soft cyan for live/connected state. Values here are the only
 * place a raw brand colour should appear; screens reference the semantic names.
 */
object AxilaneColor {
    // Brand spine — identical to Branding/Axilane/README.md.
    val Graphite = Color(0xFF0B0D12)
    val ElectricBlue = Color(0xFF3B7BFF)
    val SoftCyan = Color(0xFF5FE6FF)
    val Paper = Color(0xFFFFFFFF)
    val Mist = Color(0xFFE6E9F0)

    // Derived surfaces. Head units sit in dark cabins, so dark is the default theme
    // and light exists only for daylight readability on a bright panel.
    val Ink = Color(0xFF11141B)
    val Panel = Color(0xFF161A23)
    val PanelRaised = Color(0xFF1E2430)
    val Hairline = Color(0xFF2A313F)
    val TextPrimary = Color(0xFFF4F6FA)
    val TextSecondary = Color(0xFF9AA4B5)
    val TextMuted = Color(0xFF9AA4B5)

    // Daylight equivalents.
    val DayCanvas = Color(0xFFF2F4F8)
    val DayPanel = Color(0xFFFFFFFF)
    val DayPanelRaised = Color(0xFFE9EDF4)
    val DayHairline = Color(0xFFD3DAE6)
    val DayTextPrimary = Color(0xFF0B0D12)
    val DayTextSecondary = Color(0xFF4A5567)
    val DayTextMuted = Color(0xFF4A5567)

    // Semantic state. Warnings never reuse the brand accent so a fault never
    // reads as "connected".
    val Connected = Color(0xFF3DDC97)
    val Warning = Color(0xFFFFB020)
    val Fault = Color(0xFFFF5D5D)
}

/** Spacing scale: a 4 dp base with the steps the car UI actually uses. */
object AxilaneSpace {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val huge = 48.dp
}

/** Corner radii. Head units are glanced at, so nothing is tighter than 10 dp. */
object AxilaneRadius {
    val chip = 10.dp
    val card = 16.dp
    val panel = 22.dp
    val hero = 28.dp
    val pill = 100.dp
}

/**
 * Type scale for a screen read at arm's length while moving.
 * Sizes are sp so a system font-scale change still applies, but the floor is
 * deliberately higher than a phone app: nothing a driver must read goes below 14 sp.
 */
object AxilaneType {
    const val displaySize = 44f
    const val titleSize = 28f
    const val headingSize = 21f
    const val bodySize = 16f
    const val labelSize = 14f
    const val captionSize = 13f
}

/** Motion. Durations are short: a car screen must never feel like it is loading. */
object AxilaneMotion {
    const val fast = 140
    const val standard = 220
    const val gentle = 320

    /** Splash sequence timings, shared with the startup animation screen. */
    const val splashHold = 220
    const val splashReveal = 440
    const val splashFade = 240
}
