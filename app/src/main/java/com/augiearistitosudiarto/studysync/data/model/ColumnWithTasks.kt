package com.augiearistitosudiarto.studysync.data.model

data class ColumnWithTasks(
    val column: BoardColumn,
    val tasks: List<Task>,
)
