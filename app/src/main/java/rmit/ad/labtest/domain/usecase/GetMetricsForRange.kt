package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.repository.MetricRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import javax.inject.Inject

class GetMetricsForRange @Inject constructor(
    private val repository: MetricRepository
) {
    operator fun invoke(startDate: LocalDateTime, endDate: LocalDateTime): Flow<List<Metric>> {
        return repository.getMetricsByDateRange(startDate, endDate)
    }
}
