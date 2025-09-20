package rmit.ad.labtest.di

import android.content.Context
import androidx.room.Room
import rmit.ad.labtest.data.local.dao.MetricDao
import rmit.ad.labtest.data.local.db.HealthDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideHealthDatabase(@ApplicationContext context: Context): HealthDatabase {
        return Room.databaseBuilder(
            context,
            HealthDatabase::class.java,
            "health_database"
        ).build()
    }

    @Provides
    fun provideMetricDao(database: HealthDatabase): MetricDao {
        return database.metricDao()
    }
}
