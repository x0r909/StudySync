package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.source.firebase.FirestoreTaskSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskSource: FirestoreTaskSource,
) : TaskRepository {

    override fun observeColumnsWithTasks(groupId: String): Flow<Resource<List<ColumnWithTasks>>> =
        taskSource.observeColumnsWithTasks(groupId)

    override fun observeTask(
        groupId: String,
        columnId: String,
        taskId: String,
    ): Flow<Resource<Task>> = taskSource.observeTask(groupId, columnId, taskId)

    override fun createColumn(groupId: String, column: BoardColumn): Flow<Resource<Unit>> =
        taskSource.createColumn(groupId, column)

    override fun createDefaultColumns(groupId: String, columns: List<BoardColumn>): Flow<Resource<Unit>> =
        taskSource.createDefaultColumns(groupId, columns)

    override fun createTask(groupId: String, columnId: String, task: Task): Flow<Resource<Task>> =
        taskSource.createTask(groupId, columnId, task)

    override fun updateTask(groupId: String, columnId: String, task: Task): Flow<Resource<Unit>> =
        taskSource.updateTask(groupId, columnId, task)

    override fun moveTask(
        groupId: String,
        fromColumnId: String,
        toColumnId: String,
        task: Task,
    ): Flow<Resource<Unit>> = taskSource.moveTask(groupId, fromColumnId, toColumnId, task)

    override fun deleteTask(groupId: String, columnId: String, taskId: String): Flow<Resource<Unit>> =
        taskSource.deleteTask(groupId, columnId, taskId)

    override fun deleteColumn(groupId: String, columnId: String): Flow<Resource<Unit>> =
        taskSource.deleteColumn(groupId, columnId)
}
