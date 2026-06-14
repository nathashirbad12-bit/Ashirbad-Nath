package com.example.viewmodel

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(private val repository: HabitRepository) : ViewModel() {

    // Selected Date to view on Dashboard (defaults to today's date "yyyy-MM-dd")
    val selectedDate = MutableStateFlow(DateUtils.getCurrentDateStr())

    // User Settings Flow
    val userSettings: StateFlow<UserSettings?> = repository.userSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All habit logs Flow (needed for analytics, calendar streaks)
    val allLogs: StateFlow<List<HabitLog>> = repository.allLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reflection Journal History Flow (last 10 days stored)
    val last10Journals: StateFlow<List<ReflectionJournal>> = repository.last10JournalsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active habit log for selectedDate
    val currentHabitLog: StateFlow<HabitLog?> = selectedDate
        .flatMapLatest { date -> repository.getHabitLogByDateFlow(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Active journal entry for selectedDate
    val currentJournal: StateFlow<ReflectionJournal?> = selectedDate
        .flatMapLatest { date -> repository.getJournalByDateFlow(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Ensure settings exist. If not, insert default
        viewModelScope.launch {
            if (repository.getUserSettings() == null) {
                repository.saveUserSettings(UserSettings())
            }
        }
    }

    // --- User Actions ---

    // Complete setup with name
    fun registerUser(name: String) {
        viewModelScope.launch {
            val current = repository.getUserSettings() ?: UserSettings()
            repository.saveUserSettings(current.copy(name = name, completedSetup = true))
        }
    }

    // Update settings property
    fun updateSettings(
        theme: String? = null,
        isDarkMode: Boolean? = null,
        language: String? = null,
        soundEffects: Boolean? = null,
        notifications: Boolean? = null,
        waterTarget: Int? = null,
        readingTarget: Int? = null,
        sleepTarget: Float? = null,
        proteinTarget: Int? = null,
        name: String? = null
    ) {
        viewModelScope.launch {
            val current = repository.getUserSettings() ?: UserSettings()
            repository.saveUserSettings(
                current.copy(
                    name = name ?: current.name,
                    themeChoice = theme ?: current.themeChoice,
                    isDarkMode = isDarkMode ?: current.isDarkMode,
                    languageChoice = language ?: current.languageChoice,
                    soundEffectsEnabled = soundEffects ?: current.soundEffectsEnabled,
                    notificationsEnabled = notifications ?: current.notificationsEnabled,
                    waterTargetGla = waterTarget ?: current.waterTargetGla,
                    readingTargetMin = readingTarget ?: current.readingTargetMin,
                    sleepTargetHrs = sleepTarget ?: current.sleepTargetHrs,
                    proteinTargetG = proteinTarget ?: current.proteinTargetG
                )
            )
        }
    }

    // Trigger habit log modification for selected Date
    fun updateHabitProgress(
        waterDelta: Int = 0,
        readingDelta: Int = 0,
        proteinDelta: Int = 0,
        sleepDelta: Float = 0f,
        toggleExercise: Boolean = false,
        toggleMeditation: Boolean = false,
        context: Context? = null
    ) {
        viewModelScope.launch {
            val date = selectedDate.value
            val currentLog = repository.getHabitLogByDate(date) ?: HabitLog(date = date)
            val settings = repository.getUserSettings() ?: UserSettings()

            val newWater = (currentLog.waterCompleted + waterDelta).coerceAtLeast(0)
            val newReading = (currentLog.readingCompleted + readingDelta).coerceAtLeast(0)
            val newProtein = (currentLog.proteinCompleted + proteinDelta).coerceAtLeast(0)
            val newSleep = (currentLog.sleepHours + sleepDelta).coerceAtLeast(0f)
            val newExercise = if (toggleExercise) !currentLog.exerciseCompleted else currentLog.exerciseCompleted
            val newMeditation = if (toggleMeditation) !currentLog.meditationCompleted else currentLog.meditationCompleted

            val newLog = currentLog.copy(
                waterCompleted = newWater,
                readingCompleted = newReading,
                proteinCompleted = newProtein,
                sleepHours = newSleep,
                exerciseCompleted = newExercise,
                meditationCompleted = newMeditation
            )

            repository.updateHabitLog(newLog)

            // Play delicate sound if enabled & completion increased or checked
            if (context != null && settings.soundEffectsEnabled) {
                val isCheckoff = toggleExercise && newExercise || 
                                 toggleMeditation && newMeditation ||
                                 (waterDelta > 0 && newWater == settings.waterTargetGla) ||
                                 (readingDelta > 0 && newReading == settings.readingTargetMin) ||
                                 (proteinDelta > 0 && newProtein == settings.proteinTargetG) ||
                                 (sleepDelta > 0 && newSleep >= settings.sleepTargetHrs)
                
                if (isCheckoff || waterDelta > 0 || readingDelta > 0 || proteinDelta > 0 || sleepDelta > 0f) {
                    playSuccessSound(context)
                }
            }
        }
    }

    private fun playSuccessSound(context: Context) {
        try {
            val notificationUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val r = RingtoneManager.getRingtone(context, notificationUri)
            r.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Journal Actions ---

    // Save/update journal reflection
    fun saveJournal(goodThings: String, badHabits: String, lessonsLearned: String) {
        viewModelScope.launch {
            val date = selectedDate.value
            val journal = ReflectionJournal(
                date = date,
                goodThings = goodThings,
                badHabits = badHabits,
                lessonsLearned = lessonsLearned,
                timestamp = System.currentTimeMillis()
            )
            repository.saveReflectionJournal(journal)
        }
    }

    // View past journal
    fun deleteJournal(date: String) {
        viewModelScope.launch {
            repository.deleteJournalByDate(date)
        }
    }

    // Change target date
    fun selectDate(date: String) {
        selectedDate.value = date
    }

    // --- Stats Helpers ---

    // Streaks logic: count consecutive days starting from today or yesterday where user did >= 3 habits
    fun calculateStreak(logsList: List<HabitLog>): Int {
        if (logsList.isEmpty()) return 0
        
        // Let's index logs by date-string
        val logsMap = logsList.associateBy { it.date }
        val settings = userSettings.value ?: UserSettings()
        
        var streak = 0
        val cal = Calendar.getInstance()
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        
        // We start matching today or yesterday. If today hasn't hit target yet, check if yesterday had it
        var checkingDate = sdf.format(cal.time)
        var todayVal = logsMap[checkingDate]
        
        // If today has less than 3, we allow yesterday to continue the streak
        if (todayVal == null || getCompletedCount(todayVal, settings) < 3) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            checkingDate = sdf.format(cal.time)
        }

        while (true) {
            val log = logsMap[checkingDate]
            if (log != null && getCompletedCount(log, settings) >= 3) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
                checkingDate = sdf.format(cal.time)
            } else {
                break
            }
        }
        return streak
    }

    // Count how many habits are fully completed in static model
    fun getCompletedCount(log: HabitLog, settings: UserSettings): Int {
        var count = 0
        if (log.waterCompleted >= settings.waterTargetGla) count++
        if (log.readingCompleted >= settings.readingTargetMin) count++
        if (log.proteinCompleted >= settings.proteinTargetG) count++
        if (log.sleepHours >= settings.sleepTargetHrs) count++
        if (log.exerciseCompleted) count++
        if (log.meditationCompleted) count++
        return count
    }

    // Get weekly/monthly completion rate percentage
    fun getCompletionRate(logsList: List<UserSettings> /* simple type */): Float {
        // dummy overloaded just in case, but let's provide solid stats computation
        return 0f
    }
}

// Simple Factory provider
class MainViewModelFactory(private val repository: HabitRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
