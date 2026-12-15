package com.faustino.ritmocontrol.ui.timer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.PlayArrowIcon
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

@Composable
fun TimerRoute(
    viewModel: TimerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TimerScreen(uiState = uiState, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    uiState: TimerUiState,
    onEvent: (TimerEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.timer_title)) })
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> TimerLoading(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            uiState.isEmpty -> TimerEmpty(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            else -> TimerContent(
                activities = uiState.activities,
                onEvent = onEvent,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun TimerLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(Spacing.base))
        Text(
            text = stringResource(R.string.timer_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TimerEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(Spacing.lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(Spacing.xxl * 1.5f)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PlayArrowIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(Spacing.base))
        Text(
            text = stringResource(R.string.timer_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TimerContent(
    activities: List<TimerActivityItem>,
    onEvent: (TimerEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = activities.firstOrNull { it.isActive }
    val others = activities.filterNot { it.isActive }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Spacing.base),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        if (active != null) {
            item(key = active.id.toString()) {
                TimerActiveSessionCard(
                    item = active,
                    onEvent = onEvent,
                    modifier = Modifier.animateItem()
                )
            }
        } else {
            item(key = "start") {
                TimerStartCard(modifier = Modifier.animateItem())
            }
        }

        if (others.isNotEmpty()) {
            item(key = "activities-header") {
                Text(
                    text = stringResource(R.string.timer_activities_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.xs)
                )
            }
            items(others, key = { it.id.toString() }) { item ->
                TimerActivityCard(
                    item = item,
                    onEvent = onEvent,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

private fun previewActiveState(): TimerUiState = TimerUiState(
    activities = listOf(
        TimerActivityItem(
            id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
            name = "Correr",
            color = 0xFF0D9488L,
            isActive = true,
            elapsedSeconds = 125,
            todaySeconds = 3_725
        ),
        TimerActivityItem(
            id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
            name = "Leer",
            color = 0xFF3B82F6L,
            isActive = false,
            elapsedSeconds = 0,
            todaySeconds = 1_800
        ),
        TimerActivityItem(
            id = UUID.fromString("00000000-0000-0000-0000-000000000003"),
            name = "Meditar",
            color = 0xFF8B5CF6L,
            isActive = false,
            elapsedSeconds = 0,
            todaySeconds = 900
        )
    ),
    isLoading = false
)

private fun previewIdleState(): TimerUiState = TimerUiState(
    activities = listOf(
        TimerActivityItem(
            id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
            name = "Leer",
            color = 0xFF3B82F6L,
            isActive = false,
            elapsedSeconds = 0,
            todaySeconds = 1_800
        ),
        TimerActivityItem(
            id = UUID.fromString("00000000-0000-0000-0000-000000000003"),
            name = "Meditar",
            color = 0xFF8B5CF6L,
            isActive = false,
            elapsedSeconds = 0,
            todaySeconds = 900
        )
    ),
    isLoading = false
)

@Preview(name = "Cargando · claro", showBackground = true)
@Composable
private fun TimerLoadingLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        TimerScreen(uiState = TimerUiState(isLoading = true), onEvent = {})
    }
}

@Preview(
    name = "Cargando · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerLoadingDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        TimerScreen(uiState = TimerUiState(isLoading = true), onEvent = {})
    }
}

@Preview(name = "Vacío · claro", showBackground = true)
@Composable
private fun TimerEmptyLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        TimerScreen(
            uiState = TimerUiState(activities = emptyList(), isLoading = false),
            onEvent = {}
        )
    }
}

@Preview(
    name = "Vacío · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerEmptyDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        TimerScreen(
            uiState = TimerUiState(activities = emptyList(), isLoading = false),
            onEvent = {}
        )
    }
}

@Preview(name = "Sin sesión · claro", showBackground = true)
@Composable
private fun TimerIdleLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        TimerScreen(uiState = previewIdleState(), onEvent = {})
    }
}

@Preview(
    name = "Sin sesión · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerIdleDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        TimerScreen(uiState = previewIdleState(), onEvent = {})
    }
}

@Preview(name = "Sesión activa · claro", showBackground = true)
@Composable
private fun TimerActiveLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        TimerScreen(uiState = previewActiveState(), onEvent = {})
    }
}

@Preview(
    name = "Sesión activa · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TimerActiveDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        TimerScreen(uiState = previewActiveState(), onEvent = {})
    }
}
