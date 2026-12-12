package com.example

import com.example.data.remote.CreateTicketRequest
import com.example.data.remote.MarkIdPatchRequest
import com.example.data.remote.MobileAuthRequest
import com.example.data.remote.NetworkModule
import com.example.data.remote.ReplyTicketPatchRequest
import com.example.data.remote.SendCampusMessageRequest
import com.example.data.remote.ShokoohApiService
import com.example.data.repository.AcademyRepository
import com.squareup.moshi.Types
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AcademyApiContractTest {

    private data class CapturedRequest(
        val method: String,
        val fullUrl: String,
        val path: String,
        val query: String?,
        val authHeader: String?,
        val bodyText: String
    )

    private val mapAdapter = NetworkModule.moshi.adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    private fun parseJsonMap(raw: String): Map<String, Any?> {
        return mapAdapter.fromJson(raw) ?: emptyMap()
    }

    private fun createMockedApi(
        tokenProvider: () -> String? = { "test_token_123" },
        handler: (CapturedRequest) -> Pair<Int, String>
    ): Pair<ShokoohApiService, MutableList<CapturedRequest>> {
        val captured = mutableListOf<CapturedRequest>()

        val interceptor = Interceptor { chain ->
            val orig = chain.request()
            val isAuthPost = orig.method.equals("POST", ignoreCase = true) &&
                orig.url.encodedPath.endsWith("/api/mobile-auth")

            val reqBuilder = orig.newBuilder()
                .header("Accept", "application/json")
            if (!isAuthPost) {
                tokenProvider()?.let { token ->
                    reqBuilder.header("Authorization", "Bearer $token")
                }
            }
            val built: Request = reqBuilder.build()
            val bodyBuf = Buffer()
            built.body?.writeTo(bodyBuf)
            val snap = CapturedRequest(
                method = built.method,
                fullUrl = built.url.toString(),
                path = built.url.encodedPath,
                query = built.url.encodedQuery,
                authHeader = built.header("Authorization"),
                bodyText = bodyBuf.readUtf8()
            )
            captured.add(snap)

            val (code, json) = handler(snap)
            Response.Builder()
                .request(built)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("OK")
                .body(json.toResponseBody("application/json; charset=utf-8".toMediaType()))
                .build()
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .build()

        val service = Retrofit.Builder()
            .baseUrl(NetworkModule.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(NetworkModule.moshi))
            .build()
            .create(ShokoohApiService::class.java)

        return service to captured
    }

    @Test
    fun `register and login contracts match mobile-auth spec`() = runTest {
        val (api, captured) = createMockedApi(tokenProvider = { "stale_token_should_not_be_sent" }) { req ->
            when {
                req.method == "POST" && req.path == "/api/mobile-auth" && req.bodyText.contains("register") ->
                    200 to """{"ok":true,"status":"pending","message":"در انتظار تایید"}"""
                req.method == "POST" && req.path == "/api/mobile-auth" && req.bodyText.contains("login") ->
                    403 to """{"status":"pending","error":"حساب شما هنوز تأیید نشده است."}"""
                req.method == "GET" && req.path == "/api/mobile-auth" ->
                    200 to """{"ok":true,"user":{"id":1,"student_id":1,"name":"علی رضایی","phone":"09123456789","level":"Intermediate"}}"""
                else -> 404 to "{}"
            }
        }

        val regResp = api.mobileAuth(
            MobileAuthRequest(
                action = "register",
                phone = "09123456789",
                password = "secret123",
                firstName = "علی",
                lastName = "رضایی"
            )
        )
        assertTrue(regResp.isSuccessful)
        assertEquals("https://shokoohandisheh.dpdns.org/", NetworkModule.BASE_URL)
        assertEquals("https://shokoohandisheh.dpdns.org/api/mobile-auth", captured[0].fullUrl)
        val regJson = parseJsonMap(captured[0].bodyText)
        assertEquals("register", regJson["action"])
        assertEquals("علی", regJson["first_name"])
        assertEquals("رضایی", regJson["last_name"])
        assertEquals("09123456789", regJson["phone"])
        assertNull(captured[0].authHeader)

        val loginPendingResp = api.mobileAuth(
            MobileAuthRequest(action = "login", phone = "09123456789", password = "secret123")
        )
        assertEquals(403, loginPendingResp.code())
        val pendingJson = parseJsonMap(loginPendingResp.errorBody()!!.string())
        assertEquals("pending", pendingJson["status"])

        val sessionResp = api.getSession()
        assertTrue(sessionResp.isSuccessful)
        assertEquals("Bearer stale_token_should_not_be_sent", captured[2].authHeader)
        assertEquals("علی رضایی", sessionResp.body()?.user?.name)
    }

    @Test
    fun `campus endpoints send Bearer token and exact payloads without PUT board or admin`() = runTest {
        val (api, captured) = createMockedApi(tokenProvider = { "valid_jwt_abc" }) { req ->
            when {
                req.path == "/api/campus" && req.query == "resource=messages" && req.method == "POST" ->
                    200 to """{"ok":true,"id":42}"""
                req.path == "/api/campus" && req.query == "resource=messages" && req.method == "PATCH" ->
                    200 to """{"ok":true,"changes":1}"""
                req.path == "/api/campus" && req.query == "resource=notices" && req.method == "PATCH" ->
                    200 to """{"ok":true}"""
                req.path == "/api/campus" && req.query == "resource=tickets" && req.method == "POST" ->
                    200 to """{"ok":true,"id":77}"""
                req.path == "/api/campus" && req.query == "resource=tickets" && req.method == "PATCH" ->
                    200 to """{"ok":true,"items":[]}"""
                req.path == "/api/campus" && req.query == "resource=board&class_id=5" && req.method == "GET" ->
                    200 to """{"board":{"pages":[{"title":"P1"}],"activePage":0},"updated_at":"2026-12-11T10:00:00Z","read_only":true}"""
                else -> 200 to """{"items":[]}"""
            }
        }

        api.getCampusResource("me")
        api.getCampusResource("messages")
        api.sendCampusMessage(
            body = SendCampusMessageRequest(
                subject = "سوال",
                message = "متن پیام"
            )
        )
        api.patchCampusId("messages", MarkIdPatchRequest(id = 10))
        api.getCampusResource("notices")
        api.patchCampusId("notices", MarkIdPatchRequest(id = 20))
        api.getCampusResource("calendar")
        api.getCampusResource("tickets")
        api.getTicketDetail(ticketId = 77)
        api.createCampusTicket(body = CreateTicketRequest(subject = "موضوع", message = "توضیحات"))
        api.replyCampusTicket(body = ReplyTicketPatchRequest(id = 77, message = "پاسخ تکمیلی"))
        api.getCampusResource("library")
        api.getCampusResource("archives")
        api.getCampusResource("certificates")
        api.getClassBoard(classId = 5)
        api.downloadCampusFile(resource = "library", fileId = 3)
        api.downloadCampusFile(resource = "archives", fileId = 9)

        assertTrue(captured.all { it.authHeader == "Bearer valid_jwt_abc" })
        assertTrue(captured.none { it.path.contains("mobile-admin") })
        assertTrue(captured.none { it.method == "PUT" })

        val msgPost = captured.first { it.query == "resource=messages" && it.method == "POST" }
        val msgPostJson = parseJsonMap(msgPost.bodyText)
        assertEquals("admin", msgPostJson["to_type"])
        assertEquals(1.0, msgPostJson["to_id"])
        assertEquals("سوال", msgPostJson["subject"])
        assertEquals("متن پیام", msgPostJson["message"])

        val ticketReply = captured.first { it.query == "resource=tickets" && it.method == "PATCH" }
        val replyJson = parseJsonMap(ticketReply.bodyText)
        assertEquals(77.0, replyJson["id"])
        assertEquals("پاسخ تکمیلی", replyJson["message"])
        assertFalse(replyJson.containsKey("status"))
    }

    @Test
    fun `digit normalization and server datetime formatting work cleanly`() {
        assertEquals("09123456789", AcademyRepository.normalizeDigits("۰۹۱۲۳۴۵۶۷۸۹"))
        assertEquals("2026-12-11 • 17:30", AcademyRepository.normalizeDigits(
            AcademyRepository.formatServerDateTime("2026-12-11T17:30:00Z")
        ))
    }
}
