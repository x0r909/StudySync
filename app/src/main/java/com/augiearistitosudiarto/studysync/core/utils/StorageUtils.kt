package com.augiearistitosudiarto.studysync.core.utils

fun sanitizeStorageFilename(filename: String): String {
    val base = filename.substringAfterLast('/').substringAfterLast('\\')
    val sanitized = base.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(128)
    return sanitized.ifBlank { "file_${System.currentTimeMillis()}" }
}
