package au.edu.jcu.assessment.utilityapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class OutingPracticeTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun removingSouvenirAfterPriceIncreaseRestoresReserve() {
        compose.onNodeWithText("Start practice").performClick()

        val souvenir = compose.onNodeWithText("Include souvenir (S\$5)")
        souvenir.performScrollTo().performClick()

        compose.onNodeWithText("See what changes")
            .performScrollTo().performClick()

        compose.onNodeWithText("Money left: S\$6")
            .performScrollTo().assertIsDisplayed()

        souvenir.performScrollTo().performClick()

        compose.onNodeWithText("Money left: S\$11")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Money left: S\$10")
            .performScrollTo().assertIsDisplayed()
    }
}