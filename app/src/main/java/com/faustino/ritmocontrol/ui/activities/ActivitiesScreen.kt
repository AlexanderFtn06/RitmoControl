package com.faustino.ritmocontrol.ui.activities

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.common.ListEmptyState
import com.faustino.ritmocontrol.ui.common.ListLoadingState
import com.faustino.ritmocontrol.ui.common.ShowArchivedSwitch
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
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
    val reducedMotion = rememberReducedMotionEnabled()
    val categoryNames = remember(uiState.categories) {
        uiState.categories.associate { it.id to it.name }
    }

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
                onClick = { onEvent(ActivitiesEvent.AddClicked) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null
                    )
                },
                text = { Text(stringResource(R.string.activities_add)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ShowArchivedSwitch(
                checked = uiState.showArchived,
                onCheckedChange = {
                    onEvent(ActivitiesEvent.ShowArchivedChanged(it))
                },
                label = stringResource(R.string.activities_show_archived)
            )
            when {
                uiState.isLoading -> ListLoadingState(
                    message = stringResource(R.string.activities_loading),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            start = Spacing.base,
                            end = Spacing.base,
                            top = Spacing.xxs,
                            bottom = 88.dp
                        )
                )

                uiState.isEmpty -> ListEmptyState(
                    icon = Icons.AutoMirrored.Filled.List,
                    message = stringResource(
                        if (uiState.showArchived) {
                            R.string.activities_empty
                        } else {
                            R.string.activities_empty_active
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            start = Spacing.base,
                            end = Spacing.base,
                            top = Spacing.xxs,
                            bottom = 88.dp
                        )
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = Spacing.base,
                        end = Spacing.base,
                        top = Spacing.xxs,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    items(
                        uiState.activities,
                        key = { activity -> "activity-${activity.id}" }
                    ) { activity ->
                        val categoryName = activity.categoryId?.let {
                            categoryNames[it]
                        }
                        val animation = if (reducedMotion) {
                            Modifier
                        } else {
                            Modifier.animateItem()
                        }
                        ActivityCard(
                            activity = activity,
                            categoryName = categoryName,
                            onEvent = onEvent,
                            modifier = animation
                        )
                    }
                }
            }
        }
    }

    uiState.editor?.let { editor ->
        ActivityEditorDialog(state = editor, onEvent = onEvent)
    }
}

private fun previewCategories(): List<Category> = listOf(
    Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000101"),
        name = "Deporte",
        color = 0xFF0D9488L
    ),
    Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000102"),
        name = "Estudio",
        color = 0xFF3B82F6L,
        isArchived = true
    )
)

private fun previewActivities(): List<TrackedActivity> = listOf(
    TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Entrenamiento de fuerza",
        color = 0xFF0D9488L,
        categoryId = UUID.fromString("00000000-0000-0000-0000-000000000101")
    ),
    TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
        name = "Lectura",
        color = 0xFF3B82F6L,
        isArchived = true,
        categoryId = UUID.fromString("00000000-0000-0000-0000-000000000102")
    ),
    TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000003"),
        name = "Meditación",
        color = 0xFF8B5CF6L
    )
)

@Preview(name = "Actividades · claro", showBackground = true, heightDp = 800)
@Composable
private fun ActivitiesScreenLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        ActivitiesScreen(
            uiState = ActivitiesUiState(
                activities = previewActivities(),
                isLoading = false,
                showArchived = true,
                categories = previewCategories()
            ),
            onEvent = {}
        )
    }
}

@Preview(
    name = "Actividades · oscuro",
    showBackground = true,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ActivitiesScreenDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        ActivitiesScreen(
            uiState = ActivitiesUiState(
                activities = previewActivities(),
                isLoading = false,
                showArchived = true,
                categories = previewCategories()
            ),
            onEvent = {}
        )
    }
}

@Preview(name = "Actividades · cargando", showBackground = true, heightDp = 800)
@Composable
private fun ActivitiesScreenLoadingPreview() {
    RitmoControlTheme(darkTheme = false) {
        ActivitiesScreen(
            uiState = ActivitiesUiState(isLoading = true),
            onEvent = {}
        )
    }
}

@Preview(name = "Actividades · vacío", showBackground = true, heightDp = 800)
@Composable
private fun ActivitiesScreenEmptyPreview() {
    RitmoControlTheme(darkTheme = false) {
        ActivitiesScreen(
            uiState = ActivitiesUiState(
                isLoading = false,
                showArchived = false
            ),
            onEvent = {}
        )
    }
}
