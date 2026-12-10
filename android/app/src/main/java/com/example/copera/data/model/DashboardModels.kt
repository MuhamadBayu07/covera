
package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    val success: Boolean,
    val message: String?,
    val data: DashboardData?
)

data class DashboardData(
    @SerializedName("total_products")
    val totalProducts: Int,

    @SerializedName("active_products")
    val activeProducts: Int,

    @SerializedName("total_warehouses")
    val totalWarehouses: Int,

    @SerializedName("active_warehouses")
    val activeWarehouses: Int,

    @SerializedName("stock_summary")
    val stockSummary: DashboardStockSummary,

    @SerializedName("today_transactions")
    val todayTransactions: DashboardTodayTransactions
)

data class DashboardStockSummary(
    @SerializedName("awaiting_qc")
    val awaitingQc: Double,

    @SerializedName("awaiting_qc_by_unit")
    val awaitingQcByUnit: List<DashboardQcUnitSummary> = emptyList(),

    val available: Double,

    val failed: Double,

    val reinspection: Double,

    @SerializedName("batch_summary")
    val batchSummary: DashboardQcBatchSummary = DashboardQcBatchSummary()
)

data class DashboardQcUnitSummary(
    @SerializedName("unit_id")
    val unitId: Int,

    @SerializedName("unit_name")
    val unitName: String? = null,

    @SerializedName("unit_symbol")
    val unitSymbol: String? = null,

    @SerializedName("total_batches")
    val totalBatches: Int = 0,

    @SerializedName("total_quantity")
    val totalQuantity: Double = 0.0
)

data class DashboardQcBatchSummary(
    @SerializedName("awaiting_qc")
    val awaitingQc: Int = 0,

    val available: Int = 0,

    val failed: Int = 0,

    val reinspection: Int = 0,

    val total: Int = 0
)

data class DashboardTodayTransactions(
    @SerializedName("stock_in")
    val stockIn: Int,

    @SerializedName("stock_out")
    val stockOut: Int
)
