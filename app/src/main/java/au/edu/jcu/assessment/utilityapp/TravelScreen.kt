package au.edu.jcu.assessment.utilityapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.math.BigDecimal

@Composable
internal fun TravelScreen(
    showHints: Boolean,
    travel: TravelViewModel = viewModel(factory = TravelViewModel.Factory),
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Choose a museum ticket", style = MaterialTheme.typography.headlineMedium)
        Text(
            "You have ${sgd(TravelBudget.budget)}. Meals and transport cost " +
                    "${sgd(TravelBudget.fixedCosts)}. Try to keep " +
                    "${sgd(TravelBudget.reserve)} in reserve.",
        )

        when (val state = travel.state) {
            TravelState.Loading -> Text("Loading the EUR to SGD exchange rate…")

            TravelState.Unavailable -> {
                Text("Could not fetch the rate. Retry or use an example rate.")
                Button(onClick = travel::loadRate) {
                    Text("Retry")
                }
                OutlinedButton(onClick = travel::useExampleRate) {
                    Text("Use example rate")
                }
            }

            is TravelState.Ready -> {
                val rate = state.rate.sgdPerEuro.toPlainString()
                Text("€1 = S\$$rate")

                if (state.rate.publishedDate == null) {
                    Text("Example rate for practice.")
                    OutlinedButton(onClick = travel::loadRate) {
                        Text("Try published rate")
                    }
                } else {
                    Text("Source: Frankfurter · Rate date: ${state.rate.publishedDate}")
                }

                if (showHints) {
                    Text("Hint: Multiply the euro price by the rate to get the cost in Singapore dollars.")
                }

                TravelBudget.ticketOptions.forEach { euros ->
                    OutlinedButton(onClick = { travel.selectTicket(euros) }) {
                        Text(
                            if (travel.selectedEuros == euros) "€$euros ticket (selected)"
                            else "€$euros ticket",
                        )
                    }
                }

                Button(
                    onClick = travel::checkPlan,
                    enabled = travel.selectedEuros != null,
                ) {
                    Text("Check plan")
                }

                travel.result?.let { result ->
                    Text("€${travel.selectedEuros} × $rate = ${sgd(result.ticketSgd)}")
                    Text("Total spending: ${sgd(result.totalSgd)}")
                    Text("Money left: ${sgd(result.moneyLeft)}")
                    Text(
                        when {
                            !result.canAfford -> "This plan exceeds your budget."
                            !result.meetsReserve ->
                                "You can pay for the plan, but it falls short of your reserve."
                            else -> "You can pay for this plan and keep your reserve."
                        },
                    )
                }
            }
        }
    }
}

private fun sgd(amount: BigDecimal): String = "S\$${amount.toPlainString()}"