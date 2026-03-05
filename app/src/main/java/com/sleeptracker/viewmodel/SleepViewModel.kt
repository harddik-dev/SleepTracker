// =============================================================================
// viewmodel/SleepViewModel.kt
// MVVM: State, business logic, 7-day pad, and sheet coordination
// =============================================================================
package com.sleeptracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sleeptracker.data.db.SleepEntry
import com.sleeptracker.data.repository.SleepRepository
import com.sleeptracker.data.repository.toEpochMs
import com.sleeptracker.data.repository.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// State models
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Sealed class representing a single column in the bar graph.
 * The ViewModel pads the 7-day list so every weekday always has an entry here.
 */
sealed class DayBarState {
    abstract val date: LocalDate

    /** A day with logged sleep data → renders a solid gradient bar. */
    data class Logged(
        override val date: LocalDate,
        val entry: SleepEntry,
    ) : DayBarState()

    /**
     * A day with no entry in the DB → renders a ghost dashed-outline bar.
     * [isToday] lets the UI highlight today's ghost differently.
     */
    data class Empty(
        override val date: LocalDate,
        val isToday: Boolean = false,
    ) : DayBarState()
}

/** Top-level UI state consumed by the Dashboard composable. */
data class DashboardUiState(
    val weekBars   : List<DayBarState> = emptyList(),
    val isLoading  : Boolean           = true,
    val averageSleep: Float            = 0f,   // hours
    val averageRating: Float           = 0f,
)

/** State for the "Log Sleep" bottom sheet. */
data class SheetUiState(
    val isVisible      : Boolean    = false,
    val editingDate    : LocalDate  = LocalDate.now(),
    val bedHour        : Int        = 23,   // default 11:00 PM
    val bedMinute      : Int        = 0,
    val wakeHour       : Int        = 7,    // default  7:00 AM
    val wakeMinute     : Int        = 0,
    val rating         : Int        = 3,    // 1–5 stars
    val isSaving       : Boolean    = false,
    val saveError      : String?    = null,
)

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

@HiltViewModel
class SleepViewModel @Inject constructor(
    private val repository: SleepRepository,
) : ViewModel() {

    // ── Dashboard state ───────────────────────────────────────────────────────

    private val _anchor = MutableStateFlow(LocalDate.now())

    val dashboardState: StateFlow<DashboardUiState> = _anchor
        .flatMapLatest { anchor -> repository.observeWeek(anchor) }
        .map { entries -> buildDashboardState(entries) }
        .stateIn(
            scope         = viewModelScope,
            started       = SharingStarted.WhileSubscribed(5_000),
            initialValue  = DashboardUiState(isLoading = true),
        )

    // ── Sheet state ───────────────────────────────────────────────────────────

    private val _sheetState = MutableStateFlow(SheetUiState())
    val sheetState: StateFlow<SheetUiState> = _sheetState.asStateFlow()

    // ── Public API ────────────────────────────────────────────────────────────

    /** Open the bottom sheet, optionally pre-filling from an existing entry. */
    fun openSheet(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            val existing = repository.getForDate(date.toEpochMs())
            _sheetState.update { current ->
                if (existing != null) {
                    val bed  = epochMsToLocalTime(existing.bedTimeMillis)
                    val wake = epochMsToLocalTime(existing.wakeTimeMillis)
                    current.copy(
                        isVisible   = true,
                        editingDate = date,
                        bedHour     = bed.hour,
                        bedMinute   = snapToHalfHour(bed.minute),
                        wakeHour    = wake.hour,
                        wakeMinute  = snapToHalfHour(wake.minute),
                        rating      = existing.rating,
                        saveError   = null,
                    )
                } else {
                    current.copy(
                        isVisible   = true,
                        editingDate = date,
                        bedHour     = 23,
                        bedMinute   = 0,
                        wakeHour    = 7,
                        wakeMinute  = 0,
                        rating      = 3,
                        saveError   = null,
                    )
                }
            }
        }
    }

    fun dismissSheet() {
        _sheetState.update { it.copy(isVisible = false) }
    }

    // ── Picker mutations ──────────────────────────────────────────────────────

    fun setBedHour(hour: Int)     { _sheetState.update { it.copy(bedHour     = hour) } }
    fun setBedMinute(min: Int)    { _sheetState.update { it.copy(bedMinute   = min)  } }
    fun setWakeHour(hour: Int)    { _sheetState.update { it.copy(wakeHour    = hour) } }
    fun setWakeMinute(min: Int)   { _sheetState.update { it.copy(wakeMinute  = min)  } }
    fun setRating(rating: Int)    { _sheetState.update { it.copy(rating      = rating) } }

    // ── Save ──────────────────────────────────────────────────────────────────

    fun saveSleep() {
        val state = _sheetState.value
        viewModelScope.launch {
            _sheetState.update { it.copy(isSaving = true, saveError = null) }

            try {
                val date      = state.editingDate
                val bedMs     = localTimeToEpochMs(date, state.bedHour, state.bedMinute,
                    crossMidnight = true)
                val wakeMs    = localTimeToEpochMs(date.plusDays(1), state.wakeHour,
                    state.wakeMinute, crossMidnight = false)

                repository.logSleep(
                    SleepEntry(
                        dateMillis     = date.toEpochMs(),
                        bedTimeMillis  = bedMs,
                        wakeTimeMillis = wakeMs,
                        rating         = state.rating,
                    )
                )
                _sheetState.update { it.copy(isSaving = false, isVisible = false) }
            } catch (e: Exception) {
                _sheetState.update {
                    it.copy(isSaving = false, saveError = e.localizedMessage)
                }
            }
        }
    }

    // ── Week navigation (optional: swipe between weeks) ───────────────────────

    fun previousWeek() { _anchor.update { it.minusWeeks(1) } }
    fun nextWeek()     { _anchor.update { it.plusWeeks(1).coerceAtMost(LocalDate.now()) } }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the padded 7-day list.
     * For each day in [anchorDate-6 … anchorDate], if the DB has an entry we
     * emit [DayBarState.Logged], otherwise [DayBarState.Empty].
     */
    private fun buildDashboardState(entries: List<SleepEntry>): DashboardUiState {
        val today  = LocalDate.now()
        val anchor = _anchor.value
        val entryMap = entries.associateBy { it.dateMillis.toLocalDate() }

        val bars = (6 downTo 0).map { daysAgo ->
            val day = anchor.minusDays(daysAgo.toLong())
            val entry = entryMap[day]
            if (entry != null) {
                DayBarState.Logged(date = day, entry = entry)
            } else {
                DayBarState.Empty(date = day, isToday = day == today)
            }
        }

        val logged = entries
        val avgSleep  = if (logged.isEmpty()) 0f
        else logged.map { it.durationHours }.average().toFloat()
        val avgRating = if (logged.isEmpty()) 0f
        else logged.map { it.rating.toFloat() }.average().toFloat()

        return DashboardUiState(
            weekBars     = bars,
            isLoading    = false,
            averageSleep  = avgSleep,
            averageRating = avgRating,
        )
    }

    private fun epochMsToLocalTime(ms: Long): LocalTime {
        val offset = java.util.TimeZone.getDefault()
            .getOffset(ms).toLong()
        val adjusted = ms + offset
        val totalSeconds = (adjusted / 1000) % 86400
        return LocalTime.ofSecondOfDay(
            if (totalSeconds < 0) totalSeconds + 86400 else totalSeconds
        )
    }

    private fun localTimeToEpochMs(
        date          : LocalDate,
        hour          : Int,
        minute        : Int,
        crossMidnight : Boolean,
    ): Long {
        val base = date.atTime(hour, minute)
            .toInstant(ZoneOffset.systemDefault().rules.getOffset(
                date.atTime(hour, minute).toInstant(ZoneOffset.UTC)
            ))
            .toEpochMilli()
        return base
    }

    /** Snap any minute value to the nearest 0 or 30. */
    private fun snapToHalfHour(minute: Int): Int = if (minute < 15) 0 else if (minute < 45) 30 else 0
}

// ─────────────────────────────────────────────────────────────────────────────
// Formatting helpers (used in UI layer)
// ─────────────────────────────────────────────────────────────────────────────

private val TIME_FMT = DateTimeFormatter.ofPattern("h:mm a")

/** Format hour + minute into "11:00 PM" style. */
fun formatTime(hour: Int, minute: Int): String =
    LocalTime.of(hour, minute).format(TIME_FMT)

/** Format float hours into "7h 30m". */
fun formatDuration(hours: Float): String {
    val h = hours.toInt()
    val m = ((hours - h) * 60).toInt()
    return if (m == 0) "${h}h" else "${h}h ${m}m"
}