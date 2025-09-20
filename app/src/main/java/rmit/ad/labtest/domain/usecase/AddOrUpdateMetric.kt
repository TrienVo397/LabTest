package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.repository.MetricRepository
import javax.inject.Inject

class AddOrUpdateMetric @Inject constructor(
    private val repository: MetricRepository
) {
    suspend operator fun invoke(metric: Metric) {
        if (metric.id == 0L) {
            repository.insertMetric(metric)
        } else {
            repository.updateMetric(metric)
        }
    }
}
