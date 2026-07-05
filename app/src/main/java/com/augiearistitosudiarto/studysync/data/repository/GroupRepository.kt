package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.User
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun createGroup(group: Group): Flow<Resource<Group>>
    fun deleteGroup(groupId: String, inviteCode: String): Flow<Resource<Unit>>
    fun getGroupsByMember(uid: String): Flow<Resource<List<Group>>>
    fun observeGroup(groupId: String): Flow<Resource<Group>>
    fun getGroupByInviteCode(code: String): Flow<Resource<Group>>
    fun joinGroup(groupId: String, uid: String): Flow<Resource<Unit>>
    fun getGroupMembers(memberUids: List<String>): Flow<Resource<List<User>>>
    fun removeMember(groupId: String, uid: String): Flow<Resource<Unit>>
}
