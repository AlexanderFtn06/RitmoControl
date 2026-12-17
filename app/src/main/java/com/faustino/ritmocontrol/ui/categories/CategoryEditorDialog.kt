package com.faustino.ritmocontrol.ui.categories

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.ColorPicker
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing

@Composable
fun CategoryEditorDialog(
    state: CategoryEditorState,
    onEvent: (CategoriesEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(CategoriesEvent.DismissEditor) },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                stringResource(
                    if (state.isEditing) {
                        R.string.category_editor_edit_title
                    } else {
                        R.string.category_editor_new_title
                    }
                )
            )
        },
        text = {
            CategoryEditorForm(state = state, onEvent = onEvent)
        },
        confirmButton = {
            Button(onClick = { onEvent(CategoriesEvent.SaveClicked) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(CategoriesEvent.DismissEditor) }) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun CategoryEditorForm(
    state: CategoryEditorState,
    onEvent: (CategoriesEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.base)
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onEvent(CategoriesEvent.NameChanged(it)) },
            label = { Text(stringResource(R.string.category_name_label)) },
            isError = state.nameError,
            supportingText = if (state.nameError) {
                { Text(stringResource(R.string.category_name_required)) }
            } else {
                null
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.color_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ColorPicker(
            selectedColor = state.color,
            onColorSelected = { onEvent(CategoriesEvent.ColorChanged(it)) }
        )
    }
}

private fun previewCategoryEditorState(
    nameError: Boolean = false
): CategoryEditorState = CategoryEditorState(
    name = if (nameError) "" else "Deporte",
    color = DEFAULT_CATEGORY_COLOR,
    nameError = nameError
)

@Preview(name = "Editor de categoría · claro", showBackground = true, widthDp = 360)
@Composable
private fun CategoryEditorFormLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(Spacing.base)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                CategoryEditorForm(
                    state = previewCategoryEditorState(),
                    onEvent = {},
                    modifier = Modifier.padding(Spacing.lg)
                )
            }
        }
    }
}

@Preview(
    name = "Editor de categoría · oscuro con error",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CategoryEditorFormDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(Spacing.base)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                CategoryEditorForm(
                    state = previewCategoryEditorState(nameError = true),
                    onEvent = {},
                    modifier = Modifier.padding(Spacing.lg)
                )
            }
        }
    }
}
