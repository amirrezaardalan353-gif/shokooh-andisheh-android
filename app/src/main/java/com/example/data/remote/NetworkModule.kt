package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.SessionTokenStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.Response as OkHttpResponse
import com.example.data.local.SessionTokenStore
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val BASE_URL = "https://shokoohandisheh.dpdns.org/"

    val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    fun createApiService(
        tokenStorage: SessionTokenStore,
        onUnauthorized: () -> Unit
    ): ShokoohApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Cookie")
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenStorage, onUnauthorized))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ShokoohApiService::class.java)
    }
    fun openMessengerSocket(
        tokenStorage: SessionTokenStore,
        conversationId: Int,
        onMessageEvent: () -> Unit
    ): WebSocket? {
        val token = tokenStorage.getValidToken() ?: return null
        val socketClient = OkHttpClient.Builder()
            .pingInterval(20, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .build()
        val socketUrl = BASE_URL.replaceFirst("https://", "wss://") +
            "api/messenger?resource=stream&conversation_id=$conversationId"
        val request = Request.Builder()
            .url(socketUrl)
            .header("Authorization", "Bearer $token")
            .build()
        return socketClient.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.contains("\"type\":\"message\"")) onMessageEvent()
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: OkHttpResponse?) {
                // HTTP polling fallback remains active.
            }
        })
    }

}
