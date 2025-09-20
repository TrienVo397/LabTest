package rmit.ad.labtest.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class TipResponse(
    val slip: TipDto
)

@Serializable
data class TipDto(
    val id: Int,
    val advice: String
)
