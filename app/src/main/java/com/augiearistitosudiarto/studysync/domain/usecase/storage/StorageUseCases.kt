package com.augiearistitosudiarto.studysync.domain.usecase.storage

import android.net.Uri
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.sanitizeStorageFilename
import com.augiearistitosudiarto.studysync.data.repository.StorageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UploadFileUseCase @Inject constructor(
    private val storageRepository: StorageRepository,
) {
    operator fun invoke(
        path: String,
        uri: Uri,
        onProgress: (Float) -> Unit = {},
    ): Flow<Resource<String>> = storageRepository.uploadFile(path, uri, onProgress)
}

class UploadAvatarUseCase @Inject constructor(
    private val uploadFileUseCase: UploadFileUseCase,
) {
    operator fun invoke(uid: String, uri: Uri): Flow<Resource<String>> =
        uploadFileUseCase("avatars/$uid/avatar.jpg", uri)
}

class UploadTaskAttachmentUseCase @Inject constructor(
    private val uploadFileUseCase: UploadFileUseCase,
) {
    operator fun invoke(
        groupId: String,
        taskId: String,
        filename: String,
        uri: Uri,
        onProgress: (Float) -> Unit = {},
    ): Flow<Resource<String>> {
        val safeName = sanitizeStorageFilename(filename)
        return uploadFileUseCase("attachments/$groupId/$taskId/$safeName", uri, onProgress)
    }
}
