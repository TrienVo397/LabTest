package rmit.ad.labtest.data.repository

import rmit.ad.labtest.data.local.dao.MetricDao
import rmit.ad.labtest.data.local.entity.MetricEntity
import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.domain.repository.MetricRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MetricRepositoryImpl @Inject constructor(
    private val metricDao: MetricDao
) : MetricRepository {

    override suspend fun insertMetric(metric: Metric) {
        metricDao.insertMetric(metric.toEntity())
    }

    override suspend fun updateMetric(metric: Metric) {
        metricDao.updateMetric(metric.toEntity())
    }

    override suspend fun deleteMetric(id: Long) {
        metricDao.deleteMetricById(id)
    }

    override fun getAllMetrics(): Flow<List<Metric>> {
        return metricDao.getAllMetrics().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMetricsByType(type: MetricType): Flow<List<Metric>> {
        return metricDao.getMetricsByType(type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMetricsByDateRange(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<Metric>> {
        return metricDao.getMetricsByDateRange(startDate, endDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getLatestMetricByType(type: MetricType): Metric? {
        return metricDao.getLatestMetricByType(type)?.toDomain()
    }

    override fun getLatestMetrics(): Flow<List<Metric>> {
        return metricDao.getLatestMetrics().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // Extension functions for mapping between domain and data layers
    private fun Metric.toEntity(): MetricEntity {
        return MetricEntity(
            id = this.id,
            type = this.type,
            value = this.value,
            timestamp = this.timestamp
        )
    }

    private fun MetricEntity.toDomain(): Metric {
        return Metric(
            id = this.id,
            type = this.type,
            value = this.value,
            timestamp = this.timestamp
        )
    }
}
