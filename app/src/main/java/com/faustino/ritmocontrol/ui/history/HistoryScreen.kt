package com.faustino.ritmocontrol.ui.history

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

private val HistoryContentPadding = PaddingValues(
    start = Spacing.base,
    end = Spacing.base,
    top = Spacing.base,
    bottom = 88.dp
)

@Composable
fun HistoryRoute(
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(uiState = uiState, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onEvent: (HistoryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotionEnabled()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.history_title)) })
        },
        floatingActionButton = {
            if (uiState.canAdd) {
                ExtendedFloatingActionButton(
                    onClick = { onEvent(HistoryEvent.AddClicked) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null
                        )
                    },
                    text = { Text(stringResource(R.string.history_add)) }
                )
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(HistoryContentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(Spacing.base))
                Text(
                    text = stringResource(R.string.history_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            uiState.isEmpty -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(HistoryContentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(Spacing.base)
                            .size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.base))
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = HistoryContentPadding,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                uiState.days.forEachIndexed { index, day ->
                    item(key = "day-${day.date}") {
                        val animation = if (reducedMotion) {
                            Modifier
                        } else {
                            Modifier.animateItem()
                        }
                        HistoryDayHeader(
                            day = day,
                            modifier = animation.padding(
                                top = if (index == 0) 0.dp else Spacing.base
                            )
                        )
                    }
                    items(
                        day.entries,
                        key = { entry -> "entry-${day.date}-${entry.id}" }
                    ) { entry ->
                        val animation = if (reducedMotion) {
                            Modifier
                        } else {
                            Modifier.animateItem()
                        }
                        HistoryEntryCard(
                            entry = entry,
                            onEvent = onEvent,
                            modifier = animation
                        )
                    }
                }
            }
        }
    }

    uiState.editor?.let { editor ->
        TimeEntryEditorDialog(state = editor, onEvent = onEvent)
    }

    uiState.pendingDelete?.let { entry ->
        DeleteEntryDialog(entry = entry, onEvent = onEvent)
    }
}

private fun previewDays(): List<HistoryDayUi> = listOf(
    HistoryDayUi(
        date = LocalDate.of(2026, 1, 2),
        totalSeconds = 5_400,
        entries = listOf(
            HistoryEntryUi(
                id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
                activityName = "Entrenamiento de fuerza",
                activityColor = 0xFF0D9488L,
                startTime = LocalTime.of(18, 30),
                endTime = LocalTime.of(19, 30),
                durationSeconds = 3_600
            ),
            HistoryEntryUi(
                id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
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
                id = UUID.fromString("00000000-0000-0000-0000-000000000003"),
                activityName = "Leer",
                activityColor = 0xFF1E88E5L,
                startTime = LocalTime.of(23, 30),
                endTime = LocalTime.MIDNIGHT,
                durationSeconds = 1_800
            )
        )
    )
)

@Preview(name = "Historial · claro", showBackground = true, heightDp = 800)
@Composable
private fun HistoryScreenLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        HistoryScreen(
            uiState = HistoryUiState(
                days = previewDays(),
                isLoading = false,
                canAdd = true
            ),
            onEvent = {}
        )
    }
}

@Preview(
    name = "Historial · oscuro",
    showBackground = true,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HistoryScreenDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        HistoryScreen(
            uiState = HistoryUiState(
                days = previewDays(),
                isLoading = false,
                canAdd = true
            ),
            onEvent = {}
        )
    }
}

@Preview(name = "Historial · cargando", showBackground = true, heightDp = 800)
@Composable
private fun HistoryScreenLoadingPreview() {
    RitmoControlTheme(darkTheme = false) {
        HistoryScreen(
            uiState = HistoryUiState(isLoading = true, canAdd = false),
            onEvent = {}
        )
    }
}

@Preview(name = "Historial · vacío", showBackground = true, heightDp = 800)
@Composable
private fun HistoryScreenEmptyPreview() {
    RitmoControlTheme(darkTheme = false) {
        HistoryScreen(
            uiState = HistoryUiState(isLoading = false, canAdd = true),
            onEvent = {}
        )
    }
}
