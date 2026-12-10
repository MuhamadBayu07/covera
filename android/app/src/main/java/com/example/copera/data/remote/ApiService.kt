
package com.example.copera.data.remote

import com.example.copera.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==============================
    // AUTHENTICATION
    // ==============================

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // ==============================
    // DASHBOARD
    // ==============================

    @GET("dashboard")
    suspend fun getDashboard(): Response<DashboardResponse>


    // ==============================
    // PRODUCTS
    // ==============================

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): Response<ProductListResponse>

    @GET("categories")
    suspend fun getCategories(): Response<CategoryListResponse>

    @GET("units")
    suspend fun getUnits(): Response<UnitListResponse>

    @GET("products/{id}")
    suspend fun getProductDetail(
        @Path("id") id: Int
    ): Response<ProductSingleResponse>

    // Membuat produk reguler (endpoint lama).
    @Multipart
    @POST("products")
    suspend fun createProductMultipart(
        @Part("category_id") categoryId: RequestBody,
        @Part("unit_id") unitId: RequestBody,
        @Part("sku") sku: RequestBody,
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("is_active") isActive: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<ProductSingleResponse>

    // Membuat produk sekaligus konversi satuan
    // dan stok awal (opsional).
    @Multipart
    @POST("products/with-initial-stock")
    suspend fun createProductWithInitialStock(
        @Part("category_id") categoryId: RequestBody,
        @Part("unit_id") unitId: RequestBody,
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("is_active") isActive: RequestBody,

        // Atribut tambahan produk
        @Part("brand") brand: RequestBody?,
        @Part("model") model: RequestBody?,
        @Part("type") type: RequestBody?,
        @Part("color") color: RequestBody?,
        @Part("size") size: RequestBody?,
        @Part("specifications") specifications: RequestBody?,

        // Data konversi satuan berbentuk JSON
        @Part("unit_conversions") unitConversions: RequestBody,

        // Data stok awal berbentuk JSON (opsional)
        @Part("initial_stock") initialStock: RequestBody?,

        // Foto produk (opsional)
        @Part image: MultipartBody.Part?
    ): Response<ProductWithInitialStockResponse>

    @Multipart
    @POST("products/{id}")
    suspend fun updateProductMultipart(
        @Path("id") id: Int,
        @Part("_method") method: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("unit_id") unitId: RequestBody,
        @Part("sku") sku: RequestBody,
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("is_active") isActive: RequestBody,
        @Part("remove_image") removeImage: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<ProductSingleResponse>

    @DELETE("products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: Int
    ): Response<ApiMessageResponse>


    // ==============================
    // PRODUCT UNIT CONVERSIONS
    // ==============================

    @GET("products/{productId}/unit-conversions")
    suspend fun getProductUnitConversions(
        @Path("productId") productId: Int
    ): Response<ProductUnitConversionsResponse>

    @POST("products/{productId}/unit-conversions")
    suspend fun createProductUnitConversion(
        @Path("productId") productId: Int,
        @Body request: ProductUnitConversionRequest
    ): Response<ProductUnitConversionSingleResponse>

    @PUT("products/{productId}/unit-conversions/{conversionId}")
    suspend fun updateProductUnitConversion(
        @Path("productId") productId: Int,
        @Path("conversionId") conversionId: Int,
        @Body request: ProductUnitConversionRequest
    ): Response<ProductUnitConversionSingleResponse>

    @DELETE("products/{productId}/unit-conversions/{conversionId}")
    suspend fun deleteProductUnitConversion(
        @Path("productId") productId: Int,
        @Path("conversionId") conversionId: Int
    ): Response<ApiMessageResponse>


    // ==============================
    // WAREHOUSES
    // ==============================

    @GET("warehouses")
    suspend fun getWarehouses(
        @Query("page") page: Int = 1
    ): Response<WarehouseListResponse>

    @GET("warehouses/{id}")
    suspend fun getWarehouseDetail(
        @Path("id") id: Int
    ): Response<WarehouseSingleResponse>

    @POST("warehouses")
    suspend fun createWarehouse(
        @Body request: WarehouseRequest
    ): Response<WarehouseSingleResponse>

    @PUT("warehouses/{id}")
    suspend fun updateWarehouse(
        @Path("id") id: Int,
        @Body request: WarehouseRequest
    ): Response<WarehouseSingleResponse>

    @DELETE("warehouses/{id}")
    suspend fun deleteWarehouse(
        @Path("id") id: Int
    ): Response<ApiMessageResponse>


    // ==============================
    // STOCK IN / BARANG MASUK
    // ==============================

    @GET("stock-ins")
    suspend fun getStockIns(
        @Query("page") page: Int = 1
    ): Response<StockInListResponse>

    @GET("stock-ins/{id}")
    suspend fun getStockInDetail(
        @Path("id") id: Int
    ): Response<StockInSingleResponse>

    @POST("stock-ins")
    suspend fun createStockIn(
        @Body request: StockInRequest
    ): Response<StockInSingleResponse>


    // ==============================
    // QUALITY CONTROL / QC
    // ==============================

    @GET("qc-pending-batches")
    suspend fun getQCPendingBatches(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null,
        @Query("unit_id") unitId: Int? = null,
        @Query("status") status: String? = null
    ): Response<QCPendingListResponse>

    @GET("qc-inspections")
    suspend fun getQCInspections(
        @Query("page") page: Int = 1
    ): Response<QCInspectionListResponse>

    @POST("qc-inspections")
    suspend fun createQCInspection(
        @Body request: QCInspectionRequest
    ): Response<QCInspectionSingleResponse>


    // ==============================
    // STOCK OUT / BARANG KELUAR
    // ==============================

    @GET("stock-out-available-stock")
    suspend fun getStockOutAvailableStock(
        @Query("page") page: Int = 1
    ): Response<StockOutAvailableStockResponse>

    @GET("stock-outs")
    suspend fun getStockOuts(
        @Query("page") page: Int = 1
    ): Response<StockOutListResponse>

    @GET("stock-outs/{id}")
    suspend fun getStockOutDetail(
        @Path("id") id: Int
    ): Response<StockOutSingleResponse>

    @POST("stock-outs")
    suspend fun createStockOut(
        @Body request: StockOutRequest
    ): Response<StockOutSingleResponse>


    // ==============================
    // STOCK ADJUSTMENT / PENYESUAIAN STOK
    // ==============================

    @GET("stock-adjustments")
    suspend fun getStockAdjustments(
        @Query("page") page: Int = 1
    ): Response<StockAdjustmentListResponse>

    @GET("stock-adjustments/{id}")
    suspend fun getStockAdjustmentDetail(
        @Path("id") id: Int
    ): Response<StockAdjustmentDetailResponse>

    @POST("stock-adjustments")
    suspend fun createStockAdjustment(
        @Body request: StockAdjustmentRequest
    ): Response<StockAdjustmentCreateResponse>


    // ==============================
    // REPORTS / LAPORAN
    // ==============================

    @GET("reports/stock-movements")
    suspend fun getStockMovements(
        @Query("page") page: Int = 1,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("warehouse_id") warehouseId: Int? = null,
        @Query("movement_type") movementType: String? = null
    ): Response<StockMovementResponse>

    // Ringkasan seluruh aktivitas stok (All Time)
    @GET("reports/stock-movement-summary")
    suspend fun getStockMovementSummary(): Response<StockMovementSummaryResponse>
}
