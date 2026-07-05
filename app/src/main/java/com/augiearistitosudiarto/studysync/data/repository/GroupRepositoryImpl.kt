package com.augiearistitosudiarto.studysync.data.repository

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.data.source.firebase.FirestoreGroupSource
import com.augiearistitosudiarto.studysync.data.source.firebase.FirestoreUserSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val groupSource: FirestoreGroupSource,
    private val userSource: FirestoreUserSource,
) : GroupRepository {

    override fun createGroup(group: Group): Flow<Resource<Group>> =
        groupSource.createGroup(group)

    override fun deleteGroup(groupId: String, inviteCode: String): Flow<Resource<Unit>> =
        groupSource.deleteGroup(groupId, inviteCode)

    override fun getGroupsByMember(uid: String): Flow<Resource<List<Group>>> =
        groupSource.getGroupsByMember(uid)

    override fun observeGroup(groupId: String): Flow<Resource<Group>> =
        groupSource.observeGroup(groupId)

    override fun getGroupByInviteCode(code: String): Flow<Resource<Group>> =
        groupSource.getGroupByInviteCode(code)

    override fun joinGroup(groupId: String, uid: String): Flow<Resource<Unit>> =
        groupSource.joinGroup(groupId, uid)

    override fun getGroupMembers(memberUids: List<String>): Flow<Resource<List<User>>> =
        userSource.getUsersByIds(memberUids)

    override fun removeMember(groupId: String, uid: String): Flow<Resource<Unit>> =
        groupSource.removeMember(groupId, uid)
}
