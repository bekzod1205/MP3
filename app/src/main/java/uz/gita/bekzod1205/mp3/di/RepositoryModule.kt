package uz.gita.bekzod1205.mp3.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uz.gita.bekzod1205.mp3.data.repository.AppRepositoryImpl
import uz.gita.bekzod1205.mp3.domain.repository.AppRepository


@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun provideAppRepository(impl: AppRepositoryImpl): AppRepository
}