package rmit.ad.labtest.domain.repository

import rmit.ad.labtest.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updateUserPreferences(preferences: UserPreferences)
    suspend fun updateTheme(isDarkTheme: Boolean)
    suspend fun updateThresholds(steps: Int, heartRate: Int, sleepHours: Double)
}
