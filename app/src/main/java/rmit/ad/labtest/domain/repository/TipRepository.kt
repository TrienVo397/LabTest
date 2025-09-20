package rmit.ad.labtest.domain.repository

import rmit.ad.labtest.domain.model.HealthTip
import kotlinx.coroutines.flow.Flow

interface TipRepository {
    suspend fun getDailyTip(): HealthTip?
    fun getCachedTip(): Flow<HealthTip?>
    suspend fun cacheTip(tip: HealthTip)
}
