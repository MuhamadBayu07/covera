package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

data class StockInRequest(
    @SerializedName("supplier_name")
    val supplierName: String? = null,

    @SerializedName("transaction_date")
    val transactionDate: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("details")
    val details: List<StockInDetailRequest>
)

data class StockInDetailRequest(
    @SerializedName("product_id")
    val productId: Int,

    @SerializedName("warehouse_id")
    val warehouseId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    @SerializedName("quantity")
    val quantity: Double,

    @SerializedName("conversion_factor")
    val conversionFactor: Double = 1.0
)

data class StockInListResponse(
    val success: Boolean,
    val message: String?,
    val data: StockInPagination
)

data class StockInPagination(
    @SerializedName("current_page")
    val currentPage: Int = 1,

    @SerializedName("last_page")
    val lastPage: Int = 1,

    val data: List<StockInData> = emptyList()
)

data class StockInSingleResponse(
    val success: Boolean,
    val message: String?,
    val data: StockInData?
)

data class StockInData(
    val id: Int,

    @SerializedName("transaction_number")
    val transactionNumber: String? = null,

    @SerializedName("supplier_name")
    val supplierName: String? = null,

    @SerializedName("transaction_date")
    val transactionDate: String? = null,

    val description: String? = null,

    val details: List<StockInDetailData> = emptyList()
)

data class StockInDetailData(
    val id: Int,

    @SerializedName("product_id")
    val productId: Int? = null,

    @SerializedName("warehouse_id")
    val warehouseId: Int? = null,

    @SerializedName("unit_id")
    val unitId: Int? = null,

    val product: StockInProductData? = null,
    val warehouse: StockInWarehouseData? = null,
    val unit: StockInUnitData? = null,

    val quantity: Double = 0.0,

    @SerializedName("conversion_factor")
    val conversionFactor: Double = 1.0,

    @SerializedName("base_quantity")
    val baseQuantity: Double = 0.0,

    val batch: StockInBatchData? = null
)

data class StockInProductData(
    val id: Int,
    val sku: String? = null,
    val name: String? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null
)

data class StockInWarehouseData(
    val id: Int,
    val code: String? = null,
    val name: String? = null
)

data class StockInUnitData(
    val id: Int,
    val name: String? = null,
    val symbol: String? = null
)

data class StockInBatchData(
    val id: Int,

    @SerializedName("batch_number")
    val batchNumber: String? = null,

    @SerializedName("received_date")
    val receivedDate: String? = null,

    @SerializedName("expired_date")
    val expiredDate: String? = null
)