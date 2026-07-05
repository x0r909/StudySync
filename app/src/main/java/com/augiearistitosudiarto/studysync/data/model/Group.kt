package com.augiearistitosudiarto.studysync.data.model

import com.google.firebase.Timestamp

data class Group(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val color: String = "#007AFF",
    val inviteCode: String = "",
    val createdBy: String = "",
    val members: List<String> = emptyList(),
    val admins: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
)
