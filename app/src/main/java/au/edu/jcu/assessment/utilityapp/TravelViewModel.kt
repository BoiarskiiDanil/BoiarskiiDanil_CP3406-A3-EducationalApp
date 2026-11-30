package au.edu.jcu.assessment.utilityapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal sealed interface TravelState {
    data object Loading : TravelState
    data object Unavailable : TravelState
    data class Ready(val rate: TravelRate) : TravelState
}

internal class TravelViewModel(
    private val repository: TravelRateRepository,
) : ViewModel() {
    var state by mutableStateOf<TravelState>(TravelState.Loading)
        private set

    var selectedEuros by mutableStateOf<Int?>(null)
        private set

    var result by mutableStateOf<TravelResult?>(null)
        private set

    private var rateJob: Job? = null

    init {
        loadRate()
    }

    fun loadRate() {
        if (rateJob?.isActive == true) return
        state = TravelState.Loading
        result = null

        rateJob = viewModelScope.launch {
            try {
                state = TravelState.Ready(repository.latest())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                state = TravelState.Unavailable
            }
        }
    }

    fun useExampleRate() {
        if (state == TravelState.Unavailable) {
            state = TravelState.Ready(TravelBudget.exampleRate)
        }
    }

    fun selectTicket(euros: Int) {
        selectedEuros = euros
        result = null
    }

    fun checkPlan() {
        val rate = (state as? TravelState.Ready)?.rate ?: return
        val euros = selectedEuros ?: return
        result = TravelBudget.assess(euros, rate)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { TravelViewModel(TravelRateRepository.instance) }
        }
    }
}