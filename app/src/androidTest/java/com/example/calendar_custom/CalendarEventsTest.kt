package com.example.calendar_custom

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calendar_custom.calendar.CalendarEventStore
import com.example.calendar_custom.calendar.CalendarEvents
import java.time.LocalDate
import java.util.UUID
import org.junit.After
import org.junit.Rule
import org.junit.Test

class CalendarEventsTest {
    @get:Rule
    val composeRule = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "events-ui-test-${UUID.randomUUID()}.db"
    private val store = CalendarEventStore(context, databaseName)

    @After
    fun deleteTestDatabase() {
        store.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun addsEditsAndDeletesAnEvent() {
        val day = LocalDate.of(2024, 11, 26)
        val emptyMessage = context.getString(R.string.event_empty)
        val save = context.getString(R.string.event_save)
        val delete = context.getString(R.string.event_delete)

        composeRule.setContent {
            MaterialTheme {
                CalendarEvents(day, day.toString(), store)
            }
        }

        waitForText(emptyMessage)
        composeRule.onNodeWithText(context.getString(R.string.event_add)).performClick()
        composeRule.onNodeWithText(save).assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("Coffee")
        composeRule.onNodeWithText(save).performClick()
        waitForText("Coffee")

        composeRule.onNodeWithText(context.getString(R.string.event_edit)).performClick()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("Lunch")
        composeRule.onNodeWithText(save).performClick()
        waitForText("Lunch")
        composeRule.onNodeWithText("Coffee").assertDoesNotExist()

        composeRule.onNodeWithText(delete).performClick()
        composeRule.onNode(hasText(delete) and hasAnyAncestor(isDialog())).performClick()
        waitForText(emptyMessage)
        composeRule.onNodeWithText("Lunch").assertDoesNotExist()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodes(hasText(text) and !hasAnyAncestor(isDialog()))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
