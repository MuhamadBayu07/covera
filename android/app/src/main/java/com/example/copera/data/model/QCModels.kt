
package com.example.copera.data.model

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

// ========================================
// REQUEST PEMERIKSAAN QC
// ========================================

data class QCInspectionRequest(
    @SerializedName("batch_id")
    val batchId: Int,

    @SerializedName("inspection_stage")
    val inspectionStage: String,

    @SerializedName("inspection_date")
    val inspectionDate: String,

    @SerializedName("inspected_quantity")
    val inspectedQuantity: Double,

    @SerializedName("passed_quantity")
    val passedQuantity: Double,

    @SerializedName("failed_quantity")
    val failedQuantity: Double,

    @SerializedName("reinspection_quantity")
    val reinspectionQuantity: Double,

    val notes: String? = null
)

// ========================================
// RESPONSE ANTREAN QC
// ========================================

data class QCPendingListResponse(
    val success: Boolean,
    val message: String?,

    @SerializedName("unit_groups")
    val unitGroups: List<QCUnitGroup> = emptyList(),

    @SerializedName("summary")
    val summary: QCPendingSummary? = null,

    val filters: QCPendingFilters? = null,

    val data: QCPendingPagination
)

// ========================================
// RINGKASAN JUMLAH ANTREAN QC
// ========================================

data class QCPendingSummary(
    @SerializedName("total_batches")
    val totalBatches: Int = 0,

    @SerializedName("initial_batches")
    val initialBatches: Int = 0,

    @SerializedName("reinspection_batches")
    val reinspectionBatches: Int = 0
)

// ========================================
// KELOMPOK SATUAN ANTREAN QC
// ========================================

data class QCUnitGroup(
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

// ========================================
// FILTER ANTREAN QC
// ========================================

data class QCPendingFilters(
    val search: String? = null,

    @SerializedName("unit_id")
    val unitId: String? = null,

    @SerializedName("status")
    val status: String? = null
)

// ========================================
// PAGINATION ANTREAN QC
// ========================================

data class QCPendingPagination(
    @SerializedName("current_page")
    val currentPage: Int = 1,

    @SerializedName("last_page")
    val lastPage: Int = 1,

    @SerializedName("per_page")
    val perPage: Int = 10,

    val total: Int = 0,

    val from: Int? = null,

    val to: Int? = null,

    @SerializedName("next_page_url")
    val nextPageUrl: String? = null,

    @SerializedName("prev_page_url")
    val prevPageUrl: String? = null,

    val data: List<QCPendingData> = emptyList()
)

// ========================================
// DATA BATCH ANTREAN QC
// ========================================

data class QCPendingData(
    val id: Int,

    @SerializedName("product_id")
    val productId: Int,

    @SerializedName("warehouse_id")
    val warehouseId: Int,

    @SerializedName("batch_id")
    val batchId: Int,

    @SerializedName("stock_status")
    val stockStatus: String,

    val quantity: Double = 0.0,

    val product: QCPendingProduct? = null,

    val warehouse: QCPendingWarehouse? = null,

    val batch: QCPendingBatch? = null
)

// ========================================
// PRODUK
// ========================================

data class QCPendingProduct(
    val id: Int,

    val categoryId: Int? = null,

    @SerializedName("category_id")
    val categoryIdApi: Int? = null,

    @SerializedName("unit_id")
    val unitId: Int? = null,

    val sku: String? = null,

    val name: String? = null,

    val description: String? = null,

    val image: String? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @JsonAdapter(FlexibleBooleanAdapter::class)
    @SerializedName("is_active")
    val isActive: Boolean? = null,

    val unit: QCPendingUnit? = null
)

// ========================================
// SATUAN PRODUK
// ========================================

data class QCPendingUnit(
    val id: Int,

    val name: String? = null,

    val symbol: String? = null
)

// ========================================
// GUDANG
// ========================================

data class QCPendingWarehouse(
    val id: Int,

    val code: String? = null,

    val name: String? = null
)

// ========================================
// BATCH
// ========================================

data class QCPendingBatch(
    val id: Int,

    @SerializedName("stock_in_detail_id")
    val stockInDetailId: Int? = null,

    @SerializedName("product_id")
    val productId: Int? = null,

    @SerializedName("batch_number")
    val batchNumber: String? = null,

    @SerializedName("received_date")
    val receivedDate: String? = null,

    @SerializedName("expired_date")
    val expiredDate: String? = null
)

// ========================================
// RESPONSE RIWAYAT QC
// ========================================

data class QCInspectionListResponse(
    val success: Boolean,

    val message: String?,

    val data: QCInspectionPagination
)

data class QCInspectionPagination(
    @SerializedName("current_page")
    val currentPage: Int = 1,

    @SerializedName("last_page")
    val lastPage: Int = 1,

    val data: List<QCInspectionData> = emptyList()
)

// ========================================
// RESPONSE DETAIL QC
// ========================================

data class QCInspectionSingleResponse(
    val success: Boolean,

    val message: String?,

    val data: QCInspectionData?
)

// ========================================
// DATA RIWAYAT / DETAIL QC
// ========================================

data class QCInspectionData(
    val id: Int,

    @SerializedName("batch_id")
    val batchId: Int,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("inspection_date")
    val inspectionDate: String? = null,

    @SerializedName("inspection_stage")
    val inspectionStage: String? = null,

    @SerializedName("inspected_quantity")
    val inspectedQuantity: Double = 0.0,

    @SerializedName("passed_quantity")
    val passedQuantity: Double = 0.0,

    @SerializedName("failed_quantity")
    val failedQuantity: Double = 0.0,

    @SerializedName("reinspection_quantity")
    val reinspectionQuantity: Double = 0.0,

    val notes: String? = null,

    val batch: QCInspectionBatch? = null,

    val user: QCInspectionUser? = null
)

// ========================================
// BATCH RIWAYAT QC
// ========================================

data class QCInspectionBatch(
    val id: Int,

    @SerializedName("batch_number")
    val batchNumber: String? = null,

    val product: QCPendingProduct? = null
)

// ========================================
// PENGGUNA
// ========================================

data class QCInspectionUser(
    val id: Int,

    val name: String? = null,

    val email: String? = null
)
