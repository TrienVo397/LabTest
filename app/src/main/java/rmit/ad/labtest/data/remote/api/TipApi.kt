package rmit.ad.labtest.data.remote.api

import rmit.ad.labtest.data.remote.model.TipResponse
import retrofit2.http.GET

interface TipApi {
    @GET("advice")
    suspend fun getDailyTip(): TipResponse
}
