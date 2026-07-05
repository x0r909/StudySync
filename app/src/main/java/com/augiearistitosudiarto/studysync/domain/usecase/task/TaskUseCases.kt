package com.augiearistitosudiarto.studysync.domain.usecase.task

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.data.repository.TaskRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(
        groupId: String,
        columnId: String,
        task: Task,
    ): Flow<Resource<Task>> {
        if (task.title.isBlank()) {
            return flow { emit(Resource.Error("Judul tugas wajib diisi")) }
        }
        val uid = authRepository.currentUser()?.uid.orEmpty()
        return taskRepository.createTask(
            groupId,
            columnId,
            task.copy(createdBy = uid, createdAt = Timestamp.now(), updatedAt = Timestamp.now()),
        )
    }
}

class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String, columnId: String, task: Task): Flow<Resource<Unit>> =
        taskRepository.updateTask(groupId, columnId, task.copy(updatedAt = Timestamp.now()))
}

class MoveTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(
        groupId: String,
        task: Task,
        fromColumnId: String,
        toColumnId: String,
    ): Flow<Resource<Unit>> = taskRepository.moveTask(groupId, fromColumnId, toColumnId, task)
}

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String, columnId: String, taskId: String): Flow<Resource<Unit>> =
        taskRepository.deleteTask(groupId, columnId, taskId)
}

class ObserveBoardUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String): Flow<Resource<List<ColumnWithTasks>>> =
        taskRepository.observeColumnsWithTasks(groupId)
}

class ObserveTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String, columnId: String, taskId: String): Flow<Resource<Task>> =
        taskRepository.observeTask(groupId, columnId, taskId)
}

class CreateColumnUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String, name: String, order: Int): Flow<Resource<Unit>> {
        if (name.isBlank()) {
            return flow { emit(Resource.Error("Nama kolom wajib diisi")) }
        }
        return taskRepository.createColumn(groupId, BoardColumn(name = name, order = order))
    }
}

class DeleteColumnUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(groupId: String, columnId: String): Flow<Resource<Unit>> =
        taskRepository.deleteColumn(groupId, columnId)
}
