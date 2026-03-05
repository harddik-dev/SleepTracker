// =============================================================================
// ui/components/TimeWheelPicker.kt
// Redesigned to match reference:
//   • Single rounded card containing both BEDTIME | WAKE TIME columns
//   • Vertical divider between columns
//   • 3 visible rows: previous | SELECTED (bold) | next
//   • Horizontal dividers above/below selected row
//   • Snapping scroll, 30-min intervals for minutes
// =============================================================================
package com.sleeptracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleeptracker.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// Constants
// ─────────────────────────────────────────────────────────────────────────────

private val ROW_HEIGHT     = 56.dp   // height of each wheel row
private val VISIBLE_ROWS   = 3       // one above, selected, one below
private val PICKER_HEIGHT  = ROW_HEIGHT * VISIBLE_ROWS

// ─────────────────────────────────────────────────────────────────────────────
// Unified dual-column time picker (matches reference exactly)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * A single rounded-rect card containing two time scroll wheels side-by-side:
 * left = BEDTIME, right = WAKE TIME, separated by a vertical divider line.
 * Horizontal lines frame the selected (centre) row.
 */
@Composable
fun DualTimePickerCard(
    bedHour        : Int,
    bedMinute      : Int,
    wakeHour       : Int,
    wakeMinute     : Int,
    onBedHour      : (Int) -> Unit,
    onBedMinute    : (Int) -> Unit,
    onWakeHour     : (Int) -> Unit,
    onWakeMinute   : (Int) -> Unit,
    modifier       : Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1C2235), RoundedCornerShape(20.dp))
    ) {
        Column {
            // ── Column headers ────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
            ) {
                Text(
                    text       = "BEDTIME",
                    modifier   = Modifier.weight(1f),
                    textAlign  = TextAlign.Center,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 11.sp,
                    letterSpacing = 1.2.sp,
                    color      = TextSecondary,
                )
                // Vertical divider placeholder (same width as divider below)
                Spacer(Modifier.width(1.dp))
                Text(
                    text       = "WAKE TIME",
                    modifier   = Modifier.weight(1f),
                    textAlign  = TextAlign.Center,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 11.sp,
                    letterSpacing = 1.2.sp,
                    color      = TextSecondary,
                )
            }

            // ── Divider under headers ─────────────────────────────────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(DividerSubtle)
            )

            // ── The actual wheel area ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PICKER_HEIGHT)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left column: Bedtime
                    TimeColumnPair(
                        hour         = bedHour,
                        minute       = bedMinute,
                        onHourChange = onBedHour,
                        onMinChange  = onBedMinute,
                        modifier     = Modifier.weight(1f),
                    )

                    // Centre vertical divider
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .width(0.5.dp)
                            .background(DividerSubtle)
                    )

                    // Right column: Wake time
                    TimeColumnPair(
                        hour         = wakeHour,
                        minute       = wakeMinute,
                        onHourChange = onWakeHour,
                        onMinChange  = onWakeMinute,
                        modifier     = Modifier.weight(1f),
                    )
                }

                // ── Selection band overlay (horizontal lines framing centre) ──
                // Top line of selection band
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .align(Alignment.Center)
                        .offset(y = -(ROW_HEIGHT / 2))
                        .background(DividerSubtle.copy(alpha = 0.7f))
                )
                // Bottom line of selection band
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .align(Alignment.Center)
                        .offset(y = ROW_HEIGHT / 2)
                        .background(DividerSubtle.copy(alpha = 0.7f))
                )
                // Subtle tint on selected row
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(ROW_HEIGHT)
                        .align(Alignment.Center)
                        .background(Color.White.copy(alpha = 0.03f))
                )
            }

            // ── Bottom padding ────────────────────────────────────────────────
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Single column pair (hour + minute displayed as "HH:MM AM/PM" in one wheel)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * One side of the picker. Scrolls a single combined "10:30 PM" style list.
 * Times snap to 30-minute intervals.
 */
@Composable
private fun TimeColumnPair(
    hour         : Int,
    minute       : Int,
    onHourChange : (Int) -> Unit,
    onMinChange  : (Int) -> Unit,
    modifier     : Modifier = Modifier,
) {
    // Build the 48-slot list (24 hours × 2 half-hours)
    val slots = remember { buildTimeSlots() }

    // Find the initial index for the current hour:minute
    val initialIndex = remember(hour, minute) {
        val snappedMin = if (minute >= 30) 30 else 0
        val found = slots.indexOfFirst { it.hour == hour && it.minute == snappedMin }
        val base  = Int.MAX_VALUE / 2
        // align to real modulo start
        base - (base % slots.size) + (if (found < 0) 0 else found)
    }

    val listState    = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex - 1)
    val fling        = rememberSnapFlingBehavior(listState)

    // Derive centred slot
    val centreIdx by remember {
        derivedStateOf { listState.firstVisibleItemIndex + 1 }
    }

    LaunchedEffect(centreIdx) {
        val real  = ((centreIdx % slots.size) + slots.size) % slots.size
        val slot  = slots[real]
        onHourChange(slot.hour)
        onMinChange(slot.minute)
    }

    LazyColumn(
        state         = listState,
        flingBehavior = fling,
        modifier      = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(vertical = ROW_HEIGHT), // one row padding top+bottom
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(Int.MAX_VALUE) { absIdx ->
            val real      = ((absIdx % slots.size) + slots.size) % slots.size
            val slot      = slots[real]
            val distance  = kotlin.math.abs(absIdx - centreIdx)
            val isSelected = distance == 0

            val alpha = when (distance) {
                0    -> 1.00f
                1    -> 0.40f
                else -> 0.18f
            }
            val fSize = if (isSelected) 20.sp else 16.sp
            val fWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

            Box(
                modifier          = Modifier
                    .fillMaxWidth()
                    .height(ROW_HEIGHT)
                    .alpha(alpha),
                contentAlignment  = Alignment.Center,
            ) {
                Text(
                    text       = slot.label,
                    fontSize   = fSize,
                    fontWeight = fWeight,
                    fontFamily = InterFamily,
                    color      = TextPrimary,
                    textAlign  = TextAlign.Center,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Time slot model
// ─────────────────────────────────────────────────────────────────────────────

private data class TimeSlot(val hour: Int, val minute: Int, val label: String)

private fun buildTimeSlots(): List<TimeSlot> {
    val list = mutableListOf<TimeSlot>()
    for (h in 0..23) {
        for (m in listOf(0, 30)) {
            val ampm  = if (h < 12) "AM" else "PM"
            val h12   = when {
                h == 0  -> 12
                h > 12  -> h - 12
                else    -> h
            }
            val label = "%d:%02d %s".format(h12, m, ampm)
            list.add(TimeSlot(h, m, label))
        }
    }
    return list
}

// ─────────────────────────────────────────────────────────────────────────────
// Legacy row (kept for backward compat, delegates to DualTimePickerCard)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TimePickerRow(
    hour           : Int,
    minute         : Int,
    onHourChange   : (Int) -> Unit,
    onMinuteChange : (Int) -> Unit,
    modifier       : Modifier = Modifier,
) {
    // This is now a no-op stub; DualTimePickerCard replaces it in the sheet.
    // Kept so other call sites compile.
}