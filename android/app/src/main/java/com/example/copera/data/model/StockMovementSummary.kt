package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

data class StockMovementSummaryResponse(
    val success: Boolean,
    val message: String?,
    val data: StockMovementSummary?
)

data class StockMovementSummary(
    @SerializedName("stock_in")
    val stockIn: Int = 0,

    @SerializedName("qc_pass")
    val qcPass: Int = 0,

    @SerializedName("qc_fail")
    val qcFail: Int = 0,

    @SerializedName("qc_reinspection")
    val qcReinspection: Int = 0,

    @SerializedName("stock_out")
    val stockOut: Int = 0,

    @SerializedName("stock_adjustment")
    val stockAdjustment: Int = 0
)