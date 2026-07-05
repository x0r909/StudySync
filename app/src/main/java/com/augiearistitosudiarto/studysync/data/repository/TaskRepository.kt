package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeColumnsWithTasks(groupId: String): Flow<Resource<List<ColumnWithTasks>>>
    fun observeTask(groupId: String, columnId: String, taskId: String): Flow<Resource<Task>>
    fun createColumn(groupId: String, column: BoardColumn): Flow<Resource<Unit>>
    fun createDefaultColumns(groupId: String, columns: List<BoardColumn>): Flow<Resource<Unit>>
    fun createTask(groupId: String, columnId: String, task: Task): Flow<Resource<Task>>
    fun updateTask(groupId: String, columnId: String, task: Task): Flow<Resource<Unit>>
    fun moveTask(
        groupId: String,
        fromColumnId: String,
        toColumnId: String,
        task: Task,
    ): Flow<Resource<Unit>>
    fun deleteTask(groupId: String, columnId: String, taskId: String): Flow<Resource<Unit>>
    fun deleteColumn(groupId: String, columnId: String): Flow<Resource<Unit>>
}
