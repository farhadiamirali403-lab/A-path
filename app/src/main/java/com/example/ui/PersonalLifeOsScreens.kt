package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocEn
import com.example.ui.theme.LocFa
import com.example.ui.theme.Trans
import java.text.SimpleDateFormat
import java.util.*

// Premium Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)) // Blue to Purple
)

val SuccessGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF059669)) // Green
)

val WarningGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)) // Amber/Gold
)

// ----------------------------------------------------
// 1. AI PERSONAL COACH SCREEN
// ----------------------------------------------------
@Composable
fun AiCoachScreen(viewModel: AppViewModel, trans: Trans) {
    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val rgpVal by viewModel.rpgStatus.collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    val chatHistory = remember { mutableStateListOf<Pair<String, Boolean>>() } // String to isUser

    LaunchedEffect(aiResponse) {
        if (aiResponse.isNotBlank()) {
            chatHistory.add(Pair(aiResponse, false))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Module Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "مربی هوش مصنوعی" else "AI Personal Coach",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (trans == LocFa) "تحلیل مسیر رشد و کوچینگ تخصصی" else "Growth analyst & customized strategy advisor",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }

        // Active context hint
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (trans == LocFa) 
                        "مربی بر اساس آمار آلمانی (A1)، برنامه نویسی (سطح ${rgpVal.level}) و عادات روزانه شما آماده راهنمایی است."
                        else "Coach is active with context: German learning, Career Roadmap (Level ${rgpVal.level}), and physical training logs.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Chat conversation viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            if (chatHistory.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.SupportAgent, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), 
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (trans == LocFa) "چه کمکی از دست مربی برمی‌آید؟" else "Ask anything to your Coach",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (trans == LocFa) "مثال: برنامه مطالعه زبان آلمانی را چطور تنظیم کنم؟" else "Example: 'Create a Laravel learning plan for this week'",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = false
                ) {
                    items(chatHistory) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.second) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 12.dp, 
                                    topEnd = 12.dp, 
                                    bottomStart = if (msg.second) 12.dp else 0.dp, 
                                    bottomEnd = if (msg.second) 0.dp else 12.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (msg.second) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = msg.first,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(10.dp),
                                    color = if (msg.second) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    if (isAiLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (trans == LocFa) "در حال تحلیل..." else "Coach is analyzing...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Quick prompt helpers
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = if (trans == LocFa) {
                listOf("تحلیل پیشرفت امروز", "برنامه نویسی در آلمان", "برنامه ورزشی سریع", "Menschen کتاب آلمانی")
            } else {
                listOf("Analyze Today's Stats", "Laravel Study Path", "German Goethe Exam Tips", "Workout Motivation")
            }
            suggestions.forEach { suggestion ->
                Card(
                    modifier = Modifier.clickable {
                        chatInput = suggestion
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(suggestion, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }

        // Action Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text(if (trans == LocFa) "سوال خود را بنویسید..." else "Ask coach...", fontSize = 13.sp) },
                modifier = Modifier.weight(1f).testTag("coach_input"),
                shape = RoundedCornerShape(24.dp),
                maxLines = 2
            )
            FloatingActionButton(
                onClick = {
                    if (chatInput.isNotBlank() && !isAiLoading) {
                        chatHistory.add(Pair(chatInput, true))
                        viewModel.askCoach(chatInput)
                        chatInput = ""
                    }
                },
                shape = CircleShape,
                modifier = Modifier.size(48.dp).testTag("coach_send_btn"),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ----------------------------------------------------
// 2. SMART GOAL SYSTEM SCREEN
// ----------------------------------------------------
@Composable
fun GoalsScreen(viewModel: AppViewModel, trans: Trans) {
    val goals by viewModel.allGoals.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var goalTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Migration") }
    var selectedTimeframe by remember { mutableStateOf("Yearly") }
    var goalTargetDate by remember { mutableStateOf("2026-12-31") }
    var goalNotes by remember { mutableStateOf("") }

    val categories = listOf("Migration", "Career", "Financial", "Fitness", "Learning")
    val timeframes = listOf("Long-Term", "Yearly", "Monthly", "Weekly", "Daily")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "سیستم اهداف هوشمند" else "Smart Goal System",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "تقسیم اهداف بزرگ به گام‌های کوچک" else "Deconstruct vision into action parameters",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("add_goal_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        // Timeframe selector tabs
        var activeTimeframeFilter by remember { mutableStateOf("Yearly") }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            timeframes.forEach { tf ->
                val isSelected = activeTimeframeFilter == tf
                FilterChip(
                    selected = isSelected,
                    onClick = { activeTimeframeFilter = tf },
                    label = { Text(tf) }
                )
            }
        }

        // Goal listings
        val filteredGoals = goals.filter { it.timeframe == activeTimeframeFilter }

        if (filteredGoals.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (trans == LocFa) "هنوز هدفی در این بازه تعریف نشده است" else "No goals defined for $activeTimeframeFilter",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = { showAddDialog = true }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(if (trans == LocFa) "ایجاد اولین هدف" else "Define Goal")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredGoals) { goal ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("goal_card_${goal.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when(goal.category) {
                                            "Migration" -> Icons.Default.FlightTakeoff
                                            "Career" -> Icons.Default.Work
                                            "Financial" -> Icons.Default.AccountBalanceWallet
                                            "Fitness" -> Icons.Default.FitnessCenter
                                            else -> Icons.Default.School
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                IconButton(onClick = { viewModel.deleteGoal(goal) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                                }
                            }

                            if (goal.notes.isNotBlank()) {
                                Text(goal.notes, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${if (trans == LocFa) "هدف تا" else "Target"}: ${goal.targetDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${goal.progressPercentage}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }

                            // Interactive slider to adjust progress
                            Slider(
                                value = goal.progressPercentage.toFloat(),
                                onValueChange = { viewModel.updateGoalProgress(goal, it.toInt()) },
                                valueRange = 0f..100f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Add Goal BottomSheet Dialog simulated with overlay
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(if (trans == LocFa) "ایجاد هدف جدید" else "Define Smart Goal") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = goalTitle,
                            onValueChange = { goalTitle = it },
                            label = { Text(if (trans == LocFa) "عنوان هدف" else "Goal Title") },
                            modifier = Modifier.fillMaxWidth().testTag("goal_title_input")
                        )

                        Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        Text("Timeframe", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            timeframes.forEach { tf ->
                                FilterChip(
                                    selected = selectedTimeframe == tf,
                                    onClick = { selectedTimeframe = tf },
                                    label = { Text(tf) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = goalTargetDate,
                            onValueChange = { goalTargetDate = it },
                            label = { Text(if (trans == LocFa) "تاریخ هدف (YYYY-MM-DD)" else "Target Date") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = goalNotes,
                            onValueChange = { goalNotes = it },
                            label = { Text(if (trans == LocFa) "توضیحات" else "Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (goalTitle.isNotBlank()) {
                                viewModel.addGoal(
                                    title = goalTitle,
                                    category = selectedCategory,
                                    timeframe = selectedTimeframe,
                                    targetDate = goalTargetDate,
                                    notes = goalNotes
                                )
                                goalTitle = ""
                                goalNotes = ""
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("save_goal_btn")
                    ) {
                        Text(trans.save)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text(trans.cancel)
                    }
                }
            )
        }
    }
}

// ----------------------------------------------------
// 3. RPG GAMIFICATION SYSTEM SCREEN
// ----------------------------------------------------
@Composable
fun RpgScreen(viewModel: AppViewModel, trans: Trans) {
    val rpg by viewModel.rpgStatus.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // RPG Header back action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                if (trans == LocFa) "سیستم گیمیفیکیشن RPG" else "RPG Character Status", 
                fontWeight = FontWeight.Bold, 
                fontSize = 20.sp
            )
        }

        // RPG Header card with Character status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(PrimaryGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "AP", 
                                color = Color.White, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                if (trans == LocFa) "سطح کاربری: ${rpg.level}" else "Level ${rpg.level}", 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                if (trans == LocFa) "استاد زندگی شخصی" else "Personal Life Pathfinder", 
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                    // Streak Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarningGradient)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${rpg.streak} 🔥", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // XP Progress bar
                val currentLevelXp = rpg.xp % 100
                val progress = currentLevelXp / 100f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (trans == LocFa) "تجربه (XP)" else "Experience Points", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("$currentLevelXp / 100 XP", fontSize = 11.sp)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = Color(0xFF8B5CF6)
                    )
                }
            }
        }

        // Sub-skills XP matrix (Dynamic metrics)
        Text(if (trans == LocFa) "درخت مهارت‌ها (XP)" else "Active Skills XP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFF3B82F6))
                    Text(if (trans == LocFa) "آلمانی" else "German", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("${rpg.germanXp} XP", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFF8B5CF6))
                    Text(if (trans == LocFa) "برنامه‌نویسی" else "Code", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("${rpg.programmingXp} XP", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color(0xFF10B981))
                    Text(if (trans == LocFa) "بدن‌سازی" else "Fitness", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("${rpg.fitnessXp} XP", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        // Skill tree node progression list
        Text(if (trans == LocFa) "درخت پیشرفت آلمانی و کدنویسی" else "Skill Tree Node Progression", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SkillNodeRow(
                    nodeTitle = "Goethe B1 German Readiness", 
                    sub = "Requires German Level B1", 
                    isUnlocked = rpg.germanXp >= 40,
                    xpValue = "XP 40+"
                )
                HorizontalDivider()
                SkillNodeRow(
                    nodeTitle = "Laravel Web MVC Architecture", 
                    sub = "Requires Programming XP 60+", 
                    isUnlocked = rpg.programmingXp >= 60,
                    xpValue = "XP 60+"
                )
                HorizontalDivider()
                SkillNodeRow(
                    nodeTitle = "Cyber Security Pentest Fundamentals", 
                    sub = "Requires Network Security unlocked", 
                    isUnlocked = rpg.programmingXp >= 100,
                    xpValue = "XP 100+"
                )
            }
        }

        // Achievements Section
        Text(if (trans == LocFa) "دستاوردهای کسب شده" else "Unlocked Achievements", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        val achievements = listOf(
            Triple("German Learner", "Learned your first 20 vocab words in Menschen", rpg.germanXp >= 20),
            Triple("Laravel Catalyst", "Unlocks when coding skills are updated to Mastered", rpg.programmingXp >= 50),
            Triple("Iron Pathfinder", "Workout and body weights logged continuously", rpg.fitnessXp >= 40),
            Triple("Life OS Pioneer", "Set up your first Smart Goal list", rpg.xp >= 100)
        )

        achievements.forEach { achievement ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (achievement.third) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (achievement.third) 0.12f else 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.EmojiEvents, 
                            contentDescription = null, 
                            tint = if (achievement.third) Color(0xFFF59E0B) else Color.Gray, 
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(achievement.first, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(achievement.second, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (achievement.third) {
                        Text(if (trans == LocFa) "فعال" else "UNLOCKED", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    } else {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 4. NOTION-LIKE KNOWLEDGE MANAGEMENT SYSTEM SCREEN
// ----------------------------------------------------
@Composable
fun KnowledgeScreen(viewModel: AppViewModel, trans: Trans) {
    val notes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showAddNoteDialog by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteTags by remember { mutableStateOf("") }
    var noteCategory by remember { mutableStateOf("Programming") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // KMS Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "مدیریت دانش (KMS)" else "Knowledge OS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "یادداشت‌ها، مستندات و کدهای کاربردی" else "Personal wiki, code snippets, and book insights",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showAddNoteDialog = true },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("add_note_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Note", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        // Notion Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text(if (trans == LocFa) "جستجو در یادداشت‌ها و تگ‌ها..." else "Search notes, code snippets, tags...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth().testTag("note_search_bar"),
            shape = RoundedCornerShape(24.dp),
            singleLine = true
        )

        // Notes lazy listing
        if (notes.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.DriveFileRenameOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (trans == LocFa) "یادداشتی یافت نشد" else "No notes found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { showAddNoteDialog = true }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(if (trans == LocFa) "افزودن یادداشت" else "Create Note")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("note_card_${note.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (note.isBookSummary) Icons.Default.Book else Icons.Default.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(note.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(note.category, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(onClick = { viewModel.deleteNote(note) }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Text(note.content, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            if (note.tags.isNotBlank()) {
                                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    note.tags.split(",").forEach { tag ->
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text("#${tag.trim()}", fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Note Dialog
        if (showAddNoteDialog) {
            AlertDialog(
                onDismissRequest = { showAddNoteDialog = false },
                title = { Text(if (trans == LocFa) "افزودن به پایگاه دانش" else "Add to Knowledge Base") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text(if (trans == LocFa) "عنوان یادداشت" else "Title") },
                            modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                        )

                        OutlinedTextField(
                            value = noteContent,
                            onValueChange = { noteContent = it },
                            label = { Text(if (trans == LocFa) "محتوا (پشتیبانی از فرمت خام)" else "Markdown Content / Text") },
                            modifier = Modifier.fillMaxWidth().height(120.dp).testTag("note_content_input"),
                            maxLines = 10
                        )

                        OutlinedTextField(
                            value = noteTags,
                            onValueChange = { noteTags = it },
                            label = { Text(if (trans == LocFa) "تگ‌ها (با کاما جدا کنید)" else "Tags (comma separated)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            listOf("Programming", "German Language", "Cyber Security", "Finance", "General").forEach { cat ->
                                FilterChip(
                                    selected = noteCategory == cat,
                                    onClick = { noteCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank() && noteContent.isNotBlank()) {
                                viewModel.addNote(
                                    title = noteTitle,
                                    content = noteContent,
                                    tags = noteTags,
                                    category = noteCategory
                                )
                                noteTitle = ""
                                noteContent = ""
                                noteTags = ""
                                showAddNoteDialog = false
                            }
                        },
                        modifier = Modifier.testTag("save_note_btn")
                    ) {
                        Text(trans.save)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddNoteDialog = false }) {
                        Text(trans.cancel)
                    }
                }
            )
        }
    }
}

// ----------------------------------------------------
// 5. FINANCE & INCOME TRACKER SCREEN
// ----------------------------------------------------
@Composable
fun FinanceScreen(viewModel: AppViewModel, trans: Trans) {
    val finances by viewModel.allFinances.collectAsStateWithLifecycle()

    var showAddTransaction by remember { mutableStateOf(false) }
    var txType by remember { mutableStateOf("Income") } // Income, Expense
    var txCategory by remember { mutableStateOf("Freelance") }
    var txAmount by remember { mutableStateOf("") }
    var txNotes by remember { mutableStateOf("") }

    val categories = listOf("Freelance", "Startup", "Salary", "Food", "Rent", "Transportation", "Education", "Fitness")

    // Calculation metrics
    val totalIncome = finances.filter { it.type == "Income" }.sumOf { it.amount }
    val totalExpense = finances.filter { it.type == "Expense" }.sumOf { it.amount }
    val netSavings = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Module Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "مدیریت مالی و درآمد" else "Finance OS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "رهگیری درآمد فریلنسری و استارتاپی" else "Track startup earnings, freelance, & budgets",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showAddTransaction = true },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("add_finance_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        // Budget summary Cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(if (trans == LocFa) "درآمد کل" else "Total Income", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(String.format("$%.2f", totalIncome), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF10B981))
                }
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.Gray.copy(alpha = 0.3f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(if (trans == LocFa) "مخارج کل" else "Total Expense", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(String.format("$%.2f", totalExpense), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Red)
                }
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.Gray.copy(alpha = 0.3f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(if (trans == LocFa) "پس‌انداز خالص" else "Net Balance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(String.format("$%.2f", netSavings), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Ledger list
        Text(if (trans == LocFa) "تراکنش‌های اخیر" else "Ledger History", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (finances.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (trans == LocFa) "هیچ تراکنشی یافت نشد" else "No transactions recorded yet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(finances) { tx ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("tx_card_${tx.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (tx.type == "Income") Color(0xFF10B981).copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (tx.type == "Income") Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (tx.type == "Income") Color(0xFF10B981) else Color.Red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(tx.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (tx.notes.isNotBlank()) {
                                        Text(tx.notes, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = String.format("%s$%.2f", if (tx.type == "Income") "+" else "-", tx.amount),
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.type == "Income") Color(0xFF10B981) else Color.Red,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteFinance(tx) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Transaction Dialog
        if (showAddTransaction) {
            AlertDialog(
                onDismissRequest = { showAddTransaction = false },
                title = { Text(if (trans == LocFa) "افزودن تراکنش" else "Add Transaction") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Type toggle
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { txType = "Income" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (txType == "Income") Color(0xFF10B981) else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.weight(1.5f).testTag("tx_income_btn")
                            ) {
                                Text("Income", color = Color.White)
                            }
                            Button(
                                onClick = { txType = "Expense" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (txType == "Expense") Color.Red else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.weight(1.5f).testTag("tx_expense_btn")
                            ) {
                                Text("Expense", color = Color.White)
                            }
                        }

                        OutlinedTextField(
                            value = txAmount,
                            onValueChange = { txAmount = it },
                            label = { Text(if (trans == LocFa) "مبلغ (دلار)" else "Amount ($)") },
                            modifier = Modifier.fillMaxWidth().testTag("tx_amount_input")
                        )

                        OutlinedTextField(
                            value = txNotes,
                            onValueChange = { txNotes = it },
                            label = { Text(if (trans == LocFa) "توضیحات" else "Notes / Category desc") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = txCategory == cat,
                                    onClick = { txCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amt = txAmount.toDoubleOrNull()
                            if (amt != null && amt > 0) {
                                viewModel.addFinance(
                                    type = txType,
                                    category = txCategory,
                                    amount = amt,
                                    notes = txNotes
                                )
                                txAmount = ""
                                txNotes = ""
                                showAddTransaction = false
                            }
                        },
                        modifier = Modifier.testTag("save_tx_btn")
                    ) {
                        Text(trans.save)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddTransaction = false }) {
                        Text(trans.cancel)
                    }
                }
            )
        }
    }
}

// ----------------------------------------------------
// 6. CAREER ROADMAP SCREEN
// ----------------------------------------------------
@Composable
fun RoadmapScreen(viewModel: AppViewModel, trans: Trans) {
    var activeDomain by remember { mutableStateOf("SWE") } // SWE or CyberSec

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Module Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "مسیرهای شغلی توسعه‌دهنده" else "Career Roadmaps",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "برنامه درسی مهندسی نرم‌افزار و امنیت شبکه" else "Interactive mastery paths for SWE & Cyber security",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        }

        // Domain toggles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { activeDomain = "SWE" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeDomain == "SWE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeDomain == "SWE") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Software Engineer")
            }
            Button(
                onClick = { activeDomain = "CyberSec" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeDomain == "CyberSec") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeDomain == "CyberSec") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Cyber Security")
            }
        }

        if (activeDomain == "SWE") {
            // Software Engineering Syllabus Tree Nodes
            RoadmapNodeCard(
                step = "Step 1: Web Foundation",
                title = "HTML5, CSS3, ES6 JavaScript",
                desc = "Master the basics of DOM structure, semantic styles, responsive flex layouts, and asynchronous JavaScript execution.",
                skillRef = "JavaScript",
                xpReward = "20 XP",
                onMastered = { viewModel.gainXp(20, "programming") }
            )
            RoadmapNodeCard(
                step = "Step 2: Server Architecture",
                title = "PHP and Laravel Framework",
                desc = "Understand Web routes, controllers, blade views, Eloquent models, Spanner/Room databases, and migrations in PHP.",
                skillRef = "Laravel",
                xpReward = "40 XP",
                onMastered = { viewModel.gainXp(40, "programming") }
            )
            RoadmapNodeCard(
                step = "Step 3: Enterprise Architecture",
                title = "C# and OOP .NET Core",
                desc = "Unlocks scalable enterprise service engines, LINQ, asynchronous multithreading patterns, and REST endpoints.",
                skillRef = "C#",
                xpReward = "50 XP",
                onMastered = { viewModel.gainXp(50, "programming") }
            )
        } else {
            // Cyber Security Syllabus Tree Nodes
            RoadmapNodeCard(
                step = "Step 1: Network Architecture",
                title = "TCP/IP & OSI Routing Models",
                desc = "Fundamentals of Subnets, CIDR blocks, DNS routing, HTTP handshake, and firewall packet inspections.",
                skillRef = "Networking",
                xpReward = "20 XP",
                onMastered = { viewModel.gainXp(20, "programming") }
            )
            RoadmapNodeCard(
                step = "Step 2: Security Core",
                title = "OWASP Top 10 Web Vulnerabilities",
                desc = "Analyzing SQL injections, cross-site scripting (XSS), insecure authentications, and session management flaws.",
                skillRef = "Cyber Security",
                xpReward = "40 XP",
                onMastered = { viewModel.gainXp(40, "programming") }
            )
            RoadmapNodeCard(
                step = "Step 3: Advanced Defense",
                title = "Linux Sysadmin & Network Auditing",
                desc = "Master terminal bash scripting, Nmap scanning engines, Metasploit penetration, and server threat mitigation.",
                skillRef = "Cyber Security",
                xpReward = "50 XP",
                onMastered = { viewModel.gainXp(50, "programming") }
            )
        }
    }
}

@Composable
fun RoadmapNodeCard(step: String, title: String, desc: String, skillRef: String, xpReward: String, onMastered: () -> Unit) {
    var isMasteredState by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(step, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(xpReward, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Relates: $skillRef", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                Button(
                    onClick = {
                        if (!isMasteredState) {
                            onMastered()
                            isMasteredState = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMasteredState) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isMasteredState) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
                        }
                        Text(if (isMasteredState) "Mastered" else "Mark Mastered", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 7. KANBAN & PROJECT MANAGEMENT SCREEN
// ----------------------------------------------------
@Composable
fun KanbanScreen(viewModel: AppViewModel, trans: Trans) {
    val projects by viewModel.allProjects.collectAsStateWithLifecycle()

    var showAddProject by remember { mutableStateOf(false) }
    var projName by remember { mutableStateOf("") }
    var projRepo by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Kanban Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "برد کانبان و مدیریت پروژه" else "Kanban Board",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "ماژول یکپارچه مدیریت کارهای گیت هاب" else "Agile software boards & GitHub repositories",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showAddProject = true },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("add_project_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Project Board", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        // Github Sync Indicator banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("GitHub Repository Sync", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Simulated local git hooks checking updates.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Board list
        if (projects.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.DashboardCustomize, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (trans == LocFa) "هنوز برد پروژه‌ای ایجاد نکرده‌اید" else "No Kanban boards defined", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { showAddProject = true }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(if (trans == LocFa) "ایجاد برد پروژه" else "Create Project")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects) { proj ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(proj.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    if (proj.githubLink.isNotBlank()) {
                                        Text("Repo: ${proj.githubLink}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteProject(proj) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                                }
                            }

                            // Agile Kanban columns representation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                KanbanColPill("BACKLOG", Color.Gray, modifier = Modifier.weight(1f))
                                KanbanColPill("PROGRESS", Color(0xFF3B82F6), modifier = Modifier.weight(1f))
                                KanbanColPill("DONE", Color(0xFF10B981), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Add Project dialog
        if (showAddProject) {
            AlertDialog(
                onDismissRequest = { showAddProject = false },
                title = { Text(if (trans == LocFa) "برد پروژه جدید" else "Create Project Board") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = projName,
                            onValueChange = { projName = it },
                            label = { Text(if (trans == LocFa) "نام پروژه" else "Project Name") },
                            modifier = Modifier.fillMaxWidth().testTag("project_name_input")
                        )
                        OutlinedTextField(
                            value = projRepo,
                            onValueChange = { projRepo = it },
                            label = { Text(if (trans == LocFa) "مخزن گیت‌هاب (اختیاری)" else "GitHub Repo Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (projName.isNotBlank()) {
                                viewModel.addProject(
                                    title = projName,
                                    goals = "Agile Project Kanban Board",
                                    githubLink = projRepo
                                )
                                projName = ""
                                projRepo = ""
                                showAddProject = false
                            }
                        },
                        modifier = Modifier.testTag("save_project_btn")
                    ) {
                        Text(trans.save)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddProject = false }) {
                        Text(trans.cancel)
                    }
                }
            )
        }
    }
}

// ----------------------------------------------------
// 8. PRODUCTIVITY MULTI-TOOL SCREEN (Pomodoro, Habits, Water, Mood, Journal)
// ----------------------------------------------------
@Composable
fun ProductivityScreen(viewModel: AppViewModel, trans: Trans) {
    var activeSubTool by remember { mutableStateOf("Pomodoro") } // Pomodoro, Logs

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "جعبه ابزار بهره‌وری" else "Productivity Suite",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "تایمر پومودورو، دفترچه عادات، خواب و آب" else "Pomodoro focal, habit logger, sleep tracker, water intake",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }

        // Toggles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { activeSubTool = "Pomodoro" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTool == "Pomodoro") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeSubTool == "Pomodoro") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Pomodoro Timer")
            }
            Button(
                onClick = { activeSubTool = "Logs" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTool == "Logs") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (activeSubTool == "Logs") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Check-ins & Water")
            }
        }

        if (activeSubTool == "Pomodoro") {
            // Pomodoro interactive timer
            var isTimerRunning by remember { mutableStateOf(false) }
            var remainingSeconds by remember { mutableStateOf(1500) } // 25 minutes default

            LaunchedEffect(isTimerRunning, remainingSeconds) {
                if (isTimerRunning && remainingSeconds > 0) {
                    kotlinx.coroutines.delay(1000)
                    remainingSeconds -= 1
                } else if (remainingSeconds == 0) {
                    isTimerRunning = false
                    viewModel.gainXp(15, "general")
                    remainingSeconds = 1500 // Reset
                }
            }

            val formatMin = String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FOCUS", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text(formatMin, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { isTimerRunning = !isTimerRunning },
                        modifier = Modifier.testTag("pomo_start_btn")
                    ) {
                        Text(if (isTimerRunning) "Pause" else "Start Study")
                    }
                    OutlinedButton(
                        onClick = {
                            isTimerRunning = false
                            remainingSeconds = 1500
                        },
                        modifier = Modifier.testTag("pomo_reset_btn")
                    ) {
                        Text("Reset")
                    }
                }
            }
        } else {
            // Habits checkin logs and incremental Water glass counter
            var waterCountMl by remember { mutableStateOf(0) }
            var sleepVal by remember { mutableStateOf(7f) }
            var journalText by remember { mutableStateOf("") }
            var selectMood by remember { mutableStateOf(3) }

            val context = LocalContext.current

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Water Tracker card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Water Hydration", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$waterCountMl / 2500 ml", fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { waterCountMl = (waterCountMl + 250).coerceAtMost(5000) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text("+🥛", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { waterCountMl = (waterCountMl - 250).coerceAtLeast(0) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text("-", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Sleep and Mood slider card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Sleep and Mood Tracker", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sleep Hours", fontSize = 12.sp)
                                Text(String.format("%.1f hrs", sleepVal), fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = sleepVal,
                                onValueChange = { sleepVal = it },
                                valueRange = 4f..12f,
                                steps = 16
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Day Mood Index", fontSize = 12.sp)
                                Text("⭐".repeat(selectMood), fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..5).forEach { star ->
                                    IconButton(onClick = { selectMood = star }) {
                                        Icon(
                                            Icons.Default.Star, 
                                            contentDescription = null, 
                                            tint = if (star <= selectMood) Color(0xFFF59E0B) else Color.Gray.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Daily Journal input
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Quick Daily Journal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            OutlinedTextField(
                                value = journalText,
                                onValueChange = { journalText = it },
                                placeholder = { Text("What did you accomplish today?", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth().height(80.dp),
                                maxLines = 4
                            )
                        }
                    }
                }

                // Save All Button
                item {
                    Button(
                        onClick = {
                            viewModel.saveProductivityLog(
                                journal = journalText,
                                mood = selectMood,
                                sleepHours = sleepVal,
                                habitsJson = "{}",
                                waterMl = waterCountMl
                            )
                            Toast.makeText(context, "Productivity Log Saved! XP gained.", Toast.LENGTH_SHORT).show()
                            journalText = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_prod_log_btn")
                    ) {
                        Text("Log Complete Day")
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 9. HEALTH & PHYSICAL GYM LOG SCREEN
// ----------------------------------------------------
@Composable
fun HealthScreen(viewModel: AppViewModel, trans: Trans) {
    val logs by viewModel.allGymLogs.collectAsStateWithLifecycle()

    var showLogForm by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf("") }
    var workoutTypeInput by remember { mutableStateOf("Muscle building") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "بدن‌سازی و تناسب اندام" else "Fitness & Health OS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "رهگیری فیزیکی وزن و برنامه‌های ورزشی" else "Track workouts, active muscular progression, & physical weights",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showLogForm = !showLogForm },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("toggle_gym_form")
            ) {
                Icon(if (showLogForm) Icons.Default.Close else Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        if (showLogForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Physical Audit Log", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Body weight (kg)") },
                        modifier = Modifier.fillMaxWidth().testTag("gym_weight_input")
                    )
                    OutlinedTextField(
                        value = workoutTypeInput,
                        onValueChange = { workoutTypeInput = it },
                        label = { Text("Workout Theme (e.g. Muscle, Cardio)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val w = weightInput.toFloatOrNull()
                            if (w != null) {
                                viewModel.logGymWeight(w)
                                showLogForm = false
                                weightInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_gym_btn")
                    ) {
                        Text(trans.save)
                    }
                }
            }
        }

        // Listings
        Text(if (trans == LocFa) "تاریخچه لاگ‌های بدنی" else "Workout History Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (logs.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.SportsGymnastics, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (trans == LocFa) "اطلاعات فیزیکی ثبت نشده است" else "No physical audit weights logged", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Weight Audit: ${log.weight} kg", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Date: ${log.date} • ${log.workoutType}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteGymLog(log) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 10. INTERACTIVE LEITNER FLASHCARDS SCREEN
// ----------------------------------------------------
@Composable
fun LearningScreen(viewModel: AppViewModel, trans: Trans) {
    val cards by viewModel.allCards.collectAsStateWithLifecycle()

    var showAddCard by remember { mutableStateOf(false) }
    var cardFront by remember { mutableStateOf("") }
    var cardBack by remember { mutableStateOf("") }
    var cardCat by remember { mutableStateOf("German") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.setSelectedTab("dashboard") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = if (trans == LocFa) "فلش‌کارت‌های لایتنر" else "Leitner Deck OS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trans == LocFa) "سیستم لایتنر هوشمند یادگیری آلمانی" else "Spaced repetition dynamic learning deck",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { showAddCard = !showAddCard },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).testTag("toggle_card_form")
            ) {
                Icon(if (showAddCard) Icons.Default.Close else Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        if (showAddCard) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Leitner Flashcard", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    OutlinedTextField(
                        value = cardFront,
                        onValueChange = { cardFront = it },
                        label = { Text("Front Side (Question / Word)") },
                        modifier = Modifier.fillMaxWidth().testTag("card_front_input")
                    )
                    OutlinedTextField(
                        value = cardBack,
                        onValueChange = { cardBack = it },
                        label = { Text("Back Side (Answer / Meaning)") },
                        modifier = Modifier.fillMaxWidth().testTag("card_back_input")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("German", "Programming", "Cyber Security").forEach { cat ->
                            FilterChip(
                                selected = cardCat == cat,
                                onClick = { cardCat = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (cardFront.isNotBlank() && cardBack.isNotBlank()) {
                                viewModel.addCard(cardFront, cardBack, cardCat)
                                cardFront = ""
                                cardBack = ""
                                showAddCard = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_card_btn")
                    ) {
                        Text(trans.save)
                    }
                }
            }
        }

        // Active card study arena
        val reviewCards = cards // Simple list
        if (reviewCards.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.DynamicFeed, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (trans == LocFa) "فلش‌کارتی یافت نشد" else "Your study deck is empty!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            var activeIndex by remember { mutableStateOf(0) }
            val indexToUse = activeIndex.coerceAtMost(reviewCards.size - 1)
            val card = reviewCards[indexToUse]

            var isFlipped by remember(indexToUse) { mutableStateOf(false) }

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive flippable card UI
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { isFlipped = !isFlipped }
                        .testTag("leitner_active_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isFlipped) "ANSWER (REVERSE)" else "QUESTION (OBVERSE)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isFlipped) card.back else card.front,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Leitner Box Level ${card.box}/5 • Tap to flip",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Answer correct/incorrect controls
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            viewModel.reviewCard(card, true)
                            if (activeIndex < reviewCards.size - 1) activeIndex += 1 else activeIndex = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.testTag("card_correct_btn")
                    ) {
                        Text("Know (Box Up 👍)")
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.reviewCard(card, false)
                            if (activeIndex < reviewCards.size - 1) activeIndex += 1 else activeIndex = 0
                        },
                        border = BorderStroke(1.dp, Color.Red),
                        modifier = Modifier.testTag("card_wrong_btn")
                    ) {
                        Text("Forgot (Reset 👎)", color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun SkillNodeRow(nodeTitle: String, sub: String, isUnlocked: Boolean, xpValue: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nodeTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = sub,
                fontSize = 11.sp,
                color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isUnlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = xpValue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (isUnlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isUnlocked) Color(0xFF10B981) else Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun KanbanColPill(title: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
