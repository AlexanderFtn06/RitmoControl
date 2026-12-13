package com.faustino.ritmocontrol.ui.activities

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import java.util.UUID

@Composable
fun ActivitiesRoute(
    onManageCategories: () -> Unit,
    viewModel: ActivitiesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ActivitiesScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onManageCategories = onManageCategories
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivitiesScreen(
    uiState: ActivitiesUiState,
    onEvent: (ActivitiesEvent) -> Unit,
    onManageCategories: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.activities_title)) },
                actions = {
                    TextButton(onClick = onManageCategories) {
                        Text(stringResource(R.string.categories_title))
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEvent(ActivitiesEvent.AddClicked) }
            ) {
                Text(stringResource(R.string.activities_add))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.activities_show_archived),
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = uiState.showArchived,
                    onCheckedChange = {
                        onEvent(ActivitiesEvent.ShowArchivedChanged(it))
                    }
                )
            }
            when {
                uiState.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                uiState.isEmpty -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.activities_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(uiState.activities, key = { it.id.toString() }) { activity ->
                        ActivityListItem(activity = activity, onEvent = onEvent)
                    }
                }
            }
        }
    }
    uiState.editor?.let { editor ->
        ActivityEditorDialog(state = editor, onEvent = onEvent)
    }
}

@Composable
private fun ActivityListItem(
    activity: TrackedActivity,
    onEvent: (ActivitiesEvent) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEvent(ActivitiesEvent.EditClicked(activity)) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Color(activity.color))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.name,
                style = MaterialTheme.typography.bodyLarge
            )
            if (activity.isArchived) {
                Text(
                    text = stringResource(R.string.activities_archived_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TextButton(
            onClick = { onEvent(ActivitiesEvent.ToggleArchived(activity)) }
        ) {
            Text(
                stringResource(
                    if (activity.isArchived) {
                        R.string.activities_unarchive
                    } else {
                        R.string.activities_archive
                    }
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivitiesScreenPreview() {
    RitmoControlTheme {
        ActivitiesScreen(
            uiState = ActivitiesUiState(
                activities = listOf(
                    TrackedActivity(
                        id = UUID.randomUUID(),
                        name = "Correr",
                        color = 0xFF43A047L
                    ),
                    TrackedActivity(
                        id = UUID.randomUUID(),
                        name = "Leer",
                        color = 0xFF1E88E5L,
                        isArchived = true
                    )
                ),
                isLoading = false
            ),
            onEvent = {}
        )
    }
}
