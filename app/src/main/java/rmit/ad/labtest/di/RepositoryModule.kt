package rmit.ad.labtest.di

import rmit.ad.labtest.data.repository.MetricRepositoryImpl
import rmit.ad.labtest.data.repository.PreferencesRepositoryImpl
import rmit.ad.labtest.data.repository.TipRepositoryImpl
import rmit.ad.labtest.domain.repository.MetricRepository
import rmit.ad.labtest.domain.repository.PreferencesRepository
import rmit.ad.labtest.domain.repository.TipRepository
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
    abstract fun bindMetricRepository(
        metricRepositoryImpl: MetricRepositoryImpl
    ): MetricRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        preferencesRepositoryImpl: PreferencesRepositoryImpl
    ): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindTipRepository(
        tipRepositoryImpl: TipRepositoryImpl
    ): TipRepository
}
