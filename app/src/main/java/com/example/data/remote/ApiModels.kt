package com.example.data.remote

import com.squareup.moshi.Json

data class MobileAuthRequest(
    @Json(name = "action") val action: String,
    @Json(name = "phone") val phone: String,
    @Json(name = "password") val password: String,
    @Json(name = "first_name") val firstName: String? = null,
    @Json(name = "last_name") val lastName: String? = null
)

data class MobileAuthUserDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "student_id") val studentId: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "phone") val phone: String = "",
    @Json(name = "level") val level: String? = null
)

data class MobileAuthSessionResponse(
    @Json(name = "ok") val ok: Boolean = false,
    @Json(name = "user") val user: MobileAuthUserDto? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "error") val error: String? = null,
    @Json(name = "message") val message: String? = null
)

data class SendCampusMessageRequest(
    @Json(name = "to_type") val toType: String = "admin",
    @Json(name = "to_id") val toId: Int = 1,
    @Json(name = "subject") val subject: String,
    @Json(name = "message") val message: String,
    @Json(name = "attachment_url") val attachmentUrl: String? = null
)

data class MarkIdPatchRequest(
    @Json(name = "id") val id: Int
)

data class CreateTicketRequest(
    @Json(name = "subject") val subject: String,
    @Json(name = "message") val message: String,
    @Json(name = "category") val category: String = "عمومی",
    @Json(name = "priority") val priority: String = "normal"
)

data class ReplyTicketPatchRequest(
    @Json(name = "id") val id: Int,
    @Json(name = "message") val message: String
)
data class FcmTokenRequest(
    @Json(name = "token") val token: String
)


data class DirectChatRequest(
    @Json(name = "student_id") val studentId: Int
)

data class SendMessengerMessageRequest(
    @Json(name = "conversation_id") val conversationId: Int,
    @Json(name = "message") val message: String
)

data class MessengerReadRequest(
    @Json(name = "conversation_id") val conversationId: Int
)

data class MessengerReportRequest(
    @Json(name = "message_id") val messageId: Int,
    @Json(name = "reason") val reason: String
)
