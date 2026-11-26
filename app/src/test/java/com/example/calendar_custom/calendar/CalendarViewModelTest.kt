package com.example.calendar_custom.calendar

import androidx.lifecycle.SavedStateHandle
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarViewModelTest {
    @Test
    fun initialStateUsesTheLocalDateNearMidnight() {
        val instant = Instant.parse("2024-12-31T18:00:00Z")
        val bangkok = Clock.fixed(instant, ZoneId.of("Asia/Bangkok"))
        val losAngeles = Clock.fixed(instant, ZoneId.of("America/Los_Angeles"))

        val bangkokState = CalendarViewModel(SavedStateHandle()) { LocalDate.now(bangkok) }.uiState.value
        val losAngelesState = CalendarViewModel(SavedStateHandle()) { LocalDate.now(losAngeles) }.uiState.value

        val januaryFirst = LocalDate.of(2025, 1, 1)
        assertEquals(CalendarUiState(YearMonth.of(2025, 1), januaryFirst, januaryFirst), bangkokState)
        assertEquals(LocalDate.of(2024, 12, 31), losAngelesState.today)
    }

    @Test
    fun browsingAcrossYearsPreservesSelection() {
        val today = LocalDate.of(2024, 12, 31)
        val selectedDate = today.minusDays(5)
        val viewModel = CalendarViewModel(SavedStateHandle()) { today }

        viewModel.selectDate(selectedDate)
        assertEquals(YearMonth.of(2024, 12), viewModel.uiState.value.displayedMonth)

        viewModel.moveMonth(1)
        assertEquals(
            CalendarUiState(YearMonth.of(2025, 1), selectedDate, today),
            viewModel.uiState.value,
        )

        viewModel.moveMonth(-1)
        assertEquals(
            CalendarUiState(YearMonth.of(2024, 12), selectedDate, today),
            viewModel.uiState.value,
        )
    }

    @Test
    fun refreshingTodayKeepsTheDisplayedMonthAndSelection() {
        var date = LocalDate.of(2024, 12, 31)
        val viewModel = CalendarViewModel(SavedStateHandle()) { date }
        val selectedDate = date
        viewModel.moveMonth(-1)

        date = date.plusDays(1)
        viewModel.refreshToday()

        assertEquals(
            CalendarUiState(YearMonth.of(2024, 11), selectedDate, date),
            viewModel.uiState.value,
        )
    }

    @Test
    fun restoresMonthAndSelectionInANewViewModelAndRecomputesToday() {
        val originalDate = LocalDate.of(2024, 12, 31)
        val handle = SavedStateHandle()
        val original = CalendarViewModel(handle) { originalDate }
        val selectedDate = originalDate.minusDays(2)

        original.selectDate(selectedDate)
        original.moveMonth(2)

        val savedValues = handle.keys().associateWith { key -> handle.get<String>(key) }
        val newToday = originalDate.plusDays(1)
        val restored = CalendarViewModel(SavedStateHandle(savedValues)) { newToday }

        assertEquals(
            CalendarUiState(YearMonth.of(2025, 2), selectedDate, newToday),
            restored.uiState.value,
        )
    }
}
