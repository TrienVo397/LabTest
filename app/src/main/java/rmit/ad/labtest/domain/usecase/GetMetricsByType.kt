package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.domain.repository.MetricRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMetricsByType @Inject constructor(
    private val repository: MetricRepository
) {
    operator fun invoke(type: MetricType): Flow<List<Metric>> {
        return repository.getMetricsByType(type)
    }
}