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

const val DEFAULT_COLOR: Long = 0xFF6750A4L

val ColorOptions: List<Long> = listOf(
    DEFAULT_COLOR,
    0xFFE53935L,
    0xFFFB8C00L,
    0xFFFDD835L,
    0xFF43A047L,
    0xFF00897BL,
    0xFF1E88E5L,
    0xFF8E24AAL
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
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(color))
            .then(borderModifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
    )
}
