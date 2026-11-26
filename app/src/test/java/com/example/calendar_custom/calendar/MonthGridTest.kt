package com.example.calendar_custom.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthGridTest {
    @Test
    fun regularFebruaryStartingOnMondayFillsFourWeeks() {
        val month = YearMonth.of(2021, 2)
        val grid = createMonthGrid(month, Locale.UK)

        assertEquals(4, grid.weeks.size)
        assertEquals(LocalDate.of(2021, 2, 1), grid.weeks.first().first())
        assertEquals(LocalDate.of(2021, 2, 28), grid.weeks.last().last())
        assertMonthDates(month, grid)
    }

    @Test
    fun leapFebruaryIncludesFebruary29AndPadsTheLastWeek() {
        val month = YearMonth.of(2024, 2)
        val grid = createMonthGrid(month, Locale.UK)

        assertEquals(5, grid.weeks.size)
        assertEquals(LocalDate.of(2024, 2, 29), grid.weeks.last()[3])
        assertEquals(listOf(null, null, null), grid.weeks.last().takeLast(3))
        assertMonthDates(month, grid)
    }

    @Test
    fun nextMonthAfterDecemberBuildsJanuaryOfTheNewYear() {
        val december = YearMonth.of(2024, 12)
        val january = december.plusMonths(1)
        val decemberGrid = createMonthGrid(december, Locale.US)
        val januaryGrid = createMonthGrid(january, Locale.US)

        assertEquals(LocalDate.of(2024, 12, 31), decemberGrid.weeks.flatten().filterNotNull().last())
        assertEquals(LocalDate.of(2025, 1, 1), januaryGrid.weeks.first()[3])
        assertMonthDates(december, decemberGrid)
        assertMonthDates(january, januaryGrid)
    }

    @Test
    fun localeControlsWeekdayOrderAndDateAlignment() {
        val month = YearMonth.of(2024, 9)
        val usGrid = createMonthGrid(month, Locale.US)
        val ukGrid = createMonthGrid(month, Locale.UK)

        assertEquals(DayOfWeek.SUNDAY, usGrid.weekdays.first())
        assertEquals(DayOfWeek.SATURDAY, usGrid.weekdays.last())
        assertEquals(month.atDay(1), usGrid.weeks.first().first())

        assertEquals(DayOfWeek.MONDAY, ukGrid.weekdays.first())
        assertEquals(DayOfWeek.SUNDAY, ukGrid.weekdays.last())
        assertEquals(month.atDay(1), ukGrid.weeks.first().last())
        assertNull(ukGrid.weeks.first().first())
        assertEquals(6, ukGrid.weeks.size)
        assertMonthDates(month, usGrid)
        assertMonthDates(month, ukGrid)
    }

    private fun assertMonthDates(month: YearMonth, grid: MonthGrid) {
        assertEquals(
            (1..month.lengthOfMonth()).map(month::atDay),
            grid.weeks.flatten().filterNotNull(),
        )
        grid.weeks.forEach { week ->
            assertEquals(7, week.size)
            week.forEachIndexed { index, date ->
                date?.let { assertEquals(grid.weekdays[index], it.dayOfWeek) }
            }
        }
    }
}
