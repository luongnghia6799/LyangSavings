package com.lyang.savings.data.remote

import com.google.gson.annotations.SerializedName

data class BankListResponse(
    @SerializedName("code") val code: String,
    @SerializedName("desc") val desc: String,
    @SerializedName("data") val data: List<BankDto>?
)

data class BankDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("bin") val bin: String,
    @SerializedName("shortName") val shortName: String,
    @SerializedName("logo") val logo: String,
    @SerializedName("transferSupported") val transferSupported: Int,
    @SerializedName("lookupSupported") val lookupSupported: Int
)
