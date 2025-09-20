package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.domain.model.UserPreferences
import rmit.ad.labtest.domain.repository.MetricRepository
import rmit.ad.labtest.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class ThresholdBreachResult(
    val isBreached: Boolean,
    val breachedMetrics: List<BreachedMetric> = emptyList()
)

data class BreachedMetric(
    val metric: Metric,
    val threshold: Double,
    val breachType: BreachType
)

enum class BreachType {
    ABOVE_THRESHOLD,
    BELOW_THRESHOLD
}

class CheckThresholds @Inject constructor(
    private val metricRepository: MetricRepository,
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(): ThresholdBreachResult {
        val preferences = preferencesRepository.getUserPreferences().first()
        val latestMetrics = metricRepository.getLatestMetrics().first()
        
        val breachedMetrics = mutableListOf<BreachedMetric>()
        
        latestMetrics.forEach { metric ->
            val breach = checkMetricAgainstThreshold(metric, preferences)
            if (breach != null) {
                breachedMetrics.add(breach)
            }
        }
        
        return ThresholdBreachResult(
            isBreached = breachedMetrics.isNotEmpty(),
            breachedMetrics = breachedMetrics
        )
    }
    
    private fun checkMetricAgainstThreshold(
        metric: Metric, 
        preferences: UserPreferences
    ): BreachedMetric? {
        return when (metric.type) {
            MetricType.STEPS -> {
                if (metric.value < preferences.stepsThreshold) {
                    BreachedMetric(
                        metric = metric,
                        threshold = preferences.stepsThreshold.toDouble(),
                        breachType = BreachType.BELOW_THRESHOLD
                    )
                } else null
            }
            MetricType.HEART_RATE -> {
                if (metric.value > preferences.heartRateThreshold) {
                    BreachedMetric(
                        metric = metric,
                        threshold = preferences.heartRateThreshold.toDouble(),
                        breachType = BreachType.ABOVE_THRESHOLD
                    )
                } else null
            }
            MetricType.SLEEP -> {
                if (metric.value < preferences.sleepHoursThreshold) {
                    BreachedMetric(
                        metric = metric,
                        threshold = preferences.sleepHoursThreshold,
                        breachType = BreachType.BELOW_THRESHOLD
                    )
                } else null
            }
        }
    }
}