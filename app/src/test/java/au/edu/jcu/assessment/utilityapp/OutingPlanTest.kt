package au.edu.jcu.assessment.utilityapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OutingPlanTest {
    @Test
    fun originalPlanWithSouvenirMeetsReserveExactly() {
        val plan = SchoolOuting.assess(
            includeSouvenir = true,
            transportIncreased = false,
        )

        assertEquals(40, plan.spending)
        assertEquals(10, plan.moneyLeft)
        assertTrue(plan.meetsReserve)
    }

    @Test
    fun keepingSouvenirAfterPriceIncreaseIsAffordableButMissesReserve() {
        val plan = SchoolOuting.assess(
            includeSouvenir = true,
            transportIncreased = true,
        )

        assertEquals(6, plan.moneyLeft)
        assertTrue(plan.canAfford)
        assertFalse(plan.meetsReserve)
    }

    @Test
    fun removingSouvenirAfterPriceIncreaseRestoresReserve() {
        val plan = SchoolOuting.assess(
            includeSouvenir = false,
            transportIncreased = true,
        )

        assertEquals(39, plan.spending)
        assertEquals(11, plan.moneyLeft)
        assertTrue(plan.meetsReserve)
    }
}