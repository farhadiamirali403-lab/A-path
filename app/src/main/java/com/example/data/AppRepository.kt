package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class AppRepository(private val db: AppDatabase) {

    private val taskDao = db.taskDao()
    private val languageProgressDao = db.languageProgressDao()
    private val skillDao = db.skillDao()
    private val projectDao = db.projectDao()
    private val gymLogDao = db.gymLogDao()
    private val goalDao = db.goalDao()
    private val noteDao = db.noteDao()
    private val financeDao = db.financeDao()
    private val productivityLogDao = db.productivityLogDao()
    private val learningCardDao = db.learningCardDao()
    private val rpgStatusDao = db.rpgStatusDao()

    // Tasks API
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()
    fun getTasksByDate(date: String): Flow<List<TaskEntity>> = taskDao.getTasksByDate(date)
    suspend fun insertTask(task: TaskEntity) = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)
    suspend fun deleteTaskById(id: Int) = taskDao.deleteById(id)

    // Language Progress API (automatically insert default on start if empty)
    fun getLanguageProgress(): Flow<LanguageProgressEntity> {
        return languageProgressDao.getLanguageProgress()
            .onStart {
                // Seed if empty, check if row exists
                val current = languageProgressDao.getLanguageProgress().first()
                if (current == null) {
                    languageProgressDao.insertOrUpdate(
                        LanguageProgressEntity(
                            id = 1,
                            germanLevel = "A1",
                            germanVocabCount = 20,
                            germanListeningHours = 0.5f,
                            germanSpeakingMinutes = 15,
                            englishVocabCount = 50,
                            englishStudyMinutes = 30,
                            grammarChecklistJson = ""
                        )
                    )
                }
            }
            .map { it ?: LanguageProgressEntity() }
    }

    suspend fun updateLanguageProgress(progress: LanguageProgressEntity) {
        languageProgressDao.insertOrUpdate(progress)
    }

    // Skills API (automatically seeds standard skills if empty)
    fun getAllSkills(): Flow<List<SkillEntity>> {
        return skillDao.getAllSkills()
            .onStart {
                val list = skillDao.getAllSkills().first()
                if (list.isEmpty()) {
                    val defaultSkills = listOf(
                        SkillEntity(skillName = "HTML", progress = 0.4f, status = "Learning", category = "Programming", notes = "Basic HTML5 and semantic tags."),
                        SkillEntity(skillName = "CSS", progress = 0.3f, status = "Learning", category = "Programming", notes = "Flexbox, Grid, and responsive design."),
                        SkillEntity(skillName = "JavaScript", progress = 0.2f, status = "Learning", category = "Programming", notes = "Variables, DOM, Async, ES6+ features."),
                        SkillEntity(skillName = "PHP", progress = 0.1f, status = "Learning", category = "Programming", notes = "Basic syntax and MVC patterns."),
                        SkillEntity(skillName = "Laravel", progress = 0.0f, status = "Not Started", category = "Programming", notes = "Modern PHP Web Framework."),
                        SkillEntity(skillName = "C#", progress = 0.0f, status = "Not Started", category = "Programming", notes = "OOP, .NET ecosystem, basic console/desktop apps."),
                        SkillEntity(skillName = "Networking", progress = 0.1f, status = "Learning", category = "Networking", notes = "TCP/IP, DNS, Subnetting, routing basics."),
                        SkillEntity(skillName = "Cyber Security", progress = 0.0f, status = "Not Started", category = "Cybersecurity", notes = "Security fundamentals, OWASP top 10, linux basics.")
                    )
                    defaultSkills.forEach { skillDao.insertSkill(it) }
                }
            }
    }

    suspend fun insertSkill(skill: SkillEntity) = skillDao.insertSkill(skill)
    suspend fun updateSkill(skill: SkillEntity) = skillDao.updateSkill(skill)
    suspend fun deleteSkill(skill: SkillEntity) = skillDao.deleteSkill(skill)
    suspend fun deleteSkillById(id: Int) = skillDao.deleteById(id)

    // Projects API
    fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    suspend fun insertProject(project: ProjectEntity) = projectDao.insertProject(project)
    suspend fun updateProject(project: ProjectEntity) = projectDao.updateProject(project)
    suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)
    suspend fun deleteProjectById(id: Int) = projectDao.deleteById(id)

    // Gym Logs API
    fun getAllGymLogs(): Flow<List<GymLogEntity>> = gymLogDao.getAllGymLogs()
    suspend fun getGymLogByDate(date: String): GymLogEntity? = gymLogDao.getGymLogByDate(date)
    suspend fun insertGymLog(log: GymLogEntity) = gymLogDao.insertGymLog(log)
    suspend fun updateGymLog(log: GymLogEntity) = gymLogDao.updateGymLog(log)
    suspend fun deleteGymLog(log: GymLogEntity) = gymLogDao.deleteGymLog(log)
    suspend fun deleteGymLogById(id: Int) = gymLogDao.deleteById(id)

    // New Modular APIs: Goals
    fun getAllGoals(): Flow<List<GoalEntity>> = goalDao.getAllGoals()
    suspend fun insertGoal(goal: GoalEntity) = goalDao.insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = goalDao.updateGoal(goal)
    suspend fun deleteGoal(goal: GoalEntity) = goalDao.deleteGoal(goal)
    suspend fun deleteGoalById(id: Int) = goalDao.deleteGoalById(id)

    // Notes (Knowledge Management System)
    fun getAllNotes(): Flow<List<NoteEntity>> = noteDao.getAllNotes()
    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes("%$query%")
    suspend fun insertNote(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = noteDao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)
    suspend fun deleteNoteById(id: Int) = noteDao.deleteNoteById(id)

    // Finance API
    fun getAllFinances(): Flow<List<FinanceEntity>> = financeDao.getAllFinances()
    suspend fun insertFinance(finance: FinanceEntity) = financeDao.insertFinance(finance)
    suspend fun updateFinance(finance: FinanceEntity) = financeDao.updateFinance(finance)
    suspend fun deleteFinance(finance: FinanceEntity) = financeDao.deleteFinance(finance)
    suspend fun deleteFinanceById(id: Int) = financeDao.deleteFinanceById(id)

    // Productivity Tracker API
    fun getAllProductivityLogs(): Flow<List<ProductivityLogEntity>> = productivityLogDao.getAllLogs()
    suspend fun getProductivityLogByDate(date: String): ProductivityLogEntity? = productivityLogDao.getLogByDate(date)
    suspend fun insertProductivityLog(log: ProductivityLogEntity) = productivityLogDao.insertLog(log)

    // Spaced Repetition Learning API
    fun getAllCards(): Flow<List<LearningCardEntity>> = learningCardDao.getAllCards()
    suspend fun insertCard(card: LearningCardEntity) = learningCardDao.insertCard(card)
    suspend fun updateCard(card: LearningCardEntity) = learningCardDao.updateCard(card)
    suspend fun deleteCard(card: LearningCardEntity) = learningCardDao.deleteCard(card)
    suspend fun deleteCardById(id: Int) = learningCardDao.deleteCardById(id)

    // RPG Status API with seeding
    fun getRpgStatus(): Flow<RpgStatusEntity> {
        return rpgStatusDao.getRpgStatus()
            .onStart {
                val current = rpgStatusDao.getRpgStatus().first()
                if (current == null) {
                    rpgStatusDao.insertOrUpdate(
                        RpgStatusEntity(
                            id = 1,
                            xp = 140,
                            level = 2,
                            streak = 12,
                            lastActiveDate = "2026-07-16",
                            germanXp = 50,
                            programmingXp = 70,
                            fitnessXp = 40
                        )
                    )
                }
            }
            .map { it ?: RpgStatusEntity() }
    }
    suspend fun updateRpgStatus(status: RpgStatusEntity) = rpgStatusDao.insertOrUpdate(status)
}
