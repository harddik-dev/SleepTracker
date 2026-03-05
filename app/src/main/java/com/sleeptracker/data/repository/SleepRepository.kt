// =============================================================================
// data/repository/SleepRepository.kt  +  di/DatabaseModule.kt
// Repository: 7-day windowed data access
// DI module: Hilt singleton provision
// =============================================================================
package com.sleeptracker.data.repository

import com.sleeptracker.data.db.SleepDao
import com.sleeptracker.data.db.SleepEntry
import kotlinx.coroutines.flow.Flow
import java.time.*
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// Repository
// ─────────────────────────────────────────────────────────────────────────────

@Singleton
class SleepRepository @Inject constructor(
    private val dao: SleepDao,
) {
    /**
     * Observe the 7-day window ending on [anchorDate] (inclusive).
     * Callers receive a live [Flow] that re-emits whenever the DB changes.
     *
     * The window is:  [anchorDate - 6 days … anchorDate]
     * This corresponds to Mon–Sun when [anchorDate] = Sunday of current week,
     * or simply the rolling last-7-days view.
     */
    fun observeWeek(anchorDate: LocalDate = LocalDate.now()): Flow<List<SleepEntry>> {
        val end   = anchorDate.toEpochMs()
        val start = anchorDate.minusDays(6).toEpochMs()
        return dao.observeRange(start, end)
    }

    /**
     * Insert or overwrite the sleep entry for a given night.
     * [dateMillis] must represent midnight (00:00 UTC) of the sleep date.
     */
    suspend fun logSleep(entry: SleepEntry): Long = dao.insert(entry)

    /** Delete an entry. */
    suspend fun delete(entry: SleepEntry) = dao.delete(entry)

    /** One-shot lookup for editing an existing entry. */
    suspend fun getForDate(dateMs: Long): SleepEntry? = dao.getForDate(dateMs)
}

// ─────────────────────────────────────────────────────────────────────────────
// Extension helpers
// ─────────────────────────────────────────────────────────────────────────────

/** Converts a [LocalDate] to epoch-milliseconds at midnight UTC. */
fun LocalDate.toEpochMs(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/** Converts epoch-ms back to [LocalDate] in UTC. */
fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atOffset(ZoneOffset.UTC).toLocalDate()