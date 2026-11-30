package au.edu.jcu.assessment.utilityapp

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.IOException
import java.math.BigDecimal
import org.junit.Rule
import org.junit.Test

class TravelPracticeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun learnerCanUseAnExampleRateAndRetryForAPublishedRate() {
        val api = object : TravelRateApi {
            private var requests = 0

            override suspend fun latest(): RateResponse {
                if (requests++ == 0) throw IOException("Connection unavailable")
                return RateResponse(
                    "EUR",
                    "2026-11-27",
                    mapOf("SGD" to BigDecimal("1.51624")),
                )
            }
        }

        compose.setContent {
            MaterialTheme {
                val travel: TravelViewModel = viewModel {
                    TravelViewModel(TravelRateRepository(api))
                }
                TravelScreen(showHints = false, travel = travel)
            }
        }

        waitForText("Use example rate")
        compose.onNodeWithText("Use example rate").performScrollTo().performClick()
        compose.onNodeWithText("Example rate for practice.").assertIsDisplayed()
        compose.onNodeWithText("€18 ticket").performScrollTo().performClick()
        compose.onNodeWithText("Check plan").performScrollTo().performClick()
        compose.onNodeWithText("Money left: S\$13.00")
            .performScrollTo().assertIsDisplayed()

        compose.onNodeWithText("Try published rate").performScrollTo().performClick()

        val source = "Source: Frankfurter · Rate date: 2026-11-27"
        waitForText(source)
        compose.onNodeWithText(source).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Example rate for practice.").assertDoesNotExist()
    }

    private fun waitForText(text: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}