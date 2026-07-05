package com.augiearistitosudiarto.studysync.data.model

enum class TaskPriority {
    LOW, MEDIUM, HIGH;

    companion object {
        fun fromString(value: String?): TaskPriority = when (value?.lowercase()) {
            "low" -> LOW
            "high" -> HIGH
            else -> MEDIUM
        }
    }

    fun toFirestoreValue(): String = name.lowercase()
}
