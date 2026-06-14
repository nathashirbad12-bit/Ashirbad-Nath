package com.example.data

import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {

    val userSettingsFlow: Flow<UserSettings?> = habitDao.getUserSettingsFlow()
    val allLogsFlow: Flow<List<HabitLog>> = habitDao.getAllHabitLogsFlow()
    val last10JournalsFlow: Flow<List<ReflectionJournal>> = habitDao.getLast10JournalsFlow()

    fun getLogsRangeFlow(startDate: String, endDate: String): Flow<List<HabitLog>> {
        return habitDao.getHabitLogsRangeFlow(startDate, endDate)
    }

    suspend fun getUserSettings(): UserSettings? {
        return habitDao.getUserSettings()
    }

    suspend fun saveUserSettings(settings: UserSettings) {
        habitDao.insertUserSettings(settings)
    }

    suspend fun getHabitLogByDate(date: String): HabitLog? {
        return habitDao.getHabitLogByDate(date)
    }

    fun getHabitLogByDateFlow(date: String): Flow<HabitLog?> {
        return habitDao.getHabitLogByDateFlow(date)
    }

    suspend fun updateHabitLog(log: HabitLog) {
        habitDao.insertHabitLog(log)
    }

    suspend fun saveReflectionJournal(journal: ReflectionJournal) {
        habitDao.insertJournal(journal)
        // Automatically clean up old reflection archives (anything older than 10 days)
        val tenDaysMillis = 10L * 24 * 60 * 60 * 1000
        val cutoffTimestamp = System.currentTimeMillis() - tenDaysMillis
        habitDao.deleteJournalsOlderThan(cutoffTimestamp)
    }

    suspend fun deleteJournalByDate(date: String) {
        habitDao.deleteJournalByDate(date)
    }

    fun getJournalByDateFlow(date: String): Flow<ReflectionJournal?> = habitDao.getJournalByDateFlow(date)
}
