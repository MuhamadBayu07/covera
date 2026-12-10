
package com.example.copera.data.repository

import com.example.copera.data.model.DashboardData
import com.example.copera.data.model.StockMovementSummary
import com.example.copera.data.remote.ApiClient

class DashboardRepository {

    suspend fun getDashboard(): Result<DashboardData> {
        return try {
            val response = ApiClient.apiService.getDashboard()

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil data dashboard: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal mengambil data dashboard."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil data dashboard."
                )
            )
        }
    }

    suspend fun getStockMovementSummary(): Result<StockMovementSummary> {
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
                        body?.message ?: "Gagal mengambil ringkasan aktivitas."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil ringkasan aktivitas."
                )
            )
        }
    }
}