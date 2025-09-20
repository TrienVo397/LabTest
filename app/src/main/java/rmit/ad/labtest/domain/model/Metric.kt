package rmit.ad.labtest.domain.model

import java.time.LocalDateTime

data class Metric(
    val id: Long = 0,
    val type: MetricType,
    val value: Double,
    val timestamp: LocalDateTime
)

enum class MetricType {
    STEPS,
    HEART_RATE,
    SLEEP
}
