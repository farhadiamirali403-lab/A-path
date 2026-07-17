package com.example.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(db)

    // App Preferences / Settings
    private val prefs = application.getSharedPreferences("apath_prefs", Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(
        AppLanguage.valueOf(prefs.getString("lang", AppLanguage.FA.name) ?: AppLanguage.FA.name)
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(
        prefs.getBoolean("dark_theme", true) // Default to dark theme for modern premium tech look
    )
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Screen/Tab state
    private val _selectedTab = MutableStateFlow("dashboard")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    // Calendar Selected Date
    private val _selectedCalendarDate = MutableStateFlow(getCurrentDateString())
    val selectedCalendarDate: StateFlow<String> = _selectedCalendarDate.asStateFlow()

    // DB flows
    val allTasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val languageProgress: StateFlow<LanguageProgressEntity> = repository.getLanguageProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LanguageProgressEntity())

    val allSkills: StateFlow<List<SkillEntity>> = repository.getAllSkills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProjects: StateFlow<List<ProjectEntity>> = repository.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGymLogs: StateFlow<List<GymLogEntity>> = repository.getAllGymLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Personal Life OS Modular Flows
    val allGoals: StateFlow<List<GoalEntity>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<NoteEntity>> = repository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredNotes: StateFlow<List<NoteEntity>> = combine(allNotes, _searchQuery) { notes, query ->
        if (query.isBlank()) notes
        else notes.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.content.contains(query, ignoreCase = true) ||
            it.tags.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFinances: StateFlow<List<FinanceEntity>> = repository.getAllFinances()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProductivityLogs: StateFlow<List<ProductivityLogEntity>> = repository.getAllProductivityLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCards: StateFlow<List<LearningCardEntity>> = repository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rpgStatus: StateFlow<RpgStatusEntity> = repository.getRpgStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RpgStatusEntity())

    // Active Timer State for Language Learning
    private var timerJob: Job? = null
    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _activeTimerType = MutableStateFlow("") // "german_speaking", "english_study"
    val activeTimerType: StateFlow<String> = _activeTimerType.asStateFlow()

    // Motivational quotes
    private val quotesFa = listOf(
        "هر قدم کوچک شما، جاده‌ای به سوی فردای روشن‌تر در آلمان است.",
        "تسلط بر زبان جدید یعنی باز کردن دریچه‌ای تازه به دنیا.",
        "کدنویسی مثل هنر است، با هر خط کد دنیایی نو بسازید.",
        "امروز کارهایی را انجام می‌دهم که دیگران انجام نمی‌دهند تا فردا کارهایی را بتوانم انجام دهم که دیگران نمی‌توانند.",
        "نظم و استمرار، پل میان رویاها و موفقیت است.",
        "با هر تمرین در باشگاه، قوی‌تر از دیروز خودت می‌شوی."
    )
    private val quotesEn = listOf(
        "Every small step builds your runway to Germany.",
        "Learning a new language is opening a window to a new world.",
        "Coding is like art; you build a new universe with each line of code.",
        "Do today what others won't, so you can do tomorrow what others can't.",
        "Discipline is the bridge between goals and accomplishment.",
        "With each gym session, you build a version of yourself that is stronger."
    )

    private val _motivationQuote = MutableStateFlow("")
    val motivationQuote: StateFlow<String> = _motivationQuote.asStateFlow()

    init {
        updateMotivationQuote()
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        prefs.edit().putString("lang", lang.name).apply()
        updateMotivationQuote()
    }

    fun setDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
        prefs.edit().putBoolean("dark_theme", isDark).apply()
    }

    fun setSelectedTab(tab: String) {
        _selectedTab.value = tab
    }

    fun setSelectedCalendarDate(date: String) {
        _selectedCalendarDate.value = date
    }

    fun updateMotivationQuote() {
        val quotes = if (_language.value == AppLanguage.FA) quotesFa else quotesEn
        _motivationQuote.value = quotes[Random().nextInt(quotes.size)]
    }

    // Helper to get current Date
    fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    // Task Actions
    fun addTask(title: String, priority: String, frequency: String, reminderTime: String? = null) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(
                    title = title,
                    priority = priority,
                    frequency = frequency,
                    date = _selectedCalendarDate.value,
                    reminderTime = reminderTime
                )
            )
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val isCompleted = !task.isCompleted
            repository.updateTask(task.copy(isCompleted = isCompleted))
            if (isCompleted) {
                val isGerman = task.title.contains("german", ignoreCase = true) || task.title.contains("آلمانی", ignoreCase = true)
                val isProg = task.title.contains("code", ignoreCase = true) || task.title.contains("برنامه‌نویسی", ignoreCase = true) || task.title.contains("program", ignoreCase = true)
                gainXp(15, if (isGerman) "german" else if (isProg) "programming" else "general")
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Language Actions
    fun updateGermanLevel(level: String) {
        viewModelScope.launch {
            val current = languageProgress.value
            repository.updateLanguageProgress(current.copy(germanLevel = level))
        }
    }

    fun adjustGermanVocab(amount: Int) {
        viewModelScope.launch {
            val current = languageProgress.value
            val nextVal = (current.germanVocabCount + amount).coerceAtLeast(0)
            repository.updateLanguageProgress(current.copy(germanVocabCount = nextVal))
        }
    }

    fun adjustGermanListening(hours: Float) {
        viewModelScope.launch {
            val current = languageProgress.value
            val nextVal = (current.germanListeningHours + hours).coerceAtLeast(0f)
            repository.updateLanguageProgress(current.copy(germanListeningHours = nextVal))
        }
    }

    fun toggleGrammarTopic(topicId: String) {
        viewModelScope.launch {
            val current = languageProgress.value
            val activeList = current.grammarChecklistJson.split(",").filter { it.isNotEmpty() }.toMutableList()
            if (activeList.contains(topicId)) {
                activeList.remove(topicId)
            } else {
                activeList.add(topicId)
            }
            repository.updateLanguageProgress(current.copy(grammarChecklistJson = activeList.joinToString(",")))
        }
    }

    fun adjustEnglishVocab(amount: Int) {
        viewModelScope.launch {
            val current = languageProgress.value
            val nextVal = (current.englishVocabCount + amount).coerceAtLeast(0)
            repository.updateLanguageProgress(current.copy(englishVocabCount = nextVal))
        }
    }

    fun adjustEnglishStudy(minutes: Int) {
        viewModelScope.launch {
            val current = languageProgress.value
            val nextVal = (current.englishStudyMinutes + minutes).coerceAtLeast(0)
            repository.updateLanguageProgress(current.copy(englishStudyMinutes = nextVal))
        }
    }

    // Timer implementation
    fun startLanguageTimer(type: String) {
        if (_isTimerRunning.value) return
        _activeTimerType.value = type
        _isTimerRunning.value = true
        _timerSeconds.value = 0

        timerJob = viewModelScope.launch {
            while (_isTimerRunning.value) {
                delay(1000)
                _timerSeconds.value += 1
            }
        }
    }

    fun stopAndSaveLanguageTimer() {
        val secondsElapsed = _timerSeconds.value
        val type = _activeTimerType.value
        _isTimerRunning.value = false
        timerJob?.cancel()

        if (secondsElapsed > 0) {
            val minutesElapsed = (secondsElapsed / 60).coerceAtLeast(1)
            viewModelScope.launch {
                val current = languageProgress.value
                if (type == "german_speaking") {
                    repository.updateLanguageProgress(
                        current.copy(germanSpeakingMinutes = current.germanSpeakingMinutes + minutesElapsed)
                    )
                } else if (type == "english_study") {
                    repository.updateLanguageProgress(
                        current.copy(englishStudyMinutes = current.englishStudyMinutes + minutesElapsed)
                    )
                }
            }
        }
        _timerSeconds.value = 0
        _activeTimerType.value = ""
    }

    fun cancelLanguageTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
        _timerSeconds.value = 0
        _activeTimerType.value = ""
    }

    // Programming / Tech Skills
    fun updateSkillProgress(skill: SkillEntity, newProgress: Float) {
        viewModelScope.launch {
            val status = when {
                newProgress >= 0.9f -> "Mastered"
                newProgress > 0.05f -> "Learning"
                else -> "Not Started"
            }
            repository.updateSkill(skill.copy(progress = newProgress, status = status))
        }
    }

    fun updateSkillNotes(skill: SkillEntity, notes: String) {
        viewModelScope.launch {
            repository.updateSkill(skill.copy(notes = notes))
        }
    }

    fun addCustomSkill(skillName: String, category: String) {
        viewModelScope.launch {
            repository.insertSkill(
                SkillEntity(
                    skillName = skillName,
                    progress = 0f,
                    status = "Not Started",
                    category = category
                )
            )
        }
    }

    fun deleteSkill(skill: SkillEntity) {
        viewModelScope.launch {
            repository.deleteSkill(skill)
        }
    }

    // Startup Projects
    fun addProject(title: String, goals: String, githubLink: String = "", notes: String = "") {
        viewModelScope.launch {
            repository.insertProject(
                ProjectEntity(
                    title = title,
                    goals = goals,
                    githubLink = githubLink,
                    notes = notes,
                    progressPercentage = 0
                )
            )
        }
    }

    fun updateProjectProgress(project: ProjectEntity, percentage: Int) {
        viewModelScope.launch {
            repository.updateProject(project.copy(progressPercentage = percentage))
        }
    }

    fun updateProjectDetails(project: ProjectEntity, title: String, goals: String, notes: String, githubLink: String) {
        viewModelScope.launch {
            repository.updateProject(project.copy(title = title, goals = goals, notes = notes, githubLink = githubLink))
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    // Gym Log Actions
    fun logGymWeight(weight: Float) {
        viewModelScope.launch {
            val date = getCurrentDateString()
            val existing = repository.getGymLogByDate(date)
            if (existing != null) {
                repository.updateGymLog(existing.copy(weight = weight))
            } else {
                repository.insertGymLog(
                    GymLogEntity(
                        date = date,
                        weight = weight,
                        workoutType = "Muscle building"
                    )
                )
            }
        }
    }

    fun logGymWorkout(workoutType: String, exercisesJson: String) {
        viewModelScope.launch {
            val date = getCurrentDateString()
            val existing = repository.getGymLogByDate(date)
            if (existing != null) {
                repository.updateGymLog(existing.copy(workoutType = workoutType, exercisesJson = exercisesJson))
            } else {
                repository.insertGymLog(
                    GymLogEntity(
                        date = date,
                        weight = 70f, // default baseline
                        workoutType = workoutType,
                        exercisesJson = exercisesJson
                    )
                )
            }
        }
    }

    fun updateMuscleGainGoal(goal: Float) {
        viewModelScope.launch {
            val date = getCurrentDateString()
            val existing = repository.getGymLogByDate(date)
            if (existing != null) {
                repository.updateGymLog(existing.copy(muscleGainGoal = goal))
            } else {
                repository.insertGymLog(
                    GymLogEntity(
                        date = date,
                        muscleGainGoal = goal
                    )
                )
            }
        }
    }

    fun deleteGymLog(log: GymLogEntity) {
        viewModelScope.launch {
            repository.deleteGymLog(log)
        }
    }

    // RPG Gamification Logic
    fun gainXp(amount: Int, category: String = "general") {
        viewModelScope.launch {
            val status = rpgStatus.value
            val currentXp = status.xp + amount
            var newGermanXp = status.germanXp
            var newProgXp = status.programmingXp
            var newFitXp = status.fitnessXp
            
            when (category) {
                "german" -> newGermanXp += amount
                "programming" -> newProgXp += amount
                "fitness" -> newFitXp += amount
            }
            
            val newLevel = (currentXp / 100) + 1
            repository.updateRpgStatus(
                status.copy(
                    xp = currentXp,
                    level = newLevel,
                    germanXp = newGermanXp,
                    programmingXp = newProgXp,
                    fitnessXp = newFitXp
                )
            )
        }
    }

    fun incrementStreak() {
        viewModelScope.launch {
            val status = rpgStatus.value
            repository.updateRpgStatus(status.copy(streak = status.streak + 1))
        }
    }

    // Smart Goals Management
    fun addGoal(title: String, category: String, timeframe: String, targetDate: String, progress: Int = 0, notes: String = "", parentId: Int? = null) {
        viewModelScope.launch {
            repository.insertGoal(
                GoalEntity(
                    title = title,
                    category = category,
                    timeframe = timeframe,
                    targetDate = targetDate,
                    progressPercentage = progress,
                    notes = notes,
                    parentId = parentId
                )
            )
            gainXp(20, when (category) {
                "Learning" -> "german"
                "Career" -> "programming"
                "Fitness" -> "fitness"
                else -> "general"
            })
        }
    }

    fun updateGoalProgress(goal: GoalEntity, newProgress: Int) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(progressPercentage = newProgress))
            if (newProgress >= 100 && goal.progressPercentage < 100) {
                gainXp(50, when (goal.category) {
                    "Learning" -> "german"
                    "Career" -> "programming"
                    "Fitness" -> "fitness"
                    else -> "general"
                })
            }
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // KMS Notion-like Notes Management
    fun addNote(title: String, content: String, tags: String = "", category: String = "General", snippet: String = "", isBookSummary: Boolean = false) {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    tags = tags,
                    category = category,
                    snippet = snippet,
                    isBookSummary = isBookSummary,
                    dateCreated = getCurrentDateString()
                )
            )
            gainXp(15, if (category == "Programming" || category == "Cyber Security") "programming" else "general")
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Finance & Income Tracker
    fun addFinance(type: String, category: String, amount: Double, notes: String = "") {
        viewModelScope.launch {
            repository.insertFinance(
                FinanceEntity(
                    type = type,
                    category = category,
                    amount = amount,
                    date = getCurrentDateString(),
                    notes = notes
                )
            )
            gainXp(10, "general")
        }
    }

    fun deleteFinance(finance: FinanceEntity) {
        viewModelScope.launch {
            repository.deleteFinance(finance)
        }
    }

    // Productivity Logs Tracker (Pomodoro logs, Habit checkins, sleep, water, journal)
    fun saveProductivityLog(journal: String, mood: Int, sleepHours: Float, habitsJson: String, waterMl: Int) {
        viewModelScope.launch {
            val date = getCurrentDateString()
            val existing = repository.getProductivityLogByDate(date)
            val log = ProductivityLogEntity(
                id = existing?.id ?: 0,
                date = date,
                journal = journal,
                mood = mood,
                sleepHours = sleepHours,
                habitsJson = habitsJson,
                waterMl = waterMl
            )
            repository.insertProductivityLog(log)
            gainXp(20, "general")
        }
    }

    // Spaced Repetition Learning Deck Manager
    fun addCard(front: String, back: String, category: String = "German") {
        viewModelScope.launch {
            repository.insertCard(
                LearningCardEntity(
                    front = front,
                    back = back,
                    category = category,
                    box = 1,
                    nextReviewDate = getCurrentDateString()
                )
            )
            gainXp(10, if (category == "German") "german" else "programming")
        }
    }

    fun reviewCard(card: LearningCardEntity, correct: Boolean) {
        viewModelScope.launch {
            // Leitner box scheduling: if correct, move to next box (up to 5); if wrong, reset to box 1
            val nextBox = if (correct) (card.box + 1).coerceAtMost(5) else 1
            val calendar = Calendar.getInstance()
            // Add days based on box: Box 1 = 1 day, Box 2 = 2 days, Box 3 = 4 days, Box 4 = 7 days, Box 5 = 14 days
            val daysToAdd = when (nextBox) {
                1 -> 1
                2 -> 2
                3 -> 4
                4 -> 7
                else -> 14
            }
            calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val nextReview = sdf.format(calendar.time)

            repository.updateCard(
                card.copy(
                    box = nextBox,
                    nextReviewDate = nextReview
                )
            )
            gainXp(if (correct) 5 else 2, if (card.category == "German") "german" else "programming")
        }
    }

    fun deleteCard(card: LearningCardEntity) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }

    // AI Personal Coach REST API Integrations (Gemini API)
    private val _aiResponse = MutableStateFlow("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    fun askCoach(prompt: String) {
        if (prompt.isBlank()) return
        _isAiLoading.value = true
        _aiResponse.value = ""
        
        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    // Informative offline demo fallback
                    _aiResponse.value = "AI Coach running in Offline Sandbox Mode. Set your actual GEMINI_API_KEY in the Secrets panel for full live analysis.\n\n" +
                            "💡 ADVICE FOR YOUR PORTFOLIO:\n" +
                            "• German learning streak is excellent! Transition your grammar from active learning to spaced-repetition card decks.\n" +
                            "• For programming, HTML/CSS are mastered. Accelerate your database integration phase and start building real-world projects.\n" +
                            "• Increase water consumption slightly on high-intensity gym training days to keep hydration levels optimized."
                    _isAiLoading.value = false
                    return@launch
                }
                
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                
                val jsonRequest = """
                    {
                      "contents": [{
                        "parts": [{"text": ${JSONObject.quote(prompt)}]
                      }]
                    }
                """.trimIndent()
                
                val body = jsonRequest.toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()
                
                withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            _aiResponse.value = "Error calling AI Assistant API (Code ${response.code})."
                        } else {
                            val resBody = response.body?.string()
                            if (resBody != null) {
                                val obj = JSONObject(resBody)
                                val candidates = obj.getJSONArray("candidates")
                                if (candidates.length() > 0) {
                                    val candidate = candidates.getJSONObject(0)
                                    val content = candidate.getJSONObject("content")
                                    val parts = content.getJSONArray("parts")
                                    if (parts.length() > 0) {
                                        _aiResponse.value = parts.getJSONObject(0).getString("text")
                                    } else {
                                        _aiResponse.value = "No text content returned from Coach."
                                    }
                                } else {
                                    _aiResponse.value = "No candidates found from AI response."
                                }
                            } else {
                                _aiResponse.value = "Empty response from AI Coach service."
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                _aiResponse.value = "Connection error: ${e.localizedMessage ?: "Unknown connection failure"}. Check your internet access and try again."
            } finally {
                _isAiLoading.value = false
            }
        }
    }
}
