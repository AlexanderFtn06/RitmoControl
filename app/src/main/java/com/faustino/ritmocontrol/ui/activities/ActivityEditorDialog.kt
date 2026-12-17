package com.faustino.ritmocontrol.ui.activities

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.ui.common.ColorPicker
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityEditorDialog(
    state: ActivityEditorState,
    onEvent: (ActivitiesEvent) -> Unit
) {
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onEvent(ActivitiesEvent.DismissEditor) },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                stringResource(
                    if (state.isEditing) {
                        R.string.activity_editor_edit_title
                    } else {
                        R.string.activity_editor_new_title
                    }
                )
            )
        },
        text = {
            ActivityEditorForm(
                state = state,
                categoryMenuExpanded = categoryMenuExpanded,
                onCategoryMenuExpandedChange = { categoryMenuExpanded = it },
                onEvent = onEvent
            )
        },
        confirmButton = {
            Button(onClick = { onEvent(ActivitiesEvent.SaveClicked) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(ActivitiesEvent.DismissEditor) }) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActivityEditorForm(
    state: ActivityEditorState,
    categoryMenuExpanded: Boolean,
    onCategoryMenuExpandedChange: (Boolean) -> Unit,
    onEvent: (ActivitiesEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCategory = state.categoryOptions
        .firstOrNull { it.id == state.categoryId }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.base)
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onEvent(ActivitiesEvent.NameChanged(it)) },
            label = { Text(stringResource(R.string.activity_name_label)) },
            isError = state.nameError,
            supportingText = if (state.nameError) {
                { Text(stringResource(R.string.activity_name_required)) }
            } else {
                null
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = categoryMenuExpanded,
            onExpandedChange = {
                onCategoryMenuExpandedChange(!categoryMenuExpanded)
            }
        ) {
            OutlinedTextField(
                value = selectedCategory?.name
                    ?: stringResource(R.string.category_none),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.category_label)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = categoryMenuExpanded
                    )
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = categoryMenuExpanded,
                onDismissRequest = { onCategoryMenuExpandedChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.category_none)) },
                    onClick = {
                        onEvent(ActivitiesEvent.CategorySelected(null))
                        onCategoryMenuExpandedChange(false)
                    }
                )
                state.categoryOptions.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            onEvent(ActivitiesEvent.CategorySelected(category.id))
                            onCategoryMenuExpandedChange(false)
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(category.color))
                            )
                        }
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.color_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ColorPicker(
            selectedColor = state.color,
            onColorSelected = { onEvent(ActivitiesEvent.ColorChanged(it)) }
        )
    }
}

private fun previewEditorState(
    nameError: Boolean = false
): ActivityEditorState {
    val sport = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000101"),
        name = "Deporte",
        color = 0xFF0D9488L
    )
    val study = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000102"),
        name = "Estudio",
        color = 0xFF3B82F6L,
        isArchived = true
    )
    return ActivityEditorState(
        name = if (nameError) "" else "Entrenamiento de fuerza",
        color = DEFAULT_ACTIVITY_COLOR,
        categoryId = sport.id,
        categoryOptions = listOf(sport, study),
        nameError = nameError
    )
}

@Preview(name = "Editor de actividad · claro", showBackground = true, widthDp = 360)
@Composable
private fun ActivityEditorFormLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(Spacing.base)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                ActivityEditorForm(
                    state = previewEditorState(),
                    categoryMenuExpanded = false,
                    onCategoryMenuExpandedChange = {},
                    onEvent = {},
                    modifier = Modifier.padding(Spacing.lg)
                )
            }
        }
    }
}

@Preview(
    name = "Editor de actividad · oscuro con error",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ActivityEditorFormDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(Spacing.base)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                ActivityEditorForm(
                    state = previewEditorState(nameError = true),
                    categoryMenuExpanded = false,
                    onCategoryMenuExpandedChange = {},
                    onEvent = {},
                    modifier = Modifier.padding(Spacing.lg)
                )
            }
        }
    }
}
