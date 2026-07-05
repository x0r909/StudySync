package com.augiearistitosudiarto.studysync.di

import com.augiearistitosudiarto.studysync.data.repository.AuthRepository
import com.augiearistitosudiarto.studysync.data.repository.AuthRepositoryImpl
import com.augiearistitosudiarto.studysync.data.repository.GroupRepository
import com.augiearistitosudiarto.studysync.data.repository.GroupRepositoryImpl
import com.augiearistitosudiarto.studysync.data.repository.StorageRepository
import com.augiearistitosudiarto.studysync.data.repository.StorageRepositoryImpl
import com.augiearistitosudiarto.studysync.data.repository.TaskRepository
import com.augiearistitosudiarto.studysync.data.repository.TaskRepositoryImpl
import com.augiearistitosudiarto.studysync.data.repository.UserRepository
import com.augiearistitosudiarto.studysync.data.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGroupRepository(impl: GroupRepositoryImpl): GroupRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindStorageRepository(impl: StorageRepositoryImpl): StorageRepository
}
