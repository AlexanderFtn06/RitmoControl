package com.faustino.ritmocontrol.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Composable
fun HistoryRoute(
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(uiState = uiState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.history_title)) })
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            uiState.isEmpty -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(uiState.days, key = { it.date.toString() }) { day ->
                    HistoryDaySection(day = day)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    RitmoControlTheme {
        HistoryScreen(
            uiState = HistoryUiState(
                days = listOf(
                    HistoryDayUi(
                        date = LocalDate.of(2026, 1, 2),
                        totalSeconds = 5_400,
                        entries = listOf(
                            HistoryEntryUi(
                                id = UUID.randomUUID(),
                                activityName = "Correr",
                                activityColor = 0xFF43A047L,
                                startTime = LocalTime.of(18, 30),
                                endTime = LocalTime.of(19, 30),
                                durationSeconds = 3_600
                            ),
                            HistoryEntryUi(
                                id = UUID.randomUUID(),
                                activityName = "Leer",
                                activityColor = 0xFF1E88E5L,
                                startTime = LocalTime.of(20, 0),
                                endTime = LocalTime.of(20, 30),
                                durationSeconds = 1_800
                            )
                        )
                    ),
                    HistoryDayUi(
                        date = LocalDate.of(2026, 1, 1),
                        totalSeconds = 1_800,
                        entries = listOf(
                            HistoryEntryUi(
                                id = UUID.randomUUID(),
                                activityName = "Leer",
                                activityColor = 0xFF1E88E5L,
                                startTime = LocalTime.of(23, 30),
                                endTime = LocalTime.MIDNIGHT,
                                durationSeconds = 1_800
                            )
                        )
                    )
                ),
                isLoading = false
            )
        )
    }
}
