package com.faustino.ritmocontrol.ui.summary

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.faustino.ritmocontrol.ui.common.formatDuration
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import java.time.LocalDate
import java.util.UUID

@Composable
fun SummaryRoute(
    viewModel: SummaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SummaryScreen(uiState = uiState, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    uiState: SummaryUiState,
    onEvent: (SummaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.summary_title)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SummaryWeekHeader(
                weekStart = uiState.weekStart,
                weekEnd = uiState.weekEnd,
                isCurrentWeek = uiState.isCurrentWeek,
                canGoNext = uiState.canGoNext,
                onEvent = onEvent
            )
            SummaryViewModeChips(
                viewMode = uiState.viewMode,
                onEvent = onEvent
            )
            when {
                uiState.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    item(key = "total") {
                        SummaryTotalCard(totalSeconds = uiState.totalSeconds)
                    }
                    if (uiState.isEmpty) {
                        item(key = "empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.summary_empty),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        when (uiState.viewMode) {
                            SummaryViewMode.BY_ACTIVITY -> items(
                                items = uiState.activities,
                                key = { it.activityId.toString() }
                            ) { item ->
                                SummaryActivityRow(
                                    item = item,
                                    weekTotalSeconds = uiState.totalSeconds
                                )
                            }

                            SummaryViewMode.BY_CATEGORY -> items(
                                items = uiState.categoryRows,
                                key = { it.categoryId?.toString() ?: "no-category" }
                            ) { item ->
                                SummaryCategoryRow(
                                    item = item,
                                    weekTotalSeconds = uiState.totalSeconds
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryTotalCard(
    totalSeconds: Long,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.summary_total_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatDuration(totalSeconds),
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SummaryScreenPreview() {
    RitmoControlTheme {
        SummaryScreen(
            uiState = SummaryUiState(
                weekStart = LocalDate.of(2026, 1, 5),
                weekEnd = LocalDate.of(2026, 1, 11),
                totalSeconds = 12_600,
                activities = listOf(
                    SummaryActivityUi(
                        activityId = UUID.randomUUID(),
                        name = "Correr",
                        color = 0xFF43A047L,
                        totalSeconds = 7_200,
                        entryCount = 2,
                        percentage = 57,
                        isArchived = false
                    ),
                    SummaryActivityUi(
                        activityId = UUID.randomUUID(),
                        name = "Leer",
                        color = 0xFF1E88E5L,
                        totalSeconds = 3_600,
                        entryCount = 1,
                        percentage = 29,
                        isArchived = true
                    ),
                    SummaryActivityUi(
                        activityId = UUID.randomUUID(),
                        name = "Estudiar",
                        color = 0xFFE53935L,
                        totalSeconds = 1_800,
                        entryCount = 1,
                        percentage = 14,
                        isArchived = false
                    )
                ),
                isLoading = false
            ),
            onEvent = {}
        )
    }
}
