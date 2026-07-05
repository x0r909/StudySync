package com.augiearistitosudiarto.studysync.data.source.firebase

import android.net.Uri
import com.augiearistitosudiarto.studysync.core.utils.mapStorageError
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseStorageSource @Inject constructor(
    private val storage: FirebaseStorage,
) {
    fun uploadFile(
        path: String,
        uri: Uri,
        onProgress: (Float) -> Unit = {},
    ): Flow<Result<String>> = flow {
        try {
            val ref = storage.reference.child(path)
            val uploadTask = ref.putFile(uri)
            uploadTask.addOnProgressListener { snapshot ->
                val progress = snapshot.bytesTransferred.toFloat() / snapshot.totalByteCount
                onProgress(progress)
            }
            uploadTask.await()
            val url = ref.downloadUrl.await().toString()
            emit(Result.success(url))
        } catch (e: Exception) {
            emit(Result.failure(IllegalStateException(mapStorageError(e.message, e))))
        }
    }
}
