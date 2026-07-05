package com.augiearistitosudiarto.studysync.core.utils

import androidx.compose.ui.graphics.Color

fun String.toComposeColor(): Color {
    val hex = removePrefix("#")
    return Color(("FF$hex").toLong(16))
}

fun String.initials(): String {
    return trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "?" }
}
