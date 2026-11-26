package com.example.calendar_custom

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DateDesugaringTest {
    @Test
    fun handlesLeapDay() {
        val february = YearMonth.of(2024, 2)

        assertEquals(29, february.lengthOfMonth())
        assertEquals(LocalDate.of(2024, 2, 29), february.atEndOfMonth())
        assertEquals(LocalDate.of(2024, 3, 1), february.atEndOfMonth().plusDays(1))
    }

    @Test
    fun handlesYearRollover() {
        assertEquals(YearMonth.of(2025, 1), YearMonth.of(2024, 12).plusMonths(1))
    }
}
