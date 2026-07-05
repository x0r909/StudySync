package com.augiearistitosudiarto.studysync.data.repository

import android.net.Uri
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.data.source.firebase.FirebaseStorageSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

interface StorageRepository {
    fun uploadFile(
        path: String,
        uri: Uri,
        onProgress: (Float) -> Unit = {},
    ): Flow<Resource<String>>
}

@Singleton
class StorageRepositoryImpl @Inject constructor(
    private val storageSource: FirebaseStorageSource,
) : StorageRepository {

    override fun uploadFile(
        path: String,
        uri: Uri,
        onProgress: (Float) -> Unit,
    ): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        storageSource.uploadFile(path, uri, onProgress).collect { result ->
            result.fold(
                onSuccess = { emit(Resource.Success(it)) },
                onFailure = { emit(Resource.Error(it.message ?: "Gagal mengunggah file", it)) },
            )
        }
    }
}
