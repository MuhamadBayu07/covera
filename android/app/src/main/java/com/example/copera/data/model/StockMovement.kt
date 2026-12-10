
package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

data class StockMovementResponse(
    val success: Boolean,
    val message: String?,
    val filters: Map<String, String?>?,

    // Laravel pagination response
    val data: StockMovementPagination?
)

data class StockMovementPagination(
    @SerializedName("current_page")
    val currentPage: Int?,

    @SerializedName("data")
    val movements: List<StockMovementItem>?,

    @SerializedName("last_page")
    val lastPage: Int?,

    @SerializedName("per_page")
    val perPage: Int?,

    @SerializedName("total")
    val total: Int?
)

data class StockMovementItem(
    val id: Int,

    @SerializedName("product_id")
    val productId: Int?,

    @SerializedName("warehouse_id")
    val warehouseId: Int?,

    @SerializedName("movement_type")
    val movementType: String,

    val quantity: Double,

    val notes: String?,

    @SerializedName("created_at")
    val createdAt: String?,

    val product: StockMovementProduct?,

    val warehouse: StockMovementWarehouse?
)

data class StockMovementProduct(
    val id: Int?,
    val sku: String?,
    val name: String?
)

data class StockMovementWarehouse(
    val id: Int?,
    val code: String?,
    val name: String?
)