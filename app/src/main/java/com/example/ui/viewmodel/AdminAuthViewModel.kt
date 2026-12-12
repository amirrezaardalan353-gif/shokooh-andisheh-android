package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SecureAdminTokenStorage
import com.example.data.remote.NetworkModule
import com.squareup.moshi.Json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import okhttp3.ResponseBody
import java.util.concurrent.TimeUnit
import org.json.JSONObject

private data class AdminLoginRequest(@Json(name = "password") val password: String)
private interface AdminLoginApi {
    @POST("api/admin")
    suspend fun login(@Body body: AdminLoginRequest): Response<ResponseBody>
}

class AdminAuthViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = SecureAdminTokenStorage(application)
    private val api: AdminLoginApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(NetworkModule.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(NetworkModule.moshi))
            .build()
            .create(AdminLoginApi::class.java)
    }

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _authenticated = MutableStateFlow(storage.getValidToken() != null)
    val authenticated = _authenticated.asStateFlow()

    fun login(password: String) {
        if (password.isBlank() || _loading.value) {
            _error.value = "رمز مدیریت را وارد کنید."
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = api.login(AdminLoginRequest(password))
                val raw = response.body()?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                val token = json?.optString("token").orEmpty()
                if (response.isSuccessful && token.isNotBlank()) {
                    val expiresIn = json?.optLong("expires_in", 28800L) ?: 28800L
                    val safeTtl = expiresIn.coerceIn(60L, 28800L)
                    storage.save(token, System.currentTimeMillis() + safeTtl * 1000L)
                    _authenticated.value = true
                } else {
                    val message = json?.optString("error")?.takeIf { it.isNotBlank() }
                    _error.value = message ?: "ورود مدیر ناموفق بود. رمز را بررسی کنید."
                }
            } catch (_: Exception) {
                _error.value = "ارتباط با سرور برقرار نشد. اینترنت را بررسی کنید."
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout() {
        storage.clear()
        _authenticated.value = false
        _error.value = null
    }

    fun clearError() {
        _error.value = null
    }
}