package com.example.tugasucp2.data

import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class ApiException(val code: Int, message: String) : Exception(message)

private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(ApiException(e.code(), parseError(e)))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak bisa terhubung ke server. Pastikan backend berjalan."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }

// Backend mengirim {message} atau {errors:[{msg}]}
private fun parseError(e: HttpException): String =
    try {
        val json = JSONObject(e.response()?.errorBody()?.string() ?: "")
        val errors = json.optJSONArray("errors")
        if (errors != null) {
            (0 until errors.length()).joinToString("\n") { errors.getJSONObject(it).getString("msg") }
        } else {
            json.optString("message", "Error ${e.code()}")
        }
    } catch (_: Exception) {
        "Error ${e.code()}"
    }

// Samakan dengan normalizeEmail() di backend
private fun normalizeEmail(email: String): String {
    val clean = email.trim().lowercase()
    val domain = clean.substringAfter("@", "")
    if (domain != "gmail.com" && domain != "googlemail.com") return clean
    val local = clean.substringBefore("@").substringBefore("+").replace(".", "")
    return "$local@gmail.com"
}

class AuthRepository(private val api: ApiService = RetrofitClient.api) {
    suspend fun register(username: String, email: String, password: String) = safeCall {
        api.register(RegisterRequest(username.trim(), normalizeEmail(email), password))
    }

    suspend fun login(email: String, password: String) = safeCall {
        val response = api.login(LoginRequest(normalizeEmail(email), password))
        TokenManager.save(response.token, response.user.username)
    }
}

class HewanRepository(private val api: ApiService = RetrofitClient.api) {
    suspend fun getAll() = safeCall { api.getAll().data ?: emptyList() }
    suspend fun getById(id: Int) = safeCall { api.getById(id).data ?: error("Data kosong") }
    suspend fun create(body: HewanRequest) = safeCall { api.create(body) }
    suspend fun update(id: Int, body: HewanRequest) = safeCall { api.update(id, body) }
    suspend fun delete(id: Int) = safeCall { api.delete(id) }
}