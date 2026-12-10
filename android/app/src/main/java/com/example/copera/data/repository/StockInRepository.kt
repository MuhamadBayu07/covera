package com.example.copera.data.repository

import com.example.copera.data.model.StockInData
import com.example.copera.data.model.StockInRequest
import com.example.copera.data.remote.ApiClient

class StockInRepository {

    // Mengambil daftar transaksi barang masuk
    suspend fun getStockIns(
        page: Int = 1
    ): Result<List<StockInData>> {
        return try {
            val response = ApiClient.apiService.getStockIns(page)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil transaksi barang masuk: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true) {
                Result.success(body.data.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal mengambil transaksi barang masuk."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil transaksi barang masuk."
                )
            )
        }
    }

    // Mengambil detail transaksi barang masuk
    suspend fun getStockInDetail(
        id: Int
    ): Result<StockInData> {
        return try {
            val response = ApiClient.apiService.getStockInDetail(id)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail barang masuk: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Data barang masuk tidak ditemukan."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil detail barang masuk."
                )
            )
        }
    }

    // Menambahkan transaksi barang masuk
    suspend fun createStockIn(
        request: StockInRequest
    ): Result<StockInData> {
        return try {
            val response = ApiClient.apiService.createStockIn(request)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()
                    ?.string()
                    ?.let {
                        try {
                            org.json.JSONObject(it).optString("message")
                        } catch (_: Exception) {
                            null
                        }
                    }

                throw Exception(
                    errorMessage?.takeIf { it.isNotBlank() }
                        ?: "Gagal menambahkan barang masuk: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal menambahkan barang masuk."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat menambahkan barang masuk."
                )
            )
        }
    }
}