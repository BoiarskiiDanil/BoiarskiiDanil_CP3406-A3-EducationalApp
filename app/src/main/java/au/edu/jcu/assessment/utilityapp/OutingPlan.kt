package au.edu.jcu.assessment.utilityapp
internal object SchoolOuting {
    const val BUDGET = 50
    const val RESERVE = 10
    const val TRANSPORT = 8
    const val LUNCH = 12
    const val ADMISSION = 15
    const val SOUVENIR = 5
    const val TRANSPORT_INCREASE = 4

    fun assess(
        includeSouvenir: Boolean,
        transportIncreased: Boolean,
    ): BudgetAssessment {
        val transport = TRANSPORT + if (transportIncreased) TRANSPORT_INCREASE else 0
        val souvenir = if (includeSouvenir) SOUVENIR else 0
        val spending = transport + LUNCH + ADMISSION + souvenir

        return BudgetAssessment(
            spending = spending,
            moneyLeft = BUDGET - spending,
        )
    }
}

internal data class BudgetAssessment(
    val spending: Int,
    val moneyLeft: Int,
) {
    val canAfford: Boolean get() = moneyLeft >= 0
    val meetsReserve: Boolean get() = moneyLeft >= SchoolOuting.RESERVE
}