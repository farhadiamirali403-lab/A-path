package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        LanguageProgressEntity::class,
        SkillEntity::class,
        ProjectEntity::class,
        GymLogEntity::class,
        GoalEntity::class,
        NoteEntity::class,
        FinanceEntity::class,
        ProductivityLogEntity::class,
        LearningCardEntity::class,
        RpgStatusEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun languageProgressDao(): LanguageProgressDao
    abstract fun skillDao(): SkillDao
    abstract fun projectDao(): ProjectDao
    abstract fun gymLogDao(): GymLogDao
    abstract fun goalDao(): GoalDao
    abstract fun noteDao(): NoteDao
    abstract fun financeDao(): FinanceDao
    abstract fun productivityLogDao(): ProductivityLogDao
    abstract fun learningCardDao(): LearningCardDao
    abstract fun rpgStatusDao(): RpgStatusDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "apath_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
