package com.faustino.ritmocontrol.ui.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.ColorPicker

@Composable
fun CategoryEditorDialog(
    state: CategoryEditorState,
    onEvent: (CategoriesEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(CategoriesEvent.DismissEditor) },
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.color_label),
                    style = MaterialTheme.typography.labelLarge
                )
                ColorPicker(
                    selectedColor = state.color,
                    onColorSelected = { onEvent(CategoriesEvent.ColorChanged(it)) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(CategoriesEvent.SaveClicked) }) {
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
