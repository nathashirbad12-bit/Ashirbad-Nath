package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1, // Store a single row for configuration
    val name: String = "",
    val completedSetup: Boolean = false,
    val themeChoice: String = "Aero Mint", // Aero Mint, Warm Peach, Lavender Mist, Amber Gold, Midnight Blue
    val isDarkMode: Boolean = false,
    val languageChoice: String = "English",
    val soundEffectsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    
    // Customizable daily habit targets
    val waterTargetGla: Int = 8,       // in glasses
    val readingTargetMin: Int = 30,    // in minutes
    val sleepTargetHrs: Float = 8f,    // in hours
    val proteinTargetG: Int = 60      // in grams
)

@Entity(tableName = "habit_logs")
data class HabitLog(
    @PrimaryKey val date: String,      // format "yyyy-MM-dd"
    val waterCompleted: Int = 0,
    val readingCompleted: Int = 0,
    val proteinCompleted: Int = 0,
    val sleepHours: Float = 0f,
    val exerciseCompleted: Boolean = false,
    val meditationCompleted: Boolean = false
)

@Entity(tableName = "reflection_journals")
data class ReflectionJournal(
    @PrimaryKey val date: String,      // format "yyyy-MM-dd"
    val goodThings: String = "",
    val badHabits: String = "",
    val lessonsLearned: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
