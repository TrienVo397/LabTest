package rmit.ad.labtest.domain.model

data class HealthTip(
    val id: Int,
    val advice: String,
    val cachedAt: Long = System.currentTimeMillis()
)
