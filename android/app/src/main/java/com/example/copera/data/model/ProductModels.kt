
package com.example.copera.data.model

import android.os.Build
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

private fun isProductRunningOnEmulator(): Boolean {
    return (
            Build.FINGERPRINT.startsWith("generic") ||
                    Build.FINGERPRINT.startsWith("unknown") ||
                    Build.MODEL.contains("Emulator", ignoreCase = true) ||
                    Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
                    Build.MANUFACTURER.contains("Genymotion", ignoreCase = true) ||
                    Build.HARDWARE.contains("goldfish") ||
                    Build.HARDWARE.contains("ranchu") ||
                    (
                            Build.BRAND.startsWith("generic") &&
                                    Build.DEVICE.startsWith("generic")
                            )
            )
}

private fun getProductImageBaseUrl(): String {
    return if (isProductRunningOnEmulator()) {
        "http://10.0.2.2:8000"
    } else {
        "http://127.0.0.1:8000"
    }
}

data class Product(
    val id: Int,

    @SerializedName("category_id")
    val categoryId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    val sku: String,
    val name: String,

    val brand: String? = null,
    val model: String? = null,
    val type: String? = null,
    val color: String? = null,
    val size: String? = null,
    val specifications: String? = null,

    val description: String?,

    @SerializedName("image")
    val image: String?,

    @SerializedName("image_url")
    private val rawImageUrl: String?,

    @JsonAdapter(FlexibleBooleanAdapter::class)
    @SerializedName("is_active")
    val isActive: Boolean,

    val category: ProductCategory?,
    val unit: UnitData?
) {
    val imageUrl: String?
        get() {
            val url = rawImageUrl
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: image?.trim()?.takeIf { it.isNotBlank() }
                ?: return null

            val baseUrl = getProductImageBaseUrl()

            return when {
                url.startsWith("http://127.0.0.1:8000") ->
                    url.replaceFirst(
                        "http://127.0.0.1:8000",
                        baseUrl
                    )

                url.startsWith("http://localhost:8000") ->
                    url.replaceFirst(
                        "http://localhost:8000",
                        baseUrl
                    )

                url.startsWith("http://10.0.2.2:8000") ->
                    url.replaceFirst(
                        "http://10.0.2.2:8000",
                        baseUrl
                    )

                url.startsWith("/storage/") ->
                    "$baseUrl$url"

                url.startsWith("storage/") ->
                    "$baseUrl/$url"

                else -> url
            }
        }
}

data class ProductCategory(
    val id: Int,
    val name: String,
    val description: String?
)

data class UnitData(
    val id: Int,
    val name: String,
    val symbol: String,
    val description: String?
)

data class ProductRequest(
    @SerializedName("category_id")
    val categoryId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    val sku: String,
    val name: String,
    val description: String?,

    @SerializedName("is_active")
    val isActive: Boolean,

    val brand: String? = null,
    val model: String? = null,
    val type: String? = null,
    val color: String? = null,
    val size: String? = null,
    val specifications: String? = null
)

// ==========================================
// MODEL KONVERSI SATUAN PRODUK
// ==========================================

data class ProductUnitConversion(
    val id: Int,

    @SerializedName("product_id")
    val productId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    @SerializedName("conversion_factor")
    val conversionFactor: Double,

    val unit: UnitData?
)

data class ProductUnitConversionsData(
    @SerializedName("base_unit")
    val baseUnit: UnitData?,

    val conversions: List<ProductUnitConversion>
)

data class ProductUnitConversionsResponse(
    val success: Boolean,
    val message: String?,
    val data: ProductUnitConversionsData?
)

data class ProductUnitConversionRequest(
    @SerializedName("unit_id")
    val unitId: Int,

    @SerializedName("conversion_factor")
    val conversionFactor: Double
)

data class ProductUnitConversionSingleResponse(
    val success: Boolean,
    val message: String?,
    val data: ProductUnitConversion?
)

// ==========================================
// RESPONS PRODUK DAN DATA MASTER
// ==========================================

data class ProductListResponse(
    val success: Boolean,
    val message: String?,
    val data: ProductPagination
)

data class ProductPagination(
    val data: List<Product>,

    @SerializedName("current_page")
    val currentPage: Int,

    @SerializedName("last_page")
    val lastPage: Int,

    val total: Int
)

data class CategoryListResponse(
    val success: Boolean,
    val message: String?,
    val data: List<ProductCategory>
)

data class UnitListResponse(
    val success: Boolean,
    val message: String?,
    val data: List<UnitData>
)

data class ProductSingleResponse(
    val success: Boolean,
    val message: String?,
    val data: Product?
)

data class ApiMessageResponse(
    val success: Boolean,
    val message: String?
)

// ==========================================
// MODEL TAMBAH PRODUK + STOK AWAL
// ==========================================

data class InitialStockRequest(
    @SerializedName("supplier_name")
    val supplierName: String? = null,

    @SerializedName("transaction_date")
    val transactionDate: String,

    val description: String? = null,

    val details: List<InitialStockDetailRequest>
)

data class InitialStockDetailRequest(
    @SerializedName("warehouse_id")
    val warehouseId: Int,

    @SerializedName("unit_id")
    val unitId: Int,

    val quantity: Double
)

data class ProductWithInitialStockResponse(
    val success: Boolean,
    val message: String?,
    val data: ProductWithInitialStockData?
)

data class ProductWithInitialStockData(
    val product: Product?,

    @SerializedName("stock_in")
    val stockIn: StockInData?
)
