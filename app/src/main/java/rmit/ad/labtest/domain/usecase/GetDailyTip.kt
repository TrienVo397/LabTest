package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.HealthTip
import rmit.ad.labtest.domain.repository.TipRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDailyTip @Inject constructor(
    private val repository: TipRepository
) {
    suspend fun fetchNew(): HealthTip? {
        return repository.getDailyTip()
    }

    fun getCached(): Flow<HealthTip?> {
        return repository.getCachedTip()
    }
}
