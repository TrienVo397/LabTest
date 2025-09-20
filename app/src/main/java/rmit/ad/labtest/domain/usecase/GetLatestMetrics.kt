package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.repository.MetricRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLatestMetrics @Inject constructor(
    private val repository: MetricRepository
) {
    operator fun invoke(): Flow<List<Metric>> {
        return repository.getLatestMetrics()
    }
}
