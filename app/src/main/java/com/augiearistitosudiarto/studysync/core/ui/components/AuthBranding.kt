package com.augiearistitosudiarto.studysync.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens

@Composable
fun AuthBranding(
    modifier: Modifier = Modifier,
    title: String = "StudySync",
    subtitle: String = "Kolaborasi tugas kelompok lebih mudah",
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.primary,
        )
        Spacer(modifier = Modifier.height(Dimens.itemGap))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}
