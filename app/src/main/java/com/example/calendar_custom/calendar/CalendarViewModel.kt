package com.example.calendar_custom.calendar

import androidx.lifecycle.ViewModel
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal data class CalendarUiState(
    val displayedMonth: YearMonth,
    val selectedDate: LocalDate,
    val today: LocalDate,
)

internal class CalendarViewModel(
    private val currentDate: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(
        currentDate().let { today ->
            CalendarUiState(
                displayedMonth = YearMonth.from(today),
                selectedDate = today,
                today = today,
            )
        }
    )
    val uiState = mutableUiState.asStateFlow()

    fun moveMonth(offset: Long) {
        mutableUiState.update { state ->
            state.copy(displayedMonth = state.displayedMonth.plusMonths(offset))
        }
    }

    fun selectDate(date: LocalDate) {
        mutableUiState.update { it.copy(selectedDate = date) }
    }

    fun refreshToday() {
        mutableUiState.update { it.copy(today = currentDate()) }
    }
}
