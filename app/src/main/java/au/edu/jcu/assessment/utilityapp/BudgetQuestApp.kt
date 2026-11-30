package au.edu.jcu.assessment.utilityapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController


private enum class BudgetDestination(val route: String, val title: String) {
    Home("home", "Budget Quest"),
    Practice("practice", "Practice"),
    Settings("settings", "Settings"),
    Progress("progress", "Progress"),

    Travel("travel", "Travel practice"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BudgetQuestApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) {
        AttemptRepository(BudgetQuestDatabase.getInstance(context).outingAttemptDao())
    }
    val outingFactory = remember(repository) {
        viewModelFactory { initializer { OutingViewModel(repository) } }
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = BudgetDestination.entries.firstOrNull {
        it.route == backStackEntry?.destination?.route
    } ?: BudgetDestination.Home

    var showHints by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentDestination.title) },
                navigationIcon = {
                    if (currentDestination != BudgetDestination.Home) {
                        TextButton(onClick = { navController.navigateUp() }) {
                            Text("Back")
                        }
                    }
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = BudgetDestination.Home.route,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            composable(BudgetDestination.Home.route) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Plan an outing",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text("Make a spending plan and see how an unexpected cost affects your reserve.")

                    Button(onClick = { navController.navigate(BudgetDestination.Practice.route) }) {
                        Text("Start practice")
                    }
                    OutlinedButton(onClick = { navController.navigate(BudgetDestination.Travel.route) }) {
                        Text("Travel practice")
                    }
                    OutlinedButton(onClick = { navController.navigate(BudgetDestination.Settings.route) }) {
                        Text("Settings")
                    }
                    OutlinedButton(onClick = { navController.navigate(BudgetDestination.Progress.route) }) {
                        Text("Progress")
                    }
                }
            }

            composable(BudgetDestination.Practice.route) {
                val outing: OutingViewModel = viewModel(factory = outingFactory)
                UtilityScreen(showHints = showHints, outing = outing)
            }

            composable(BudgetDestination.Settings.route) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = showHints,
                            role = Role.Switch,
                            onValueChange = { showHints = it },
                        )
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Show practice hints", modifier = Modifier.weight(1f))
                    Switch(checked = showHints, onCheckedChange = null)
                }
            }

            composable(BudgetDestination.Practice.route) {
                val outing: OutingViewModel = viewModel(factory = outingFactory)
                UtilityScreen(showHints = showHints, outing = outing)
            }

            composable(BudgetDestination.Travel.route) {
                TravelScreen(showHints = showHints)
            }

            composable(BudgetDestination.Progress.route) {
                ProgressScreen(repository)
            }
        }
    }
}