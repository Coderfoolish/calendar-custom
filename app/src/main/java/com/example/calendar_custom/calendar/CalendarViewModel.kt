package com.example.calendar_custom.calendar

import androidx.lifecycle.SavedStateHandle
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
    private val savedStateHandle: SavedStateHandle,
    private val currentDate: () -> LocalDate,
) : ViewModel() {
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle, { LocalDate.now() })
    private val mutableUiState = MutableStateFlow(
        currentDate().let { today ->
            CalendarUiState(
                displayedMonth = savedStateHandle.get<String>(DISPLAYED_MONTH)
                    ?.let(YearMonth::parse) ?: YearMonth.from(today),
                selectedDate = savedStateHandle.get<String>(SELECTED_DATE)
                    ?.let(LocalDate::parse) ?: today,
                today = today,
            )
        }
    )
    val uiState = mutableUiState.asStateFlow()

    init {
        val initialState = uiState.value
        savedStateHandle[DISPLAYED_MONTH] = initialState.displayedMonth.toString()
        savedStateHandle[SELECTED_DATE] = initialState.selectedDate.toString()
    }

    fun moveMonth(offset: Long) {
        val month = mutableUiState.value.displayedMonth.plusMonths(offset)
        savedStateHandle[DISPLAYED_MONTH] = month.toString()
        mutableUiState.update { it.copy(displayedMonth = month) }
    }

    fun selectDate(date: LocalDate) {
        savedStateHandle[SELECTED_DATE] = date.toString()
        mutableUiState.update { it.copy(selectedDate = date) }
    }

    fun refreshToday() {
        mutableUiState.update { it.copy(today = currentDate()) }
    }

    private companion object {
        const val DISPLAYED_MONTH = "displayedMonth"
        const val SELECTED_DATE = "selectedDate"
    }
}
