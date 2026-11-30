package au.edu.jcu.assessment.utilityapp

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "outing_attempts")
internal data class OutingAttempt(
    @PrimaryKey val id: String,
    val completedAtMillis: Long,
    val originalMoneyLeft: Int,
    val revisedMoneyLeft: Int,
    val metReserve: Boolean,
)

@Dao
internal interface OutingAttemptDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(attempt: OutingAttempt)

    @Query("SELECT * FROM outing_attempts ORDER BY completedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<OutingAttempt>>
}

internal class AttemptRepository(private val dao: OutingAttemptDao) {
    val attempts = dao.observeAll()

    suspend fun save(attempt: OutingAttempt) = dao.insert(attempt)
}

@Database(entities = [OutingAttempt::class], version = 1, exportSchema = false)
internal abstract class BudgetQuestDatabase : RoomDatabase() {
    abstract fun outingAttemptDao(): OutingAttemptDao

    companion object {
        private var instance: BudgetQuestDatabase? = null

        @Synchronized
        fun getInstance(context: Context): BudgetQuestDatabase =
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                BudgetQuestDatabase::class.java,
                "budget-quest.db",
            ).build().also { instance = it }
    }
}