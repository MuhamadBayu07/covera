package com.example.copera.data.repository

import com.example.copera.data.model.LoginRequest
import com.example.copera.data.model.LoginResponse
import com.example.copera.data.remote.ApiClient
import com.example.copera.data.remote.TokenManager

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Result<LoginResponse> {
        return try {
            val response = ApiClient.apiService.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val body = response.body()

                if (body != null) {
                    val token = body.data?.token

                    if (body.success && !token.isNullOrBlank()) {
                        TokenManager.token = token
                    }

                    Result.success(body)
                } else {
                    Result.failure(
                        Exception("Respons server kosong.")
                    )
                }
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?: "Login gagal. Periksa email dan password."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Tidak dapat terhubung ke server."
                )
            )
        }
    }

    fun logout() {
        TokenManager.token = null
    }
}
