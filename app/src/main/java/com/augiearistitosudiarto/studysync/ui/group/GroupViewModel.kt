package com.augiearistitosudiarto.studysync.ui.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.domain.usecase.group.CreateGroupUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupsUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.JoinGroupUseCase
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

data class ActionState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successGroup: Group? = null,
)

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val getGroupsUseCase: GetGroupsUseCase,
    private val createGroupUseCase: CreateGroupUseCase,
    private val joinGroupUseCase: JoinGroupUseCase,
) : ViewModel() {

    private val refreshKey = MutableStateFlow(0)

    val groups: StateFlow<Resource<List<Group>>> = refreshKey
        .flatMapLatest { getGroupsUseCase() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    private val _createGroupState = MutableStateFlow(ActionState())
    val createGroupState: StateFlow<ActionState> = _createGroupState.asStateFlow()

    private val _joinGroupState = MutableStateFlow(ActionState())
    val joinGroupState: StateFlow<ActionState> = _joinGroupState.asStateFlow()

    fun refresh() {
        refreshKey.update { it + 1 }
    }

    fun createGroup(name: String, description: String, color: String) {
        viewModelScope.launch {
            createGroupUseCase(name.trim(), description.trim(), color).collect { result ->
                when (result) {
                    is Resource.Loading -> _createGroupState.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> _createGroupState.update {
                        it.copy(isLoading = false, successGroup = result.data, error = null)
                    }
                    is Resource.Error -> _createGroupState.update {
                        it.copy(isLoading = false, error = result.userMessage("Gagal membuat grup"))
                    }
                }
            }
        }
    }

    fun joinGroup(code: String) {
        viewModelScope.launch {
            joinGroupUseCase(code.trim()).collect { result ->
                when (result) {
                    is Resource.Loading -> _joinGroupState.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> _joinGroupState.update {
                        it.copy(isLoading = false, successGroup = result.data, error = null)
                    }
                    is Resource.Error -> _joinGroupState.update {
                        it.copy(isLoading = false, error = result.userMessage("Gagal bergabung ke grup"))
                    }
                }
            }
        }
    }

    fun clearCreateState() {
        _createGroupState.value = ActionState()
    }

    fun clearJoinState() {
        _joinGroupState.value = ActionState()
    }
}
