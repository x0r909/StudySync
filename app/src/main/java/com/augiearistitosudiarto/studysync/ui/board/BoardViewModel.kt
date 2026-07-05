package com.augiearistitosudiarto.studysync.ui.board

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.model.TaskPriority
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupMembersUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.CreateColumnUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.CreateTaskUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.DeleteColumnUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.MoveTaskUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.task.ObserveBoardUseCase
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BoardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeBoardUseCase: ObserveBoardUseCase,
    private val getGroupUseCase: GetGroupUseCase,
    private val getGroupMembersUseCase: GetGroupMembersUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val moveTaskUseCase: MoveTaskUseCase,
    private val createColumnUseCase: CreateColumnUseCase,
    private val deleteColumnUseCase: DeleteColumnUseCase,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])

    private val groupRefreshKey = MutableStateFlow(0)
    private val boardRefreshKey = MutableStateFlow(0)

    val boardState: StateFlow<Resource<List<ColumnWithTasks>>> = boardRefreshKey
        .flatMapLatest { observeBoardUseCase(groupId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    val group: StateFlow<Resource<Group>> = groupRefreshKey
        .flatMapLatest { getGroupUseCase(groupId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    private val _members = MutableStateFlow<List<User>>(emptyList())
    val members: StateFlow<List<User>> = _members.asStateFlow()

    private val _isCreatingTask = MutableStateFlow(false)
    val isCreatingTask: StateFlow<Boolean> = _isCreatingTask.asStateFlow()

    private val _showCreateTaskSheet = MutableStateFlow<String?>(null)
    val showCreateTaskSheet: StateFlow<String?> = _showCreateTaskSheet.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            group.collect { groupResult ->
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

    fun openCreateTaskSheet(columnId: String) {
        clearError()
        _showCreateTaskSheet.value = columnId
    }

    fun closeCreateTaskSheet() {
        _showCreateTaskSheet.value = null
    }

    fun createTask(
        columnId: String,
        title: String,
        description: String,
        assignedTo: String?,
        priority: TaskPriority,
        deadline: Timestamp?,
    ) {
        viewModelScope.launch {
            _isCreatingTask.value = true
            createTaskUseCase(
                groupId,
                columnId,
                Task(
                    title = title,
                    description = description,
                    assignedTo = assignedTo,
                    priority = priority,
                    deadline = deadline,
                ),
            ).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _isCreatingTask.value = false
                        closeCreateTaskSheet()
                    }
                    is Resource.Error -> {
                        _isCreatingTask.value = false
                        _error.value = result.userMessage("Gagal membuat tugas")
                    }
                    is Resource.Loading -> Unit
                }
            }
        }
    }

    fun moveTask(task: Task, fromColumnId: String, toColumnId: String) {
        viewModelScope.launch {
            moveTaskUseCase(groupId, task, fromColumnId, toColumnId).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal memindahkan tugas")
                }
            }
        }
    }

    fun addColumn(name: String) {
        val order = (boardState.value as? Resource.Success)?.data?.size ?: 0
        viewModelScope.launch {
            createColumnUseCase(groupId, name, order).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal menambah kolom")
                }
            }
        }
    }

    fun deleteColumn(columnId: String) {
        viewModelScope.launch {
            deleteColumnUseCase(groupId, columnId).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal menghapus kolom")
                }
            }
        }
    }

    fun refresh() {
        groupRefreshKey.update { it + 1 }
        boardRefreshKey.update { it + 1 }
    }

    fun clearError() {
        _error.value = null
    }
}
