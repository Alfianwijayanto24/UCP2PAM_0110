package com.example.tugasucp2.data


import com.google.gson.annotations.SerializedName

data class RegisterRequest(val username: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class User(val id: String, val username: String)
data class LoginResponse(val message: String, val token: String, val user: User)

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Int,
    val status: String
)

data class ApiResponse<T>(val success: Boolean, val message: String?, val data: T?)
data class MessageResponse(val message: String?)