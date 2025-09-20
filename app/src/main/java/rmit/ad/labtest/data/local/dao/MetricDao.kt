package rmit.ad.labtest.data.local.dao

import androidx.room.*
import rmit.ad.labtest.data.local.entity.MetricEntity
import rmit.ad.labtest.domain.model.MetricType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface MetricDao {
    @Insert
    suspend fun insertMetric(metric: MetricEntity): Long

    @Update
    suspend fun updateMetric(metric: MetricEntity)

    @Delete
    suspend fun deleteMetric(metric: MetricEntity)

    @Query("DELETE FROM metrics WHERE id = :id")
    suspend fun deleteMetricById(id: Long)

    @Query("SELECT * FROM metrics ORDER BY timestamp DESC")
    fun getAllMetrics(): Flow<List<MetricEntity>>

    @Query("SELECT * FROM metrics WHERE type = :type ORDER BY timestamp DESC")
    fun getMetricsByType(type: MetricType): Flow<List<MetricEntity>>

    @Query("SELECT * FROM metrics WHERE timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    fun getMetricsByDateRange(startDate: LocalDateTime, endDate: LocalDateTime): Flow<List<MetricEntity>>

    @Query("SELECT * FROM metrics WHERE type = :type ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestMetricByType(type: MetricType): MetricEntity?

    @Query("""
        SELECT * FROM metrics m1 
        WHERE m1.timestamp = (
            SELECT MAX(m2.timestamp) 
            FROM metrics m2 
            WHERE m2.type = m1.type
        ) 
        ORDER BY m1.type
    """)
    fun getLatestMetrics(): Flow<List<MetricEntity>>
}
