package com.augiearistitosudiarto.studysync.data.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val fcmToken: String? = null, // stored in userPrivate/{uid}, not in users collection
    val createdAt: Timestamp = Timestamp.now(),
)
