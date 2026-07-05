package com.augiearistitosudiarto.studysync.data.source.firebase

import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.resourceError
import com.augiearistitosudiarto.studysync.data.model.Group
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreGroupSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private val groupsCollection get() = firestore.collection("groups")
    private val inviteCodesCollection get() = firestore.collection("inviteCodes")

    fun createGroup(group: Group): Flow<Resource<Group>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = groupsCollection.document()
            val newGroup = group.copy(id = docRef.id)
            docRef.set(newGroup.toMap()).await()
            inviteCodesCollection.document(newGroup.inviteCode.uppercase()).set(
                mapOf("groupId" to newGroup.id),
            ).await()
            emit(Resource.Success(newGroup))
        } catch (e: Exception) {
            emit(resourceError("Gagal membuat grup", e))
        }
    }

    fun deleteGroup(groupId: String, inviteCode: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            if (inviteCode.isNotBlank()) {
                inviteCodesCollection.document(inviteCode.uppercase()).delete().await()
            }
            groupsCollection.document(groupId).delete().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal menghapus grup", e))
        }
    }

    fun getGroupsByMember(uid: String): Flow<Resource<List<Group>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = groupsCollection
            .whereArrayContains("members", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(resourceError("Gagal memuat grup", error))
                    return@addSnapshotListener
                }
                val groups = snapshot?.documents?.map { it.toGroup() } ?: emptyList()
                trySend(Resource.Success(groups.sortedByDescending { it.updatedAt.seconds }))
            }
        awaitClose { listener.remove() }
    }

    fun observeGroup(groupId: String): Flow<Resource<Group>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = groupsCollection.document(groupId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(resourceError("Gagal memuat grup", error))
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(Resource.Success(snapshot.toGroup()))
                } else {
                    trySend(Resource.Error("Grup tidak ditemukan"))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getGroupByInviteCode(code: String): Flow<Resource<Group>> = flow {
        emit(Resource.Loading)
        try {
            val inviteDoc = inviteCodesCollection.document(code.uppercase()).get().await()
            if (!inviteDoc.exists()) {
                emit(Resource.Error("Kode tidak ditemukan"))
                return@flow
            }
            val groupId = inviteDoc.getString("groupId").orEmpty()
            if (groupId.isBlank()) {
                emit(Resource.Error("Kode tidak valid"))
                return@flow
            }
            val groupSnapshot = groupsCollection.document(groupId).get().await()
            if (!groupSnapshot.exists()) {
                emit(Resource.Error("Grup tidak ditemukan"))
                return@flow
            }
            emit(Resource.Success(groupSnapshot.toGroup()))
        } catch (e: Exception) {
            emit(resourceError("Gagal mencari grup", e))
        }
    }

    fun joinGroup(groupId: String, uid: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val groupRef = groupsCollection.document(groupId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(groupRef)
                if (!snapshot.exists()) {
                    error("Grup tidak ditemukan")
                }
                val members = (snapshot.get("members") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()
                if (!members.contains(uid)) {
                    members.add(uid)
                    transaction.update(
                        groupRef,
                        mapOf(
                            "members" to members,
                            "updatedAt" to Timestamp.now(),
                        ),
                    )
                }
            }.await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal bergabung ke grup", e))
        }
    }

    fun removeMember(groupId: String, uid: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            groupsCollection.document(groupId).update(
                mapOf(
                    "members" to FieldValue.arrayRemove(uid),
                    "admins" to FieldValue.arrayRemove(uid),
                    "updatedAt" to Timestamp.now(),
                ),
            ).await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(resourceError("Gagal menghapus anggota", e))
        }
    }
}
