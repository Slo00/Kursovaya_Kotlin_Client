package com.example.musicapp.di

import com.example.musicapp.data.repository.AuthRepositoryImpl
import com.example.musicapp.data.repository.MusicRepositoryImpl
import com.example.musicapp.data.repository.SearchHistoryRepositoryImpl
import com.example.musicapp.domain.repository.AuthRepository
import com.example.musicapp.domain.repository.MusicRepository
import com.example.musicapp.domain.repository.SearchHistoryRepository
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
    abstract fun bindMusicRepository(impl: MusicRepositoryImpl): MusicRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(
        impl: SearchHistoryRepositoryImpl
    ): SearchHistoryRepository
}
