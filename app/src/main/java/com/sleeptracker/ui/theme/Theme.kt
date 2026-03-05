// =============================================================================
// ui/theme/Theme.kt
// Material 3 dark-only theme wiring colors + typography from Figma tokens
// =============================================================================
package com.sleeptracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

// ── Dark colour scheme (the app is dark-only, matching Figma) ─────────────────
private val DarkColorScheme = darkColorScheme(
    primary          = AccentIndigo,
    onPrimary        = TextPrimary,
    primaryContainer = SurfaceCard,
    secondary        = AccentAmber,
    onSecondary      = BackgroundDeep,
    background       = BackgroundDeep,
    onBackground     = TextPrimary,
    surface          = SurfaceCard,
    onSurface        = TextPrimary,
    surfaceVariant   = SurfaceSheet,
    onSurfaceVariant = TextSecondary,
    outline          = DividerSubtle,
    outlineVariant   = GhostBarStroke,
    error            = Color(0xFFCF6679),
    onError          = Color(0xFF370007),
)

@Composable
fun SleepTrackerTheme(
    // Force dark — the Figma design is dark-only
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = DarkColorScheme

    // Make status-bar & nav-bar transparent / dark to match deep background
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setSystemBarsColor(
            color     = BackgroundDeep,
            darkIcons = false
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = SleepTrackerTypography,
        content     = content
    )
}

// ── Design-token Dimension constants ─────────────────────────────────────────
// Extracted from Figma spacing / corner-radius measurements
object Dimens {
    // Padding
    const val PaddingXS  = 4    // dp
    const val PaddingS   = 8    // dp
    const val PaddingM   = 16   // dp
    const val PaddingL   = 24   // dp
    const val PaddingXL  = 32   // dp
    const val PaddingXXL = 48   // dp

    // Corner radii
    const val RadiusS    = 8    // dp  — tag chips
    const val RadiusM    = 16   // dp  — cards
    const val RadiusL    = 24   // dp  — bottom sheet
    const val RadiusBar  = 6    // dp  — bar tops

    // Bar graph
    const val BarWidth      = 28   // dp — solid bar width
    const val BarSpacing    = 12   // dp — gap between bars
    const val GraphHeight   = 200  // dp — canvas height for bar chart

    // Bottom sheet
    const val SheetPeekHeight  = 0   // dp — fully collapsed when hidden
    const val PickerItemHeight = 56  // dp — each wheel row height
    const val PickerVisible    = 5   // number of visible items in wheel
}