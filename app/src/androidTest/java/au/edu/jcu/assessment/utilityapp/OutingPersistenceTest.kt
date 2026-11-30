package au.edu.jcu.assessment.utilityapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OutingPersistenceTest {
    @Test
    fun savedOutingSurvivesDatabaseReopeningWithoutDuplicates() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "outing-test-${UUID.randomUUID()}.db"
        val attempt = OutingAttempt(
            id = "test-round",
            completedAtMillis = 1L,
            originalMoneyLeft = 10,
            revisedMoneyLeft = 11,
            metReserve = true,
        )

        fun openDatabase() =
            Room.databaseBuilder(context, BudgetQuestDatabase::class.java, name).build()

        try {
            val firstDatabase = openDatabase()
            try {
                val repository = AttemptRepository(firstDatabase.outingAttemptDao())
                repository.save(attempt)
                repository.save(attempt)
            } finally {
                firstDatabase.close()
            }

            val reopenedDatabase = openDatabase()
            try {
                val repository = AttemptRepository(reopenedDatabase.outingAttemptDao())
                val saved = withTimeout(10_000) { repository.attempts.first() }
                assertEquals(listOf(attempt), saved)
            } finally {
                reopenedDatabase.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}