
package com.example.copera.data.repository

import com.example.copera.data.model.StockAdjustment
import com.example.copera.data.model.StockAdjustmentCreateResponse
import com.example.copera.data.model.StockAdjustmentListResponse
import com.example.copera.data.model.StockAdjustmentRequest
import com.example.copera.data.remote.ApiClient
import org.json.JSONObject

class StockAdjustmentRepository {

    // Mengambil daftar transaksi penyesuaian stok
    suspend fun getStockAdjustments(
        page: Int = 1
    ): Result<List<StockAdjustment>> {
        return try {
            val response = ApiClient.apiService.getStockAdjustments(page)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil daftar penyesuaian stok: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal mengambil daftar penyesuaian stok."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil daftar penyesuaian stok."
                )
            )
        }
    }

    // Mengambil detail transaksi penyesuaian stok
    suspend fun getStockAdjustmentDetail(
        id: Int
    ): Result<StockAdjustment> {
        return try {
            val response = ApiClient.apiService.getStockAdjustmentDetail(id)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail penyesuaian stok: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Data penyesuaian stok tidak ditemukan."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil detail penyesuaian stok."
                )
            )
        }
    }

    // Menyimpan transaksi penyesuaian stok
    suspend fun createStockAdjustment(
        request: StockAdjustmentRequest
    ): Result<StockAdjustment> {
        return try {
            val response = ApiClient.apiService.createStockAdjustment(request)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()
                    ?.string()
                    ?.let {
                        try {
                            JSONObject(it).optString("message")
                        } catch (e: Exception) {
                            null
                        }
                    }

                throw Exception(
                    errorMessage?.takeIf { it.isNotBlank() }
                        ?: "Gagal menyimpan penyesuaian stok: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal menyimpan penyesuaian stok."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat menyimpan penyesuaian stok."
                )
            )
        }
    }
}
