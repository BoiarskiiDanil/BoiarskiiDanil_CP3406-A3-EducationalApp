package au.edu.jcu.assessment.utilityapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

internal class OutingViewModel : ViewModel() {
    var includeSouvenir by mutableStateOf(false)
        private set

    var originalPlan by mutableStateOf<BudgetAssessment?>(null)
        private set

    val currentPlan: BudgetAssessment
        get() = SchoolOuting.assess(
            includeSouvenir = includeSouvenir,
            transportIncreased = originalPlan != null,
        )

    fun setSouvenirIncluded(included: Boolean) {
        includeSouvenir = included
    }

    fun revealTransportIncrease() {
        if (originalPlan == null) {
            originalPlan = currentPlan
        }
    }

    fun restart() {
        includeSouvenir = false
        originalPlan = null
    }
}