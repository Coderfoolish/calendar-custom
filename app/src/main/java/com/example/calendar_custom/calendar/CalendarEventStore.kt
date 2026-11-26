package com.example.calendar_custom.calendar

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

internal data class CalendarEvent(val id: Long, val title: String)

internal class CalendarEventStore(context: Context, databaseName: String = "calendar-events.db") :
    SQLiteOpenHelper(context.applicationContext, databaseName, null, 1) {

    private val revision = MutableStateFlow(0L)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE events (
                _id INTEGER PRIMARY KEY AUTOINCREMENT,
                day TEXT NOT NULL,
                title TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX events_by_day ON events(day)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun observe(date: LocalDate) = revision.map {
        withContext(Dispatchers.IO) {
            try {
                Result.success(read(date))
            } catch (error: SQLiteException) {
                Result.failure(error)
            }
        }
    }

    suspend fun save(date: LocalDate, id: Long?, title: String) = withContext(Dispatchers.IO) {
        val trimmedTitle = title.trim()
        require(trimmedTitle.isNotEmpty())
        val values = ContentValues().apply { put("title", trimmedTitle) }
        if (id == null) {
            values.put("day", date.toString())
            writableDatabase.insertOrThrow("events", null, values)
        } else if (writableDatabase.update("events", values, "_id = ? AND day = ?", args(date, id)) != 1) {
            throw SQLiteException("Event could not be updated")
        }
        revision.update { it + 1 }
    }

    suspend fun delete(date: LocalDate, id: Long) = withContext(Dispatchers.IO) {
        writableDatabase.delete("events", "_id = ? AND day = ?", args(date, id))
        revision.update { it + 1 }
    }

    private fun read(date: LocalDate): List<CalendarEvent> =
        readableDatabase.query(
            "events", arrayOf("_id", "title"), "day = ?", arrayOf(date.toString()),
            null, null, "_id ASC",
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(CalendarEvent(cursor.getLong(0), cursor.getString(1)))
            }
        }

    private fun args(date: LocalDate, id: Long) = arrayOf(id.toString(), date.toString())

    companion object {
        private var instance: CalendarEventStore? = null

        @Synchronized
        fun getInstance(context: Context): CalendarEventStore =
            instance ?: CalendarEventStore(context).also { instance = it }
    }
}
