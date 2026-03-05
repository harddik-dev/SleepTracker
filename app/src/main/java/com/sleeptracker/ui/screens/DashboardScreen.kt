package com.sleeptracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sleeptracker.ui.components.*
import com.sleeptracker.ui.theme.*
import com.sleeptracker.viewmodel.*
import java.time.format.DateTimeFormatter
import java.time.LocalDate

// Dashboard Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SleepViewModel = hiltViewModel(),
) {
    val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
    val sheet     by viewModel.sheetState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(sheet.isVisible) {
        if (sheet.isVisible) sheetState.show() else sheetState.hide()
    }

    // Compute quality % from avg rating (rating 1–5 → 0–100%)
    val qualityPercent = ((dashboard.averageRating / 5f) * 100).toInt()

    // Week range label e.g. "Oct 16 - 22"
    val weekLabel = rememberWeekLabel(dashboard.weekBars)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp) // bottom nav height
                .verticalScroll(rememberScrollState())
        ) {

            // ── Top Bar ───────────────────────────────────────────────────────
            TopBar()

            // ── Week Navigation ───────────────────────────────────────────────
            WeekNavRow(
                weekLabel   = weekLabel,
                onPrevious  = { viewModel.previousWeek() },
                onNext      = { viewModel.nextWeek() },
            )

            Spacer(Modifier.height(28.dp))

            // ── Average Quality Hero ──────────────────────────────────────────
            QualityHero(
                qualityPercent = qualityPercent,
                hasData        = dashboard.averageRating > 0f,
            )

            Spacer(Modifier.height(28.dp))

            // ── Bar Graph Card ────────────────────────────────────────────────
            BarGraphCard(
                bars      = dashboard.weekBars,
                isLoading = dashboard.isLoading,
                onBarTap  = { viewModel.openSheet(it.date) },
            )

            Spacer(Modifier.height(24.dp))
        }

        // ── Bottom Navigation Bar ─────────────────────────────────────────────
        BottomNavBar(
            onAddClick = { viewModel.openSheet() },
            modifier   = Modifier.align(Alignment.BottomCenter),
        )
    }

    // ── Bottom Sheet ──────────────────────────────────────────────────────────
    if (sheet.isVisible) {
        LogSleepSheet(
            state         = sheet,
            sheetState    = sheetState,
            onDismiss     = { viewModel.dismissSheet() },
            onBedHour     = { viewModel.setBedHour(it) },
            onBedMinute   = { viewModel.setBedMinute(it) },
            onWakeHour    = { viewModel.setWakeHour(it) },
            onWakeMinute  = { viewModel.setWakeMinute(it) },
            onRating      = { viewModel.setRating(it) },
            onSave        = { viewModel.saveSleep() },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top Bar  — calendar icon | "Zen Sleep" centred | settings icon
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {


        Text(
            text       = "Zen Sleep",
            style      = MaterialTheme.typography.headlineSmall,
            color      = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign  = TextAlign.Center,
        )


    }

    HorizontalDivider(
        color     = DividerSubtle,
        thickness = 0.5.dp,
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Week Navigation  — "< Previous"  |  "Oct 16 - 22"  |  "Next >"
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WeekNavRow(
    weekLabel  : String,
    onPrevious : () -> Unit,
    onNext     : () -> Unit,
) {
    Row(
        modifier             = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Previous button
        Surface(
            onClick      = onPrevious,
            color        = SurfaceCard,
            shape        = RoundedCornerShape(50),
            modifier     = Modifier.height(40.dp),
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("‹", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Previous",
                    color      = TextPrimary,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = InterFamily,
                )
            }
        }

        // Week range
        Text(
            text      = weekLabel,
            color     = TextSecondary,
            fontSize  = 14.sp,
            fontFamily = InterFamily,
        )

        // Next button
        Surface(
            onClick  = onNext,
            color    = SurfaceCard,
            shape    = RoundedCornerShape(50),
            modifier = Modifier.height(40.dp),
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "Next",
                    color      = TextPrimary,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = InterFamily,
                )
                Text("›", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Quality Hero  — "Average Sleep Quality" / "82%" / "+5% trend badge"
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun QualityHero(qualityPercent: Int, hasData: Boolean) {
    Column(
        modifier          = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text      = "Average Sleep Quality",
            color     = TextSecondary,
            fontSize  = 15.sp,
            fontFamily = InterFamily,
        )
        Spacer(Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text       = if (hasData) "$qualityPercent%" else "--%",
                color      = TextPrimary,
                fontSize   = 56.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
            )

            // Trend badge — green pill (static display, wired to real delta if needed)
            if (hasData) {
                Surface(
                    color = Color(0xFF1A3A2A),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text     = "↗ 5%",
                        color    = Color(0xFF4ADE80),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bar Graph Card  — dark rounded card containing the canvas bar chart
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BarGraphCard(
    bars      : List<DayBarState>,
    isLoading : Boolean,
    onBarTap  : (DayBarState) -> Unit,
) {
    Surface(
        color    = SurfaceCard,
        shape    = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier         = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color       = AccentIndigo,
                        strokeWidth = 2.dp,
                        modifier    = Modifier.size(32.dp),
                    )
                }
            } else {
                SleepBarGraph(
                    bars       = bars,
                    onBarClick = onBarTap,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom Navigation Bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BottomNavBar(
    onAddClick : () -> Unit,
    modifier   : Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1020))
            .navigationBarsPadding()
            .height(72.dp),
    ) {
        // Left — Sleep tab


        // Centre — circular FAB
        Box(
            modifier          = Modifier.align(Alignment.Center),
            contentAlignment  = Alignment.Center,
        ) {
            // Outer glow ring
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(AccentIndigo.copy(alpha = 0.25f))
            )
            // Button
            Surface(
                onClick  = onAddClick,
                color    = Color(0xFF3A3CF0),
                shape    = CircleShape,
                modifier = Modifier.size(54.dp),
                shadowElevation = 8.dp,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector        = Icons.Rounded.Add,
                        contentDescription = "Log Sleep",
                        tint               = Color.White,
                        modifier           = Modifier.size(26.dp),
                    )
                }
            }
        }


    }
}

/** Formats "Oct 16 - 22" from the 7-bar list. */
@Composable
private fun rememberWeekLabel(bars: List<DayBarState>): String {
    return remember(bars) {
        if (bars.isEmpty()) return@remember ""
        val first = bars.first().date
        val last  = bars.last().date
        val fmt   = DateTimeFormatter.ofPattern("MMM d")
        val fmtDay = DateTimeFormatter.ofPattern("d")
        "${first.format(fmt)} - ${last.format(fmtDay)}"
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Log Sleep Bottom Sheet — redesigned to match reference image
// Layout: drag handle → "Log Sleep" + "Total Sleep: X.X Hours" (blue)
//         → dual-column time picker card (BEDTIME | WAKE TIME)
//         → Sleep Quality stars (centred, large)
//         → full-width pill "Save Sleep Log" button
// ═════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSleepSheet(
    state        : com.sleeptracker.viewmodel.SheetUiState,
    sheetState   : SheetState,
    onDismiss    : () -> Unit,
    onBedHour    : (Int) -> Unit,
    onBedMinute  : (Int) -> Unit,
    onWakeHour   : (Int) -> Unit,
    onWakeMinute : (Int) -> Unit,
    onRating     : (Int) -> Unit,
    onSave       : () -> Unit,
) {
    // Live "Total Sleep" calculation
    val totalHours = remember(state.bedHour, state.bedMinute, state.wakeHour, state.wakeMinute) {
        val bedMins  = state.bedHour * 60 + state.bedMinute
        var wakeMins = state.wakeHour * 60 + state.wakeMinute
        if (wakeMins <= bedMins) wakeMins += 24 * 60   // crosses midnight
        (wakeMins - bedMins) / 60f
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        containerColor   = Color(0xFF0D1120),
        shape            = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 6.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF3A3F5C))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            // ── Title ─────────────────────────────────────────────────────────
            Text(
                text       = "Log Sleep",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize   = 16.sp,
                color      = TextSecondary,
            )

            Spacer(Modifier.height(4.dp))

            // ── Total Sleep hero (blue, bold, large) ──────────────────────────
            Text(
                text       = "Total Sleep: ${"%.1f".format(totalHours)} Hours",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize   = 28.sp,
                color      = Color(0xFF4466FF),
            )

            Spacer(Modifier.height(20.dp))

            // ── Dual time picker card ─────────────────────────────────────────
            DualTimePickerCard(
                bedHour      = state.bedHour,
                bedMinute    = state.bedMinute,
                wakeHour     = state.wakeHour,
                wakeMinute   = state.wakeMinute,
                onBedHour    = onBedHour,
                onBedMinute  = onBedMinute,
                onWakeHour   = onWakeHour,
                onWakeMinute = onWakeMinute,
            )

            Spacer(Modifier.height(28.dp))

            // ── Sleep Quality ─────────────────────────────────────────────────
            Text(
                text       = "Sleep Quality",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize   = 15.sp,
                color      = TextSecondary,
            )

            Spacer(Modifier.height(14.dp))

            StarRating(
                rating         = state.rating,
                onRatingChange = onRating,
                starSize       = 42.dp,
                spacing        = 14.dp,
            )

            // Error text
            if (state.saveError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    state.saveError,
                    color    = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Save pill button ──────────────────────────────────────────────
            Button(
                onClick  = onSave,
                enabled  = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape  = RoundedCornerShape(50),   // full pill shape
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3A3CF0),
                    contentColor   = Color.White,
                ),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color       = Color.White,
                        modifier    = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text       = "Save Sleep Log",
                        fontSize   = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        letterSpacing = 0.3.sp,
                    )
                }
            }
        }
    }
}