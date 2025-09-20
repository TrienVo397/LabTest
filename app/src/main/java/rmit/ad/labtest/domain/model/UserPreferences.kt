package rmit.ad.labtest.domain.model

data class UserPreferences(
    val isDarkTheme: Boolean = false,
    val stepsThreshold: Int = 10000,
    val heartRateThreshold: Int = 100,
    val sleepHoursThreshold: Double = 8.0
)
