
package com.example.copera.ui.screens.stockins

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.copera.data.model.Product
import com.example.copera.data.model.ProductUnitConversionsData
import com.example.copera.data.model.StockInData
import com.example.copera.data.model.StockInRequest
import com.example.copera.data.model.WarehouseData
import com.example.copera.data.repository.ProductRepository
import com.example.copera.data.repository.StockInRepository
import com.example.copera.data.repository.WarehouseRepository

class StockInViewModel(
    private val stockInRepository: StockInRepository,
    private val productRepository: ProductRepository,
    private val warehouseRepository: WarehouseRepository
) {

    // =====================================================
    // STOCK IN STATE
    // =====================================================

    var stockIns by mutableStateOf<List<StockInData>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // =====================================================
    // FORM OPTIONS STATE
    // =====================================================

    var products by mutableStateOf<List<Product>>(emptyList())
        private set

    var warehouses by mutableStateOf<List<WarehouseData>>(emptyList())
        private set

    var isLoadingOptions by mutableStateOf(false)
        private set

    var optionsError by mutableStateOf<String?>(null)
        private set

    // =====================================================
    // PRODUCT UNIT CONVERSION STATE
    // =====================================================

    var productUnitConversions by mutableStateOf<ProductUnitConversionsData?>(null)
        private set

    var isLoadingConversions by mutableStateOf(false)
        private set

    var conversionError by mutableStateOf<String?>(null)
        private set

    private var conversionRequestId = 0

    suspend fun loadProductUnitConversions(productId: Int?) {
        conversionRequestId++
        val currentRequestId = conversionRequestId

        productUnitConversions = null
        conversionError = null
        isLoadingConversions = false

        if (productId == null) return

        isLoadingConversions = true

        try {
            val result = productRepository.getProductUnitConversions(productId)

            if (currentRequestId != conversionRequestId) return

            result.onSuccess { data ->
                productUnitConversions = data
            }.onFailure { error ->
                conversionError = error.message
                    ?: "Gagal mengambil konversi satuan produk."
            }

        } catch (e: Exception) {
            if (currentRequestId == conversionRequestId) {
                conversionError = e.message
                    ?: "Terjadi kesalahan saat mengambil konversi satuan."
            }
        } finally {
            if (currentRequestId == conversionRequestId) {
                isLoadingConversions = false
            }
        }
    }

    // =====================================================
    // SAVE STATE
    // =====================================================

    var isSaving by mutableStateOf(false)
        private set

    var formError by mutableStateOf<String?>(null)
        private set

    // =====================================================
    // LOAD STOCK IN HISTORY
    // =====================================================

    suspend fun loadStockIns() {
        if (isLoading) return

        isLoading = true
        errorMessage = null

        try {
            val result = stockInRepository.getStockIns()

            result.onSuccess { data ->
                stockIns = data
            }.onFailure { error ->
                errorMessage = error.message
                    ?: "Gagal mengambil riwayat barang masuk."
            }

        } catch (e: Exception) {
            errorMessage = e.message
                ?: "Terjadi kesalahan saat mengambil riwayat barang masuk."
        } finally {
            isLoading = false
        }
    }

    // =====================================================
    // LOAD PRODUCT AND WAREHOUSE OPTIONS
    // =====================================================

    suspend fun loadOptions() {
        if (isLoadingOptions) return

        isLoadingOptions = true
        optionsError = null

        try {
            val productResult = productRepository.getProducts()

            productResult.onSuccess { data ->
                products = data.filter { it.isActive }
            }.onFailure { error ->
                optionsError = error.message
                    ?: "Gagal mengambil daftar produk."
            }

            val warehouseResult = warehouseRepository.getWarehouses()

            warehouseResult.onSuccess { data ->
                warehouses = data.filter { it.isActive }
            }.onFailure { error ->
                val message = error.message
                    ?: "Gagal mengambil daftar gudang."

                optionsError = if (optionsError == null) {
                    message
                } else {
                    "$optionsError\n$message"
                }
            }

        } catch (e: Exception) {
            optionsError = e.message
                ?: "Terjadi kesalahan saat memuat pilihan produk dan gudang."
        } finally {
            isLoadingOptions = false
        }
    }

    // =====================================================
    // CREATE STOCK IN
    // =====================================================

    suspend fun createStockIn(request: StockInRequest): Boolean {
        if (isSaving) return false

        isSaving = true
        formError = null

        return try {
            val result = stockInRepository.createStockIn(request)

            result.fold(
                onSuccess = {
                    val historyResult = stockInRepository.getStockIns()

                    historyResult.onSuccess { data ->
                        stockIns = data
                    }.onFailure { error ->
                        errorMessage = error.message
                            ?: "Transaksi berhasil, tetapi riwayat gagal diperbarui."
                    }

                    true
                },
                onFailure = { error ->
                    formError = error.message
                        ?: "Gagal menyimpan barang masuk."

                    false
                }
            )

        } catch (e: Exception) {
            formError = e.message
                ?: "Terjadi kesalahan saat menyimpan barang masuk."

            false
        } finally {
            isSaving = false
        }
    }

    // =====================================================
    // CLEAR ERROR
    // =====================================================

    fun clearError() {
        errorMessage = null
    }

    fun clearFormError() {
        formError = null
    }

    fun updateFormError(message: String?) {
        formError = message
    }
}
