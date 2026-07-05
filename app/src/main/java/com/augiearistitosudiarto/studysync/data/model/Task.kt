package com.augiearistitosudiarto.studysync.data.model

import com.google.firebase.Timestamp

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val deadline: Timestamp? = null,
    val attachments: List<String> = emptyList(),
    val createdBy: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
)
