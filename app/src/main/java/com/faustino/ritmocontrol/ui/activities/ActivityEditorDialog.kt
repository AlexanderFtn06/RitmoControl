package com.faustino.ritmocontrol.ui.activities

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R

@Composable
fun ActivityEditorDialog(
    state: ActivityEditorState,
    onEvent: (ActivitiesEvent) -> Unit
) {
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                Text(
                    text = stringResource(R.string.activity_color_label),
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    itemsIndexed(ActivityColors) { index, option ->
                        ActivityColorOption(
                            color = option,
                            selected = option == state.color,
                            description = stringResource(
                                R.string.activity_color_option,
                                index + 1
                            ),
                            onClick = { onEvent(ActivitiesEvent.ColorChanged(option)) }
                        )
                    }
                }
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

@Composable
private fun ActivityColorOption(
    color: Long,
    selected: Boolean,
    description: String,
    onClick: () -> Unit
) {
    val borderModifier = if (selected) {
        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(color))
            .then(borderModifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
    )
}
