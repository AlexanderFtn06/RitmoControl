package com.faustino.ritmocontrol.ui.common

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R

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
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(vertical = 4.dp)
    ) {
        itemsIndexed(ColorOptions) { index, option ->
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
    val borderModifier = if (selected) {
        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(color))
            .then(borderModifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
    )
}
