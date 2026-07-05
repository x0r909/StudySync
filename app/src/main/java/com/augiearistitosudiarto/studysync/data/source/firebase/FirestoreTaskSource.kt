package com.augiearistitosudiarto.studysync.data.source.firebase

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.resourceError
import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreTaskSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private fun columnsRef(groupId: String) =
        firestore.collection("groups").document(groupId).collection("columns")

    private fun tasksRef(groupId: String, columnId: String) =
        columnsRef(groupId).document(columnId).collection("tasks")

    fun observeColumnsWithTasks(groupId: String): Flow<Resource<List<ColumnWithTasks>>> = callbackFlow {
        trySend(Resource.Loading)
        var columnsListener: ListenerRegistration? = null
        val taskListeners = mutableMapOf<String, ListenerRegistration>()
        val columnsMap = mutableMapOf<String, BoardColumn>()
        val tasksMap = mutableMapOf<String, MutableList<Task>>()

        fun emitCurrent() {
            val result = columnsMap.values
                .sortedBy { it.order }
                .map { column ->
                    ColumnWithTasks(
                        column = column,
                        tasks = tasksMap[column.id]?.toList() ?: emptyList(),
                    )
                }
            trySend(Resource.Success(result))
        }

        fun emitListenerError(error: Exception, fallback: String) {
            trySend(resourceError(fallback, error))
        }

        columnsListener = columnsRef(groupId)
            .orderBy("order")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    emitListenerError(error, "Gagal memuat board")
                    return@addSnapshotListener
                }
                val currentColumnIds = snapshot?.documents?.map { it.id }?.toSet() ?: emptySet()

                taskListeners.keys.filter { it !in currentColumnIds }.forEach { removedId ->
                    taskListeners.remove(removedId)?.remove()
                    tasksMap.remove(removedId)
                }

                columnsMap.clear()
                snapshot?.documents?.forEach { doc ->
                    val column = doc.toBoardColumn()
                    columnsMap[column.id] = column
                    if (column.id !in taskListeners) {
                        tasksMap[column.id] = mutableListOf()
                        taskListeners[column.id] = tasksRef(groupId, column.id)
                            .addSnapshotListener { taskSnapshot, taskError ->
                                if (taskError != null) {
                                    emitListenerError(taskError, "Gagal memuat tugas")
                                    return@addSnapshotListener
                                }
                                tasksMap[column.id] = taskSnapshot?.documents
                                    ?.map { it.toTask() }
                                    ?.sortedBy { it.createdAt.seconds }
                                    ?.toMutableList()
                                    ?: mutableListOf()
                                emitCurrent()
                            }
                    }
                }
                emitCurrent()
            }

        awaitClose {
            columnsListener?.remove()
            taskListeners.values.forEach { it.remove() }
        }
    }

    fun observeTask(
        groupId: String,
        columnId: String,
        taskId: String,
    ): Flow<Resource<Task>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = tasksRef(groupId, columnId).document(taskId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(resourceError("Gagal memuat tugas", error))
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(Resource.Success(snapshot.toTask()))
                } else {
                    trySend(Resource.Error("Tugas tidak ditemukan"))
                }
            }
        awaitClose { listener.remove() }
    }

    fun createColumn(groupId: String, column: BoardColumn): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = columnsRef(groupId).document()
            docRef.set(column.copy(id = docRef.id).toMap()).await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat kolom", e))
        }
    }

    fun createDefaultColumns(groupId: String, columns: List<BoardColumn>): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val batch = firestore.batch()
            columns.forEach { column ->
                val ref = columnsRef(groupId).document()
                batch.set(ref, column.copy(id = ref.id).toMap())
            }
            batch.commit().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat kolom default", e))
        }
    }

    fun createTask(groupId: String, columnId: String, task: Task): Flow<Resource<Task>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = tasksRef(groupId, columnId).document()
            val newTask = task.copy(id = docRef.id, updatedAt = Timestamp.now())
            docRef.set(newTask.toMap()).await()
            emit(Resource.Success(newTask))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat tugas", e))
        }
    }

    fun updateTask(groupId: String, columnId: String, task: Task): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            tasksRef(groupId, columnId).document(task.id)
                .set(task.copy(updatedAt = Timestamp.now()).toMap())
                .await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal memperbarui tugas", e))
        }
    }

    fun moveTask(
        groupId: String,
        fromColumnId: String,
        toColumnId: String,
        task: Task,
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val batch = firestore.batch()
            val fromRef = tasksRef(groupId, fromColumnId).document(task.id)
            val toRef = tasksRef(groupId, toColumnId).document(task.id)
            batch.delete(fromRef)
            batch.set(toRef, task.copy(updatedAt = Timestamp.now()).toMap())
            batch.commit().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal memindahkan tugas", e))
        }
    }

    fun deleteTask(groupId: String, columnId: String, taskId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            tasksRef(groupId, columnId).document(taskId).delete().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal menghapus tugas", e))
        }
    }

    fun deleteColumn(groupId: String, columnId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val taskDocs = tasksRef(groupId, columnId).get().await().documents
            taskDocs.chunked(FIRESTORE_BATCH_LIMIT).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            columnsRef(groupId).document(columnId).delete().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal menghapus kolom", e))
        }
    }

    private companion object {
        const val FIRESTORE_BATCH_LIMIT = 499
    }
}
