package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

// =========================
// REQUEST: SIMPAN PENYESUAIAN
// =========================

data class StockAdjustmentRequest(
    @SerializedName("transaction_date")
    val transactionDate: String,

    val reason: String,

    val description: String? = null,

    val details: List<StockAdjustmentDetailRequest>
)

data class StockAdjustmentDetailRequest(
    @SerializedName("product_id")
    val productId: Int,

    @SerializedName("warehouse_id")
    val warehouseId: Int,

    @SerializedName("batch_id")
    val batchId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    @SerializedName("physical_quantity")
    val physicalQuantity: Double
)

// =========================
// RESPONSE: DAFTAR PENYESUAIAN
// =========================

data class StockAdjustmentListResponse(
    val success: Boolean,
    val message: String? = null,
    val data: StockAdjustmentPagination? = null
)

data class StockAdjustmentPagination(
    val current_page: Int = 1,
    val last_page: Int = 1,
    val per_page: Int = 15,
    val total: Int = 0,
    val data: List<StockAdjustment> = emptyList()
)

// =========================
// RESPONSE: DETAIL PENYESUAIAN
// =========================

data class StockAdjustmentDetailResponse(
    val success: Boolean,
    val message: String? = null,
    val data: StockAdjustment? = null
)

data class StockAdjustment(
    val id: Int,
    val transaction_number: String,
    val transaction_date: String,
    val reason: String,
    val description: String? = null,
    val user: StockAdjustmentUser? = null,
    val details: List<StockAdjustmentItem> = emptyList()
)

data class StockAdjustmentUser(
    val id: Int,
    val name: String? = null
)

data class StockAdjustmentItem(
    val id: Int,
    val product_id: Int,
    val warehouse_id: Int,
    val batch_id: Int,
    val unit_id: Int,

    val system_quantity: Double,
    val physical_quantity: Double,
    val difference_quantity: Double,

    val conversion_factor: Double,
    val base_system_quantity: Double,
    val base_physical_quantity: Double,
    val base_difference_quantity: Double,

    val product: StockAdjustmentProduct? = null,
    val warehouse: StockAdjustmentWarehouse? = null,
    val batch: StockAdjustmentBatch? = null,
    val unit: StockAdjustmentUnit? = null
)

data class StockAdjustmentProduct(
    val id: Int,
    val sku: String? = null,
    val name: String
)

data class StockAdjustmentWarehouse(
    val id: Int,
    val name: String,
    val code: String? = null
)

data class StockAdjustmentBatch(
    val id: Int,
    val batch_number: String? = null,
    val batch_code: String? = null
)

data class StockAdjustmentUnit(
    val id: Int,
    val name: String? = null,
    val symbol: String? = null
)

// =========================
// RESPONSE: API UMUM
// =========================

data class StockAdjustmentCreateResponse(
    val success: Boolean,
    val message: String? = null,
    val data: StockAdjustment? = null
)
