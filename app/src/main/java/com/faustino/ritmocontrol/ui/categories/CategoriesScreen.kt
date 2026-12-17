package com.faustino.ritmocontrol.ui.categories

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.ui.common.ListEmptyState
import com.faustino.ritmocontrol.ui.common.ListLoadingState
import com.faustino.ritmocontrol.ui.common.ShowArchivedSwitch
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

@Composable
fun CategoriesRoute(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesScreen(uiState = uiState, onEvent = viewModel::onEvent, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    uiState: CategoriesUiState,
    onEvent: (CategoriesEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotionEnabled()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.categories_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEvent(CategoriesEvent.AddClicked) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null
                    )
                },
                text = { Text(stringResource(R.string.categories_add)) }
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
                    onEvent(CategoriesEvent.ShowArchivedChanged(it))
                },
                label = stringResource(R.string.categories_show_archived)
            )
            when {
                uiState.isLoading -> ListLoadingState(
                    message = stringResource(R.string.categories_loading),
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
                            R.string.categories_empty
                        } else {
                            R.string.categories_empty_active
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
                        uiState.categories,
                        key = { category -> "category-${category.id}" }
                    ) { category ->
                        val animation = if (reducedMotion) {
                            Modifier
                        } else {
                            Modifier.animateItem()
                        }
                        CategoryCard(
                            category = category,
                            onEvent = onEvent,
                            modifier = animation
                        )
                    }
                }
            }
        }
    }

    uiState.editor?.let { editor ->
        CategoryEditorDialog(state = editor, onEvent = onEvent)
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
    ),
    Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000103"),
        name = "Descanso",
        color = 0xFF8B5CF6L
    )
)

@Preview(name = "Categorías · claro", showBackground = true, heightDp = 800)
@Composable
private fun CategoriesScreenLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        CategoriesScreen(
            uiState = CategoriesUiState(
                categories = previewCategories(),
                isLoading = false,
                showArchived = true
            ),
            onEvent = {},
            onBack = {}
        )
    }
}

@Preview(
    name = "Categorías · oscuro",
    showBackground = true,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CategoriesScreenDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        CategoriesScreen(
            uiState = CategoriesUiState(
                categories = previewCategories(),
                isLoading = false,
                showArchived = true
            ),
            onEvent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Categorías · cargando", showBackground = true, heightDp = 800)
@Composable
private fun CategoriesScreenLoadingPreview() {
    RitmoControlTheme(darkTheme = false) {
        CategoriesScreen(
            uiState = CategoriesUiState(isLoading = true),
            onEvent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Categorías · vacío", showBackground = true, heightDp = 800)
@Composable
private fun CategoriesScreenEmptyPreview() {
    RitmoControlTheme(darkTheme = false) {
        CategoriesScreen(
            uiState = CategoriesUiState(
                isLoading = false,
                showArchived = false
            ),
            onEvent = {},
            onBack = {}
        )
    }
}
