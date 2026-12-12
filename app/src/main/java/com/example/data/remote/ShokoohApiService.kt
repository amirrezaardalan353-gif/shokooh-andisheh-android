
package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ShokoohApiService {

    @POST("api/mobile-auth")
    suspend fun mobileAuth(
        @Body body: MobileAuthRequest
    ): Response<ResponseBody>

    @GET("api/mobile-auth")
    suspend fun getSession(): Response<MobileAuthSessionResponse>

    @GET("api/campus")
    suspend fun getCampusResource(
        @Query("resource") resource: String
    ): Response<ResponseBody>

    @GET("api/campus")
    suspend fun getTicketDetail(
        @Query("resource") resource: String = "tickets",
        @Query("ticket_id") ticketId: Int
    ): Response<ResponseBody>

    @GET("api/campus")
    suspend fun getClassBoard(
        @Query("resource") resource: String = "board",
        @Query("class_id") classId: Int
    ): Response<ResponseBody>

    @Streaming
    @GET("api/campus")
    suspend fun downloadCampusFile(
        @Query("resource") resource: String,
        @Query("file") fileId: Int
    ): Response<ResponseBody>

    @POST("api/campus")
    suspend fun registerFcmToken(
        @Query("resource") resource: String = "fcm-token",
        @Body body: FcmTokenRequest
    ): Response<ResponseBody>

    @POST("api/campus")
    suspend fun sendCampusMessage(
        @Query("resource") resource: String = "messages",
        @Body body: SendCampusMessageRequest
    ): Response<ResponseBody>

    @PATCH("api/campus")
    suspend fun patchCampusId(
        @Query("resource") resource: String,
        @Body body: MarkIdPatchRequest
    ): Response<ResponseBody>

    @POST("api/campus")
    suspend fun createCampusTicket(
        @Query("resource") resource: String = "tickets",
        @Body body: CreateTicketRequest
    ): Response<ResponseBody>

    @PATCH("api/campus")
    suspend fun replyCampusTicket(
        @Query("resource") resource: String = "tickets",
        @Body body: ReplyTicketPatchRequest
    ): Response<ResponseBody>
    @GET("api/messenger")
    suspend fun getMessengerResource(
        @Query("resource") resource: String,
        @Query("conversation_id") conversationId: Int? = null,
        @Query("after") after: Long? = null
    ): Response<ResponseBody>

    @POST("api/messenger")
    suspend fun startDirectChat(
        @Query("resource") resource: String = "direct",
        @Body body: DirectChatRequest
    ): Response<ResponseBody>

    @POST("api/messenger")
    suspend fun sendMessengerMessage(
        @Query("resource") resource: String = "messages",
        @Body body: SendMessengerMessageRequest
    ): Response<ResponseBody>

    @PATCH("api/messenger")
    suspend fun markMessengerRead(
        @Query("resource") resource: String = "read",
        @Body body: MessengerReadRequest
    ): Response<ResponseBody>

    @POST("api/messenger")
    suspend fun reportMessengerMessage(
        @Query("resource") resource: String = "reports",
        @Body body: MessengerReportRequest
    ): Response<ResponseBody>

}
