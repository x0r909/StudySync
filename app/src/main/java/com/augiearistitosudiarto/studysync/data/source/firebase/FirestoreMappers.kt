package com.augiearistitosudiarto.studysync.data.source.firebase

import com.augiearistitosudiarto.studysync.data.model.BoardColumn
import com.augiearistitosudiarto.studysync.data.model.Group
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.model.TaskPriority
import com.augiearistitosudiarto.studysync.data.model.User
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue

fun DocumentSnapshot.toUser(): User = User(
    uid = id,
    name = getString("name").orEmpty(),
    email = getString("email").orEmpty(),
    photoUrl = getString("photoUrl"),
    fcmToken = getString("fcmToken"),
    createdAt = getTimestamp("createdAt") ?: Timestamp.now(),
)

fun DocumentSnapshot.toGroup(): Group = Group(
    id = id,
    name = getString("name").orEmpty(),
    description = getString("description").orEmpty(),
    color = getString("color") ?: "#007AFF",
    inviteCode = getString("inviteCode").orEmpty(),
    createdBy = getString("createdBy").orEmpty(),
    members = (get("members") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
    admins = (get("admins") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
    createdAt = getTimestamp("createdAt") ?: Timestamp.now(),
    updatedAt = getTimestamp("updatedAt") ?: Timestamp.now(),
)

fun DocumentSnapshot.toBoardColumn(): BoardColumn = BoardColumn(
    id = id,
    name = getString("name").orEmpty(),
    order = getLong("order")?.toInt() ?: 0,
    createdAt = getTimestamp("createdAt") ?: Timestamp.now(),
)

fun DocumentSnapshot.toTask(): Task = Task(
    id = id,
    title = getString("title").orEmpty(),
    description = getString("description").orEmpty(),
    assignedTo = getString("assignedTo"),
    priority = TaskPriority.fromString(getString("priority")),
    deadline = getTimestamp("deadline"),
    attachments = (get("attachments") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
    createdBy = getString("createdBy").orEmpty(),
    createdAt = getTimestamp("createdAt") ?: Timestamp.now(),
    updatedAt = getTimestamp("updatedAt") ?: Timestamp.now(),
)

fun User.toMap(): Map<String, Any?> = mapOf(
    "name" to name,
    "email" to email,
    "photoUrl" to photoUrl,
    "fcmToken" to fcmToken,
    "createdAt" to createdAt,
)

fun Group.toMap(): Map<String, Any?> = mapOf(
    "name" to name,
    "description" to description,
    "color" to color,
    "inviteCode" to inviteCode,
    "createdBy" to createdBy,
    "members" to members,
    "admins" to admins,
    "createdAt" to createdAt,
    "updatedAt" to updatedAt,
)

fun BoardColumn.toMap(): Map<String, Any?> = mapOf(
    "name" to name,
    "order" to order,
    "createdAt" to createdAt,
)

fun Task.toMap(): Map<String, Any?> = mapOf(
    "title" to title,
    "description" to description,
    "assignedTo" to assignedTo,
    "priority" to priority.toFirestoreValue(),
    "deadline" to deadline,
    "attachments" to attachments,
    "createdBy" to createdBy,
    "createdAt" to createdAt,
    "updatedAt" to updatedAt,
)

fun fieldUpdatedAt(): Map<String, Any> = mapOf("updatedAt" to FieldValue.serverTimestamp())
