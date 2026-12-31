package com.lyang.savings.data.remote

import retrofit2.http.GET

interface VietQrApi {
    @GET("v2/banks")
    suspend fun getBanks(): BankListResponse
    
    companion object {
        const val BASE_URL = "https://api.vietqr.io/"
    }
}
