package au.edu.jcu.assessment.utilityapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Composable
internal fun ProgressScreen(repository: AttemptRepository) {
    val results = remember(repository) {
        repository.attempts
            .map { Result.success(it) }
            .catch { emit(Result.failure(it)) }
    }
    val result by results.collectAsStateWithLifecycle(initialValue = null)
    val attempts = result?.getOrNull()

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            result == null -> Text("Loading progress…")
            attempts == null -> Text("Could not load progress. Reopen this screen to try again.")
            attempts.isEmpty() -> Text("No saved attempts yet.")
            else -> {
                val latest = attempts.first()
                Text(
                    "Rounds completed: ${attempts.size}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text("Reserve goal met: ${attempts.count { it.metReserve }} of ${attempts.size}")
                Text("Latest round · School outing", style = MaterialTheme.typography.titleMedium)
                Text("Original money left: S\$${latest.originalMoneyLeft}")
                Text("Revised money left: S\$${latest.revisedMoneyLeft}")
            }
        }
    }
}