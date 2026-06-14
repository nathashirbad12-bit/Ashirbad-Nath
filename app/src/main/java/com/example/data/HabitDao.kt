package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    // --- User Settings ---
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun getUserSettingsFlow(): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getUserSettings(): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSettings(settings: UserSettings)

    // --- Habit Logs ---
    @Query("SELECT * FROM habit_logs WHERE date = :date LIMIT 1")
    suspend fun getHabitLogByDate(date: String): HabitLog?

    @Query("SELECT * FROM habit_logs WHERE date = :date LIMIT 1")
    fun getHabitLogByDateFlow(date: String): Flow<HabitLog?>

    @Query("SELECT * FROM habit_logs ORDER BY date DESC")
    fun getAllHabitLogsFlow(): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getHabitLogsRangeFlow(startDate: String, endDate: String): Flow<List<HabitLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLog)

    // --- Reflection Journals ---
    @Query("SELECT * FROM reflection_journals WHERE date = :date LIMIT 1")
    suspend fun getJournalByDate(date: String): ReflectionJournal?

    @Query("SELECT * FROM reflection_journals WHERE date = :date LIMIT 1")
    fun getJournalByDateFlow(date: String): Flow<ReflectionJournal?>

    @Query("SELECT * FROM reflection_journals ORDER BY date DESC LIMIT 10")
    fun getLast10JournalsFlow(): Flow<List<ReflectionJournal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: ReflectionJournal)

    @Query("DELETE FROM reflection_journals WHERE date = :date")
    suspend fun deleteJournalByDate(date: String)

    @Query("DELETE FROM reflection_journals WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteJournalsOlderThan(cutoffTimestamp: Long)
}
