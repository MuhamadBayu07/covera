package com.example.copera.data.repository

import com.example.copera.data.model.StockOutAvailableStockItem
import com.example.copera.data.model.StockOutData
import com.example.copera.data.model.StockOutRequest
import com.example.copera.data.remote.ApiClient

class StockOutRepository {

    // Mengambil seluruh daftar stok yang tersedia.
    suspend fun getAvailableStock(
        page: Int = 1
    ): Result<List<StockOutAvailableStockItem>> {
        return try {
            val allStocks = mutableListOf<StockOutAvailableStockItem>()
            var currentPage = page
            var lastPage = page

            do {
                val response = ApiClient.apiService
                    .getStockOutAvailableStock(currentPage)

                if (!response.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil stok tersedia: HTTP ${response.code()}"
                    )
                }

                val body = response.body()

                if (body?.success != true || body.data == null) {
                    throw Exception(
                        body?.message ?: "Gagal mengambil stok tersedia."
                    )
                }

                allStocks.addAll(body.data.data)
                lastPage = body.data.last_page
                currentPage++

            } while (currentPage <= lastPage)

            Result.success(allStocks)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat mengambil stok tersedia."
                )
            )
        }
    }

    // Mengambil daftar transaksi barang keluar.
    suspend fun getStockOuts(
        page: Int = 1
    ): Result<List<StockOutData>> {
        return try {
            val response = ApiClient.apiService.getStockOuts(page)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil transaksi barang keluar: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message
                            ?: "Gagal mengambil transaksi barang keluar."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Tidak dapat mengambil transaksi barang keluar."
                )
            )
        }
    }

    // Mengambil detail transaksi barang keluar.
    suspend fun getStockOutDetail(
        id: Int
    ): Result<StockOutData> {
        return try {
            val response = ApiClient.apiService.getStockOutDetail(id)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail barang keluar: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message
                            ?: "Data barang keluar tidak ditemukan."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Tidak dapat mengambil detail barang keluar."
                )
            )
        }
    }

    // Menambahkan transaksi barang keluar.
    suspend fun createStockOut(
        request: StockOutRequest
    ): Result<StockOutData> {
        return try {
            val response = ApiClient.apiService.createStockOut(request)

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
                        ?: "Gagal menambahkan barang keluar: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message
                            ?: "Gagal menambahkan barang keluar."
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Tidak dapat menambahkan barang keluar."
                )
            )
        }
    }
}