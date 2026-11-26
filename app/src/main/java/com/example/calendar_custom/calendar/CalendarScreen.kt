package com.example.calendar_custom.calendar

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.calendar_custom.R
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

@Composable
internal fun CalendarScreen(
    state: CalendarUiState,
    eventStore: CalendarEventStore,
    onMoveMonth: (Long) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val grid = remember(state.displayedMonth, locale) {
        createMonthGrid(state.displayedMonth, locale)
    }
    val monthFormatter = remember(locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "yLLLL"), locale)
    }
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
    }
    val dayFormatter = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthButton(
                text = if (isRtl) "›" else "‹",
                label = stringResource(R.string.calendar_previous_month),
                onClick = { onMoveMonth(-1) },
            )
            Text(
                text = monthFormatter.format(state.displayedMonth.atDay(1)),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            MonthButton(
                text = if (isRtl) "‹" else "›",
                label = stringResource(R.string.calendar_next_month),
                onClick = { onMoveMonth(1) },
            )
        }
        Row(Modifier.fillMaxWidth()) {
            grid.weekdays.forEach { weekday ->
                Text(
                    text = weekday.getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        grid.weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    Box(modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        if (date != null) {
                            val fullDate = dateFormatter.format(date)
                            val isToday = date == state.today
                            DayCell(
                                number = dayFormatter.format(date.dayOfMonth),
                                label = if (isToday) {
                                    stringResource(R.string.calendar_today_date, fullDate)
                                } else {
                                    fullDate
                                },
                                isToday = isToday,
                                isSelected = date == state.selectedDate,
                                onClick = { onSelectDate(date) },
                            )
                        }
                    }
                }
            }
        }
        key(state.selectedDate) {
            CalendarEvents(state.selectedDate, dateFormatter.format(state.selectedDate), eventStore)
        }
    }
}

@Composable
private fun MonthButton(text: String, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = label }) {
        Text(text, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun DayCell(
    number: String,
    label: String,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = isSelected, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.padding(horizontal = 2.dp),
            shape = CircleShape,
            color = if (isSelected) colors.primaryContainer else colors.surface,
            contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
            border = if (isToday) BorderStroke(2.dp, colors.primary) else null,
        ) {
            Box(
                modifier = Modifier.heightIn(min = 36.dp).padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
    }
}
