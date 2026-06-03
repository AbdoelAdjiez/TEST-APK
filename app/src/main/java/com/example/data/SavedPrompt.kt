package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_prompts")
data class SavedPrompt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val style: String,
    val prompt: String,
    val negativePrompt: String,
    val aspectRatio: String,
    val motionEffect: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface SavedPromptDao {
    @Query("SELECT * FROM saved_prompts ORDER BY timestamp DESC")
    fun getAllSavedPrompts(): Flow<List<SavedPrompt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: SavedPrompt): Long

    @Query("DELETE FROM saved_prompts WHERE id = :id")
    suspend fun deletePromptById(id: Int)

    @Query("SELECT EXISTS(SELECT * FROM saved_prompts WHERE prompt = :prompt)")
    suspend fun isPromptSaved(prompt: String): Boolean
}

@Database(entities = [SavedPrompt::class], version = 1, exportSchema = false)
abstract class PromptDatabase : RoomDatabase() {
    abstract fun savedPromptDao(): SavedPromptDao

    companion object {
        @Volatile
        private var INSTANCE: PromptDatabase? = null

        fun getDatabase(context: android.content.Context): PromptDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    PromptDatabase::class.java,
                    "prompt_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class PromptRepository(private val dao: SavedPromptDao) {
    val allSavedPrompts: Flow<List<SavedPrompt>> = dao.getAllSavedPrompts()

    suspend fun savePrompt(prompt: SavedPrompt): Long {
        return dao.insertPrompt(prompt)
    }

    suspend fun deleteById(id: Int) {
        dao.deletePromptById(id)
    }

    suspend fun isSaved(text: String): Boolean {
        return dao.isPromptSaved(text)
    }
}
