package com.example.calendar_custom

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calendar_custom.calendar.CalendarEvent
import com.example.calendar_custom.calendar.CalendarEventStore
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarEventStoreTest {
    @Test
    fun changesPersistAndAreScopedToTheSelectedDate() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "events-test-${UUID.randomUUID()}.db"
        val date = LocalDate.of(2024, 11, 26)
        val nextDate = date.plusDays(1)
        try {
            val event = CalendarEventStore(context, databaseName).use { store ->
                store.save(date, null, " First event ")
                store.save(nextDate, null, "Other day")
                store.observe(date).first().getOrThrow().single().also {
                    assertEquals("First event", it.title)
                    store.save(date, it.id, "Updated event")
                }
            }

            CalendarEventStore(context, databaseName).use { reopened ->
                assertEquals(
                    listOf(CalendarEvent(event.id, "Updated event")),
                    reopened.observe(date).first().getOrThrow(),
                )
                reopened.delete(nextDate, event.id)
                assertEquals(1, reopened.observe(date).first().getOrThrow().size)
                reopened.delete(date, event.id)
            }

            CalendarEventStore(context, databaseName).use { reopened ->
                assertTrue(reopened.observe(date).first().getOrThrow().isEmpty())
                assertEquals("Other day", reopened.observe(nextDate).first().getOrThrow().single().title)
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}
