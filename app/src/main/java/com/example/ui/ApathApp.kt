package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.*
import java.util.*

@Composable
fun ApathApp(
    viewModel: AppViewModel = viewModel(),
    onThemeToggle: (Boolean) -> Unit = {}
) {
    val currentLang by viewModel.language.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    val trans = if (currentLang == AppLanguage.FA) LocFa else LocEn
    val layoutDirection = if (currentLang == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MyApplicationTheme(darkTheme = isDark) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    bottomBar = {
                        ApathBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = { viewModel.setSelectedTab(it) },
                            trans = trans
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { targetTab ->
                            when (targetTab) {
                                "dashboard" -> DashboardScreen(viewModel, trans)
                                "tasks" -> TasksScreen(viewModel, trans)
                                "languages" -> LanguagesScreen(viewModel, trans)
                                "career" -> CareerScreen(viewModel, trans)
                                "gym" -> GymScreen(viewModel, trans)
                                "stats" -> StatsScreen(viewModel, trans)
                                "calendar" -> CalendarScreen(viewModel, trans)
                                "settings" -> SettingsScreen(viewModel, trans, onThemeToggle)
                                "coach" -> AiCoachScreen(viewModel, trans)
                                "goals" -> GoalsScreen(viewModel, trans)
                                "rpg" -> RpgScreen(viewModel, trans)
                                "knowledge" -> KnowledgeScreen(viewModel, trans)
                                "finance" -> FinanceScreen(viewModel, trans)
                                "roadmap" -> RoadmapScreen(viewModel, trans)
                                "kanban" -> KanbanScreen(viewModel, trans)
                                "productivity" -> ProductivityScreen(viewModel, trans)
                                "health" -> HealthScreen(viewModel, trans)
                                "learning" -> LearningScreen(viewModel, trans)
                                else -> DashboardScreen(viewModel, trans)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ApathBottomNavigation(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    trans: Trans
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp)
            )
    ) {
        val items = listOf(
            Triple("dashboard", trans.dashboard, Icons.Default.Dashboard),
            Triple("tasks", trans.tasks, Icons.Default.CheckCircle),
            Triple("languages", trans.language, Icons.Default.Translate),
            Triple("career", trans.programming, Icons.Default.Work),
            Triple("gym", trans.gym, Icons.Default.FitnessCenter)
        )

        items.forEach { (tab, label, icon) ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_tab_$tab")
            )
        }
    }
}

// ----------------------------------------------------
// SCREEN 1: DASHBOARD
// ----------------------------------------------------
@Composable
fun DashboardScreen(viewModel: AppViewModel, trans: Trans) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val progress by viewModel.languageProgress.collectAsStateWithLifecycle()
    val quote by viewModel.motivationQuote.collectAsStateWithLifecycle()

    val todayDate = viewModel.getCurrentDateString()
    val todayTasks = tasks.filter { it.date == todayDate }
    val completedCount = todayTasks.count { it.isCompleted }
    val totalCount = todayTasks.size
    val dailyPercent = if (totalCount > 0) (completedCount * 100 / totalCount) else 0

    // Pre-calculate study hours
    val studyHours = progress.germanListeningHours + (progress.germanSpeakingMinutes / 60f) + (progress.englishStudyMinutes / 60f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header (High Density Style)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Profile Avatar "AP" with Blue-to-Purple Gradient
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF2563EB),
                                            Color(0xFF7C3AED)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AP",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text(
                                text = trans.appName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                )
                                Text(
                                    text = if (trans == LocFa) "فعال • برنامه مهاجرت" else "ACTIVE • Prep Focus",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF22C55E)
                                )
                            }
                        }
                    }

                    // Streak Flame Pill (High Density indicator)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = 1.dp,
                                color = Color(0xFFF59E0B).copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (trans == LocFa) "۱۲ 🔥" else "12 🔥",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF59E0B)
                            )
                        }
                    }
                }

                // Motivation Quote Card (High Density compact layout)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "\"$quote\"",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 16.sp
                            )
                        }
                        IconButton(
                            onClick = { viewModel.updateMotivationQuote() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Quote",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Shortcut Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardShortcutCard(
                    title = trans.stats,
                    icon = Icons.Default.BarChart,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { viewModel.setSelectedTab("stats") },
                    modifier = Modifier.weight(1f)
                )
                DashboardShortcutCard(
                    title = trans.calendar,
                    icon = Icons.Default.CalendarMonth,
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = { viewModel.setSelectedTab("calendar") },
                    modifier = Modifier.weight(1f)
                )
                DashboardShortcutCard(
                    title = trans.settings,
                    icon = Icons.Default.Settings,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { viewModel.setSelectedTab("settings") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Performance Stat Cards Grid (High Density Layout)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = trans.todayProgress,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Daily Goal % Circular Canvas Card (Left Column)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    val canvasTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    Canvas(modifier = Modifier.size(44.dp)) {
                                        drawArc(
                                            color = canvasTrackColor,
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 4.dp.toPx())
                                        )
                                        drawArc(
                                            color = DarkPrimary,
                                            startAngle = -90f,
                                            sweepAngle = (dailyPercent * 3.6f),
                                            useCenter = false,
                                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "$dailyPercent%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Column {
                                    Text(
                                        text = trans.dailyGoalsPercent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = if (trans == LocFa) "اهداف امروز" else "Today's Target",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Study/Task Metrics Card (Right Column)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Row 1: Tasks
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Task,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "$completedCount/$totalCount",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = trans.completedTasks,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Row 2: Study Hours
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.HourglassEmpty,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = String.format("%.1f %s", studyHours, if (trans == LocFa) "ساعت" else "hrs"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = trans.learningHours,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Split Progress Bar (50% Language study, 25% Career study, 15% Gym activity, 10% empty track)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        ) {
                            Box(modifier = Modifier.weight(0.50f).fillMaxHeight().background(Color(0xFF2563EB)))
                            Box(modifier = Modifier.weight(0.25f).fillMaxHeight().background(Color(0xFF7C3AED)))
                            Box(modifier = Modifier.weight(0.15f).fillMaxHeight().background(Color(0xFFF97316)))
                            Box(modifier = Modifier.weight(0.10f).fillMaxHeight().background(Color.Transparent))
                        }

                        // Compact Progress Legend Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF2563EB)))
                                Text(text = if (trans == LocFa) "زبان (۵۰٪)" else "Lang (50%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF7C3AED)))
                                Text(text = if (trans == LocFa) "فناوری (۲۵٪)" else "Tech (25%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFF97316)))
                                Text(text = if (trans == LocFa) "ورزش (۱۵٪)" else "Gym (15%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Active / Today's Tasks
        if (todayTasks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = trans.activeTasks,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    todayTasks.forEach { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleTaskCompletion(task) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (task.isCompleted)
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                else
                                    MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (task.isCompleted)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                    modifier = Modifier.scale(0.85f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = task.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (task.isCompleted)
                                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                    else
                                        MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (task.priority) {
                                                "High" -> Color(0xFFEF4444).copy(alpha = 0.12f)
                                                "Medium" -> Color(0xFF3B82F6).copy(alpha = 0.12f)
                                                else -> Color(0xFF64748B).copy(alpha = 0.12f)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = when (task.priority) {
                                            "High" -> trans.priorityHigh
                                            "Medium" -> trans.priorityMedium
                                            else -> trans.priorityLow
                                        },
                                        fontSize = 10.sp,
                                        color = when (task.priority) {
                                            "High" -> Color(0xFFEF4444)
                                            "Medium" -> Color(0xFF3B82F6)
                                            else -> Color(0xFF94A3B8)
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Germany Migration Student Daily Schedule Timeline
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = trans.dailySchedule,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    val timeline = listOf(
                        ScheduleItem(trans.scheduleWakeUp, trans.scheduleWakeUpDesc, Icons.Default.WbSunny, Color(0xFFF59E0B)),
                        ScheduleItem(trans.scheduleGermanLearn, trans.scheduleGermanLearnDesc, Icons.Default.MenuBook, Color(0xFF3B82F6)),
                        ScheduleItem(trans.scheduleGermanPractice, trans.scheduleGermanPracticeDesc, Icons.Default.RecordVoiceOver, Color(0xFF8B5CF6)),
                        ScheduleItem(trans.scheduleProgramming, trans.scheduleProgrammingDesc, Icons.Default.Code, Color(0xFF10B981)),
                        ScheduleItem(trans.scheduleEnglish, trans.scheduleEnglishDesc, Icons.Default.Language, Color(0xFFEC4899)),
                        ScheduleItem(trans.schedulePersonalProj, trans.schedulePersonalProjDesc, Icons.Default.RocketLaunch, Color(0xFF6366F1)),
                        ScheduleItem(trans.scheduleGym, trans.scheduleGymDesc, Icons.Default.FitnessCenter, Color(0xFFEF4444)),
                        ScheduleItem(trans.scheduleSecurity, trans.scheduleSecurityDesc, Icons.Default.Security, Color(0xFF14B8A6)),
                        ScheduleItem(trans.scheduleGermanReview, trans.scheduleGermanReviewDesc, Icons.Default.AssignmentTurnedIn, Color(0xFF06B6D4)),
                        ScheduleItem(trans.scheduleFreeTime, trans.scheduleFreeTimeDesc, Icons.Default.Bedtime, Color(0xFF64748B))
                    )

                    timeline.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Timeline Left Indicator
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(28.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(item.color.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.color,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                // Vertical Line connecting timeline elements (only if not the last item)
                                if (index < timeline.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(34.dp)
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Timeline Text Card
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.time,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = item.color
                                    )
                                    // Soft dot separator
                                    Box(
                                        modifier = Modifier
                                            .size(3.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                                    )
                                }
                                Text(
                                    text = item.description,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------
        // PERSONAL LIFE OS PORTAL LAUNCHPAD
        // ----------------------------------------------------
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (trans == LocFa) "ماژول‌های سیستم‌عامل زندگی" else "Personal Life OS Modules",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // 2-column Grid of modules
                    val modules = listOf(
                        Triple(if (trans == LocFa) "مربی هوش مصنوعی" else "AI Coach", Icons.Default.Psychology, "coach"),
                        Triple(if (trans == LocFa) "درخت مهارت و بازی" else "RPG Profile", Icons.Default.EmojiEvents, "rpg"),
                        Triple(if (trans == LocFa) "سیستم اهداف هوشمند" else "Smart Goals", Icons.Default.Flag, "goals"),
                        Triple(if (trans == LocFa) "پایگاه دانش KMS" else "Knowledge KMS", Icons.Default.Description, "knowledge"),
                        Triple(if (trans == LocFa) "مدیریت تراکنش مالی" else "Finance Tracker", Icons.Default.AccountBalanceWallet, "finance"),
                        Triple(if (trans == LocFa) "مسیرهای نقشه راه" else "Career Roadmaps", Icons.Default.Map, "roadmap"),
                        Triple(if (trans == LocFa) "برد پروژه‌ها کانبان" else "Kanban Board", Icons.Default.DashboardCustomize, "kanban"),
                        Triple(if (trans == LocFa) "ابزار پومودورو و آب" else "Productivity", Icons.Default.HourglassEmpty, "productivity"),
                        Triple(if (trans == LocFa) "بدن‌سازی و وزن کشی" else "Fitness Health", Icons.Default.FitnessCenter, "health"),
                        Triple(if (trans == LocFa) "فلش‌کارت‌های لایتنر" else "Leitner Decks", Icons.Default.DynamicFeed, "learning")
                    )

                    modules.chunked(2).forEach { rowPair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPair.forEach { module ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.setSelectedTab(module.third) }
                                        .testTag("launchpad_btn_${module.third}"),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = module.second,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = module.first,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ScheduleItem(
    val time: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun DashboardShortcutCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag("shortcut_$title"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}


// ----------------------------------------------------
// SCREEN 2: TASKS MANAGEMENT
// ----------------------------------------------------
@Composable
fun TasksScreen(viewModel: AppViewModel, trans: Trans) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val calendarDate by viewModel.selectedCalendarDate.collectAsStateWithLifecycle()

    var showForm by remember { mutableStateOf(false) }
    var taskTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("Medium") }
    var selectedFrequency by remember { mutableStateOf("Daily") }

    // Top Tabs: Filter
    var filterTab by remember { mutableStateOf("All") }

    val filteredTasks = tasks.filter {
        val matchesTab = when (filterTab) {
            "Daily" -> it.frequency == "Daily"
            "Weekly" -> it.frequency == "Weekly"
            "Monthly" -> it.frequency == "Monthly"
            else -> true
        }
        val matchesDate = if (filterTab == "All") it.date == calendarDate else true
        matchesTab && matchesDate
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = trans.createTask)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Title
            Text(
                text = trans.tasks,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Dynamic date summary
            Text(
                text = "${trans.calendarMonth}: $calendarDate",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            // Tab Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Daily", "Weekly", "Monthly").forEach { tab ->
                    val isSelected = filterTab == tab
                    val label = when (tab) {
                        "All" -> if (trans == LocFa) "کارهای امروز" else "Today"
                        "Daily" -> trans.freqDaily
                        "Weekly" -> trans.freqWeekly
                        "Monthly" -> trans.freqMonthly
                        else -> tab
                    }
                    Button(
                        onClick = { filterTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            // Task Form popup
            if (showForm) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(trans.createTask, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = { taskTitle = it },
                            placeholder = { Text(trans.taskPlaceholder, fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )

                        // Priority selection
                        Text(trans.taskPriority, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Low", "Medium", "High").forEach { priority ->
                                val isSelected = selectedPriority == priority
                                val label = when (priority) {
                                    "Low" -> trans.priorityLow
                                    "Medium" -> trans.priorityMedium
                                    else -> trans.priorityHigh
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { selectedPriority = priority }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Frequency selection
                        Text(trans.taskFrequency, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Daily", "Weekly", "Monthly").forEach { freq ->
                                val isSelected = selectedFrequency == freq
                                val label = when (freq) {
                                    "Daily" -> trans.freqDaily
                                    "Weekly" -> trans.freqWeekly
                                    else -> trans.freqMonthly
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { selectedFrequency = freq }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showForm = false }) {
                                Text(trans.cancel, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    if (taskTitle.isNotBlank()) {
                                        viewModel.addTask(taskTitle, selectedPriority, selectedFrequency)
                                        taskTitle = ""
                                        showForm = false
                                    }
                                },
                                modifier = Modifier.testTag("task_save_button")
                            ) {
                                Text(trans.save)
                            }
                        }
                    }
                }
            }

            // Tasks List
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.5f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Task,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(trans.noTasks, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTasks) { task ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                    modifier = Modifier
                                        .testTag("task_checkbox_${task.id}")
                                        .scale(0.85f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = when(task.frequency) {
                                                "Daily" -> trans.freqDaily
                                                "Weekly" -> trans.freqWeekly
                                                else -> trans.freqMonthly
                                            },
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (task.priority) {
                                                        "High" -> Color(0xFFEF4444).copy(alpha = 0.12f)
                                                        "Medium" -> Color(0xFF3B82F6).copy(alpha = 0.12f)
                                                        else -> Color(0xFF64748B).copy(alpha = 0.12f)
                                                    }
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = when (task.priority) {
                                                    "High" -> trans.priorityHigh
                                                    "Medium" -> trans.priorityMedium
                                                    else -> trans.priorityLow
                                                },
                                                fontSize = 9.sp,
                                                color = when (task.priority) {
                                                    "High" -> Color(0xFFEF4444)
                                                    "Medium" -> Color(0xFF3B82F6)
                                                    else -> Color(0xFF94A3B8)
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteTask(task) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("delete_task_${task.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.Red.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 3: LANGUAGE LEARNING TRACKER
// ----------------------------------------------------
@Composable
fun LanguagesScreen(viewModel: AppViewModel, trans: Trans) {
    val progress by viewModel.languageProgress.collectAsStateWithLifecycle()
    val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val timerSecs by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val timerType by viewModel.activeTimerType.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("German") }

    val formattedTime = String.format("%02d:%02d", timerSecs / 60, timerSecs % 60)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Text(
                text = trans.language,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Toggle Tabs: German vs English
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { activeTab = "German" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == "German") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeTab == "German") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (trans == LocFa) "زبان آلمانی" else "German")
                }
                Button(
                    onClick = { activeTab = "English" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == "English") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeTab == "English") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (trans == LocFa) "زبان انگلیسی" else "English")
                }
            }
        }

        if (activeTab == "German") {
            // Level Selector Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(trans.germanSection, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${trans.currentLevel}: ${progress.germanLevel}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("A1", "A2", "B1", "B2").forEach { lvl ->
                                val isSelected = progress.germanLevel == lvl
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { viewModel.updateGermanLevel(lvl) }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        lvl,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Word count and Listening hrs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(trans.vocabCount, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${progress.germanVocabCount}", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.adjustGermanVocab(-5) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                    Text("-۵", fontSize = 11.sp)
                                }
                                Button(onClick = { viewModel.adjustGermanVocab(5) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                    Text("+۵", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(trans.listeningHoursVal, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("%.1f %s", progress.germanListeningHours, if (trans == LocFa) "ساعت" else "hrs"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.adjustGermanListening(-0.5f) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                    Text("-۰.۵", fontSize = 9.sp)
                                }
                                Button(onClick = { viewModel.adjustGermanListening(0.5f) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                    Text("+۰.۵", fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Speaking Stopwatch practice module
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(trans.speakingTimer, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${progress.germanSpeakingMinutes} ${trans.minutes}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }

                        if (isTimerRunning && timerType == "german_speaking") {
                            Text(formattedTime, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = DarkPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = { viewModel.stopAndSaveLanguageTimer() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Green)) {
                                    Text(if (trans == LocFa) "توقف و ذخیره" else "Save Practice")
                                }
                                Button(onClick = { viewModel.cancelLanguageTimer() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                                    Text(trans.cancel)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.startLanguageTimer("german_speaking") },
                                modifier = Modifier.testTag("start_german_timer")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(trans.quickTimer)
                            }
                        }
                    }
                }
            }

            // Grammar Checklist Section matching Level!
            item {
                Text(trans.grammarChecklist, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            val filteredGrammar = GrammarTopics.filter { it.level == progress.germanLevel }
            val checkedTopics = progress.grammarChecklistJson.split(",").filter { it.isNotEmpty() }

            items(filteredGrammar) { topic ->
                val isChecked = checkedTopics.contains(topic.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.toggleGrammarTopic(topic.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { viewModel.toggleGrammarTopic(topic.id) },
                            modifier = Modifier.testTag("grammar_checkbox_${topic.id}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (trans == LocFa) topic.titleFa else topic.titleEn,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

        } else {
            // English Section Tab
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(trans.englishSection, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(trans.vocabCount, fontSize = 12.sp)
                                Text("${progress.englishVocabCount}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(onClick = { viewModel.adjustEnglishVocab(-5) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                        Text("-۵", fontSize = 11.sp)
                                    }
                                    Button(onClick = { viewModel.adjustEnglishVocab(5) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                        Text("+۵", fontSize = 11.sp)
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (trans == LocFa) "دقیقه مطالعه" else "Study Mins", fontSize = 12.sp)
                                Text("${progress.englishStudyMinutes}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(onClick = { viewModel.adjustEnglishStudy(-10) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                        Text("-۱۰", fontSize = 9.sp)
                                    }
                                    Button(onClick = { viewModel.adjustEnglishStudy(10) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) {
                                        Text("+۱۰", fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // English Study Practice Timer
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(trans.studyTimer, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        if (isTimerRunning && timerType == "english_study") {
                            Text(formattedTime, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = DarkSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = { viewModel.stopAndSaveLanguageTimer() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Green)) {
                                    Text(if (trans == LocFa) "توقف و ثبت زمان" else "Stop & Log")
                                }
                                Button(onClick = { viewModel.cancelLanguageTimer() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                                    Text(trans.cancel)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.startLanguageTimer("english_study") },
                                modifier = Modifier.testTag("start_english_timer")
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(trans.quickTimer)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 4: PROGRAMMING CAREER & STARTUPS
// ----------------------------------------------------
@Composable
fun CareerScreen(viewModel: AppViewModel, trans: Trans) {
    val skills by viewModel.allSkills.collectAsStateWithLifecycle()
    val projects by viewModel.allProjects.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("Skills") }
    var showProjectForm by remember { mutableStateOf(false) }

    var pTitle by remember { mutableStateOf("") }
    var pGoals by remember { mutableStateOf("") }
    var pGithub by remember { mutableStateOf("") }
    var pNotes by remember { mutableStateOf("") }

    var showSkillForm by remember { mutableStateOf(false) }
    var sName by remember { mutableStateOf("") }
    var sCategory by remember { mutableStateOf("Programming") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Text(
                text = trans.programming,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Skill vs Startup Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { activeSubTab = "Skills" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == "Skills") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeSubTab == "Skills") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (trans == LocFa) "مهارت‌ها" else "Skills & Tech")
                }
                Button(
                    onClick = { activeSubTab = "Projects" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == "Projects") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeSubTab == "Projects") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(trans.startupProjects)
                }
            }
        }

        if (activeSubTab == "Skills") {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(trans.learningRoadmap, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Button(
                        onClick = { showSkillForm = !showSkillForm },
                        modifier = Modifier.testTag("toggle_skill_form"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (showSkillForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showSkillForm) trans.cancel else trans.addSkill,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (showSkillForm) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("add_skill_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = trans.addSkill,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = sName,
                                onValueChange = { sName = it },
                                label = { Text(if (trans == LocFa) "نام مهارت" else "Skill Name") },
                                modifier = Modifier.fillMaxWidth().testTag("skill_name_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (trans == LocFa) "دسته‌بندی مهارت" else "Skill Category",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val categories = listOf("Programming", "Networking", "Cybersecurity", "General")
                                    categories.forEach { cat ->
                                        val isSelected = sCategory == cat
                                        val displayLabel = when (cat) {
                                            "Programming" -> trans.progSkills
                                            "Networking" -> trans.netSkills
                                            "Cybersecurity" -> trans.cyberSkills
                                            else -> if (trans == LocFa) "عمومی" else "General"
                                        }
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                            ),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { sCategory = cat }
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = displayLabel,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (sName.isNotBlank()) {
                                        viewModel.addCustomSkill(sName, sCategory)
                                        sName = ""
                                        showSkillForm = false
                                    }
                                },
                                modifier = Modifier.align(Alignment.End).testTag("save_skill_btn")
                            ) {
                                Text(trans.save)
                            }
                        }
                    }
                }
            }

            items(skills) { skill ->
                var expanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(skill.skillName, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when (skill.status) {
                                                "Mastered" -> Color(0xFFD1FAE5)
                                                "Learning" -> Color(0xFFDBEAFE)
                                                else -> Color(0xFFF1F5F9)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = when(skill.status) {
                                            "Mastered" -> trans.statusMastered
                                            "Learning" -> trans.statusLearning
                                            else -> trans.statusNotStarted
                                        },
                                        fontSize = 10.sp,
                                        color = when (skill.status) {
                                            "Mastered" -> Color(0xFF065F46)
                                            "Learning" -> Color(0xFF1E40AF)
                                            else -> Color(0xFF475569)
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSkill(skill) },
                                    modifier = Modifier.size(28.dp).testTag("delete_skill_${skill.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Skill",
                                        tint = Color.Red.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = skill.progress,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("${(skill.progress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(trans.notes, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(skill.notes.ifEmpty { trans.skillPlaceholder }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(trans.skillProgress, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Slider(
                                value = skill.progress,
                                onValueChange = { viewModel.updateSkillProgress(skill, it) },
                                modifier = Modifier.testTag("skill_slider_${skill.id}")
                            )
                        }
                    }
                }
            }
        } else {
            // Startup Projects Tab
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(trans.startupProjects, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Button(onClick = { showProjectForm = !showProjectForm }, modifier = Modifier.testTag("toggle_proj_form")) {
                        Icon(if (showProjectForm) Icons.Default.Close else Icons.Default.Add, contentDescription = null)
                    }
                }
            }

            if (showProjectForm) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(trans.createProject, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                            OutlinedTextField(
                                value = pTitle,
                                onValueChange = { pTitle = it },
                                label = { Text(trans.projectTitle) },
                                modifier = Modifier.fillMaxWidth().testTag("proj_title_input")
                            )

                            OutlinedTextField(
                                value = pGoals,
                                onValueChange = { pGoals = it },
                                label = { Text(trans.projectGoals) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = pGithub,
                                onValueChange = { pGithub = it },
                                label = { Text(trans.githubLink) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = pNotes,
                                onValueChange = { pNotes = it },
                                label = { Text(trans.notes) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (pTitle.isNotBlank()) {
                                        viewModel.addProject(pTitle, pGoals, pGithub, pNotes)
                                        pTitle = ""
                                        pGoals = ""
                                        pGithub = ""
                                        pNotes = ""
                                        showProjectForm = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("proj_save_button")
                            ) {
                                Text(trans.save)
                            }
                        }
                    }
                }
            }

            if (projects.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text(trans.noProjects, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            } else {
                items(projects) { project ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(project.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (project.githubLink.isNotEmpty()) {
                                        Icon(
                                            Icons.Default.Link,
                                            contentDescription = "GitHub",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteProject(project) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                                    }
                                }
                            }

                            if (project.goals.isNotEmpty()) {
                                Text("${trans.projectGoals}: ${project.goals}", fontSize = 13.sp)
                            }

                            if (project.notes.isNotEmpty()) {
                                Text("${trans.notes}: ${project.notes}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${trans.progressPercent}: ${project.progressPercentage}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = project.progressPercentage.toFloat(),
                                    onValueChange = { viewModel.updateProjectProgress(project, it.toInt()) },
                                    valueRange = 0f..100f,
                                    modifier = Modifier.weight(1f).testTag("proj_slider_${project.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 5: GYM TRACKER (FITNESS)
// ----------------------------------------------------
@Composable
fun GymScreen(viewModel: AppViewModel, trans: Trans) {
    val logs by viewModel.allGymLogs.collectAsStateWithLifecycle()

    var inputWeight by remember { mutableStateOf("") }
    var muscleGoalInput by remember { mutableStateOf("") }

    var routineType by remember { mutableStateOf("Muscle building") }
    var loggedExerciseName by remember { mutableStateOf("") }
    var loggedWeightVal by remember { mutableStateOf("") }
    var loggedRepsVal by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Text(
                text = trans.gym,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Weight tracking box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(trans.logWeight, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputWeight,
                            onValueChange = { inputWeight = it },
                            placeholder = { Text("e.g. 74.5") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("gym_weight_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )

                        Button(
                            onClick = {
                                val w = inputWeight.toFloatOrNull()
                                if (w != null) {
                                    viewModel.logGymWeight(w)
                                    inputWeight = ""
                                }
                            },
                            modifier = Modifier.testTag("gym_weight_log_btn")
                        ) {
                            Text(trans.save)
                        }
                    }
                }
            }
        }

        // Exercises log builder
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(trans.exercises, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    OutlinedTextField(
                        value = loggedExerciseName,
                        onValueChange = { loggedExerciseName = it },
                        placeholder = { Text(trans.exerciseName) },
                        modifier = Modifier.fillMaxWidth().testTag("gym_exercise_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = loggedWeightVal,
                            onValueChange = { loggedWeightVal = it },
                            placeholder = { Text(trans.weightLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = loggedRepsVal,
                            onValueChange = { loggedRepsVal = it },
                            placeholder = { Text(trans.repsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            if (loggedExerciseName.isNotBlank() && loggedWeightVal.isNotBlank() && loggedRepsVal.isNotBlank()) {
                                val logLine = "$loggedExerciseName: ${loggedWeightVal}kg x $loggedRepsVal reps"
                                viewModel.logGymWorkout(routineType, logLine)
                                loggedExerciseName = ""
                                loggedWeightVal = ""
                                loggedRepsVal = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("gym_log_workout_btn")
                    ) {
                        Text(trans.addExercise)
                    }
                }
            }
        }

        // Saved Gym Entries list
        item {
            Text(trans.workoutPlans, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (logs.isEmpty()) {
            item {
                Text(
                    text = if (trans == LocFa) "سابقه‌ای ثبت نشده است." else "No gym logs yet.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        } else {
            items(logs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.date, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = { viewModel.deleteGymLog(log) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            }
                        }
                        if (log.weight > 0) {
                            Text("${trans.currentWeight}: ${log.weight} kg", fontWeight = FontWeight.SemiBold)
                        }
                        if (log.exercisesJson.isNotEmpty()) {
                            Text("${trans.completedSets}:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(log.exercisesJson, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 6: STATISTICS (CUSTOM CANVAS DRAWINGS)
// ----------------------------------------------------
@Composable
fun StatsScreen(viewModel: AppViewModel, trans: Trans) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val progress by viewModel.languageProgress.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = trans.stats,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Custom drawn curved line chart for Flow Intensity (Weekly)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(trans.weeklyProductivityChart, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val points = listOf(20f, 60f, 40f, 90f, 50f, 80f, 95f) // Simulation values
                        val stepX = size.width / (points.size - 1)
                        val maxVal = 100f

                        // Draw background Grid lines
                        for (i in 0..4) {
                            val y = size.height * (i / 4f)
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.1f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Draw Curve Line and Gradient Fill
                        val path = androidx.compose.ui.graphics.Path()
                        points.forEachIndexed { i, p ->
                            val x = i * stepX
                            val y = size.height - (p / maxVal * size.height)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }

                        // Draw Line Stroke
                        drawPath(
                            path = path,
                            color = DarkPrimary,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw dots on peaks
                        points.forEachIndexed { i, p ->
                            val x = i * stepX
                            val y = size.height - (p / maxVal * size.height)
                            drawCircle(color = DarkSecondary, radius = 4.dp.toPx(), center = Offset(x, y))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                            Text(it, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Monthly breakdown segment graph (custom Ring segments)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trans.monthlyHoursChart, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(modifier = Modifier.size(100.dp)) {
                            // Draw nice multi-color ring segments represent: German, English, Programming
                            drawArc(
                                color = LightPrimary,
                                startAngle = 0f,
                                sweepAngle = 180f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = LightSecondary,
                                startAngle = 180f,
                                sweepAngle = 100f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = LightTertiary,
                                startAngle = 280f,
                                sweepAngle = 80f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Spacer(modifier = Modifier.width(24.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LegendRow("German study (50%)", LightPrimary)
                            LegendRow("Programming (28%)", LightSecondary)
                            LegendRow("English practice (22%)", LightTertiary)
                        }
                    }
                }
            }
        }

        // Language & Skill meters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(trans.languageLearningProgress, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Column {
                        Text(trans.germanSection, fontSize = 12.sp)
                        LinearProgressIndicator(progress = 0.65f, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                    }
                    Column {
                        Text(trans.englishSection, fontSize = 12.sp)
                        LinearProgressIndicator(progress = 0.85f, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun LegendRow(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ----------------------------------------------------
// SCREEN 7: CALENDAR SCREEN
// ----------------------------------------------------
@Composable
fun CalendarScreen(viewModel: AppViewModel, trans: Trans) {
    val selectedDate by viewModel.selectedCalendarDate.collectAsStateWithLifecycle()
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()

    var showExamForm by remember { mutableStateOf(false) }
    var examTitle by remember { mutableStateOf("") }
    val upcomingExamsList = remember {
        mutableStateListOf(
            "Goethe B1 Zertifikat: 2026-08-15",
            "IELTS General Training: 2026-09-02"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = trans.calendarMonth,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Custom compact calendar monthly layout representation (July 2026)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("July 2026", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                    // Days label
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf(trans.sat, trans.sun, trans.mon, trans.tue, trans.wed, trans.thu, trans.fri).forEach {
                            Text(it, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                        }
                    }

                    // Calendar Days Grid (Pre-configured for July 2026, which starts on Wednesday)
                    val days = (1..31).toList()
                    val leadingBlanks = 4 // offset for Wed start
                    val gridItems = List(leadingBlanks) { null } + days

                    val rows = gridItems.chunked(7)
                    rows.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            row.forEach { dayNum ->
                                if (dayNum != null) {
                                    val dateStr = String.format("2026-07-%02d", dayNum)
                                    val isSelected = selectedDate == dateStr
                                    val hasTasks = tasks.any { it.date == dateStr }

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    hasTasks -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { viewModel.setSelectedCalendarDate(dateStr) }
                                            .testTag("calendar_day_$dayNum"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            fontWeight = if (isSelected || hasTasks) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> Color.White
                                                hasTasks -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            fontSize = 13.sp
                                        )
                                    }
                                } else {
                                    Box(modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Actions
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${trans.calendarMonth}: $selectedDate", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Button(
                        onClick = { viewModel.setSelectedTab("tasks") },
                        modifier = Modifier.fillMaxWidth().testTag("go_to_date_tasks")
                    ) {
                        Text(if (trans == LocFa) "مدیریت کارهای این روز" else "Manage Tasks for this day")
                    }
                }
            }
        }

        // Exam Deadlines Manager
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(trans.importantDeadlines, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Button(onClick = { showExamForm = !showExamForm }, modifier = Modifier.testTag("toggle_exam_form")) {
                    Icon(if (showExamForm) Icons.Default.Close else Icons.Default.Add, contentDescription = null)
                }
            }
        }

        if (showExamForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(trans.addDeadline, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        OutlinedTextField(
                            value = examTitle,
                            onValueChange = { examTitle = it },
                            placeholder = { Text(trans.examPlaceholder) },
                            modifier = Modifier.fillMaxWidth().testTag("exam_title_input")
                        )
                        Button(
                            onClick = {
                                if (examTitle.isNotBlank()) {
                                    upcomingExamsList.add(examTitle)
                                    examTitle = ""
                                    showExamForm = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("exam_save_button")
                        ) {
                            Text(trans.save)
                        }
                    }
                }
            }
        }

        items(upcomingExamsList) { exam ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(exam, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    IconButton(onClick = { upcomingExamsList.remove(exam) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 8: SETTINGS
// ----------------------------------------------------
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    trans: Trans,
    onThemeToggle: (Boolean) -> Unit
) {
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val progress by viewModel.languageProgress.collectAsStateWithLifecycle()
    val skills by viewModel.allSkills.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // JSON Growth Report compilation
    val progressReportJson = """
    {
      "app": "A-Path",
      "timestamp": "2026-07-17",
      "languages": {
         "german": { "level": "${progress.germanLevel}", "vocab": ${progress.germanVocabCount} },
         "english": { "vocab": ${progress.englishVocabCount}, "studyTime": ${progress.englishStudyMinutes} }
      },
      "competencies": [
         ${skills.joinToString(",") { "{ \"skill\": \"${it.skillName}\", \"progress\": ${it.progress} }" }}
      ]
    }
    """.trimIndent()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = trans.settings,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Visual Theme Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(trans.themeMode, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(if (isDark) trans.darkMode else trans.lightMode, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = {
                            viewModel.setDarkTheme(it)
                            onThemeToggle(it)
                        },
                        modifier = Modifier.testTag("theme_switch")
                    )
                }
            }
        }

        // Language settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(trans.selectLanguage, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setLanguage(AppLanguage.FA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lang == AppLanguage.FA) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (lang == AppLanguage.FA) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f).testTag("lang_fa_btn")
                        ) {
                            Text("فارسی (RTL)")
                        }
                        Button(
                            onClick = { viewModel.setLanguage(AppLanguage.EN) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lang == AppLanguage.EN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (lang == AppLanguage.EN) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f).testTag("lang_en_btn")
                        ) {
                            Text("English")
                        }
                    }
                }
            }
        }

        // Backup Data Offline
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        Toast
                            .makeText(context, trans.backupSuccess, Toast.LENGTH_LONG)
                            .show()
                    }
                    .testTag("backup_db_btn"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(trans.backupData, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(trans.backupDesc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Export JSON growth report
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        Toast
                            .makeText(context, trans.exportSuccess, Toast.LENGTH_LONG)
                            .show()
                    }
                    .testTag("export_progress_btn"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(trans.exportProgress, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(trans.exportDesc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Copyable JSON report text block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (lang == AppLanguage.FA) "گزارش رشد صادر شده (JSON)" else "Exported Growth Report (JSON)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        text = progressReportJson,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
