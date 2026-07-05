package com.augiearistitosudiarto.studysync.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.domain.usecase.group.ObserveGroupMembersUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.ObserveGroupUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.RemoveMemberUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MembersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authRepository: AuthRepository,
    private val observeGroupUseCase: ObserveGroupUseCase,
    private val observeGroupMembersUseCase: ObserveGroupMembersUseCase,
    private val removeMemberUseCase: RemoveMemberUseCase,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])
    val currentUid: String = authRepository.currentUser()?.uid.orEmpty()

    private val reloadKey = MutableStateFlow(0)

    val group: StateFlow<Resource<Group>> = reloadKey
        .flatMapLatest { observeGroupUseCase(groupId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    val members: StateFlow<Resource<List<User>>> = reloadKey
        .flatMapLatest { observeGroupMembersUseCase(groupId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    val isCurrentUserAdmin: StateFlow<Boolean> = group
        .map { result -> (result as? Resource.Success)?.data?.admins?.contains(currentUid) == true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun removeMember(uid: String) {
        viewModelScope.launch {
            removeMemberUseCase(groupId, uid).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal menghapus anggota")
                }
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun refresh() {
        reloadKey.update { it + 1 }
    }
}
