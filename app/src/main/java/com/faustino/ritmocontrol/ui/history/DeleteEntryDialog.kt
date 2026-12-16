package com.faustino.ritmocontrol.ui.history

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import java.time.LocalTime
import java.util.UUID

@Composable
fun DeleteEntryDialog(
    entry: HistoryEntryUi,
    onEvent: (HistoryEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(HistoryEvent.DismissDelete) },
        icon = {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = null
            )
        },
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
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        iconContentColor = MaterialTheme.colorScheme.error,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun previewEntry(): HistoryEntryUi = HistoryEntryUi(
    id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
    activityName = "Entrenamiento de fuerza",
    activityColor = 0xFF0D9488L,
    startTime = LocalTime.of(23, 30),
    endTime = LocalTime.MIDNIGHT,
    durationSeconds = 1_800
)

@Preview(name = "Borrado · claro", showBackground = true)
@Composable
private fun DeleteEntryDialogLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        DeleteEntryDialog(entry = previewEntry(), onEvent = {})
    }
}

@Preview(
    name = "Borrado · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DeleteEntryDialogDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        DeleteEntryDialog(entry = previewEntry(), onEvent = {})
    }
}
