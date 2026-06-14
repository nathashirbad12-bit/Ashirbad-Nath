package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.HabitRepository
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Database, Dao and Repository
    val database = AppDatabase.getDatabase(applicationContext)
    val repository = HabitRepository(database.habitDao())

    // Initialize ViewModel using Factory
    val factory = MainViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

    setContent {
      val settings by viewModel.userSettings.collectAsStateWithLifecycle()
      val themeChoice = settings?.themeChoice ?: "Aero Mint"
      val isDarkMode = settings?.isDarkMode ?: isSystemInDarkTheme()

      MyApplicationTheme(
        themeChoice = themeChoice,
        isDarkMode = isDarkMode
      ) {
        Surface(
          modifier = Modifier.fillMaxSize()
        ) {
          MainAppScreen(viewModel = viewModel)
        }
      }
    }
  }
}
