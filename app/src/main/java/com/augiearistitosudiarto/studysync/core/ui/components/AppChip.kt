package com.augiearistitosudiarto.studysync.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.augiearistitosudiarto.studysync.core.ui.theme.PriorityHigh
import com.augiearistitosudiarto.studysync.core.ui.theme.PriorityLow
import com.augiearistitosudiarto.studysync.core.ui.theme.PriorityMedium
import com.augiearistitosudiarto.studysync.data.model.TaskPriority

@Composable
fun AppChip(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = text,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = color,
        style = MaterialTheme.typography.labelSmall,
    )
}

@Composable
fun PriorityBadge(
    priority: TaskPriority,
    modifier: Modifier = Modifier,
) {
    val (color, label) = when (priority) {
        TaskPriority.LOW -> PriorityLow to "Rendah"
        TaskPriority.MEDIUM -> PriorityMedium to "Sedang"
        TaskPriority.HIGH -> PriorityHigh to "Tinggi"
    }
    AppChip(text = label, modifier = modifier, color = color)
}

fun TaskPriority.color(): Color = when (this) {
    TaskPriority.LOW -> PriorityLow
    TaskPriority.MEDIUM -> PriorityMedium
    TaskPriority.HIGH -> PriorityHigh
}
