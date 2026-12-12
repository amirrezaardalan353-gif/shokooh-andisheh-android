package com.example.data.repository

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.local.AccountStatusType
import com.example.data.local.AppDatabase
import com.example.data.local.SessionPreferencesStore
import com.example.data.local.SessionTokenStore
import com.example.data.local.StudentAccountEntity
import com.example.data.model.AnnouncementItem
import com.example.data.model.ArchiveSessionItem
import com.example.data.model.BoardPage
import com.example.data.model.CalendarEventItem
import com.example.data.model.CampusBoardState
import com.example.data.model.CampusIdentityMe
import com.example.data.model.CampusMessageItem
import com.example.data.model.CampusTicketDetail
import com.example.data.model.CampusTicketReply
import com.example.data.model.CampusTicketSummary
import com.example.data.model.CertificateItem
import com.example.data.model.FileOpenOutcome
import com.example.data.model.LibraryResource
import com.example.data.model.ResourceType
import com.example.data.remote.CreateTicketRequest
import com.example.data.remote.FcmTokenRequest
import com.example.data.remote.MarkIdPatchRequest
import com.example.data.remote.MobileAuthRequest
import com.example.data.remote.MobileAuthUserDto
import com.example.data.remote.NetworkModule
import com.example.data.remote.ReplyTicketPatchRequest
import com.example.data.remote.SendCampusMessageRequest
import com.example.data.remote.ShokoohApiService
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

sealed interface AuthResult {
    data class Success(val student: StudentAccountEntity) : AuthResult
    data class Pending(val message: String, val mobile: String = "") : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface SessionCheckResult {
    data class Authenticated(val student: StudentAccountEntity) : SessionCheckResult
    data class Pending(val message: String) : SessionCheckResult
    data object Expired : SessionCheckResult
    data object Unauthenticated : SessionCheckResult
}

sealed interface CampusResult<out T> {
    data class Success<T>(val data: T) : CampusResult<T>
    data class Error(val message: String) : CampusResult<Nothing>
}

data class MessagesPayload(
    val items: List<CampusMessageItem>,
    val unread: Int
)

class AcademyRepository(
    private val database: AppDatabase,
    private val prefs: SessionPreferencesStore,
    private val tokenStorage: SessionTokenStore,
    private val apiService: ShokoohApiService
) {
    private val studentDao = database.studentDao()

    private suspend fun registerFcmToken() {
        try {
            val token = Tasks.await(FirebaseMessaging.getInstance().token)

            if (token.isBlank()) return

            val response = apiService.registerFcmToken(
                body = FcmTokenRequest(token = token)
            )

            if (!response.isSuccessful) {
                Log.w(
                    "ShokoohFCM",
                    "ثبت توکن اعلان ناموفق بود: HTTP ${response.code()}"
                )
            } else {
                Log.d("ShokoohFCM", "توکن اعلان در سرور ثبت شد.")
            }
        } catch (e: Exception) {
            Log.w("ShokoohFCM", "ثبت توکن اعلان انجام نشد.", e)
        }
    }

    val loggedInMobile: Flow<String?> = prefs.loggedInMobile
    val notifyClassStart: Flow<Boolean> = prefs.notifyClassStart
    val notifyDeadline: Flow<Boolean> = prefs.notifyDeadline

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentStudent: Flow<StudentAccountEntity?> = prefs.loggedInMobile.flatMapLatest { mobile ->
        if (mobile == null) flowOf(null) else studentDao.observeByMobile(mobile)
    }

    suspend fun restoreAndVerifySession(): SessionCheckResult = withContext(Dispatchers.IO) {
        val token = tokenStorage.getValidToken()
        if (token.isNullOrBlank()) {
            prefs.setLoggedInMobile(null)
            return@withContext SessionCheckResult.Unauthenticated
        }

        val savedMobile = prefs.loggedInMobile.firstOrNull()
        return@withContext try {
            val response = apiService.getSession()
            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.user
                val bodyStatus = body?.status.orEmpty()
                if (bodyStatus.equals("pending", ignoreCase = true)) {
                    clearSessionData()
                    return@withContext SessionCheckResult.Pending(
                        body?.message?.takeIf { it.isNotBlank() }
                            ?: "حساب شما در انتظار تأیید مدیر آموزشگاه است."
                    )
                }
                if (bodyStatus.isNotBlank() && !bodyStatus.equals("approved", ignoreCase = true)) {
                    clearSessionData()
                    return@withContext SessionCheckResult.Expired
                }
                if (body?.ok == true && user != null) {
                    val entity = mapUserToEntity(user)
                    if (savedMobile != null && savedMobile != entity.mobile) {
                        studentDao.deleteAll()
                    }
                    studentDao.insert(entity)
                    prefs.setLoggedInMobile(entity.mobile)
                    registerFcmToken()
                    SessionCheckResult.Authenticated(entity)
                } else {
                    clearSessionData()
                    SessionCheckResult.Expired
                }
            } else {
                val rawError = response.errorBody()?.string()
                logDebugHttpError(response, rawError)
                val errJson = parseJsonSafely(rawError)
                val status = errJson?.optString("status").orEmpty()
                if (response.code() == 403 && status.equals("pending", ignoreCase = true)) {
                    clearSessionData()
                    SessionCheckResult.Pending(
                        extractMessage(errJson) ?: "حساب شما در انتظار تأیید مدیر آموزشگاه است."
                    )
                } else {
                    clearSessionData()
                    SessionCheckResult.Expired
                }
            }
        } catch (_: IOException) {
            val cached = if (savedMobile != null) studentDao.getByMobile(savedMobile) else null
            if (cached != null && tokenStorage.getValidToken() != null) {
                SessionCheckResult.Authenticated(cached)
            } else {
                SessionCheckResult.Unauthenticated
            }
        } catch (_: Exception) {
            SessionCheckResult.Unauthenticated
        }
    }

    suspend fun login(mobile: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeDigits(mobile).trim()
        if (!Regex("^09\\d{9}$").matches(normalized)) {
            return@withContext AuthResult.Error("شماره موبایل باید ۱۱ رقم و با ۰۹ شروع شود.")
        }
        if (password.length < 6) {
            return@withContext AuthResult.Error("رمز عبور باید حداقل ۶ کاراکتر باشد.")
        }

        return@withContext try {
            val response = apiService.mobileAuth(
                MobileAuthRequest(
                    action = "login",
                    phone = normalized,
                    password = password
                )
            )
            val rawBody = if (response.isSuccessful) {
                response.body()?.string()
            } else {
                response.errorBody()?.string()
            }
            val json = parseJsonSafely(rawBody)
            val status = json?.optString("status").orEmpty()

            if (response.code() == 403 && status.equals("pending", ignoreCase = true)) {
                clearSessionData()
                return@withContext AuthResult.Pending(
                    message = extractMessage(json) ?: "حساب شما ثبت شده و در انتظار تأیید مدیر آموزشگاه است.",
                    mobile = normalized
                )
            }

            if (!response.isSuccessful) {
                logDebugHttpError(response, rawBody)
                val msg = extractMessage(json)
                    ?: "ورود ناموفق بود (کد ${toPersianDigits(response.code().toString())})."
                return@withContext AuthResult.Error(msg)
            }

            if (status.equals("pending", ignoreCase = true)) {
                clearSessionData()
                return@withContext AuthResult.Pending(
                    message = extractMessage(json) ?: "حساب شما ثبت شده و در انتظار تأیید مدیر آموزشگاه است.",
                    mobile = normalized
                )
            }

            val token = json?.optString("token").orEmpty()
                .ifBlank { json?.optString("accessToken").orEmpty() }
            if (token.isBlank()) {
                val errMsg = extractMessage(json) ?: "توکن نشست از سرور دریافت نشد."
                return@withContext AuthResult.Error(errMsg)
            }

            tokenStorage.saveSession(token)

            val sessionResponse = try {
                apiService.getSession()
            } catch (_: IOException) {
                null
            }

            val userDto = when {
                sessionResponse != null && sessionResponse.isSuccessful && sessionResponse.body()?.ok == true ->
                    sessionResponse.body()?.user
                sessionResponse != null && !sessionResponse.isSuccessful -> {
                    val rawSessionErr = sessionResponse.errorBody()?.string()
                    logDebugHttpError(sessionResponse, rawSessionErr)
                    val errJson = parseJsonSafely(rawSessionErr)
                    val errStatus = errJson?.optString("status").orEmpty()
                    clearSessionData()
                    return@withContext if (sessionResponse.code() == 403 && errStatus.equals("pending", ignoreCase = true)) {
                        AuthResult.Pending(
                            message = extractMessage(errJson) ?: "حساب شما در انتظار تأیید مدیر آموزشگاه است.",
                            mobile = normalized
                        )
                    } else {
                        AuthResult.Error(extractMessage(errJson) ?: "اعتبارسنجی نشست ناموفق بود.")
                    }
                }
                else -> parseUserFromJson(json)
            }

            if (userDto == null) {
                clearSessionData()
                return@withContext AuthResult.Error("دریافت اطلاعات حساب کاربری از سرور انجام نشد.")
            }

            val entity = mapUserToEntity(userDto, fallbackPhone = normalized)
            val previousMobile = prefs.loggedInMobile.firstOrNull()
            if (previousMobile != null && previousMobile != entity.mobile) {
                studentDao.deleteAll()
            }
            studentDao.insert(entity)
            prefs.setLoggedInMobile(entity.mobile)
            registerFcmToken()
            AuthResult.Success(entity)
        } catch (_: IOException) {
            AuthResult.Error("اتصال به سرور شکوه اندیشه برقرار نشد. وضعیت اینترنت خود را بررسی کنید.")
        } catch (_: Exception) {
            AuthResult.Error("خطا در ارتباط با سرور احراز هویت. لطفاً دوباره تلاش کنید.")
        }
    }

    suspend fun register(
        firstName: String,
        lastName: String,
        mobile: String,
        password: String,
        confirmPassword: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val cleanFirst = firstName.trim()
        val cleanLast = lastName.trim()
        val normalizedMobile = normalizeDigits(mobile).trim()

        if (cleanFirst.length < 2 || cleanLast.length < 2) {
            return@withContext AuthResult.Error("لطفاً نام و نام خانوادگی معتبر وارد کنید.")
        }
        if (!Regex("^09\\d{9}$").matches(normalizedMobile)) {
            return@withContext AuthResult.Error("شماره موبایل باید ۱۱ رقم و با ۰۹ شروع شود.")
        }
        if (password.length < 6) {
            return@withContext AuthResult.Error("رمز عبور باید حداقل ۶ کاراکتر باشد.")
        }
                if (password != confirmPassword) {
            return@withContext AuthResult.Error("رمز عبور و تکرار آن یکسان نیستند.")
        }

        return@withContext try {
            val response = apiService.mobileAuth(
                MobileAuthRequest(
                    action = "register",
                    phone = normalizedMobile,
                    password = password,
                    firstName = cleanFirst,
                    lastName = cleanLast
                )
            )
            val rawBody = if (response.isSuccessful) {
                response.body()?.string()
            } else {
                response.errorBody()?.string()
            }
            val json = parseJsonSafely(rawBody)
            val status = json?.optString("status").orEmpty()

            if (response.code() == 403 && status.equals("pending", ignoreCase = true)) {
                tokenStorage.clearSession()
                return@withContext AuthResult.Pending(
                    message = extractMessage(json) ?: "درخواست ثبت‌نام شما ثبت شد و در انتظار تأیید مدیر آموزشگاه است.",
                    mobile = normalizedMobile
                )
            }

            if (!response.isSuccessful) {
                logDebugHttpError(response, rawBody)

                val msg = extractMessage(json)
                    ?: "ثبت‌نام ناموفق بود (کد ${toPersianDigits(response.code().toString())})."

                val diagnostic = json?.optString("diagnostic")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() && it != "null" }
                    ?.take(180)

                val detailedMessage = if (response.code() >= 500 && diagnostic != null) {
                    "$msg\nجزئیات فنی: $diagnostic"
                } else {
                    msg
                }

                return@withContext AuthResult.Error(detailedMessage)
            }

            val token = json?.optString("token").orEmpty()
                .ifBlank { json?.optString("accessToken").orEmpty() }
            if (token.isNotBlank() && status.equals("approved", ignoreCase = true)) {
                tokenStorage.saveSession(token)
                val sessionResponse = runCatching { apiService.getSession() }.getOrNull()
                val userDto = sessionResponse?.body()?.user ?: parseUserFromJson(json)
                if (userDto != null) {
                    val entity = mapUserToEntity(userDto, fallbackPhone = normalizedMobile)
                    studentDao.insert(entity)
                    prefs.setLoggedInMobile(entity.mobile)
                    registerFcmToken()
                    return@withContext AuthResult.Success(entity)
                }
            }

            tokenStorage.clearSession()
            AuthResult.Pending(
                message = extractMessage(json) ?: "درخواست ثبت‌نام شما ثبت شد و در انتظار تأیید مدیر آموزشگاه است.",
                mobile = normalizedMobile
            )
        } catch (_: IOException) {
            AuthResult.Error("اتصال به سرور شکوه اندیشه برقرار نشد. وضعیت اینترنت خود را بررسی کنید.")
        } catch (_: Exception) {
            AuthResult.Error("خطا در ارسال درخواست ثبت‌نام. لطفاً دوباره تلاش کنید.")
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        clearSessionData()
    }

    private suspend fun clearSessionData() {
        tokenStorage.clearSession()
        prefs.setLoggedInMobile(null)
        studentDao.deleteAll()
    }

    suspend fun setNotifyClassStart(enabled: Boolean) {
        prefs.setNotifyClassStart(enabled)
    }

    suspend fun setNotifyDeadline(enabled: Boolean) {
        prefs.setNotifyDeadline(enabled)
    }

    // ---- Connected Campus APIs ----

    suspend fun fetchMe(): CampusResult<CampusIdentityMe> = executeCampusCall {
        val resp = apiService.getCampusResource("me")
        parseCampusJson(resp) { json ->
            CampusIdentityMe(
                type = json.optString("type", ""),
                id = json.optInt("id", 0)
            )
        }
    }

    suspend fun fetchMessages(currentStudentId: Int): CampusResult<MessagesPayload> = executeCampusCall {
        val resp = apiService.getCampusResource("messages")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            val list = buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    val senderType = obj.optString("sender_type", obj.optString("from_type", ""))
                    val senderId = obj.optInt("sender_id", obj.optInt("from_id", 0))
                    val fromStudent = senderType.equals("student", ignoreCase = true) ||
                        (currentStudentId > 0 && senderId == currentStudentId && !senderType.equals("admin", ignoreCase = true) && !senderType.equals("teacher", ignoreCase = true))
                    val senderName = obj.optString("sender_name", "").ifBlank {
                        when {
                            fromStudent -> "شما"
                            senderType.equals("teacher", ignoreCase = true) -> "استاد"
                            else -> "واحد آموزش"
                        }
                    }
                    val subject = obj.optString("subject", "").ifBlank { "پیام آموزشی" }
                    val msgText = obj.optString("message", obj.optString("body", obj.optString("text", "")))
                    val attachment = obj.optString("attachment_url", "").takeIf { it.isNotBlank() && it != "null" }
                    add(
                        CampusMessageItem(
                            id = obj.optInt("id", i + 1),
                            senderType = senderType,
                            senderId = senderId,
                            senderName = senderName,
                            toType = obj.optString("to_type", "admin"),
                            toId = obj.optInt("to_id", 1),
                            subject = subject,
                            message = msgText,
                            attachmentUrl = attachment,
                            isRead = parseBoolFlag(obj, "is_read", default = true),
                            createdAt = formatServerDateTime(obj.optString("created_at", "")),
                            isFromStudent = fromStudent
                        )
                    )
                }
            }
            val unread = json.optInt("unread", list.count { !it.isRead && !it.isFromStudent })
            MessagesPayload(items = list, unread = unread)
        }
    }

    suspend fun sendMessage(subject: String, message: String): CampusResult<Int> = executeCampusCall {
        val resp = apiService.sendCampusMessage(
            body = SendCampusMessageRequest(
                toType = "admin",
                toId = 1,
                subject = subject.trim().ifBlank { "پیام زبان‌آموز" },
                message = message.trim(),
                attachmentUrl = null
            )
        )
        parseCampusJson(resp) { json ->
            json.optInt("id", 0)
        }
    }

    suspend fun markMessageRead(id: Int): CampusResult<Unit> = executeCampusCall {
        val resp = apiService.patchCampusId("messages", MarkIdPatchRequest(id = id))
        parseCampusJson(resp) { Unit }
    }

    suspend fun fetchNotices(): CampusResult<List<AnnouncementItem>> = executeCampusCall {
        val resp = apiService.getCampusResource("notices")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    val priority = obj.optString("priority", "")
                    val important = parseBoolFlag(obj, "is_important", default = false) ||
                        parseBoolFlag(obj, "important", default = false) ||
                        priority.equals("high", ignoreCase = true) ||
                        priority.equals("urgent", ignoreCase = true)
                    val category = obj.optString("category", obj.optString("type", "")).ifBlank {
                        if (important) "اطلاعیه مهم" else "اطلاعیه آموزشی"
                    }
                    val title = obj.optString("title", "اطلاعیه آموزشگاه")
                    val body = obj.optString("body", obj.optString("message", obj.optString("content", "")))
                    val rawDate = obj.optString("created_at", obj.optString("published_at", ""))
                    add(
                        AnnouncementItem(
                            id = obj.optInt("id", i + 1),
                            categoryLabel = category,
                            isImportant = important,
                            dateLabel = formatServerDateTime(rawDate),
                            title = title,
                            body = body,
                            isRead = parseBoolFlag(obj, "is_read", default = false)
                        )
                    )
                }
            }
        }
    }

    suspend fun markNoticeRead(id: Int): CampusResult<Unit> = executeCampusCall {
        val resp = apiService.patchCampusId("notices", MarkIdPatchRequest(id = id))
        parseCampusJson(resp) { Unit }
    }

    suspend fun fetchCalendar(): CampusResult<List<CalendarEventItem>> = executeCampusCall {
        val resp = apiService.getCampusResource("calendar")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    val eventType = obj.optString("event_type", "class")
                    val title = obj.optString("title", "").ifBlank { "جلسه آموزشی" }
                    val isExam = eventType.contains("exam", ignoreCase = true) ||
                        eventType.contains("quiz", ignoreCase = true) ||
                        title.contains("آزمون")
                    val classIdRaw = obj.optInt("class_id", 0)
                    add(
                        CalendarEventItem(
                            id = obj.optInt("id", i + 1),
                            title = title,
                            details = obj.optString("details", "").takeIf { it != "null" }.orEmpty(),
                            eventType = eventType,
                            startsAt = formatServerDateTime(obj.optString("starts_at", "")),
                            endsAt = formatServerDateTime(obj.optString("ends_at", "")),
                            classId = classIdRaw.takeIf { it > 0 },
                            classTitle = obj.optString("class_title", "").takeIf { it != "null" }.orEmpty(),
                            createdAt = formatServerDateTime(obj.optString("created_at", "")),
                            isExam = isExam
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchTickets(): CampusResult<List<CampusTicketSummary>> = executeCampusCall {
        val resp = apiService.getCampusResource("tickets")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    add(parseTicketSummary(obj, fallbackIndex = i + 1))
                }
            }
        }
    }

    suspend fun fetchTicketDetail(ticketId: Int): CampusResult<CampusTicketDetail> = executeCampusCall {
        val resp = apiService.getTicketDetail(ticketId = ticketId)
        parseCampusJson(resp) { json ->
            val ticketObj = json.optJSONObject("ticket") ?: JSONObject().apply { put("id", ticketId) }
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            CampusTicketDetail(
                ticket = parseTicketSummary(ticketObj, fallbackIndex = ticketId),
                replies = parseTicketReplies(itemsArray)
            )
        }
    }

    suspend fun createTicket(
        subject: String,
        message: String,
        category: String = "عمومی",
        priority: String = "normal"
    ): CampusResult<Int> = executeCampusCall {
        val resp = apiService.createCampusTicket(
            body = CreateTicketRequest(
                subject = subject.trim(),
                message = message.trim(),
                category = category.trim().ifBlank { "عمومی" },
                priority = priority.trim().ifBlank { "normal" }
            )
        )
        parseCampusJson(resp) { json ->
            json.optInt("id", 0)
        }
    }

    suspend fun replyTicket(ticketId: Int, message: String): CampusResult<List<CampusTicketReply>> = executeCampusCall {
        val resp = apiService.replyCampusTicket(
            body = ReplyTicketPatchRequest(
                id = ticketId,
                message = message.trim()
            )
        )
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            parseTicketReplies(itemsArray)
        }
    }

    suspend fun fetchLibrary(): CampusResult<List<LibraryResource>> = executeCampusCall {
        val resp = apiService.getCampusResource("library")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    val mime = obj.optString("mime", "").takeIf { it != "null" }.orEmpty()
                    val url = obj.optString("url", "").takeIf { it != "null" }.orEmpty()
                    val category = obj.optString("category", "").takeIf { it != "null" }.orEmpty()
                    val classIdRaw = obj.optInt("class_id", 0)
                    val teacherIdRaw = obj.optInt("teacher_id", 0)
                    add(
                        LibraryResource(
                            id = obj.optInt("id", i + 1),
                            title = obj.optString("title", "منبع آموزشی"),
                            description = obj.optString("description", "").takeIf { it != "null" }.orEmpty(),
                            category = category,
                            mime = mime,
                            url = url,
                            classId = classIdRaw.takeIf { it > 0 },
                            teacherId = teacherIdRaw.takeIf { it > 0 },
                            createdAt = formatServerDateTime(obj.optString("created_at", "")),
                            classTitle = obj.optString("class_title", "").takeIf { it != "null" }.orEmpty(),
                            type = classifyResourceType(mime, url, category)
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchArchives(): CampusResult<List<ArchiveSessionItem>> = executeCampusCall {
        val resp = apiService.getCampusResource("archives")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    val mime = obj.optString("mime", "").takeIf { it != "null" }.orEmpty()
                    val url = obj.optString("url", "").takeIf { it != "null" }.orEmpty()
                    val classIdRaw = obj.optInt("class_id", 0)
                    val durationRaw = obj.optInt("duration_minutes", 0)
                    add(
                        ArchiveSessionItem(
                            id = obj.optInt("id", i + 1),
                            classId = classIdRaw.takeIf { it > 0 },
                            title = obj.optString("title", "جلسه ضبط‌شده"),
                            description = obj.optString("description", "").takeIf { it != "null" }.orEmpty(),
                            mime = mime,
                            url = url,
                            durationMinutes = durationRaw.takeIf { it > 0 },
                            sessionDate = formatServerDateTime(obj.optString("session_date", "")),
                            createdAt = formatServerDateTime(obj.optString("created_at", "")),
                            classTitle = obj.optString("class_title", "").takeIf { it != "null" }.orEmpty(),
                            type = classifyResourceType(mime, url, "")
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchCertificates(): CampusResult<List<CertificateItem>> = executeCampusCall {
        val resp = apiService.getCampusResource("certificates")
        parseCampusJson(resp) { json ->
            val itemsArray = json.optJSONArray("items") ?: JSONArray()
            buildList {
                for (i in 0 until itemsArray.length()) {
                    val obj = itemsArray.optJSONObject(i) ?: continue
                    add(
                        CertificateItem(
                            id = obj.optInt("id", i + 1),
                            title = obj.optString("title", "گواهینامه دوره"),
                            courseTitle = obj.optString("course_title", "").takeIf { it != "null" }.orEmpty(),
                            certificateCode = obj.optString("certificate_code", "").takeIf { it != "null" }.orEmpty(),
                            issuedAt = formatServerDateTime(obj.optString("issued_at", ""))
                        )
                    )
                }
            }
        }
    }

    /**
     * Strictly read-only board fetch (`GET /api/campus?resource=board&class_id=CLASS_ID`).
     * Students never mutate or PUT board data.
     */
    suspend fun fetchBoard(classId: Int, classTitle: String): CampusResult<CampusBoardState> = executeCampusCall {
        val resp = apiService.getClassBoard(classId = classId)
        parseCampusJson(resp) { json ->
            val boardObj = json.optJSONObject("board")
                ?: parseJsonSafely(json.optString("board", ""))
            val pagesArray = boardObj?.optJSONArray("pages") ?: JSONArray()
            val activePage = boardObj?.optInt("activePage", 0) ?: 0
            val updatedAt = json.optString("updated_at", "").takeIf { it.isNotBlank() && it != "null" }
            val readOnly = json.optBoolean("read_only", true)

            val parsedPages = buildList {
                for (i in 0 until pagesArray.length()) {
                    add(parseBoardPage(index = i, raw = pagesArray.opt(i)))
                }
            }
            CampusBoardState(
                classId = classId,
                classTitle = classTitle,
                pages = parsedPages,
                activePage = activePage.coerceIn(0, (parsedPages.size - 1).coerceAtLeast(0)),
                updatedAt = updatedAt?.let { formatServerDateTime(it) },
                readOnly = readOnly
            )
        }
    }

    suspend fun openCampusFile(
        context: Context,
        resource: String,
        fileId: Int,
        mimeHint: String,
        titleHint: String,
        fallbackUrl: String
    ): FileOpenOutcome = withContext(Dispatchers.IO) {
        try {
            val response = apiService.downloadCampusFile(resource = resource, fileId = fileId)
            if (!response.isSuccessful) {
                val errJson = parseJsonSafely(response.errorBody()?.string())
                val msg = extractMessage(errJson)
                    ?: "خطا در دریافت فایل از سرور (کد ${toPersianDigits(response.code().toString())})."
                return@withContext FileOpenOutcome.Error(msg)
            }

            val body = response.body()
                ?: return@withContext FileOpenOutcome.Error("پاسخ خالی از سرور دریافت شد.")

            val headerContentType = response.headers()["Content-Type"]
                ?: body.contentType()?.toString()
                ?: ""

            if (headerContentType.contains("application/json", ignoreCase = true)) {
                val rawText = body.string()
                val json = parseJsonSafely(rawText)
                val targetUrl = json?.optString("url", "")?.takeIf { it.isNotBlank() && it != "null" }
                    ?: fallbackUrl.takeIf { it.isNotBlank() }
                    ?: return@withContext FileOpenOutcome.Error(
                        extractMessage(json) ?: "آدرس فایل در پاسخ سرور یافت نشد."
                    )
                return@withContext launchExternalUrl(context, targetUrl)
            }

            val resolvedMime = headerContentType.substringBefore(';').trim()
                .takeIf { it.isNotBlank() && it != "application/octet-stream" }
                ?: mimeHint.takeIf { it.isNotBlank() }
                ?: "application/octet-stream"

            val disposition = response.headers()["Content-Disposition"].orEmpty()
            val fileNameFromHeader = parseContentDispositionFileName(disposition)
            val ext = fileNameFromHeader?.substringAfterLast('.', "")
                ?.takeIf { it.isNotBlank() && it.length <= 6 }
                ?: MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime)
                ?: guessExtensionFromMimeOrUrl(resolvedMime, fallbackUrl)

            val safeBase = sanitizeFileName(titleHint.ifBlank { "${resource}_$fileId" })
            val finalFileName = if (ext.isNotBlank()) "${safeBase}_$fileId.$ext" else "${safeBase}_$fileId"

            val downloadsDir = File(context.cacheDir, "campus_downloads").apply {
                if (!exists()) mkdirs()
            }
            val targetFile = File(downloadsDir, finalFileName)
            val canonicalDir = downloadsDir.canonicalPath
            val canonicalTarget = targetFile.canonicalPath
            if (!canonicalTarget.startsWith(canonicalDir + File.separator)) {
                return@withContext FileOpenOutcome.Error("مسیر فایل دریافتی نامعتبر است.")
            }

            body.byteStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile
            )
            withContext(Dispatchers.Main) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, resolvedMime)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(viewIntent, "باز کردن فایل").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(chooser)
                    FileOpenOutcome.Success("فایل با موفقیت دریافت و باز شد.")
                } catch (_: ActivityNotFoundException) {
                    FileOpenOutcome.Error("برنامه‌ای برای نمایش این نوع فایل روی دستگاه یافت نشد.")
                }
            }
        } catch (_: IOException) {
            FileOpenOutcome.Error("خطا در اتصال به سرور هنگام دریافت فایل.")
        } catch (_: Exception) {
            FileOpenOutcome.Error("امکان باز کردن این فایل وجود نداشت.")
        }
    }

    private suspend fun launchExternalUrl(context: Context, rawUrl: String): FileOpenOutcome {
        val resolved = when {
            rawUrl.startsWith("https://", ignoreCase = true) ||
                rawUrl.startsWith("http://", ignoreCase = true) -> rawUrl
            rawUrl.startsWith("/") -> NetworkModule.BASE_URL.trimEnd('/') + rawUrl
            else -> return FileOpenOutcome.Error("نشانی فایل پشتیبانی نمی‌شود.")
        }
        val parsed = Uri.parse(resolved)
        val scheme = parsed.scheme.orEmpty().lowercase()
        if (scheme != "http" && scheme != "https") {
            return FileOpenOutcome.Error("پروتکل نشانی فایل مجاز نیست.")
        }
        return withContext(Dispatchers.Main) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                FileOpenOutcome.Success("در حال باز کردن فایل در مرورگر یا پخش‌کننده...")
            } catch (_: ActivityNotFoundException) {
                FileOpenOutcome.Error("برنامه‌ای برای باز کردن این نشانی یافت نشد.")
            }
        }
    }

    // ---- Helpers ----

    private suspend fun <T> executeCampusCall(block: suspend () -> CampusResult<T>): CampusResult<T> =
        withContext(Dispatchers.IO) {
            try {
                block()
            } catch (_: IOException) {
                CampusResult.Error("ارتباط با سرور برقرار نشد. اتصال اینترنت را بررسی کنید.")
            } catch (_: Exception) {
                CampusResult.Error("خطا در پردازش اطلاعات دریافتی از سرور.")
            }
        }

    private fun <T> parseCampusJson(
        response: Response<ResponseBody>,
        mapper: (JSONObject) -> T
    ): CampusResult<T> {
        val raw = if (response.isSuccessful) {
            response.body()?.string()
        } else {
            response.errorBody()?.string()
        }
        val json = parseJsonSafely(raw)
        if (!response.isSuccessful) {
            logDebugHttpError(response, raw)
            val msg = extractMessage(json)
                ?: "خطا در دریافت اطلاعات از سرور (کد ${toPersianDigits(response.code().toString())})."
            return CampusResult.Error(msg)
        }
        if (json == null) {
            return CampusResult.Error("ساختار پاسخ سرور نامعتبر است.")
        }
        return CampusResult.Success(mapper(json))
    }
        private fun parseTicketSummary(obj: JSONObject, fallbackIndex: Int): CampusTicketSummary {
        val subject = obj.optString("subject", "").ifBlank { "درخواست پشتیبانی" }
        val message = obj.optString("message", obj.optString("description", ""))
        val category = obj.optString("category", "عمومی").takeIf { it.isNotBlank() && it != "null" } ?: "عمومی"
        val priority = obj.optString("priority", "normal").takeIf { it.isNotBlank() && it != "null" } ?: "normal"
        val status = obj.optString("status", "open").takeIf { it.isNotBlank() && it != "null" } ?: "open"
        return CampusTicketSummary(
            id = obj.optInt("id", fallbackIndex),
            subject = subject,
            message = message,
            category = category,
            priority = priority,
            status = status,
            createdAt = formatServerDateTime(obj.optString("created_at", "")),
            updatedAt = formatServerDateTime(obj.optString("updated_at", ""))
        )
    }

    private fun parseTicketReplies(itemsArray: JSONArray): List<CampusTicketReply> = buildList {
        for (i in 0 until itemsArray.length()) {
            val obj = itemsArray.optJSONObject(i) ?: continue
            val senderType = obj.optString("sender_type", obj.optString("author_type", ""))
            val isFromStudent = senderType.equals("student", ignoreCase = true) ||
                obj.optBoolean("is_student", false)
            val senderName = obj.optString("sender_name", "").takeIf { it.isNotBlank() && it != "null" }
                ?: if (isFromStudent) "شما" else "پشتیبانی آموزشگاه"
            val text = obj.optString("message", obj.optString("body", obj.optString("text", "")))
            add(
                CampusTicketReply(
                    id = obj.optInt("id", i + 1),
                    senderType = senderType,
                    senderName = senderName,
                    message = text,
                    createdAt = formatServerDateTime(obj.optString("created_at", "")),
                    isFromStudent = isFromStudent
                )
            )
        }
    }

    private fun parseBoardPage(index: Int, raw: Any?): BoardPage {
        val fallbackTitle = "صفحه ${toPersianDigits((index + 1).toString())}"
        if (raw == null || raw == JSONObject.NULL) {
            return BoardPage(index = index, title = fallbackTitle, lines = emptyList(), elementCount = 0)
        }
        if (raw is String) {
            val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
            return BoardPage(index = index, title = fallbackTitle, lines = lines, elementCount = lines.size)
        }
        if (raw is JSONObject) {
            val title = raw.optString("title", raw.optString("name", "")).takeIf { it.isNotBlank() && it != "null" }
                ?: fallbackTitle
            val lines = mutableListOf<String>()
            val directText = raw.optString("text", raw.optString("content", ""))
                .takeIf { it.isNotBlank() && it != "null" }
            if (directText != null) {
                lines.addAll(directText.lines().map { it.trim() }.filter { it.isNotBlank() })
            }
            val elementsArr = raw.optJSONArray("elements")
                ?: raw.optJSONArray("items")
                ?: raw.optJSONArray("strokes")
                ?: raw.optJSONArray("objects")
            var elementCount = lines.size
            if (elementsArr != null) {
                elementCount = maxOf(elementCount, elementsArr.length())
                for (j in 0 until elementsArr.length()) {
                    val el = elementsArr.opt(j)
                    when (el) {
                        is String -> if (el.isNotBlank()) lines.add(el.trim())
                        is JSONObject -> {
                            val txt = el.optString("text", el.optString("label", el.optString("title", "")))
                                .takeIf { it.isNotBlank() && it != "null" }
                            if (txt != null) lines.add(txt.trim())
                        }
                    }
                }
            }
            return BoardPage(
                index = index,
                title = title,
                lines = lines.distinct(),
                elementCount = elementCount
            )
        }
        if (raw is JSONArray) {
            val lines = mutableListOf<String>()
            for (j in 0 until raw.length()) {
                when (val el = raw.opt(j)) {
                    is String -> if (el.isNotBlank()) lines.add(el.trim())
                    is JSONObject -> {
                        val txt = el.optString("text", el.optString("label", ""))
                            .takeIf { it.isNotBlank() && it != "null" }
                        if (txt != null) lines.add(txt.trim())
                    }
                }
            }
            return BoardPage(index = index, title = fallbackTitle, lines = lines, elementCount = raw.length())
        }
        return BoardPage(index = index, title = fallbackTitle, lines = emptyList(), elementCount = 0)
    }

    private fun classifyResourceType(mime: String, url: String, category: String): ResourceType {
        val m = mime.lowercase()
        val u = url.lowercase()
        val c = category.lowercase()
        return when {
            m.contains("pdf") || u.endsWith(".pdf") || c.contains("pdf") || c.contains("کتاب") || c.contains("جزوه") -> ResourceType.PDF
            m.startsWith("audio/") || u.endsWith(".mp3") || u.endsWith(".wav") || u.endsWith(".m4a") || c.contains("صوت") -> ResourceType.AUDIO
            m.startsWith("video/") || u.endsWith(".mp4") || u.endsWith(".webm") || u.endsWith(".mkv") || c.contains("ویدیو") -> ResourceType.VIDEO
            else -> ResourceType.OTHER
        }
    }

    private fun parseBoolFlag(obj: JSONObject, key: String, default: Boolean): Boolean {
        if (!obj.has(key) || obj.isNull(key)) return default
        val value = obj.opt(key) ?: return default
        return when (value) {
            is Boolean -> value
            is Number -> value.toInt() != 0
            is String -> value.equals("true", ignoreCase = true) || value == "1"
            else -> default
        }
    }

    private fun parseContentDispositionFileName(header: String): String? {
        if (header.isBlank()) return null
        val match = Regex("""filename\*?=(?:UTF-8''|")?([^";]+)"?""", RegexOption.IGNORE_CASE)
            .find(header)
        return match?.groupValues?.getOrNull(1)?.trim()
    }

    private fun sanitizeFileName(name: String): String {
        val cleaned = name.replace(Regex("""[^a-zA-Z0-9._\-\u0600-\u06FF]+"""), "_")
            .trim('_', '.')
        return cleaned.take(40).ifBlank { "campus_file" }
    }

    private fun guessExtensionFromMimeOrUrl(mime: String, url: String): String {
        val fromUrl = url.substringBefore('?').substringAfterLast('.', "")
        if (fromUrl.isNotBlank() && fromUrl.length <= 5 && fromUrl.all { it.isLetterOrDigit() }) {
            return fromUrl.lowercase()
        }
        return when {
            mime.contains("pdf", ignoreCase = true) -> "pdf"
            mime.contains("mpeg", ignoreCase = true) -> "mp3"
            mime.contains("mp4", ignoreCase = true) -> "mp4"
            mime.contains("png", ignoreCase = true) -> "png"
            mime.contains("jpeg", ignoreCase = true) || mime.contains("jpg", ignoreCase = true) -> "jpg"
            else -> ""
        }
    }

    private fun parseJsonSafely(raw: String?): JSONObject? {
        if (raw.isNullOrBlank()) return null
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractMessage(json: JSONObject?): String? {
        if (json == null) return null
        val err = json.optString("error").trim()
        if (err.isNotBlank() && err != "null") return err
        val msg = json.optString("message").trim()
        if (msg.isNotBlank() && msg != "null") return msg
        return null
    }

    private fun logDebugHttpError(response: Response<*>, rawErrorBody: String?) {
        if (!BuildConfig.DEBUG) return
        val req = response.raw().request
        val safeBody = rawErrorBody
            .orEmpty()
            .replace(Regex(""""(token|accessToken|password)"\s*:\s*"[^"]*"""", RegexOption.IGNORE_CASE)) {
                "\"${it.groupValues[1]}\":\"[REDACTED]\""
            }
            .take(1000)
            .ifBlank { "<empty>" }
        runCatching {
            Log.d(
                "ShokoohHttp",
                "HTTP ${response.code()} ${req.method} ${req.url} | errorBody=$safeBody"
            )
        }
    }

    private fun parseUserFromJson(json: JSONObject?): MobileAuthUserDto? {
        val userObj = json?.optJSONObject("user") ?: return null
        return MobileAuthUserDto(
            id = userObj.optInt("id", 0),
            studentId = userObj.optInt("student_id", 0),
            name = userObj.optString("name", ""),
            phone = userObj.optString("phone", ""),
            level = userObj.optString("level", "").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    private fun mapUserToEntity(user: MobileAuthUserDto, fallbackPhone: String = ""): StudentAccountEntity {
        val cleanName = user.name.trim().ifBlank { "زبان‌آموز شکوه اندیشه" }
        val parts = cleanName.split(Regex("\\s+"), limit = 2)
        val first = parts.firstOrNull().orEmpty().ifBlank { cleanName }
        val last = parts.getOrNull(1).orEmpty()
        val phone = normalizeDigits(user.phone.ifBlank { fallbackPhone }).trim()
        val code = when {
            user.studentId > 0 -> user.studentId.toString()
            user.id > 0 -> user.id.toString()
            else -> ""
        }
        return StudentAccountEntity(
            mobile = phone,
            serverUserId = user.id,
            studentId = user.studentId,
            fullName = cleanName,
            firstName = first,
            lastName = last,
            studentCode = code,
            level = user.level?.takeIf { it.isNotBlank() } ?: "تعیین‌نشده",
            status = AccountStatusType.APPROVED.name
        )
    }
        companion object {
        fun normalizeDigits(input: String): String {
            val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
            val sb = StringBuilder(input.length)
            for (ch in input) {
                val pIdx = persian.indexOf(ch)
                val aIdx = arabic.indexOf(ch)
                when {
                    pIdx >= 0 -> sb.append(('0'.code + pIdx).toChar())
                    aIdx >= 0 -> sb.append(('0'.code + aIdx).toChar())
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        fun toPersianDigits(input: String): String {
            val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            val sb = StringBuilder(input.length)
            for (ch in input) {
                if (ch in '0'..'9') {
                    sb.append(persian[ch - '0'])
                } else {
                    sb.append(ch)
                }
            }
            return sb.toString()
        }

        fun formatServerDateTime(raw: String): String {
            val clean = raw.trim()
            if (clean.isBlank() || clean == "null") return ""
            // Handle ISO 8601 like 2026-12-11T17:30:00Z or 2026-12-11 17:30:00
            val match = Regex("""^(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2})""").find(clean)
            if (match != null) {
                val datePart = match.groupValues[1]
                val timePart = match.groupValues[2]
                return toPersianDigits("$datePart • $timePart")
            }
            return toPersianDigits(clean)
        }
    }
}
