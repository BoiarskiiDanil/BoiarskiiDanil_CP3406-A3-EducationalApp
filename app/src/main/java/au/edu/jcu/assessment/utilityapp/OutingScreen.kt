package au.edu.jcu.assessment.utilityapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun OutingScreen(
    includeSouvenir: Boolean,
    originalPlan: BudgetAssessment?,
    currentPlan: BudgetAssessment,
    onSouvenirChange: (Boolean) -> Unit,
    onRevealIncrease: () -> Unit,
    onRestart: () -> Unit,
    showHints: Boolean = true,
    saveState: RoundSaveState = RoundSaveState.Ready,
    onFinishRound: () -> Unit = {},
) {
    val transport = SchoolOuting.TRANSPORT +
            if (originalPlan == null) 0 else SchoolOuting.TRANSPORT_INCREASE

    val canEdit = saveState != RoundSaveState.Saving &&
            saveState != RoundSaveState.Saved

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Budget Quest", style = MaterialTheme.typography.headlineMedium)
        Text("School outing", style = MaterialTheme.typography.titleLarge)
        Text("You have S\$${SchoolOuting.BUDGET}. Try to keep S\$${SchoolOuting.RESERVE} in reserve.")

        if (originalPlan == null) {
            Text("Decide whether to buy a souvenir, then see what changes.")
        } else {
            Text(
                "Transport now costs S\$${SchoolOuting.TRANSPORT_INCREASE} more. " +
                        "Can you still keep your reserve?"
            )

            if (showHints) {
                Text("Hint: Subtract the reserve from your budget to find how much you can spend.")
            }
        }

        Text("Transport: S\$$transport")
        Text("Lunch: S\$${SchoolOuting.LUNCH}")
        Text("Admission: S\$${SchoolOuting.ADMISSION}")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = includeSouvenir,
                    enabled = canEdit,
                    role = Role.Checkbox,
                    onValueChange = onSouvenirChange,
                )
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Checkbox(
                checked = includeSouvenir,
                onCheckedChange = null,
                enabled = canEdit,
            )
            Text("Include souvenir (S\$${SchoolOuting.SOUVENIR})")
        }

        if (originalPlan == null) {
            PlanSummary("Current plan", currentPlan)
            Button(onClick = onRevealIncrease) {
                Text("See what changes")
            }
        } else {
            PlanSummary("Original plan", originalPlan)
            PlanSummary("Revised plan", currentPlan)

            when (saveState) {
                RoundSaveState.Ready, RoundSaveState.Failed -> {
                    if (saveState == RoundSaveState.Failed) {
                        Text("Could not save your round. Please try again.")
                    }
                    Button(onClick = onFinishRound) {
                        Text("Finish round")
                    }
                }
                RoundSaveState.Saving -> Text("Saving round…")
                RoundSaveState.Saved -> Text("Round saved. See your result in Progress.")
            }

            OutlinedButton(
                onClick = onRestart,
                enabled = saveState != RoundSaveState.Saving,
            ) {
                Text("Start over")
            }
        }
    }
}

@Composable
private fun PlanSummary(title: String, plan: BudgetAssessment) {
    val feedback = when {
        !plan.canAfford ->
            "This plan is S\$${-plan.moneyLeft} over your budget."
        !plan.meetsReserve ->
            "You can pay for this plan, but you are S\$${SchoolOuting.RESERVE - plan.moneyLeft} short of your reserve goal."
        else ->
            "You can pay for this plan and keep your reserve."
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("Total spending: S\$${plan.spending}")
            Text("Money left: S\$${plan.moneyLeft}")
            Text(feedback)
        }
    }
}