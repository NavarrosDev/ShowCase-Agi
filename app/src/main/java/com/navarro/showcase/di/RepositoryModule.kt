package com.navarro.showcase.di

import com.navarro.showcase.data.repository.TvShowRepositoryImpl
import com.navarro.showcase.domain.repository.TvShowRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindTvShowRepository(impl: TvShowRepositoryImpl): TvShowRepository
}
