package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import javax.inject.Inject

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val errors: List<String>) : ValidationResult()
}

class ValidateMetric @Inject constructor() {
    
    operator fun invoke(metric: Metric): ValidationResult {
        val errors = mutableListOf<String>()
        
        // Validate metric value based on type
        when (metric.type) {
            MetricType.STEPS -> {
                if (metric.value < 0) {
                    errors.add("Steps cannot be negative")
                }
                if (metric.value > 100000) {
                    errors.add("Steps value seems unrealistic (max: 100,000)")
                }
            }
            MetricType.HEART_RATE -> {
                if (metric.value < 30) {
                    errors.add("Heart rate too low (min: 30 bpm)")
                }
                if (metric.value > 220) {
                    errors.add("Heart rate too high (max: 220 bpm)")
                }
            }
            MetricType.SLEEP -> {
                if (metric.value < 0) {
                    errors.add("Sleep hours cannot be negative")
                }
                if (metric.value > 24) {
                    errors.add("Sleep hours cannot exceed 24 hours")
                }
            }
        }
        
        // Validate timestamp (not in the future)
        val now = java.time.LocalDateTime.now()
        if (metric.timestamp.isAfter(now)) {
            errors.add("Metric timestamp cannot be in the future")
        }
        
        // Validate timestamp (not too old - more than 30 days)
        val thirtyDaysAgo = now.minusDays(30)
        if (metric.timestamp.isBefore(thirtyDaysAgo)) {
            errors.add("Metric timestamp cannot be more than 30 days old")
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
}