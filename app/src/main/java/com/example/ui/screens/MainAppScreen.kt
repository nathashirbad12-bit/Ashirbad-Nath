package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.ThemeManager
import com.example.util.DateUtils
import com.example.viewmodel.MainViewModel
import java.util.*

// Enum helper representing screens
enum class AppScreen {
    DASHBOARD,
    JOURNAL,
    ANALYTICS,
    SETTINGS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val selectedDateStr by viewModel.selectedDate.collectAsStateWithLifecycle()
    val habitLog by viewModel.currentHabitLog.collectAsStateWithLifecycle()
    val journalEntry by viewModel.currentJournal.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val last10Journals by viewModel.last10Journals.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AppScreen.DASHBOARD) }

    // If settings are not loaded yet, show indicator
    if (settings == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val currentSettings = settings!!

    if (!currentSettings.completedSetup) {
        SetupScreen(
            onSetupComplete = { name -> viewModel.registerUser(name) }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = activeTab == AppScreen.DASHBOARD,
                        onClick = { activeTab = AppScreen.DASHBOARD },
                        icon = { Icon(Icons.Filled.GridView, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_dashboard")
                    )
                    NavigationBarItem(
                        selected = activeTab == AppScreen.JOURNAL,
                        onClick = { activeTab = AppScreen.JOURNAL },
                        icon = { Icon(Icons.Filled.EditNote, contentDescription = "Journal") },
                        label = { Text("Journal") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_journal")
                    )
                    NavigationBarItem(
                        selected = activeTab == AppScreen.ANALYTICS,
                        onClick = { activeTab = AppScreen.ANALYTICS },
                        icon = { Icon(Icons.Filled.InsertChart, contentDescription = "Analytics") },
                        label = { Text("Analytics") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_analytics")
                    )
                    NavigationBarItem(
                        selected = activeTab == AppScreen.SETTINGS,
                        onClick = { activeTab = AppScreen.SETTINGS },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            )
                        )
                    )
            ) {
                Crossfade(targetState = activeTab, label = "ScreenTransition") { screen ->
                    when (screen) {
                        AppScreen.DASHBOARD -> DashboardScreen(
                            viewModel = viewModel,
                            settings = currentSettings,
                            selectedDateStr = selectedDateStr,
                            log = habitLog ?: HabitLog(date = selectedDateStr),
                            allLogs = allLogs,
                            journalEntry = journalEntry,
                            onRequestReflect = { activeTab = AppScreen.JOURNAL }
                        )
                        AppScreen.JOURNAL -> JournalScreen(
                            viewModel = viewModel,
                            settings = currentSettings,
                            selectedDateStr = selectedDateStr,
                            currentJournal = journalEntry ?: ReflectionJournal(date = selectedDateStr),
                            last10Journals = last10Journals
                        )
                        AppScreen.ANALYTICS -> AnalyticsScreen(
                            viewModel = viewModel,
                            settings = currentSettings,
                            allLogs = allLogs,
                            last10Journals = last10Journals
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            settings = currentSettings
                        )
                    }
                }
            }
        }
    }
}

// =================== SETUP SCREEN ===================

@Composable
fun SetupScreen(
    onSetupComplete: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SelfImprovement,
                        contentDescription = "Welcome Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = "Welcome to Habit Tracker",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Let's personalize your self-improvement journal. To get started, please enter your name:",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        showError = false
                    },
                    label = { Text("Your Name") },
                    placeholder = { Text("e.g. Ashish") },
                    singleLine = true,
                    isError = showError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                if (showError) {
                    Text(
                        text = "Kindly enter a name to proceed",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = {
                        if (nameInput.trim().isNotEmpty()) {
                            onSetupComplete(nameInput.trim())
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("setup_submit_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Start My Journey",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

// =================== DASHBOARD SCREEN ===================

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    settings: UserSettings,
    selectedDateStr: String,
    log: HabitLog,
    allLogs: List<HabitLog>,
    journalEntry: ReflectionJournal?,
    onRequestReflect: () -> Unit
) {
    val context = LocalContext.current
    val currentStreak = remember(allLogs, settings) { viewModel.calculateStreak(allLogs) }
    
    // Calculate total daily completion rate
    val completedCount = remember(log, settings) { viewModel.getCompletedCount(log, settings) }
    val progressPercent = (completedCount.toFloat() / 6f).coerceIn(0f, 1f)

    var showCustomizerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcoming & Streaks Header
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = DateUtils.getGreetingMessage(settings.name),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = DateUtils.formatDateStrForDisplay(selectedDateStr),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        // Nightly Reflection Prompt Reminder
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val isNightTime = hour >= 18 // 6:00 PM or later
        if (isNightTime && journalEntry == null && settings.notificationsEnabled) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onRequestReflect() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = "Bedtime Journal",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nightly Reflection Pending",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Text(
                                text = "Take 2 minutes to record your good deeds and mistakes before sleeping.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Go",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Selected Date Quick Navigator (Shows last 5 days)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quick Navigator",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val past5Days = remember { DateUtils.getPastNDays(5) }
                        past5Days.forEach { originalDate ->
                            val isSelected = originalDate == selectedDateStr
                            val letter = DateUtils.getDayOfWeekLetter(originalDate)
                            val shortDate = DateUtils.formatDateShort(originalDate).split(" ").lastOrNull() ?: ""
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .clickable { viewModel.selectDate(originalDate) }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = shortDate,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Progress Rings & Streak Status Widget
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular progress ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(90.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { progressPercent },
                            modifier = Modifier.size(90.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 10.dp,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(progressPercent * 100).toInt()}%",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "$completedCount/6 Done",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Daily Routine Progress",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Streaks",
                                tint = Color(0xFFFF5722),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "$currentStreak Day Streak!",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }

                        TextButton(
                            onClick = { showCustomizerDialog = true },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Tune, contentDescription = "Targets", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Customize targets", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // LIST OF INDIVIDUAL HABITS
        item {
            Text(
                text = "Today's Rituals",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // HABIT 1: DRINKING WATER
        item {
            HabitIncrementCard(
                title = "Drinking Water",
                subtitle = "Goal: ${settings.waterTargetGla} glasses",
                currentVal = "${log.waterCompleted} Glasses",
                isCompleted = log.waterCompleted >= settings.waterTargetGla,
                icon = Icons.Filled.WaterDrop,
                iconTint = Color(0xFF2196F3),
                onIncrement = { viewModel.updateHabitProgress(waterDelta = 1, context = context) },
                onDecrement = { viewModel.updateHabitProgress(waterDelta = -1, context = context) },
                testTag = "habit_water"
            )
        }

        // HABIT 2: READING BOOK
        item {
            HabitIncrementCard(
                title = "Reading Book",
                subtitle = "Goal: ${settings.readingTargetMin} mins",
                currentVal = "${log.readingCompleted} Mins",
                isCompleted = log.readingCompleted >= settings.readingTargetMin,
                icon = Icons.Filled.MenuBook,
                iconTint = Color(0xFFE91E63),
                onIncrement = { viewModel.updateHabitProgress(readingDelta = 5, context = context) },
                onDecrement = { viewModel.updateHabitProgress(readingDelta = -5, context = context) },
                testTag = "habit_reading"
            )
        }

        // HABIT 3: PROTEIN INTAKE
        item {
            HabitIncrementCard(
                title = "Protein Intake",
                subtitle = "Goal: ${settings.proteinTargetG} grams",
                currentVal = "${log.proteinCompleted} Grams",
                isCompleted = log.proteinCompleted >= settings.proteinTargetG,
                icon = Icons.Filled.EnergySavingsLeaf,
                iconTint = Color(0xFF4CAF50),
                onIncrement = { viewModel.updateHabitProgress(proteinDelta = 5, context = context) },
                onDecrement = { viewModel.updateHabitProgress(proteinDelta = -5, context = context) },
                testTag = "habit_protein"
            )
        }

        // HABIT 4: SLEEP TRACKING
        item {
            HabitIncrementCard(
                title = "Sleep Tracker",
                subtitle = "Goal: ${settings.sleepTargetHrs} hours",
                currentVal = "${log.sleepHours} Hours",
                isCompleted = log.sleepHours >= settings.sleepTargetHrs,
                icon = Icons.Filled.Bedtime,
                iconTint = Color(0xFF9C27B0),
                onIncrement = { viewModel.updateHabitProgress(sleepDelta = 0.5f, context = context) },
                onDecrement = { viewModel.updateHabitProgress(sleepDelta = -0.5f, context = context) },
                testTag = "habit_sleep"
            )
        }

        // HABIT 5: EXERCISE/WORKOUT
        item {
            HabitToggleCard(
                title = "Exercise / Workout",
                description = "Strengthen your mind and physical envelope.",
                isCompleted = log.exerciseCompleted,
                icon = Icons.Filled.FitnessCenter,
                iconTint = Color(0xFFFF9800),
                onToggle = { viewModel.updateHabitProgress(toggleExercise = true, context = context) },
                testTag = "habit_exercise"
            )
        }

        // HABIT 6: CHANTING / MEDITATION
        item {
            HabitToggleCard(
                title = "Chanting / Meditation",
                description = "Ground your thoughts & expand inner peace.",
                isCompleted = log.meditationCompleted,
                icon = Icons.Filled.SelfImprovement,
                iconTint = Color(0xFF009688),
                onToggle = { viewModel.updateHabitProgress(toggleMeditation = true, context = context) },
                testTag = "habit_meditation"
            )
        }
    }

    // Target Customizer Dialog
    if (showCustomizerDialog) {
        TargetCustomizerDialog(
            settings = settings,
            onDismiss = { showCustomizerDialog = false },
            onUpdateTargets = { w, r, s, p ->
                viewModel.updateSettings(
                    waterTarget = w,
                    readingTarget = r,
                    sleepTarget = s,
                    proteinTarget = p
                )
                showCustomizerDialog = false
            }
        )
    }
}

// Custom incremental habit row card
@Composable
fun HabitIncrementCard(
    title: String,
    subtitle: String,
    currentVal: String,
    isCompleted: Boolean,
    icon: ImageVector,
    iconTint: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) iconTint.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) iconTint.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(26.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCompleted) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = iconTint, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = currentVal,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isCompleted) iconTint else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Tactile decrement/increment buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Reduce", modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .background(iconTint, CircleShape)
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Increase",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Custom binary toggle habit card
@Composable
fun HabitToggleCard(
    title: String,
    description: String,
    isCompleted: Boolean,
    icon: ImageVector,
    iconTint: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { onToggle() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) iconTint.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) iconTint.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(26.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = "Checkbox",
                    tint = if (isCompleted) iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// Customizable targets dialog
@Composable
fun TargetCustomizerDialog(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onUpdateTargets: (Int, Int, Float, Int) -> Unit
) {
    var water by remember { mutableStateOf(settings.waterTargetGla.toString()) }
    var reading by remember { mutableStateOf(settings.readingTargetMin.toString()) }
    var sleep by remember { mutableStateOf(settings.sleepTargetHrs.toString()) }
    var protein by remember { mutableStateOf(settings.proteinTargetG.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Personal Targets",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Tailor your daily milestones to fit your health & mental goals.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )

                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it },
                    label = { Text("Water Target (Glasses)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = reading,
                    onValueChange = { reading = it },
                    label = { Text("Reading Target (Mins)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = sleep,
                    onValueChange = { sleep = it },
                    label = { Text("Sleep Target (Hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein Target (Grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        shape = RoundedCornerShape(10.dp),
                        onClick = {
                            val w = water.toIntOrNull() ?: settings.waterTargetGla
                            val r = reading.toIntOrNull() ?: settings.readingTargetMin
                            val s = sleep.toFloatOrNull() ?: settings.sleepTargetHrs
                            val p = protein.toIntOrNull() ?: settings.proteinTargetG
                            onUpdateTargets(w, r, s, p)
                        }
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}

// =================== JOURNAL SCREEN ===================

@Composable
fun JournalScreen(
    viewModel: MainViewModel,
    settings: UserSettings,
    selectedDateStr: String,
    currentJournal: ReflectionJournal,
    last10Journals: List<ReflectionJournal>
) {
    var goodThingsInput by remember(currentJournal) { mutableStateOf(currentJournal.goodThings) }
    var badHabitsInput by remember(currentJournal) { mutableStateOf(currentJournal.badHabits) }
    var lessonsInput by remember(currentJournal) { mutableStateOf(currentJournal.lessonsLearned) }

    var isEditState by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcoming & Header
        item {
            Column {
                Text(
                    text = "Reflection Journal",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Acknowledge today's efforts, correct tomorrow's path.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Active Input Section
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Reflections",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = DateUtils.formatDateShort(selectedDateStr),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    // Field 1: Good Things I Did Today
                    Column {
                        Text(
                            text = "✨ Good Things I Did Today",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = goodThingsInput,
                            onValueChange = { goodThingsInput = it },
                            placeholder = { Text("List your accomplishments, kind acts, or focused tasks...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("journal_good_things"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Field 2: Bad Habits or Mistakes Today
                    Column {
                        Text(
                            text = "⚠️ Bad Habits / Mistakes Today",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = badHabitsInput,
                            onValueChange = { badHabitsInput = it },
                            placeholder = { Text("Acknowledge slips, distractions, or negative habits...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("journal_bad_habits"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Field 3: Lessons Learned
                    Column {
                        Text(
                            text = "🎓 Lessons Learned Today",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = lessonsInput,
                            onValueChange = { lessonsInput = it },
                            placeholder = { Text("What did today teach you to behave better tomorrow?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("journal_lessons"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Save Button
                    val isChanged = goodThingsInput != currentJournal.goodThings ||
                                    badHabitsInput != currentJournal.badHabits ||
                                    lessonsInput != currentJournal.lessonsLearned

                    Button(
                        onClick = {
                            viewModel.saveJournal(
                                goodThings = goodThingsInput,
                                badHabits = badHabitsInput,
                                lessonsLearned = lessonsInput
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("journal_save_button"),
                        enabled = isChanged || goodThingsInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Daily Reflection", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Timeline of recent 10 days reflections
        item {
            Text(
                text = "Last 10 Days Reflection Archive",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (last10Journals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No prior reflection entries. Reflections are saved automatically.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(last10Journals) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateUtils.formatDateStrForDisplay(entry.date),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Row {
                                IconButton(
                                    onClick = { viewModel.selectDate(entry.date) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteJournal(entry.date) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (entry.goodThings.isNotBlank()) {
                            Text(
                                text = "✨ Good deeds:",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = entry.goodThings,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        if (entry.badHabits.isNotBlank()) {
                            Text(
                                text = "⚠️ Mistakes & slips:",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = entry.badHabits,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        if (entry.lessonsLearned.isNotBlank()) {
                            Text(
                                text = "🎓 Lessons behavior:",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = entry.lessonsLearned,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =================== STATISTICS SCREEN ===================

@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel,
    settings: UserSettings,
    allLogs: List<HabitLog>,
    last10Journals: List<ReflectionJournal>
) {
    // Current streak
    val streakCount = remember(allLogs, settings) { viewModel.calculateStreak(allLogs) }

    // Success Rate: Total completed habit milestones out of total logs
    val totalMetrics = allLogs.size * 6
    val completedMetrics = remember(allLogs, settings) {
        allLogs.sumOf { log -> viewModel.getCompletedCount(log, settings) }
    }
    val successRate = if (totalMetrics > 0) (completedMetrics.toFloat() / totalMetrics.toFloat()) else 0f

    // Total productive days: Days with >= 3 habits checked (past 10 logs)
    val productiveDays = remember(allLogs, settings) {
        allLogs.count { log -> viewModel.getCompletedCount(log, settings) >= 3 }
    }

    // Weekly Summary highlights
    val weeklyLogs = remember(allLogs) {
        val cutoff = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        allLogs.filter { log ->
            try {
                val lDate = sdf.parse(log.date)
                lDate != null && lDate.time >= cutoff
            } catch (e: Exception) { false }
        }
    }

    // Most completed habits count
    val waterDone = weeklyLogs.count { it.waterCompleted >= settings.waterTargetGla }
    val readingDone = weeklyLogs.count { it.readingCompleted >= settings.readingTargetMin }
    val proteinDone = weeklyLogs.count { it.proteinCompleted >= settings.proteinTargetG }
    val sleepDone = weeklyLogs.count { it.sleepHours >= settings.sleepTargetHrs }
    val exerciseDone = weeklyLogs.count { it.exerciseCompleted }
    val meditationDone = weeklyLogs.count { it.meditationCompleted }

    val habitNamesAndScores = listOf(
        "Water Intake" to waterDone,
        "Reading Core" to readingDone,
        "Protein Target" to proteinDone,
        "Sleep Window" to sleepDone,
        "Fitness Workout" to exerciseDone,
        "Meditation Zen" to meditationDone
    )
    val mostCompletedHabit = habitNamesAndScores.maxByOrNull { it.second } ?: ("None" to 0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Headline
        item {
            Column {
                Text(
                    text = "Analytics & Streaks",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Quantifiable self-improvement logs.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Quick Stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Stk", tint = Color(0xFFFF5722), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Active Streak", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$streakCount Days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }

                // Success rate card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = "Scc", tint = Color(0xFFFFD700), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Success Rate", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${(successRate * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Habit completed history visual progress bar chart (local render)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Core Habit Success Chart",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    habitNamesAndScores.forEach { (name, count) ->
                        val ratio = if (weeklyLogs.isNotEmpty()) count.toFloat() / weeklyLogs.size.toFloat() else 0f
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(text = "$count/${weeklyLogs.size} days", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // Weekly Summary card highlighting required properties:
        // Most completed habits, Common mistakes, Personal improvements, Total productive days
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Summary", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Weekly Mindfulness Report",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    // 1. Most completed habit
                    Text(
                        text = "🏆 Most Consistent Habit",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (mostCompletedHabit.second > 0) "${mostCompletedHabit.first} (${mostCompletedHabit.second} days this week)" else "Keep logging to reveal insights!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 2. Common mistakes (Gathered from Journals)
                    val commonMistakesList = last10Journals
                        .map { it.badHabits }
                        .filter { it.isNotBlank() }
                        .take(3)
                    
                    Text(
                        text = "⚠️ Slip-Ups Being Overcome",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (commonMistakesList.isEmpty()) {
                        Text(
                            text = "No recorded slip-ups. Keep up the high standard!",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    } else {
                        commonMistakesList.forEach { mistake ->
                            Text(
                                text = "• $mistake",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // 3. Personal Improvements (Lessons Learned)
                    val improvementList = last10Journals
                        .map { it.lessonsLearned }
                        .filter { it.isNotBlank() }
                        .take(3)

                    Text(
                        text = "🎓 Wisdom & Core Improvements",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (improvementList.isEmpty()) {
                        Text(
                            text = "Wisdom quotes will display as you journal.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    } else {
                        improvementList.forEach { lesson ->
                            Text(
                                text = "• \"$lesson\"",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // 4. Productive days
                    Text(
                        text = "⚡ Broad Productivity Summary",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "You logged $productiveDays fully productive days (at least 3 routines finished per day) in your total tracker logs.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}

// =================== SETTINGS SCREEN ===================

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    settings: UserSettings
) {
    var editNameInput by remember { mutableStateOf(settings.name) }
    var expandedThemeDropdown by remember { mutableStateOf(false) }
    var expandedLanguageDropdown by remember { mutableStateOf(false) }

    val languages = listOf("English", "Spanish", "Hindi", "French", "German")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Headings
        item {
            Column {
                Text(
                    text = "Preferences & Profile",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Customize themes, languages, and profile credentials.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Section: User Profile Editing
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "User Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = { editNameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (editNameInput.trim().isNotEmpty()) {
                                viewModel.updateSettings(name = editNameInput.trim())
                            }
                        },
                        enabled = editNameInput != settings.name && editNameInput.trim().isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_save_profile_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Profile Changes", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Section: Aesthetic customization
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Styling & Theme",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Theme Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Color Theme", style = MaterialTheme.typography.bodyLarge)
                        Box {
                            Button(
                                onClick = { expandedThemeDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(settings.themeChoice, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                            }
                            DropdownMenu(
                                expanded = expandedThemeDropdown,
                                onDismissRequest = { expandedThemeDropdown = false }
                            ) {
                                ThemeManager.ThemeList.forEach { theme ->
                                    DropdownMenuItem(
                                        text = { Text(theme) },
                                        onClick = {
                                            viewModel.updateSettings(theme = theme)
                                            expandedThemeDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Light/Dark mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark Mode Override", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.isDarkMode,
                            onCheckedChange = { viewModel.updateSettings(isDarkMode = it) },
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }

                    // Language Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Language selection", style = MaterialTheme.typography.bodyLarge)
                        Box {
                            Button(
                                onClick = { expandedLanguageDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(settings.languageChoice, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                            }
                            DropdownMenu(
                                expanded = expandedLanguageDropdown,
                                onDismissRequest = { expandedLanguageDropdown = false }
                            ) {
                                languages.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang) },
                                        onClick = {
                                            viewModel.updateSettings(language = lang)
                                            expandedLanguageDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section: System Preference toggles
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "System Config",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Sound Effects
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.soundEffectsEnabled,
                            onCheckedChange = { viewModel.updateSettings(soundEffects = it) }
                        )
                    }

                    // Notifications & Reminders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notifications & Reminders", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { viewModel.updateSettings(notifications = it) }
                        )
                    }
                }
            }
        }
    }
}
