package rmit.ad.labtest.data.repository

import rmit.ad.labtest.data.remote.api.TipApi
import rmit.ad.labtest.data.remote.model.TipDto
import rmit.ad.labtest.domain.model.HealthTip
import rmit.ad.labtest.domain.repository.TipRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TipRepositoryImpl @Inject constructor(
    private val tipApi: TipApi,
    private val dataStore: DataStore<Preferences>
) : TipRepository {

    private object CacheKeys {
        val TIP_ID = intPreferencesKey("cached_tip_id")
        val TIP_ADVICE = stringPreferencesKey("cached_tip_advice")
        val TIP_CACHED_AT = longPreferencesKey("cached_tip_at")
    }

    override suspend fun getDailyTip(): HealthTip? {
        return try {
            val response = tipApi.getDailyTip()
            val tip = response.slip.toDomain()
            cacheTip(tip)
            tip
        } catch (e: Exception) {
            null
        }
    }

    override fun getCachedTip(): Flow<HealthTip?> {
        return dataStore.data.map { preferences ->
            val id = preferences[CacheKeys.TIP_ID]
            val advice = preferences[CacheKeys.TIP_ADVICE]
            val cachedAt = preferences[CacheKeys.TIP_CACHED_AT]

            if (id != null && advice != null && cachedAt != null) {
                HealthTip(id = id, advice = advice, cachedAt = cachedAt)
            } else {
                null
            }
        }
    }

    override suspend fun cacheTip(tip: HealthTip) {
        dataStore.edit { preferences ->
            preferences[CacheKeys.TIP_ID] = tip.id
            preferences[CacheKeys.TIP_ADVICE] = tip.advice
            preferences[CacheKeys.TIP_CACHED_AT] = tip.cachedAt
        }
    }

    private fun TipDto.toDomain(): HealthTip {
        return HealthTip(
            id = this.id,
            advice = this.advice,
            cachedAt = System.currentTimeMillis()
        )
    }
}
