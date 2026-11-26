package com.example.calendar_custom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.flowWithLifecycle
import com.example.calendar_custom.calendar.CalendarEventStore
import com.example.calendar_custom.calendar.CalendarScreen
import com.example.calendar_custom.calendar.CalendarViewModel
import com.example.calendar_custom.ui.theme.CalendarcustomTheme

class MainActivity : ComponentActivity() {
    private val calendarViewModel by viewModels<CalendarViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val eventStore = CalendarEventStore.getInstance(applicationContext)
        val initialState = calendarViewModel.uiState.value
        setContent {
            val uiStateFlow = remember { calendarViewModel.uiState.flowWithLifecycle(lifecycle) }
            val uiState by uiStateFlow.collectAsState(initialState)

            CalendarcustomTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalendarScreen(
                        state = uiState,
                        eventStore = eventStore,
                        onMoveMonth = calendarViewModel::moveMonth,
                        onSelectDate = calendarViewModel::selectDate,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        calendarViewModel.refreshToday()
    }
}
