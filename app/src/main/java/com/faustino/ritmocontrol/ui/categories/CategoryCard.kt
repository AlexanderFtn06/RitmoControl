package com.faustino.ritmocontrol.ui.categories

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

/**
 * Tarjeta de una categoría: franja con su color, nombre, píldora de archivada
 * y acción de archivar/desarchivar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryCard(
    category: Category,
    onEvent: (CategoriesEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onEvent(CategoriesEvent.EditClicked(category)) },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Color(category.color))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = Spacing.base,
                        top = Spacing.sm,
                        bottom = Spacing.sm
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (category.isArchived) {
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        ArchivedPill()
                    }
                }
            }
            TextButton(
                onClick = { onEvent(CategoriesEvent.ToggleArchived(category)) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (category.isArchived) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Text(
                    stringResource(
                        if (category.isArchived) {
                            R.string.categories_unarchive
                        } else {
                            R.string.categories_archive
                        }
                    )
                )
            }
            Spacer(modifier = Modifier.width(Spacing.xxs))
        }
    }
}

@Composable
private fun ArchivedPill() {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            text = stringResource(R.string.categories_archived_label),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = Spacing.xs,
                vertical = Spacing.xxs
            )
        )
    }
}

private fun previewCategory(
    id: String,
    name: String,
    color: Long,
    isArchived: Boolean = false
): Category = Category(
    id = UUID.fromString(id),
    name = name,
    color = color,
    isArchived = isArchived
)

@Preview(name = "Categoría · claro", showBackground = true)
@Composable
private fun CategoryCardLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryCard(
                category = previewCategory(
                    id = "00000000-0000-0000-0000-000000000101",
                    name = "Deporte",
                    color = 0xFF0D9488L
                ),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Categoría archivada · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CategoryCardDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryCard(
                category = previewCategory(
                    id = "00000000-0000-0000-0000-000000000102",
                    name = "Estudio",
                    color = 0xFF3B82F6L,
                    isArchived = true
                ),
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
