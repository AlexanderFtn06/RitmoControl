package com.faustino.ritmocontrol.ui.activities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.common.ColorPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityEditorDialog(
    state: ActivityEditorState,
    onEvent: (ActivitiesEvent) -> Unit
) {
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    val selectedCategory = state.categoryOptions.firstOrNull { it.id == state.categoryId }

    AlertDialog(
        onDismissRequest = { onEvent(ActivitiesEvent.DismissEditor) },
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
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = categoryMenuExpanded,
                    onExpandedChange = {
                        categoryMenuExpanded = !categoryMenuExpanded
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
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.category_none)) },
                            onClick = {
                                onEvent(ActivitiesEvent.CategorySelected(null))
                                categoryMenuExpanded = false
                            }
                        )
                        state.categoryOptions.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    onEvent(ActivitiesEvent.CategorySelected(category.id))
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.color_label),
                    style = MaterialTheme.typography.labelLarge
                )
                ColorPicker(
                    selectedColor = state.color,
                    onColorSelected = { onEvent(ActivitiesEvent.ColorChanged(it)) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(ActivitiesEvent.SaveClicked) }) {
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
