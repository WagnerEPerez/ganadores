package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ValidationOutcome
import com.example.data.WinnerEntity
import com.example.data.WinnerRepository
import com.example.util.DominicanDateFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ValidationUiState {
    data object Waiting : ValidationUiState

    data class NewWinner(
        val digits: String,
        val formattedDate: String,
        val secondsRemaining: Int = COUNTDOWN_SECONDS
    ) : ValidationUiState

    data class AlreadyWinner(
        val digits: String,
        val registeredAtText: String,
        val secondsRemaining: Int = COUNTDOWN_SECONDS
    ) : ValidationUiState

    companion object {
        const val COUNTDOWN_SECONDS = 10
    }
}

class GanadoresViewModel(
    private val repository: WinnerRepository,
    private val dateFormatter: () -> String = { DominicanDateFormatter.format() },
    private val countdownTickMillis: Long = 1_000L
) : ViewModel() {

    private val _digitsInput = MutableStateFlow("")
    val digitsInput: StateFlow<String> = _digitsInput.asStateFlow()

    private val _validationState = MutableStateFlow<ValidationUiState>(ValidationUiState.Waiting)
    val validationState: StateFlow<ValidationUiState> = _validationState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _focusRequestTrigger = MutableStateFlow(0)
    val focusRequestTrigger: StateFlow<Int> = _focusRequestTrigger.asStateFlow()

    val allWinners: StateFlow<List<WinnerEntity>> = repository.allWinners
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val totalCount: StateFlow<Int> = repository.totalCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = 0
        )

    val filteredWinners: StateFlow<List<WinnerEntity>> =
        combine(allWinners, _searchQuery) { winners, query ->
            val cleanQuery = query.filter { it.isDigit() }
            if (cleanQuery.isEmpty()) {
                winners
            } else {
                winners.filter { it.digits.contains(cleanQuery) }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private var countdownJob: Job? = null
    private var processJob: Job? = null

    fun onDigitsChanged(rawValue: String) {
        cancelTimers()
        val onlyDigits = rawValue.filter { it.isDigit() }
        val currentState = _validationState.value
        val isShowingResult = currentState is ValidationUiState.NewWinner ||
            currentState is ValidationUiState.AlreadyWinner

        val nextDigits = if (isShowingResult && onlyDigits.length > 5) {
            onlyDigits.drop(5).take(5)
        } else {
            onlyDigits.take(5)
        }

        _digitsInput.value = nextDigits

        if (nextDigits.length < 5) {
            _validationState.value = ValidationUiState.Waiting
            return
        }

        processFiveDigits(nextDigits)
    }

    private fun processFiveDigits(digits: String) {
        processJob?.cancel()
        processJob = viewModelScope.launch {
            val formattedNow = dateFormatter()
            val outcome = repository.validateOrRegister(
                digits = digits,
                formattedDate = formattedNow
            )
            _validationState.value = when (outcome) {
                is ValidationOutcome.NewWinner -> ValidationUiState.NewWinner(
                    digits = outcome.winner.digits,
                    formattedDate = outcome.winner.registeredAtText,
                    secondsRemaining = ValidationUiState.COUNTDOWN_SECONDS
                )
                is ValidationOutcome.AlreadyWinner -> ValidationUiState.AlreadyWinner(
                    digits = outcome.existingWinner.digits,
                    registeredAtText = outcome.existingWinner.registeredAtText,
                    secondsRemaining = ValidationUiState.COUNTDOWN_SECONDS
                )
            }
            startCountdown()
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (remaining in (ValidationUiState.COUNTDOWN_SECONDS - 1) downTo 1) {
                delay(countdownTickMillis)
                updateCountdownSeconds(remaining)
            }
            delay(countdownTickMillis)
            clearScreen()
        }
    }

    private fun updateCountdownSeconds(seconds: Int) {
        _validationState.value = when (val state = _validationState.value) {
            is ValidationUiState.NewWinner -> state.copy(secondsRemaining = seconds)
            is ValidationUiState.AlreadyWinner -> state.copy(secondsRemaining = seconds)
            ValidationUiState.Waiting -> ValidationUiState.Waiting
        }
    }

    fun clearScreen() {
        cancelTimers()
        _digitsInput.value = ""
        _validationState.value = ValidationUiState.Waiting
        _focusRequestTrigger.value += 1
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query.filter { it.isDigit() }.take(5)
    }

    fun deleteWinner(digits: String) {
        viewModelScope.launch {
            repository.deleteWinner(digits)
        }
    }

    fun clearAllWinners() {
        viewModelScope.launch {
            repository.clearAllWinners()
            clearScreen()
        }
    }

    private fun cancelTimers() {
        countdownJob?.cancel()
        countdownJob = null
        processJob?.cancel()
        processJob = null
    }

    override fun onCleared() {
        cancelTimers()
        super.onCleared()
    }

    companion object {
        fun factory(repository: WinnerRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GanadoresViewModel(repository) as T
                }
            }
    }
}
