// =============================================================================
// data/db/SleepDatabase.kt
// Room setup: Entity → DAO → Database
// =============================================================================
package com.sleeptracker.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────────────────────────────────────
// Entity
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Represents a single night of logged sleep.
 *
 * @param id            Auto-generated primary key
 * @param dateMillis    Epoch-ms for midnight of the *sleep date* (the night
 *                      the user went to bed, not the morning they woke up).
 *                      Used as the calendar key for weekly grouping.
 * @param bedTimeMillis Epoch-ms of when the user went to bed.
 * @param wakeTimeMillis Epoch-ms of when the user woke up.
 * @param rating        Sleep quality 1–5 (drives bar gradient & star display).
 */
@Entity(tableName = "sleep_entries")
data class SleepEntry(
    @PrimaryKey(autoGenerate = true)
    val id          : Long  = 0,
    val dateMillis  : Long,          // midnight key
    val bedTimeMillis  : Long,       // absolute epoch ms
    val wakeTimeMillis : Long,       // absolute epoch ms
    val rating      : Int,           // 1..5
) {
    /** Derived: duration in fractional hours (max clamped to 12 h for display) */
    val durationHours: Float
        get() = ((wakeTimeMillis - bedTimeMillis) / 3_600_000f).coerceIn(0f, 12f)
}

// ─────────────────────────────────────────────────────────────────────────────
// DAO
// ─────────────────────────────────────────────────────────────────────────────

@Dao
interface SleepDao {

    /**
     * Insert or replace an entry. Returns the new rowId.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SleepEntry): Long

    /**
     * Observe all entries whose [dateMillis] falls within [startMs]..[endMs].
     * The query orders by date so callers receive a chronological list.
     */
    @Query(
        """
        SELECT * FROM sleep_entries
        WHERE dateMillis BETWEEN :startMs AND :endMs
        ORDER BY dateMillis ASC
        """
    )
    fun observeRange(startMs: Long, endMs: Long): Flow<List<SleepEntry>>

    /**
     * One-shot fetch for a specific calendar day.
     * Returns null if no entry was logged for that day.
     */
    @Query("SELECT * FROM sleep_entries WHERE dateMillis = :dateMs LIMIT 1")
    suspend fun getForDate(dateMs: Long): SleepEntry?

    /** Delete a single entry by id (used for edit/undo). */
    @Delete
    suspend fun delete(entry: SleepEntry)

    /** Delete everything (used in testing / reset). */
    @Query("DELETE FROM sleep_entries")
    suspend fun deleteAll()
}

// ─────────────────────────────────────────────────────────────────────────────
// Database
// ─────────────────────────────────────────────────────────────────────────────

@Database(
    entities  = [SleepEntry::class],
    version   = 1,
    exportSchema = false
)
abstract class SleepDatabase : RoomDatabase() {
    abstract fun sleepDao(): SleepDao

    companion object {
        const val DATABASE_NAME = "sleep_tracker.db"
    }
}