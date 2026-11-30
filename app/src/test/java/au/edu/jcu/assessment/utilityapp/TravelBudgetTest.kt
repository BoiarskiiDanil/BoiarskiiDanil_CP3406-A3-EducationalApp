package au.edu.jcu.assessment.utilityapp

import com.google.gson.Gson
import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TravelBudgetTest {
    @Test
    fun bothTicketsAreAffordableButOnlyOneMeetsTheReserve() {
        val cheaper = TravelBudget.assess(18, TravelBudget.exampleRate)
        val dearer = TravelBudget.assess(22, TravelBudget.exampleRate)

        assertEquals(BigDecimal("13.00"), cheaper.moneyLeft)
        assertTrue(cheaper.meetsReserve)
        assertEquals(BigDecimal("7.00"), dearer.moneyLeft)
        assertTrue(dearer.canAfford)
        assertFalse(dearer.meetsReserve)
    }

    @Test
    fun publishedResponseKeepsTheRateAndItsDate() = runBlocking {
        val repository = TravelRateRepository(object : TravelRateApi {
            override suspend fun latest() = Gson().fromJson(
                """{"base":"EUR","date":"2026-11-27","rates":{"SGD":1.51624}}""",
                RateResponse::class.java,
            )
        })

        assertEquals(
            TravelRate(BigDecimal("1.51624"), LocalDate.of(2026, 11, 27)),
            repository.latest(),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun responseWithoutAnSgdRateIsRejected() = runBlocking {
        val repository = TravelRateRepository(object : TravelRateApi {
            override suspend fun latest() =
                RateResponse("EUR", "2026-11-27", emptyMap())
        })

        repository.latest()
        Unit
    }
}