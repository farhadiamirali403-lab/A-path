package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val priority: String = "Medium", // Low, Medium, High
    val isCompleted: Boolean = false,
    val date: String, // YYYY-MM-DD
    val frequency: String = "Daily", // Daily, Weekly, Monthly
    val reminderTime: String? = null
)

@Entity(tableName = "language_progress")
data class LanguageProgressEntity(
    @PrimaryKey val id: Int = 1,
    val germanLevel: String = "A1", // A1, A2, B1, B2
    val germanVocabCount: Int = 0,
    val germanListeningHours: Float = 0f,
    val germanSpeakingMinutes: Int = 0,
    val englishVocabCount: Int = 0,
    val englishStudyMinutes: Int = 0,
    val grammarChecklistJson: String = "" // List of completed grammar topic keys (e.g. "a1_nominativ,a1_akkusativ")
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val skillName: String,
    val progress: Float = 0f, // 0.0 to 1.0
    val status: String = "Not Started", // Not Started, Learning, Mastered
    val category: String = "Programming", // Programming, Networking, Cybersecurity
    val notes: String = ""
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val goals: String = "",
    val progressPercentage: Int = 0,
    val notes: String = "",
    val githubLink: String = ""
)

@Entity(tableName = "gym_logs")
data class GymLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val weight: Float = 0f,
    val workoutType: String = "", // e.g., Muscle building, Workout tracking
    val exercisesJson: String = "", // e.g., JSON list of exercises
    val muscleGainGoal: Float = 0f
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // Migration, Career, Financial, Fitness, Learning
    val timeframe: String, // Long-Term, Yearly, Monthly, Weekly, Daily
    val parentId: Int? = null,
    val targetDate: String = "",
    val progressPercentage: Int = 0,
    val notes: String = ""
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val tags: String = "",
    val category: String = "General",
    val snippet: String = "",
    val isBookSummary: Boolean = false,
    val dateCreated: String = ""
)

@Entity(tableName = "finances")
data class FinanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // Income, Expense
    val category: String, // Freelance, Startup, Saving, Personal, Education, Health
    val amount: Double = 0.0,
    val date: String = "",
    val notes: String = ""
)

@Entity(tableName = "productivity_logs")
data class ProductivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val journal: String = "",
    val mood: Int = 3, // 1-5
    val sleepHours: Float = 8f,
    val habitsJson: String = "", // Map of HabitName to Boolean
    val waterMl: Int = 0
)

@Entity(tableName = "learning_cards")
data class LearningCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val front: String,
    val back: String,
    val category: String = "German", // German, Programming, Cyber Security
    val box: Int = 1, // Leitner system box 1-5
    val nextReviewDate: String = "" // YYYY-MM-DD
)

@Entity(tableName = "rpg_status")
data class RpgStatusEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 1,
    val lastActiveDate: String = "",
    val germanXp: Int = 0,
    val programmingXp: Int = 0,
    val fitnessXp: Int = 0
)
