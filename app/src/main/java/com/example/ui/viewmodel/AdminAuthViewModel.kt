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
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import okhttp3.ResponseBody
import java.util.concurrent.TimeUnit
import org.json.JSONObject

private data class AdminLoginRequest(@Json(name = "password") val password: String)

data class AdminDashboardStats(
    val students: Long = 0,
    val teachers: Long = 0,
    val classes: Long = 0,
    val payments: Long = 0,
    val registrations: Long = 0,
    val newRegistrations: Long = 0,
    val monthlyRevenue: Long = 0
)

private interface AdminLoginApi {
    @POST("api/admin")
    suspend fun login(@Body body: AdminLoginRequest): Response<ResponseBody>

    @GET("api/admin")
    suspend fun dashboard(
        @Query("resource") resource: String = "dashboard",
        @Header("Authorization") authorization: String
    ): Response<ResponseBody>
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

    private val _dashboardLoading = MutableStateFlow(false)
    val dashboardLoading = _dashboardLoading.asStateFlow()
    private val _dashboardError = MutableStateFlow<String?>(null)
    val dashboardError = _dashboardError.asStateFlow()
    private val _dashboardStats = MutableStateFlow<AdminDashboardStats?>(null)
    val dashboardStats = _dashboardStats.asStateFlow()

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

    fun loadDashboard() {
        if (_dashboardLoading.value) return
        viewModelScope.launch {
            _dashboardLoading.value = true
            _dashboardError.value = null
            try {
                val token = storage.getValidToken()
                if (token.isNullOrBlank()) {
                    _authenticated.value = false
                    _dashboardError.value = "نشست مدیر منقضی شده است. دوباره وارد شوید."
                    return@launch
                }
                val response = api.dashboard(authorization = "Bearer $token")
                val raw = response.body()?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (response.isSuccessful && json != null) {
                    _dashboardStats.value = AdminDashboardStats(
                        students = json.optLong("students"),
                        teachers = json.optLong("teachers"),
                        classes = json.optLong("classes"),
                        payments = json.optLong("payments"),
                        registrations = json.optLong("registrations"),
                        newRegistrations = json.optLong("newRegistrations"),
                        monthlyRevenue = json.optLong("monthlyRevenue")
                    )
                } else {
                    val message = json?.optString("error")?.takeIf { it.isNotBlank() }
                    _dashboardError.value = message ?: "دریافت آمار مدیریت ناموفق بود."
                    if (response.code() == 401) {
                        storage.clear()
                        _authenticated.value = false
                    }
                }
            } catch (_: Exception) {
                _dashboardError.value = "ارتباط با سرور برقرار نشد. دوباره تلاش کنید."
            } finally {
                _dashboardLoading.value = false
            }
        }
    }

    fun logout() {
        storage.clear()
        _authenticated.value = false
        _error.value = null
        _dashboardStats.value = null
        _dashboardError.value = null
    }

    fun clearError() {
        _error.value = null
    }
}