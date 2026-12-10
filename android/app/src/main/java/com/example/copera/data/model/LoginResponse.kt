
package com.example.copera.data.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?
)

data class LoginData(
    val user: UserData,
    val token: String,
    val token_type: String
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val role: RoleData?
)

data class RoleData(
    val id: Int,
    val name: String
)
