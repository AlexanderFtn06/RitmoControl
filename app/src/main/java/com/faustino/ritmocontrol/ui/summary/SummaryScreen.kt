package com.faustino.ritmocontrol.ui.summary

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import com.faustino.ritmocontrol.ui.common.BarChartIcon
import com.faustino.ritmocontrol.ui.common.rememberReducedMotionEnabled
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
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
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = Spacing.base)
        if (uiState.isLoading) {
            SummaryLoading(modifier = contentModifier)
        } else {
            Column(modifier = contentModifier) {
                SummaryHeroCard(
                    weekStart = uiState.weekStart,
                    weekEnd = uiState.weekEnd,
                    isCurrentWeek = uiState.isCurrentWeek,
                    canGoNext = uiState.canGoNext,
                    totalSeconds = uiState.totalSeconds,
                    onEvent = onEvent
                )
                Spacer(modifier = Modifier.height(Spacing.base))
                SummaryViewModeChips(
                    viewMode = uiState.viewMode,
                    onEvent = onEvent
                )
                Spacer(modifier = Modifier.height(Spacing.base))
                SummaryContent(
                    uiState = uiState,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(Spacing.base))
        Text(
            text = stringResource(R.string.summary_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SummaryEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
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
                imageVector = BarChartIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(Spacing.base))
        Text(
            text = stringResource(R.string.summary_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryContent(
    uiState: SummaryUiState,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotionEnabled()
    if (reducedMotion) {
        SummaryContentBody(
            uiState = uiState,
            reducedMotion = true,
            modifier = modifier
        )
    } else {
        AnimatedContent(
            targetState = SummaryContentKey(
                weekStart = uiState.weekStart,
                viewMode = uiState.viewMode
            ),
            modifier = modifier,
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(200)) +
                        slideInVertically(animationSpec = tween(200)) { height ->
                            height / 24
                        }
                    ).togetherWith(fadeOut(animationSpec = tween(120)))
            },
            label = "summaryContent"
        ) {
            SummaryContentBody(
                uiState = uiState,
                reducedMotion = false,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun SummaryContentBody(
    uiState: SummaryUiState,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (uiState.isEmpty) {
        SummaryEmpty(modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = Spacing.base),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        when (uiState.viewMode) {
            SummaryViewMode.BY_ACTIVITY -> items(
                items = uiState.activities,
                key = { it.activityId.toString() }
            ) { item ->
                SummaryActivityRow(
                    item = item,
                    weekTotalSeconds = uiState.totalSeconds,
                    modifier = if (reducedMotion) Modifier else Modifier.animateItem()
                )
            }

            SummaryViewMode.BY_CATEGORY -> items(
                items = uiState.categoryRows,
                key = { it.categoryId?.toString() ?: "no-category" }
            ) { item ->
                SummaryCategoryRow(
                    item = item,
                    weekTotalSeconds = uiState.totalSeconds,
                    modifier = if (reducedMotion) Modifier else Modifier.animateItem()
                )
            }
        }
    }
}

private data class SummaryContentKey(
    val weekStart: LocalDate,
    val viewMode: SummaryViewMode
)

private fun previewActivitiesState(): SummaryUiState = SummaryUiState(
    weekStart = LocalDate.of(2026, 1, 5),
    weekEnd = LocalDate.of(2026, 1, 11),
    totalSeconds = 12_600,
    activities = listOf(
        SummaryActivityUi(
            activityId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
            name = "Correr",
            color = 0xFF0D9488L,
            totalSeconds = 7_200,
            entryCount = 2,
            percentage = 57,
            isArchived = false
        ),
        SummaryActivityUi(
            activityId = UUID.fromString("00000000-0000-0000-0000-000000000002"),
            name = "Leer",
            color = 0xFF3B82F6L,
            totalSeconds = 3_600,
            entryCount = 1,
            percentage = 29,
            isArchived = true
        ),
        SummaryActivityUi(
            activityId = UUID.fromString("00000000-0000-0000-0000-000000000003"),
            name = "Estudiar",
            color = 0xFF8B5CF6L,
            totalSeconds = 1_800,
            entryCount = 1,
            percentage = 14,
            isArchived = false
        )
    ),
    viewMode = SummaryViewMode.BY_ACTIVITY,
    canGoNext = false,
    isCurrentWeek = true,
    isLoading = false
)

private fun previewCategoriesState(): SummaryUiState = SummaryUiState(
    weekStart = LocalDate.of(2026, 1, 5),
    weekEnd = LocalDate.of(2026, 1, 11),
    totalSeconds = 12_600,
    categoryRows = listOf(
        SummaryCategoryUi(
            categoryId = UUID.fromString("00000000-0000-0000-0000-000000000010"),
            name = "Deporte",
            color = 0xFF3B82F6L,
            totalSeconds = 7_200,
            entryCount = 2,
            percentage = 57,
            isArchived = false
        ),
        SummaryCategoryUi(
            categoryId = UUID.fromString("00000000-0000-0000-0000-000000000011"),
            name = "Estudio",
            color = 0xFF8B5CF6L,
            totalSeconds = 3_600,
            entryCount = 1,
            percentage = 29,
            isArchived = true
        ),
        SummaryCategoryUi(
            categoryId = null,
            name = null,
            color = null,
            totalSeconds = 1_800,
            entryCount = 1,
            percentage = 14,
            isArchived = false
        )
    ),
    viewMode = SummaryViewMode.BY_CATEGORY,
    canGoNext = false,
    isCurrentWeek = true,
    isLoading = false
)

private fun previewEmptyState(): SummaryUiState = SummaryUiState(
    weekStart = LocalDate.of(2026, 1, 5),
    weekEnd = LocalDate.of(2026, 1, 11),
    totalSeconds = 0,
    activities = emptyList(),
    categoryRows = emptyList(),
    viewMode = SummaryViewMode.BY_ACTIVITY,
    canGoNext = false,
    isCurrentWeek = true,
    isLoading = false
)

private fun previewLoadingState(): SummaryUiState = SummaryUiState(
    weekStart = LocalDate.of(2026, 1, 5),
    weekEnd = LocalDate.of(2026, 1, 11),
    isLoading = true
)

@Composable
private fun SummaryPreview(darkTheme: Boolean, uiState: SummaryUiState) {
    RitmoControlTheme(darkTheme = darkTheme) {
        SummaryScreen(uiState = uiState, onEvent = {})
    }
}

@Preview(name = "Cargando · claro", showBackground = true)
@Composable
private fun SummaryLoadingLightPreview() {
    SummaryPreview(darkTheme = false, uiState = previewLoadingState())
}

@Preview(
    name = "Cargando · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryLoadingDarkPreview() {
    SummaryPreview(darkTheme = true, uiState = previewLoadingState())
}

@Preview(name = "Vacío · claro", showBackground = true)
@Composable
private fun SummaryEmptyLightPreview() {
    SummaryPreview(darkTheme = false, uiState = previewEmptyState())
}

@Preview(
    name = "Vacío · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryEmptyDarkPreview() {
    SummaryPreview(darkTheme = true, uiState = previewEmptyState())
}

@Preview(name = "Por actividad · claro", showBackground = true)
@Composable
private fun SummaryActivitiesLightPreview() {
    SummaryPreview(darkTheme = false, uiState = previewActivitiesState())
}

@Preview(
    name = "Por actividad · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryActivitiesDarkPreview() {
    SummaryPreview(darkTheme = true, uiState = previewActivitiesState())
}

@Preview(name = "Por categoría · claro", showBackground = true)
@Composable
private fun SummaryCategoriesLightPreview() {
    SummaryPreview(darkTheme = false, uiState = previewCategoriesState())
}

@Preview(
    name = "Por categoría · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SummaryCategoriesDarkPreview() {
    SummaryPreview(darkTheme = true, uiState = previewCategoriesState())
}
