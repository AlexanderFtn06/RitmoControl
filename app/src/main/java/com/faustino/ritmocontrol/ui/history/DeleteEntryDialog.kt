package com.faustino.ritmocontrol.ui.history

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.faustino.ritmocontrol.R

@Composable
fun DeleteEntryDialog(
    entry: HistoryEntryUi,
    onEvent: (HistoryEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(HistoryEvent.DismissDelete) },
        title = { Text(stringResource(R.string.history_delete_title)) },
        text = {
            Text(
                stringResource(
                    R.string.history_delete_message,
                    entry.activityName
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onEvent(HistoryEvent.ConfirmDelete) },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(HistoryEvent.DismissDelete) }) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
