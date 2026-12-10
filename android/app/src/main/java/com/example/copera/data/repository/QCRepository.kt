
package com.example.copera.data.repository

import com.example.copera.data.model.*
import com.example.copera.data.remote.ApiClient
import org.json.JSONObject

class QCRepository {

    // ==============================
    // ANTREAN QC
    // ==============================

    suspend fun getPendingBatches(
        page: Int = 1,
        search: String? = null,
        unitId: Int? = null,
        status: String? = null
    ): Result<QCPendingListResponse> {
        return try {
            val response = ApiClient.apiService.getQCPendingBatches(
                page = page,
                search = search,
                unitId = unitId,
                status = status
            )

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?: "Gagal mengambil antrean QC"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==============================
    // RIWAYAT QC
    // ==============================

    suspend fun getQCInspections(
        page: Int = 1
    ): Result<QCInspectionListResponse> {
        return try {
            val response = ApiClient.apiService.getQCInspections(page)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(
                        Exception(body.message ?: "Gagal mengambil riwayat QC")
                    )
                }
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?: "Gagal mengambil riwayat QC"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==============================
    // SIMPAN HASIL INSPEKSI QC
    // ==============================

    suspend fun createQCInspection(
        request: QCInspectionRequest
    ): Result<QCInspectionData> {
        return try {
            val response = ApiClient.apiService.createQCInspection(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (body.success && body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(
                        Exception(body.message ?: "Gagal menyimpan hasil QC")
                    )
                }
            } else {
                val errorMessage = try {
                    val errorJson = JSONObject(
                        response.errorBody()?.string() ?: "{}"
                    )
                    errorJson.optString(
                        "message",
                        "Gagal menyimpan hasil QC"
                    )
                } catch (e: Exception) {
                    "Gagal menyimpan hasil QC"
                }

                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
