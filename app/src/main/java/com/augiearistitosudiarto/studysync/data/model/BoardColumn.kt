package com.augiearistitosudiarto.studysync.data.model

import com.google.firebase.Timestamp

data class BoardColumn(
    val id: String = "",
    val name: String = "",
    val order: Int = 0,
    val createdAt: Timestamp = Timestamp.now(),
)
