package com.example.calendar_custom.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.WeekFields
import java.util.Locale

internal data class MonthGrid(
    val weekdays: List<DayOfWeek>,
    val weeks: List<List<LocalDate?>>,
)

internal fun createMonthGrid(month: YearMonth, locale: Locale): MonthGrid {
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val weekdays = List(7) { firstDayOfWeek.plus(it.toLong()) }

    val leadingEmptyCells = weekdays.indexOf(month.atDay(1).dayOfWeek)
    val daysInMonth = month.lengthOfMonth()
    val occupiedCells = leadingEmptyCells + daysInMonth
    val trailingEmptyCells = (weekdays.size - occupiedCells % weekdays.size) % weekdays.size

    val cells = List(occupiedCells + trailingEmptyCells) { index ->
        val day = index - leadingEmptyCells + 1
        if (day in 1..daysInMonth) month.atDay(day) else null
    }

    return MonthGrid(weekdays, cells.chunked(weekdays.size))
}
