
package com.example.copera.data.model

import com.google.gson.annotations.SerializedName

// ==========================================
// STOK TERSEDIA
// ==========================================

data class StockOutAvailableStockResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: StockOutAvailableStockPagination? = null
)

data class StockOutAvailableStockPagination(
    val current_page: Int = 1,
    val data: List<StockOutAvailableStockItem> = emptyList(),
    val last_page: Int = 1,
    val per_page: Int = 15,
    val total: Int = 0
)

data class StockOutAvailableStockItem(
    val id: Int,
    val product_id: Int? = null,
    val warehouse_id: Int? = null,
    val batch_id: Int? = null,
    val stock_status: String? = null,
    val quantity: Double = 0.0,

    val product: StockOutProduct? = null,
    val warehouse: StockOutWarehouse? = null,
    val batch: StockOutBatch? = null
)

// ==========================================
// PRODUK, GUDANG, DAN BATCH
// ==========================================

data class StockOutProduct(
    val id: Int,
    val sku: String? = null,
    val name: String? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null,

    val unit: StockOutUnit? = null
)

data class StockOutWarehouse(
    val id: Int,
    val name: String? = null,
    val code: String? = null
)

data class StockOutBatch(
    val id: Int,
    val batch_number: String? = null,
    val batch_code: String? = null,
    val stock_in_detail: StockOutStockInDetail? = null
)

data class StockOutStockInDetail(
    val id: Int,
    val warehouse_id: Int? = null,
    val unit_id: Int? = null,
    val unit: StockOutUnit? = null
)

data class StockOutUnit(
    val id: Int,
    val name: String? = null,
    val symbol: String? = null
)


// ==========================================
// RIWAYAT BARANG KELUAR
// ==========================================

data class StockOutListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: StockOutPagination? = null
)

data class StockOutPagination(
    val current_page: Int = 1,
    val data: List<StockOutData> = emptyList(),
    val last_page: Int = 1,
    val per_page: Int = 15,
    val total: Int = 0
)

data class StockOutSingleResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: StockOutData? = null
)

data class StockOutData(
    val id: Int,
    val transaction_number: String? = null,
    val transaction_date: String? = null,
    val type: String? = null,
    val user_id: Int? = null,
    val reason: String? = null,
    val description: String? = null,

    val user: StockOutUser? = null,
    val details: List<StockOutDetailData> = emptyList()
)

data class StockOutUser(
    val id: Int,
    val name: String? = null,
    val email: String? = null
)

data class StockOutDetailData(
    val id: Int,
    val stock_out_id: Int? = null,
    val product_id: Int? = null,
    val warehouse_id: Int? = null,
    val batch_id: Int? = null,
    val unit_id: Int? = null,
    val quantity: Double = 0.0,
    val conversion_factor: Double = 1.0,
    val base_quantity: Double = 0.0,

    val product: StockOutProduct? = null,
    val warehouse: StockOutWarehouse? = null,
    val batch: StockOutBatch? = null,
    val unit: StockOutUnit? = null
)


// ==========================================
// REQUEST SIMPAN BARANG KELUAR
// ==========================================

data class StockOutRequest(
    val transaction_date: String,
    val type: String,
    val reason: String? = null,
    val description: String? = null,
    val details: List<StockOutDetailRequest>
)

data class StockOutDetailRequest(
    val product_id: Int,
    val warehouse_id: Int,
    val batch_id: Int,
    val unit_id: Int,
    val quantity: Double
)
