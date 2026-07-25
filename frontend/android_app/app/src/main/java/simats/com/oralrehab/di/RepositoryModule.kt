package simats.com.oralrehab.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import simats.com.oralrehab.data.repository.OralRehabRepositoryImpl
import simats.com.oralrehab.domain.repository.OralRehabRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOralRehabRepository(
        oralRehabRepositoryImpl: OralRehabRepositoryImpl
    ): OralRehabRepository
}
