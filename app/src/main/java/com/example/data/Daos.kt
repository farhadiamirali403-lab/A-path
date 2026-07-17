package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY id DESC")
    fun getTasksByDate(date: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface LanguageProgressDao {
    @Query("SELECT * FROM language_progress WHERE id = 1")
    fun getLanguageProgress(): Flow<LanguageProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(progress: LanguageProgressEntity)
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skills ORDER BY skillName ASC")
    fun getAllSkills(): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity)

    @Update
    suspend fun updateSkill(skill: SkillEntity)

    @Delete
    suspend fun deleteSkill(skill: SkillEntity)

    @Query("DELETE FROM skills WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface GymLogDao {
    @Query("SELECT * FROM gym_logs ORDER BY date DESC")
    fun getAllGymLogs(): Flow<List<GymLogEntity>>

    @Query("SELECT * FROM gym_logs WHERE date = :date LIMIT 1")
    suspend fun getGymLogByDate(date: String): GymLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGymLog(log: GymLogEntity)

    @Update
    suspend fun updateGymLog(log: GymLogEntity)

    @Delete
    suspend fun deleteGymLog(log: GymLogEntity)

    @Query("DELETE FROM gym_logs WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoalById(id: Int)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE :query OR content LIKE :query OR tags LIKE :query")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Int)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finances ORDER BY date DESC")
    fun getAllFinances(): Flow<List<FinanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinance(finance: FinanceEntity)

    @Update
    suspend fun updateFinance(finance: FinanceEntity)

    @Delete
    suspend fun deleteFinance(finance: FinanceEntity)

    @Query("DELETE FROM finances WHERE id = :id")
    suspend fun deleteFinanceById(id: Int)
}

@Dao
interface ProductivityLogDao {
    @Query("SELECT * FROM productivity_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<ProductivityLogEntity>>

    @Query("SELECT * FROM productivity_logs WHERE date = :date LIMIT 1")
    suspend fun getLogByDate(date: String): ProductivityLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ProductivityLogEntity)
}

@Dao
interface LearningCardDao {
    @Query("SELECT * FROM learning_cards ORDER BY id DESC")
    fun getAllCards(): Flow<List<LearningCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: LearningCardEntity)

    @Update
    suspend fun updateCard(card: LearningCardEntity)

    @Delete
    suspend fun deleteCard(card: LearningCardEntity)

    @Query("DELETE FROM learning_cards WHERE id = :id")
    suspend fun deleteCardById(id: Int)
}

@Dao
interface RpgStatusDao {
    @Query("SELECT * FROM rpg_status WHERE id = 1")
    fun getRpgStatus(): Flow<RpgStatusEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(status: RpgStatusEntity)
}
