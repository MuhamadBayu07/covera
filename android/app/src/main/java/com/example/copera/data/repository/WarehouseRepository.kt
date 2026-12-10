
package com.example.copera.data.repository

import com.example.copera.data.model.WarehouseData
import com.example.copera.data.model.WarehouseRequest
import com.example.copera.data.remote.ApiClient

class WarehouseRepository {

    // Mengambil daftar gudang
    suspend fun getWarehouses(
        page: Int = 1
    ): Result<List<WarehouseData>> {
        return try {
            val response = ApiClient.apiService.getWarehouses(page)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil data gudang: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true) {
                Result.success(body.data.data)
            } else {
                Result.failure(
                    Exception(body?.message ?: "Gagal mengambil data gudang.")
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(e.message ?: "Tidak dapat mengambil data gudang.")
            )
        }
    }

    // Mengambil detail gudang
    suspend fun getWarehouseDetail(
        id: Int
    ): Result<WarehouseData> {
        return try {
            val response = ApiClient.apiService.getWarehouseDetail(id)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail gudang: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(body?.message ?: "Data gudang tidak ditemukan.")
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(e.message ?: "Tidak dapat mengambil detail gudang.")
            )
        }
    }

    // Menambahkan gudang
    suspend fun createWarehouse(
        request: WarehouseRequest
    ): Result<WarehouseData> {
        return try {
            val response = ApiClient.apiService.createWarehouse(request)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal menambahkan gudang: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(body?.message ?: "Gagal menambahkan gudang.")
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(e.message ?: "Tidak dapat menambahkan gudang.")
            )
        }
    }

    // Memperbarui gudang
    suspend fun updateWarehouse(
        id: Int,
        request: WarehouseRequest
    ): Result<WarehouseData> {
        return try {
            val response = ApiClient.apiService.updateWarehouse(id, request)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal memperbarui gudang: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(body?.message ?: "Gagal memperbarui gudang.")
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(e.message ?: "Tidak dapat memperbarui gudang.")
            )
        }
    }

    // Menghapus gudang
    suspend fun deleteWarehouse(
        id: Int
    ): Result<String> {
        return try {
            val response = ApiClient.apiService.deleteWarehouse(id)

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
                        ?: "Gagal menghapus gudang: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true) {
                Result.success(body.message ?: "Gudang berhasil dihapus.")
            } else {
                Result.failure(
                    Exception(body?.message ?: "Gagal menghapus gudang.")
                )
            }

        } catch (e: Exception) {
            Result.failure(
                Exception(e.message ?: "Tidak dapat menghapus gudang.")
            )
        }
    }
}
