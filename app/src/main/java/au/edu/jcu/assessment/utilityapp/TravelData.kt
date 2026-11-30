package au.edu.jcu.assessment.utilityapp

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

internal data class RateResponse(
    val base: String?,
    val date: String?,
    val rates: Map<String, BigDecimal>?,
)

internal interface TravelRateApi {
    @GET("v1/latest?base=EUR&symbols=SGD")
    suspend fun latest(): RateResponse
}

internal data class TravelRate(
    val sgdPerEuro: BigDecimal,
    val publishedDate: LocalDate?,
)

internal class TravelRateRepository(private val api: TravelRateApi) {
    suspend fun latest(): TravelRate {
        val response = api.latest()
        val rate = requireNotNull(response.rates?.get("SGD"))
        require(response.base == "EUR" && rate.signum() > 0)
        return TravelRate(rate, LocalDate.parse(requireNotNull(response.date)))
    }

    companion object {
        val instance: TravelRateRepository by lazy {
            val api = Retrofit.Builder()
                .baseUrl("https://api.frankfurter.dev/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TravelRateApi::class.java)
            TravelRateRepository(api)
        }
    }
}

internal data class TravelResult(
    val ticketSgd: BigDecimal,
    val totalSgd: BigDecimal,
    val moneyLeft: BigDecimal,
) {
    val canAfford: Boolean get() = moneyLeft.signum() >= 0
    val meetsReserve: Boolean get() = moneyLeft >= TravelBudget.reserve
}

internal object TravelBudget {
    val budget = BigDecimal("60.00")
    val reserve = BigDecimal("10.00")
    val fixedCosts = BigDecimal("20.00")
    val exampleRate = TravelRate(BigDecimal("1.50"), publishedDate = null)
    val ticketOptions = listOf(18, 22)

    fun assess(euros: Int, rate: TravelRate): TravelResult {
        val ticket = euros.toBigDecimal().multiply(rate.sgdPerEuro)
            .setScale(2, RoundingMode.HALF_UP)
        val total = fixedCosts.add(ticket)
        return TravelResult(ticket, total, budget.subtract(total))
    }
}