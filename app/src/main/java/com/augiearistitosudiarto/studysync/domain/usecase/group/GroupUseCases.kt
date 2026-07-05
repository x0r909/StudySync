package com.augiearistitosudiarto.studysync.domain.usecase.group

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.data.repository.GroupRepository
import com.augiearistitosudiarto.studysync.data.repository.TaskRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.random.Random

class CreateGroupUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(
        name: String,
        description: String,
        color: String,
    ): Flow<Resource<Group>> {
        val uid = authRepository.currentUser()?.uid
            ?: return flow { emit(Resource.Error("Silakan masuk terlebih dahulu")) }

        val inviteCode = generateInviteCode()
        val group = Group(
            name = name,
            description = description,
            color = color,
            inviteCode = inviteCode,
            createdBy = uid,
            members = listOf(uid),
            admins = listOf(uid),
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
        )

        return groupRepository.createGroup(group).flatMapLatest { result ->
            when (result) {
                is Resource.Success -> createDefaultColumns(result.data)
                is Resource.Error -> flow { emit(Resource.Error(result.message, result.throwable)) }
                is Resource.Loading -> flow { emit(Resource.Loading) }
            }
        }
    }

    private fun createDefaultColumns(group: Group): Flow<Resource<Group>> {
        val defaultColumns = listOf(
            BoardColumn(name = "To Do", order = 0),
            BoardColumn(name = "In Progress", order = 1),
            BoardColumn(name = "Done", order = 2),
        )
        return flow {
            emit(Resource.Loading)
            try {
                defaultColumns.forEach { column ->
                    taskRepository.createColumn(group.id, column).collect { colResult ->
                        if (colResult is Resource.Error) {
                            throw colResult.throwable ?: Exception(colResult.message)
                        }
                    }
                }
                emit(Resource.Success(group))
            } catch (e: Exception) {
                emit(Resource.Error(e.message ?: "Gagal membuat kolom default", e))
            }
        }
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
}

class JoinGroupUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(code: String): Flow<Resource<Group>> {
        val uid = authRepository.currentUser()?.uid
            ?: return flow { emit(Resource.Error("Silakan masuk terlebih dahulu")) }

        return groupRepository.getGroupByInviteCode(code).flatMapLatest { result ->
            when (result) {
                is Resource.Success -> {
                    val group = result.data
                    if (uid in group.members) {
                        flow { emit(Resource.Success(group)) }
                    } else {
                        groupRepository.joinGroup(group.id, uid).flatMapLatest { joinResult ->
                            when (joinResult) {
                                is Resource.Success -> flow {
                                    emit(Resource.Success(group.copy(members = group.members + uid)))
                                }
                                is Resource.Error -> flow {
                                    emit(Resource.Error(joinResult.message, joinResult.throwable))
                                }
                                is Resource.Loading -> flow { emit(Resource.Loading) }
                            }
                        }
                    }
                }
                is Resource.Error -> flow { emit(Resource.Error(result.message, result.throwable)) }
                is Resource.Loading -> flow { emit(Resource.Loading) }
            }
        }
    }
}

class GetGroupsUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<Resource<List<Group>>> {
        val uid = authRepository.currentUser()?.uid
            ?: return flow { emit(Resource.Success(emptyList())) }
        return groupRepository.getGroupsByMember(uid)
    }
}

class GetGroupUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
) {
    operator fun invoke(groupId: String): Flow<Resource<Group>> =
        groupRepository.getGroup(groupId)
}

class InviteMemberUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
) {
    operator fun invoke(groupId: String): Flow<Resource<String>> =
        groupRepository.getGroup(groupId).flatMapLatest { result ->
            when (result) {
                is Resource.Success -> flow { emit(Resource.Success(result.data.inviteCode)) }
                is Resource.Error -> flow { emit(Resource.Error(result.message, result.throwable)) }
                is Resource.Loading -> flow { emit(Resource.Loading) }
            }
        }
}

class GetGroupMembersUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
) {
    operator fun invoke(memberUids: List<String>): Flow<Resource<List<User>>> =
        groupRepository.getGroupMembers(memberUids)
}

class RemoveMemberUseCase @Inject constructor(
    private val groupRepository: GroupRepository,
) {
    operator fun invoke(groupId: String, uid: String): Flow<Resource<Unit>> =
        groupRepository.removeMember(groupId, uid)
}
