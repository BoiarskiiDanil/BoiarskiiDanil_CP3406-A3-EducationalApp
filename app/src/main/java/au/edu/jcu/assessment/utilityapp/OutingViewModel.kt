package au.edu.jcu.assessment.utilityapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal enum class RoundSaveState { Ready, Saving, Saved, Failed }

internal class OutingViewModel(
    private val repository: AttemptRepository,
) : ViewModel() {
    var includeSouvenir by mutableStateOf(false)
        private set

    var originalPlan by mutableStateOf<BudgetAssessment?>(null)
        private set

    var saveState by mutableStateOf(RoundSaveState.Ready)
        private set

    private var attemptId = UUID.randomUUID().toString()

    val currentPlan: BudgetAssessment
        get() = SchoolOuting.assess(
            includeSouvenir = includeSouvenir,
            transportIncreased = originalPlan != null,
        )

    fun setSouvenirIncluded(included: Boolean) {
        if (saveState == RoundSaveState.Saving || saveState == RoundSaveState.Saved) return
        includeSouvenir = included
    }

    fun revealTransportIncrease() {
        if (originalPlan == null) originalPlan = currentPlan
    }

    fun finishRound() {
        val original = originalPlan ?: return
        if (saveState == RoundSaveState.Saving || saveState == RoundSaveState.Saved) return

        val revised = currentPlan
        val attempt = OutingAttempt(
            id = attemptId,
            completedAtMillis = System.currentTimeMillis(),
            originalMoneyLeft = original.moneyLeft,
            revisedMoneyLeft = revised.moneyLeft,
            metReserve = revised.meetsReserve,
        )

        saveState = RoundSaveState.Saving
        viewModelScope.launch {
            try {
                repository.save(attempt)
                saveState = RoundSaveState.Saved
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                saveState = RoundSaveState.Failed
            }
        }
    }

    fun restart() {
        if (saveState == RoundSaveState.Saving) return
        attemptId = UUID.randomUUID().toString()
        includeSouvenir = false
        originalPlan = null
        saveState = RoundSaveState.Ready
    }
}