package com.example.calendar_custom

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.junit.Rule
import org.junit.Test

class CalendarScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensCalendarAndKeepsDisplayedMonthAndSelectionWhenActivityIsRecreated() {
        val context = composeRule.activity
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val dateToSelect = currentMonth.atDay(if (today.dayOfMonth == 1) 2 else 1)
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
            .withLocale(context.resources.configuration.locales[0])
        val todayLabel = context.getString(R.string.calendar_today_date, formatter.format(today))
        val dateLabel = formatter.format(dateToSelect)
        val nextMonthDateLabel = formatter.format(currentMonth.plusMonths(1).atDay(1))
        val nextMonth = context.getString(R.string.calendar_next_month)
        val previousMonth = context.getString(R.string.calendar_previous_month)

        composeRule.onNodeWithContentDescription(todayLabel).assertIsSelected()
        composeRule.onNodeWithContentDescription(dateLabel).performClick().assertIsSelected()
        composeRule.onNodeWithContentDescription(todayLabel).assertIsNotSelected()
        composeRule.onNodeWithContentDescription(nextMonth).performClick()
        composeRule.onNodeWithContentDescription(nextMonthDateLabel).assertExists()
        composeRule.onNodeWithContentDescription(dateLabel).assertDoesNotExist()

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithContentDescription(nextMonthDateLabel).assertExists()
        composeRule.onNodeWithContentDescription(dateLabel).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(previousMonth).performClick()
        composeRule.onNodeWithContentDescription(dateLabel).assertIsSelected()
    }
}
