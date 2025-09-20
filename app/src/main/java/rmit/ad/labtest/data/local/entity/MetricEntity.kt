package rmit.ad.labtest.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import rmit.ad.labtest.domain.model.MetricType
import java.time.LocalDateTime

@Entity(tableName = "metrics")
data class MetricEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: MetricType,
    val value: Double,
    val timestamp: LocalDateTime
)
