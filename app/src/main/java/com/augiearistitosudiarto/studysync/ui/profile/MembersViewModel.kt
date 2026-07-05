package com.augiearistitosudiarto.studysync.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupMembersUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.GetGroupUseCase
import com.augiearistitosudiarto.studysync.domain.usecase.group.RemoveMemberUseCase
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
class MembersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authRepository: AuthRepository,
    getGroupUseCase: GetGroupUseCase,
    private val getGroupMembersUseCase: GetGroupMembersUseCase,
    private val removeMemberUseCase: RemoveMemberUseCase,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])
    val currentUid: String = authRepository.currentUser()?.uid.orEmpty()

    private val refreshKey = MutableStateFlow(0)

    val group: StateFlow<Resource<Group>> = refreshKey
        .flatMapLatest { getGroupUseCase(groupId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    private val _members = MutableStateFlow<Resource<List<User>>>(Resource.Loading)
    val members: StateFlow<Resource<List<User>>> = _members.asStateFlow()

    private val _isCurrentUserAdmin = MutableStateFlow(false)
    val isCurrentUserAdmin: StateFlow<Boolean> = _isCurrentUserAdmin.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            group.collect { groupResult ->
                when (groupResult) {
                    is Resource.Success -> {
                        _isCurrentUserAdmin.value = currentUid in groupResult.data.admins
                        getGroupMembersUseCase(groupResult.data.members).collect { membersResult ->
                            _members.value = membersResult
                        }
                    }
                    is Resource.Error -> {
                        _isCurrentUserAdmin.value = false
                        _members.value = Resource.Error(
                            groupResult.userMessage("Gagal memuat grup"),
                            groupResult.throwable,
                        )
                    }
                    is Resource.Loading -> _members.value = Resource.Loading
                }
            }
        }
    }

    fun removeMember(uid: String) {
        viewModelScope.launch {
            removeMemberUseCase(groupId, uid).collect { result ->
                if (result is Resource.Error) {
                    _error.value = result.userMessage("Gagal menghapus anggota")
                }
            }
        }
    }

    fun refresh() {
        refreshKey.update { it + 1 }
    }

    fun clearError() {
        _error.value = null
    }
}
