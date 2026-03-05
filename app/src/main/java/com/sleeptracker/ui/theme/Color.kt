// =============================================================================
// ui/theme/Color.kt
// Design tokens extracted from Figma: Sleep Tracker (node-id 1-2)
// =============================================================================
package com.sleeptracker.ui.theme

import androidx.compose.ui.graphics.Color

// ── Background & Surface ─────────────────────────────────────────────────────
/** Deep midnight navy — primary background */
val BackgroundDeep      = Color(0xFF0B0D17)
/** Slightly elevated card/sheet surface */
val SurfaceCard         = Color(0xFF131726)
/** Bottom-sheet & modal background */
val SurfaceSheet        = Color(0xFF1A1F35)
/** Subtle divider / ghost-bar stroke */
val DividerSubtle       = Color(0xFF252A42)

// ── Bar Gradient — Indigo → Amber (sleep quality spectrum) ───────────────────
/** Gradient start: deep indigo (low rating / bedtime end) */
val BarGradientStart    = Color(0xFF5B4BEB)   // #5B4BEB
/** Gradient mid: periwinkle / blue-violet */
val BarGradientMid      = Color(0xFF7B6CF6)   // #7B6CF6
/** Gradient end: warm amber (high rating / wake-time end) */
val BarGradientEnd      = Color(0xFFFFC14E)   // #FFC14E

// ── Star Rating ───────────────────────────────────────────────────────────────
/** Filled star fill */
val StarActive          = Color(0xFFFFD166)   // #FFD166
/** Star outer glow (shadow / bloom) */
val StarGlow            = Color(0xFFFFC14E)   // #FFC14E  alpha applied in code
/** Empty star outline */
val StarInactive        = Color(0xFF2E344F)   // #2E344F

// ── Ghost Bar ─────────────────────────────────────────────────────────────────
/** Dashed outline stroke for missing days */
val GhostBarStroke      = Color(0xFF3A4166)   // #3A4166
/** Ghost bar fill (very subtle tint) */
val GhostBarFill        = Color(0x0D3A4166)   // 5 % opacity of stroke color

// ── Text ──────────────────────────────────────────────────────────────────────
val TextPrimary         = Color(0xFFEBEDF5)   // #EBEDF5
val TextSecondary       = Color(0xFF8891B4)   // #8891B4
val TextTertiary        = Color(0xFF4E567A)   // #4E567A

// ── Accent / CTA ─────────────────────────────────────────────────────────────
val AccentIndigo        = Color(0xFF7B6CF6)   // same as mid-gradient — primary action
val AccentAmber         = Color(0xFFFFC14E)   // secondary / warm accent

// ── Semantic helpers ─────────────────────────────────────────────────────────
val RatingColor1        = Color(0xFF5B4BEB)   // rating 1 star — deep indigo
val RatingColor2        = Color(0xFF6E5CF0)
val RatingColor3        = Color(0xFF9B7FEE)
val RatingColor4        = Color(0xFFD4A94A)
val RatingColor5        = Color(0xFFFFC14E)   // rating 5 stars — amber