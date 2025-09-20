package rmit.ad.labtest.data.repository

import rmit.ad.labtest.data.local.prefs.PreferencesDataSource
import rmit.ad.labtest.domain.model.UserPreferences
import rmit.ad.labtest.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val preferencesDataSource: PreferencesDataSource
) : PreferencesRepository {

    override fun getUserPreferences(): Flow<UserPreferences> {
        return preferencesDataSource.getUserPreferences()
    }

    override suspend fun updateUserPreferences(preferences: UserPreferences) {
        preferencesDataSource.updateUserPreferences(preferences)
    }

    override suspend fun updateTheme(isDarkTheme: Boolean) {
        preferencesDataSource.updateTheme(isDarkTheme)
    }

    override suspend fun updateThresholds(steps: Int, heartRate: Int, sleepHours: Double) {
        preferencesDataSource.updateThresholds(steps, heartRate, sleepHours)
    }
}
