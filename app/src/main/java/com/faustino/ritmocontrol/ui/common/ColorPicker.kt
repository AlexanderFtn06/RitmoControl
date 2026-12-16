package com.faustino.ritmocontrol.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing

// Teal de marca: color por defecto de nuevas actividades y categorías.
// Los colores ya guardados en la base de datos no se migran ni se tocan.
const val DEFAULT_COLOR: Long = 0xFF0D9488L

val ColorOptions: List<Long> = listOf(
    DEFAULT_COLOR, // Teal (marca)
    0xFF22C55EL, // Verde
    0xFF06B6D4L, // Cian
    0xFF3B82F6L, // Azul
    0xFF8B5CF6L, // Violeta
    0xFFEC4899L, // Rosa
    0xFFF97316L, // Naranja
    0xFFEF4444L  // Rojo
)

@Composable
fun ColorPicker(
    selectedColor: Long,
    onColorSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        modifier = modifier.padding(vertical = Spacing.xxs)
    ) {
        itemsIndexed(
            items = ColorOptions,
            key = { _, option -> option }
        ) { index, option ->
            ColorOption(
                color = option,
                selected = option == selectedColor,
                description = stringResource(R.string.color_option, index + 1),
                onClick = { onColorSelected(option) }
            )
        }
    }
}

@Composable
private fun ColorOption(
    color: Long,
    selected: Boolean,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(color))
                .then(
                    if (selected) {
                        Modifier.border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                        )
                    } else {
                        Modifier
                    }
                )
        )
    }
}

@Preview(name = "Selector de color · claro", showBackground = true)
@Composable
private fun ColorPickerLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ColorPicker(
                selectedColor = DEFAULT_COLOR,
                onColorSelected = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Selector de color · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ColorPickerDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ColorPicker(
                selectedColor = DEFAULT_COLOR,
                onColorSelected = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
