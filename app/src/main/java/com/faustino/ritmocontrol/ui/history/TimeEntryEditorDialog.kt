package com.faustino.ritmocontrol.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeEntryEditorDialog(
    state: HistoryEditorState,
    onEvent: (HistoryEvent) -> Unit
) {
    var activityMenuExpanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onEvent(HistoryEvent.DismissEditor) },
        title = {
            Text(
                stringResource(
                    if (state.isEditing) {
                        R.string.history_editor_edit_title
                    } else {
                        R.string.history_editor_new_title
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = activityMenuExpanded,
                    onExpandedChange = {
                        activityMenuExpanded = !activityMenuExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = state.selectedActivity?.name.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.history_editor_activity)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = activityMenuExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = activityMenuExpanded,
                        onDismissRequest = { activityMenuExpanded = false }
                    ) {
                        state.activities.forEach { activity ->
                            DropdownMenuItem(
                                text = { Text(activity.name) },
                                onClick = {
                                    onEvent(HistoryEvent.ActivitySelected(activity.id))
                                    activityMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                EditorDateTimeField(
                    label = stringResource(R.string.history_editor_start),
                    date = state.startDate,
                    time = state.startTime,
                    onDateClick = { showStartDatePicker = true },
                    onTimeClick = { showStartTimePicker = true }
                )

                EditorDateTimeField(
                    label = stringResource(R.string.history_editor_end),
                    date = state.endDate,
                    time = state.endTime,
                    onDateClick = { showEndDatePicker = true },
                    onTimeClick = { showEndTimePicker = true }
                )

                state.error?.let { error ->
                    Text(
                        text = stringResource(error.messageRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onEvent(HistoryEvent.SaveClicked) },
                enabled = !state.isSaving
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(HistoryEvent.DismissEditor) }) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showStartDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.startDate.toPickerMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onEvent(HistoryEvent.StartDateChanged(millis.toPickerDate()))
                        }
                        showStartDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showStartTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.startTime.hour,
            initialMinute = state.startTime.minute,
            is24Hour = true
        )
        var displayMode by remember { mutableStateOf(TimePickerDisplayMode.Input) }
        TimePickerDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(
                            HistoryEvent.StartTimeChanged(
                                LocalTime.of(pickerState.hour, pickerState.minute)
                            )
                        )
                        showStartTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_accept))
                }
            },
            modeToggleButton = {
                TimePickerDialogDefaults.DisplayModeToggle(
                    onDisplayModeChange = {
                        displayMode = if (displayMode == TimePickerDisplayMode.Input) {
                            TimePickerDisplayMode.Picker
                        } else {
                            TimePickerDisplayMode.Input
                        }
                    },
                    displayMode = displayMode
                )
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            title = { Text(stringResource(R.string.history_editor_start_time)) }
        ) {
            if (displayMode == TimePickerDisplayMode.Input) {
                TimeInput(state = pickerState)
            } else {
                TimePicker(state = pickerState)
            }
        }
    }

    if (showEndDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.endDate.toPickerMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onEvent(HistoryEvent.EndDateChanged(millis.toPickerDate()))
                        }
                        showEndDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.endTime.hour,
            initialMinute = state.endTime.minute,
            is24Hour = true
        )
        var displayMode by remember { mutableStateOf(TimePickerDisplayMode.Input) }
        TimePickerDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(
                            HistoryEvent.EndTimeChanged(
                                LocalTime.of(pickerState.hour, pickerState.minute)
                            )
                        )
                        showEndTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_accept))
                }
            },
            modeToggleButton = {
                TimePickerDialogDefaults.DisplayModeToggle(
                    onDisplayModeChange = {
                        displayMode = if (displayMode == TimePickerDisplayMode.Input) {
                            TimePickerDisplayMode.Picker
                        } else {
                            TimePickerDisplayMode.Input
                        }
                    },
                    displayMode = displayMode
                )
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            title = { Text(stringResource(R.string.history_editor_end_time)) }
        ) {
            if (displayMode == TimePickerDisplayMode.Input) {
                TimeInput(state = pickerState)
            } else {
                TimePicker(state = pickerState)
            }
        }
    }
}

@Composable
private fun EditorDateTimeField(
    label: String,
    date: LocalDate,
    time: LocalTime,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDateClick,
                modifier = Modifier.weight(1f)
            ) {
                Text(formatEditorDate(date))
            }
            OutlinedButton(
                onClick = onTimeClick,
                modifier = Modifier.weight(1f)
            ) {
                Text(formatEditorTime(time))
            }
        }
    }
}

private val editorDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

private val editorTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm")

private fun formatEditorDate(date: LocalDate): String =
    date.format(editorDateFormatter)

private fun formatEditorTime(time: LocalTime): String =
    time.format(editorTimeFormatter)

private fun LocalDate.toPickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toPickerDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

private fun HistoryEditorError.messageRes(): Int = when (this) {
    HistoryEditorError.INVALID_RANGE -> R.string.history_editor_invalid_range
    HistoryEditorError.OVERLAP -> R.string.history_editor_overlap
    HistoryEditorError.ACTIVITY_REQUIRED -> R.string.history_editor_activity_required
}
