package rmit.ad.labtest.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import rmit.ad.labtest.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferenceKeys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val STEPS_THRESHOLD = intPreferencesKey("steps_threshold")
        val HEART_RATE_THRESHOLD = intPreferencesKey("heart_rate_threshold")
        val SLEEP_HOURS_THRESHOLD = doublePreferencesKey("sleep_hours_threshold")
    }

    fun getUserPreferences(): Flow<UserPreferences> {
        return dataStore.data.map { preferences ->
            UserPreferences(
                isDarkTheme = preferences[PreferenceKeys.IS_DARK_THEME] ?: false,
                stepsThreshold = preferences[PreferenceKeys.STEPS_THRESHOLD] ?: 10000,
                heartRateThreshold = preferences[PreferenceKeys.HEART_RATE_THRESHOLD] ?: 100,
                sleepHoursThreshold = preferences[PreferenceKeys.SLEEP_HOURS_THRESHOLD] ?: 8.0
            )
        }
    }

    suspend fun updateUserPreferences(preferences: UserPreferences) {
        dataStore.edit { prefs ->
            prefs[PreferenceKeys.IS_DARK_THEME] = preferences.isDarkTheme
            prefs[PreferenceKeys.STEPS_THRESHOLD] = preferences.stepsThreshold
            prefs[PreferenceKeys.HEART_RATE_THRESHOLD] = preferences.heartRateThreshold
            prefs[PreferenceKeys.SLEEP_HOURS_THRESHOLD] = preferences.sleepHoursThreshold
        }
    }

    suspend fun updateTheme(isDarkTheme: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.IS_DARK_THEME] = isDarkTheme
        }
    }

    suspend fun updateThresholds(steps: Int, heartRate: Int, sleepHours: Double) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.STEPS_THRESHOLD] = steps
            preferences[PreferenceKeys.HEART_RATE_THRESHOLD] = heartRate
            preferences[PreferenceKeys.SLEEP_HOURS_THRESHOLD] = sleepHours
        }
    }
}
