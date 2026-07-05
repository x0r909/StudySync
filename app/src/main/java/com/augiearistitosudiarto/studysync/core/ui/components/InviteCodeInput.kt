package com.augiearistitosudiarto.studysync.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens

private const val INVITE_CODE_LENGTH = 6
private val INVITE_CODE_ALLOWED = Regex("[A-Z0-9]")

@Composable
fun InviteCodeInput(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val focusRequesters = remember { List(INVITE_CODE_LENGTH) { FocusRequester() } }
    val chars = code.uppercase().padEnd(INVITE_CODE_LENGTH, ' ').take(INVITE_CODE_LENGTH)

    LaunchedEffect(Unit) {
        focusRequesters.first().requestFocus()
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.itemGap),
    ) {
        for (index in 0 until INVITE_CODE_LENGTH) {
            val char = chars[index]
            val displayValue = if (char == ' ') "" else char.toString()
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val borderColor = if (isFocused) colors.primary else colors.outline

            BasicTextField(
                value = displayValue,
                onValueChange = { raw ->
                    val sanitized = raw.uppercase().filter { it.isLetterOrDigit() }
                    when {
                        sanitized.length > 1 -> {
                            val pasted = sanitized.take(INVITE_CODE_LENGTH)
                            onCodeChange(pasted)
                            val focusIndex = pasted.length.coerceAtMost(INVITE_CODE_LENGTH - 1)
                            focusRequesters[focusIndex].requestFocus()
                        }
                        sanitized.isNotEmpty() -> {
                            val updated = replaceCharAt(code, index, sanitized.first())
                            onCodeChange(updated)
                            if (index < INVITE_CODE_LENGTH - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        }
                        displayValue.isNotEmpty() -> {
                            onCodeChange(removeCharAt(code, index))
                        }
                        index > 0 -> {
                            val prevIndex = index - 1
                            onCodeChange(removeCharAt(code, prevIndex))
                            focusRequesters[prevIndex].requestFocus()
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.inviteCodeCellHeight)
                    .focusRequester(focusRequesters[index]),
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Center,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
                    color = colors.onSurface,
                ),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                ),
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.inviteCodeCellHeight)
                            .background(colors.surfaceVariant, shape)
                            .border(1.dp, borderColor, shape),
                        contentAlignment = Alignment.Center,
                    ) {
                        innerTextField()
                    }
                },
            )
        }
    }
}

private fun replaceCharAt(code: String, index: Int, char: Char): String {
    val normalized = code.uppercase().filter { it.toString().matches(INVITE_CODE_ALLOWED) }
    val builder = normalized.padEnd(INVITE_CODE_LENGTH, ' ').take(INVITE_CODE_LENGTH).toMutableList()
    builder[index] = char
    return builder.joinToString("").trimEnd()
}

private fun removeCharAt(code: String, index: Int): String {
    val normalized = code.uppercase().filter { it.toString().matches(INVITE_CODE_ALLOWED) }
    if (index >= normalized.length) return normalized
    return normalized.removeRange(index, index + 1)
}
