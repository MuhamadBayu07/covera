
package com.example.copera.data.repository

import com.example.copera.data.model.StockMovementItem
import com.example.copera.data.model.StockMovementSummary
import com.example.copera.data.remote.ApiClient

class StockMovementRepository {

    // =========================================
    // MENGAMBIL AKTIVITAS TERBARU
    // =========================================

    suspend fun getLatestMovements(
        page: Int = 1
    ): Result<List<StockMovementItem>> {

        return try {
            val response = ApiClient.apiService.getStockMovements(
                page = page
            )

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil aktivitas: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(
                    body.data.movements ?: emptyList()
                )
            } else {
                Result.failure(
                    Exception(
                        body?.message
                            ?: "Gagal mengambil aktivitas terbaru."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Tidak dapat mengambil aktivitas terbaru."
                )
            )
        }
    }


    // =========================================
    // MENGAMBIL RINGKASAN AKTIVITAS ALL TIME
    // =========================================

    suspend fun getMovementSummary(): Result<StockMovementSummary> {

        return try {
            val response = ApiClient.apiService.getStockMovementSummary()

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil ringkasan aktivitas: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message
                            ?: "Gagal mengambil ringkasan aktivitas."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Tidak dapat mengambil ringkasan aktivitas."
                )
            )
        }
    }
}
