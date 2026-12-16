package com.faustino.ritmocontrol.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing

/**
 * Estado vacío para listas: ícono en un círculo tonal y un mensaje centrado.
 * El espaciado exterior lo aplica la pantalla.
 */
@Composable
fun ListEmptyState(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(Spacing.base)
                    .size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(Spacing.base))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "Lista vacía · claro", showBackground = true)
@Composable
private fun ListEmptyStateLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ListEmptyState(
                icon = Icons.AutoMirrored.Filled.List,
                message = "No hay actividades todavía",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Lista vacía · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ListEmptyStateDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ListEmptyState(
                icon = Icons.AutoMirrored.Filled.List,
                message = "No hay actividades todavía",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(Spacing.base)
            )
        }
    }
}
