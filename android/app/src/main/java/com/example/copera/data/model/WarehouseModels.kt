
package com.example.copera.data.model

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class WarehouseData(
    val id: Int,
    val code: String,
    val name: String,
    val address: String?,
    val description: String?,

    @JsonAdapter(FlexibleBooleanAdapter::class)
    @SerializedName("is_active")
    val isActive: Boolean,

    @SerializedName("stock_balances")
    val stockBalances: List<WarehouseStockBalanceData>? = emptyList()
)

data class WarehouseStockBalanceData(
    val id: Int,

    @SerializedName("batch_id")
    val batchId: Int?,

    @SerializedName("stock_status")
    val stockStatus: String,

    val quantity: String,

    val product: WarehouseStockProductData?
)

data class WarehouseStockProductData(
    val id: Int,
    val name: String,
    val sku: String?
)

data class WarehouseRequest(
    val code: String,
    val name: String,
    val address: String?,
    val description: String?,

    @SerializedName("is_active")
    val isActive: Boolean
)

data class WarehouseListResponse(
    val success: Boolean,
    val message: String?,
    val data: WarehousePagination
)

data class WarehousePagination(
    @SerializedName("current_page")
    val currentPage: Int,

    @SerializedName("last_page")
    val lastPage: Int,

    val data: List<WarehouseData>
)

data class WarehouseSingleResponse(
    val success: Boolean,
    val message: String?,
    val data: WarehouseData?
)
