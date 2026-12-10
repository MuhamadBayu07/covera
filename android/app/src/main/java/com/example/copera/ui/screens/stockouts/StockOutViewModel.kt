
package com.example.copera.ui.screens.stockouts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.copera.data.model.StockOutData
import com.example.copera.data.model.StockOutRequest
import com.example.copera.data.repository.StockOutRepository

/**
 * Mengelola state dan proses data untuk halaman Stock Out.
 *
 * Menggunakan Compose State agar perubahan data dapat
 * diamati langsung oleh StockOutScreen.
 */
internal class StockOutViewModel(
    private val repository: StockOutRepository
) {

    // =====================================================
    // STATE
    // =====================================================

    var stockOuts by mutableStateOf<List<StockOutData>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var formError by mutableStateOf<String?>(null)
        private set

    // =====================================================
    // LOAD STOCK OUT HISTORY
    // =====================================================

    suspend fun loadStockOuts() {
        if (isLoading) return

        isLoading = true
        errorMessage = null

        try {
            repository.getStockOuts()
                .onSuccess { result ->
                    stockOuts = result
                }
                .onFailure { error ->
                    errorMessage = error.message
                        ?: "Gagal mengambil riwayat barang keluar."
                }
        } catch (error: Exception) {
            errorMessage = error.message
                ?: "Terjadi kesalahan saat mengambil data."
        } finally {
            isLoading = false
        }
    }

    // =====================================================
    // CREATE STOCK OUT TRANSACTION
    // =====================================================

    suspend fun createStockOut(
        request: StockOutRequest
    ): Boolean {

        if (isSaving) return false

        isSaving = true
        errorMessage = null
        formError = null

        return try {
            val result = repository.createStockOut(request)

            result.onSuccess {
                // Muat ulang riwayat setelah transaksi berhasil.
                loadStockOuts()
            }

            result.onFailure { error ->
                formError = error.message
                    ?: "Gagal menyimpan transaksi barang keluar."
            }

            result.isSuccess

        } catch (error: Exception) {
            formError = error.message
                ?: "Terjadi kesalahan saat menyimpan transaksi."

            false

        } finally {
            isSaving = false
        }
    }

    // =====================================================
    // ERROR MANAGEMENT
    // =====================================================

    fun updateFormError(message: String?) {
        formError = message
    }

    fun clearError() {
        errorMessage = null
        formError = null
    }
}
