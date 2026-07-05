package com.augiearistitosudiarto.studysync.ui.task

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.toUserMessage
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.source.firebase.FirebaseStorageSource
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupMembersUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.DeleteTaskUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.ObserveTaskUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeTaskUseCase: ObserveTaskUseCase,
    private val getGroupUseCase: GetGroupUseCase,
    private val getGroupMembersUseCase: GetGroupMembersUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val storageSource: FirebaseStorageSource,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])
    private val columnId: String = checkNotNull(savedStateHandle["columnId"])
    private val taskId: String = checkNotNull(savedStateHandle["taskId"])

    private val refreshKey = MutableStateFlow(0)

    val task: StateFlow<Resource<Task>> = refreshKey
        .flatMapLatest { observeTaskUseCase(groupId, columnId, taskId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    private val _members = MutableStateFlow<List<User>>(emptyList())
    val members: StateFlow<List<User>> = _members.asStateFlow()

    private val _uploadProgress = MutableStateFlow<Float?>(null)
    val uploadProgress: StateFlow<Float?> = _uploadProgress.asStateFlow()

    private val _deleted = MutableSharedFlow<Unit>()
    val deleted: SharedFlow<Unit> = _deleted.asSharedFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            getGroupUseCase(groupId).collect { groupResult ->
                when (groupResult) {
                    is Resource.Success -> {
                        getGroupMembersUseCase(groupResult.data.members).collect { membersResult ->
                            when (membersResult) {
                                is Resource.Success -> _members.value = membersResult.data
                                is Resource.Error -> _error.value = membersResult.userMessage("Gagal memuat anggota")
                                is Resource.Loading -> Unit
                            }
                        }
                    }
                    is Resource.Error -> _members.value = emptyList()
                    is Resource.Loading -> Unit
                }
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(groupId, columnId, task).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal memperbarui tugas")
                }
            }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            deleteTaskUseCase(groupId, columnId, taskId).collect { result ->
                when (result) {
                    is Resource.Success -> _deleted.emit(Unit)
                    is Resource.Error -> _error.value = result.userMessage("Gagal menghapus tugas")
                    is Resource.Loading -> Unit
                }
            }
        }
    }

    fun uploadAttachment(uri: Uri, filename: String) {
        val currentTask = (task.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            _uploadProgress.value = 0f
            var uploadFailed = false
            storageSource.uploadFile(
                path = "attachments/$groupId/${currentTask.id}/$filename",
                uri = uri,
                onProgress = { _uploadProgress.value = it },
            ).collect { result ->
                result.onSuccess { url ->
                    val updated = currentTask.copy(attachments = currentTask.attachments + url)
                    updateTaskUseCase(groupId, columnId, updated).collect { updateResult ->
                        if (updateResult is Resource.Error) {
                            _error.value = updateResult.userMessage("Gagal menyimpan lampiran")
                        }
                    }
                    _uploadProgress.value = null
                }.onFailure { e ->
                    _error.value = e.toUserMessage("Gagal mengunggah file")
                    _uploadProgress.value = null
                    uploadFailed = true
                }
            }
            if (uploadFailed) return@launch
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun reload() {
        refreshKey.update { it + 1 }
    }
}

fun openAttachmentIntent(uri: String): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse(uri))
