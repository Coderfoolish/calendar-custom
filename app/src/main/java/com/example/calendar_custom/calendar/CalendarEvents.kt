package com.example.calendar_custom.calendar

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.calendar_custom.R
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
internal fun CalendarEvents(date: LocalDate, dateLabel: String, store: CalendarEventStore) {
    val events by produceState<Result<List<CalendarEvent>>?>(null, date, store) {
        store.observe(date).collect { value = it }
    }
    val scope = rememberCoroutineScope()
    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var draft by remember { mutableStateOf<String?>(null) }
    var deletingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var saving by remember { mutableStateOf(false) }
    var writeFailed by remember { mutableStateOf(false) }

    fun changeEvents(operation: suspend () -> Unit) {
        if (saving) return
        saving = true
        writeFailed = false
        scope.launch {
            try {
                operation()
                draft = null
                deletingEvent = null
            } catch (_: SQLiteException) {
                writeFailed = true
            } finally {
                saving = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.event_heading, dateLabel),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        Button(onClick = {
            editingEvent = null
            writeFailed = false
            draft = ""
        }) {
            Text(stringResource(R.string.event_add))
        }
        val result = events
        if (result?.isFailure == true) {
            Text(stringResource(R.string.event_load_error), color = MaterialTheme.colorScheme.error)
        }
        result?.getOrNull()?.let { items ->
            if (items.isEmpty()) Text(stringResource(R.string.event_empty))
            items.forEach { event ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(event.title, style = MaterialTheme.typography.bodyLarge)
                        Row {
                            TextButton(onClick = {
                                editingEvent = event
                                writeFailed = false
                                draft = event.title
                            }) {
                                Text(stringResource(R.string.event_edit))
                            }
                            TextButton(onClick = {
                                writeFailed = false
                                deletingEvent = event
                            }) {
                                Text(stringResource(R.string.event_delete))
                            }
                        }
                    }
                }
            }
        }
    }

    draft?.let { title ->
        AlertDialog(
            onDismissRequest = { if (!saving) draft = null },
            title = {
                Text(stringResource(if (editingEvent == null) R.string.event_add else R.string.event_edit))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.event_title)) },
                        singleLine = true,
                        enabled = !saving,
                    )
                    EventWriteError(writeFailed)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() && !saving,
                    onClick = {
                        val id = editingEvent?.id
                        changeEvents { store.save(date, id, title) }
                    },
                ) {
                    Text(stringResource(R.string.event_save))
                }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { draft = null }) {
                    Text(stringResource(R.string.event_cancel))
                }
            },
        )
    }

    deletingEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { if (!saving) deletingEvent = null },
            title = { Text(stringResource(R.string.event_delete_prompt)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(event.title)
                    EventWriteError(writeFailed)
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = { changeEvents { store.delete(date, event.id) } }) {
                    Text(stringResource(R.string.event_delete))
                }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { deletingEvent = null }) {
                    Text(stringResource(R.string.event_cancel))
                }
            },
        )
    }
}

@Composable
private fun EventWriteError(visible: Boolean) {
    if (visible) Text(stringResource(R.string.event_write_error), color = MaterialTheme.colorScheme.error)
}
