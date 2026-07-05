package com.augiearistitosudiarto.studysync.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens

enum class AppButtonVariant {
    Filled,
    Outlined,
    Destructive,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isOutlined: Boolean = false,
    variant: AppButtonVariant = if (isOutlined) AppButtonVariant.Outlined else AppButtonVariant.Filled,
) {
    val resolvedVariant = if (isOutlined) AppButtonVariant.Outlined else variant
    when (resolvedVariant) {
        AppButtonVariant.Outlined -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier.fillMaxWidth().height(Dimens.buttonHeight),
                enabled = enabled,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(text)
            }
        }
        AppButtonVariant.Destructive -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier.fillMaxWidth().height(Dimens.buttonHeight),
                enabled = enabled,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text)
            }
        }
        AppButtonVariant.Filled -> {
            Button(
                onClick = onClick,
                modifier = modifier.fillMaxWidth().height(Dimens.buttonHeight),
                enabled = enabled,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(text)
            }
        }
    }
}
