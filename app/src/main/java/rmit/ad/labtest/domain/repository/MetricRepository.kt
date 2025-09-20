package rmit.ad.labtest.domain.repository

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface MetricRepository {
    suspend fun insertMetric(metric: Metric)
    suspend fun updateMetric(metric: Metric)
    suspend fun deleteMetric(id: Long)
    fun getAllMetrics(): Flow<List<Metric>>
    fun getMetricsByType(type: MetricType): Flow<List<Metric>>
    fun getMetricsByDateRange(startDate: LocalDateTime, endDate: LocalDateTime): Flow<List<Metric>>
    suspend fun getLatestMetricByType(type: MetricType): Metric?
    fun getLatestMetrics(): Flow<List<Metric>>
}
