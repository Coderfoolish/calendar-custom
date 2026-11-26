package com.example.calendar_custom

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calendar_custom.calendar.CalendarScreen
import com.example.calendar_custom.calendar.CalendarViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.junit.Rule
import org.junit.Test

class CalendarScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectedDateRemainsSelectedAfterBrowsingAnotherMonth() {
        val today = LocalDate.of(2024, 11, 26)
        val dateToSelect = today.minusDays(1)
        val viewModel = CalendarViewModel { today }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val locale = context.resources.configuration.locales[0]
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
        val todayLabel = context.getString(R.string.calendar_today_date, formatter.format(today))
        val dateLabel = formatter.format(dateToSelect)
        val nextMonth = context.getString(R.string.calendar_next_month)
        val previousMonth = context.getString(R.string.calendar_previous_month)

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            MaterialTheme {
                CalendarScreen(state, viewModel::moveMonth, viewModel::selectDate)
            }
        }

        composeRule.onNodeWithContentDescription(todayLabel).assertIsSelected()
        composeRule.onNodeWithContentDescription(dateLabel).performClick().assertIsSelected()
        composeRule.onNodeWithContentDescription(todayLabel).assertExists()
        composeRule.onNodeWithContentDescription(nextMonth).performClick()
        composeRule.onNodeWithContentDescription(dateLabel).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(previousMonth).performClick()
        composeRule.onNodeWithContentDescription(dateLabel).assertIsSelected()
    }
}
