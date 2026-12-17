package com.faustino.ritmocontrol.ui.activities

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
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import com.faustino.ritmocontrol.ui.theme.Spacing
import java.util.UUID

/**
 * Tarjeta de una actividad: franja con su color, nombre, categoría opcional,
 * píldora de archivada y acción de archivar/desarchivar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityCard(
    activity: TrackedActivity,
    categoryName: String?,
    onEvent: (ActivitiesEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onEvent(ActivitiesEvent.EditClicked(activity)) },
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
                    .background(Color(activity.color))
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
                        text = activity.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (activity.isArchived) {
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        ArchivedPill()
                    }
                }
                if (categoryName != null) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(
                onClick = { onEvent(ActivitiesEvent.ToggleArchived(activity)) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (activity.isArchived) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Text(
                    stringResource(
                        if (activity.isArchived) {
                            R.string.activities_unarchive
                        } else {
                            R.string.activities_archive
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
            text = stringResource(R.string.activities_archived_label),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = Spacing.xs,
                vertical = Spacing.xxs
            )
        )
    }
}

private val previewCategoryId: UUID =
    UUID.fromString("00000000-0000-0000-0000-000000000101")

private fun previewActivity(
    id: String,
    name: String,
    color: Long,
    isArchived: Boolean = false,
    categoryId: UUID? = previewCategoryId
): TrackedActivity = TrackedActivity(
    id = UUID.fromString(id),
    name = name,
    color = color,
    isArchived = isArchived,
    categoryId = categoryId
)

@Preview(name = "Actividad · claro", showBackground = true)
@Composable
private fun ActivityCardLightPreview() {
    RitmoControlTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ActivityCard(
                activity = previewActivity(
                    id = "00000000-0000-0000-0000-000000000001",
                    name = "Entrenamiento de fuerza",
                    color = 0xFF0D9488L
                ),
                categoryName = "Deporte",
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}

@Preview(
    name = "Actividad archivada · oscuro",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ActivityCardDarkPreview() {
    RitmoControlTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ActivityCard(
                activity = previewActivity(
                    id = "00000000-0000-0000-0000-000000000002",
                    name = "Lectura",
                    color = 0xFF3B82F6L,
                    isArchived = true
                ),
                categoryName = "Estudio",
                onEvent = {},
                modifier = Modifier.padding(Spacing.base)
            )
        }
    }
}
