package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.repository.MetricRepository
import javax.inject.Inject

class DeleteMetric @Inject constructor(
    private val repository: MetricRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteMetric(id)
    }
}