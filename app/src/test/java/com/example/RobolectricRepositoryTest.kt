package com.example

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.SessionPreferencesStore
import com.example.data.local.SessionTokenStore
import com.example.data.model.ResourceType
import com.example.data.remote.AuthInterceptor
import com.example.data.remote.NetworkModule
import com.example.data.remote.ShokoohApiService
import com.example.data.repository.AcademyRepository
import com.example.data.repository.AuthResult
import com.example.data.repository.CampusResult
import com.example.data.repository.SessionCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RobolectricRepositoryTest {

    private class InMemoryTokenStore : SessionTokenStore {
        var token: String? = null
        var expiresAt: Long = 0L

        override fun saveSession(token: String, expiresAtMillis: Long) {
            this.token = token
            this.expiresAt = expiresAtMillis
        }

        override fun getValidToken(): String? {
            val t = token ?: return null
            if (System.currentTimeMillis() >= expiresAt) {
                clearSession()
                return null
            }
            return t
        }

        override fun clearSession() {
            token = null
            expiresAt = 0L
        }
    }

    private class InMemoryPrefsStore : SessionPreferencesStore {
        private val mobile = MutableStateFlow<String?>(null)
        private val classStart = MutableStateFlow(true)
        private val deadline = MutableStateFlow(true)
        override val loggedInMobile: Flow<String?> = mobile
        override val notifyClassStart: Flow<Boolean> = classStart
        override val notifyDeadline: Flow<Boolean> = deadline
        override suspend fun setLoggedInMobile(mobile: String?) { this.mobile.value = mobile }
        override suspend fun setNotifyClassStart(enabled: Boolean) { classStart.value = enabled }
        override suspend fun setNotifyDeadline(enabled: Boolean) { deadline.value = enabled }
    }

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var prefs: InMemoryPrefsStore
    private lateinit var tokenStore: InMemoryTokenStore

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = InMemoryPrefsStore()
        tokenStore = InMemoryTokenStore()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun buildRepo(
        onUnauthorized: () -> Unit = {},
        handler: (method: String, path: String, query: String?, auth: String?, body: String) -> Triple<Int, String, String>
    ): AcademyRepository {
        val mockNetworkInterceptor = Interceptor { chain ->
            val req = chain.request()
            val buf = Buffer()
            req.body?.writeTo(buf)
            val (code, contentType, payload) = handler(
                req.method,
                req.url.encodedPath,
                req.url.encodedQuery,
                req.header("Authorization"),
                buf.readUtf8()
            )
            Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("HTTP_$code")
                .header("Content-Type", contentType)
                .body(payload.toResponseBody(contentType.toMediaType()))
                .build()
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore, onUnauthorized))
            .addInterceptor(mockNetworkInterceptor)
            .build()

        val api: ShokoohApiService = Retrofit.Builder()
            .baseUrl(NetworkModule.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(NetworkModule.moshi))
            .build()
            .create(ShokoohApiService::class.java)

        return AcademyRepository(db, prefs, tokenStore, api)
    }

    @Test
    fun `auth lifecycle handles register pending, rejected error, approved login, 401 expiry, and logout`() = runBlocking {
        var approved = false
        var unauthorizedTriggered = false

        val repo = buildRepo(onUnauthorized = { unauthorizedTriggered = true }) { method, path, _, auth, body ->
            when {
                method == "POST" && path == "/api/mobile-auth" && body.contains("register") ->
                    Triple(200, "application/json", """{"ok":true,"status":"pending","message":"درخواست شما در صف بررسی قرار گرفت."}""")

                method == "POST" && path == "/api/mobile-auth" && body.contains("login") && body.contains("09120000002") ->
                    Triple(403, "application/json", """{"error":"حساب شما توسط مدیریت غیرفعال شده است."}""")

                method == "POST" && path == "/api/mobile-auth" && body.contains("login") && !approved ->
                    Triple(403, "application/json", """{"status":"pending","message":"منتظر تأیید مدیر بمانید."}""")

                method == "POST" && path == "/api/mobile-auth" && body.contains("login") && approved ->
                    Triple(200, "application/json", """{"ok":true,"token":"tok_approved_999"}""")

                method == "GET" && path == "/api/mobile-auth" && auth == "Bearer tok_approved_999" ->
                    Triple(200, "application/json", """{"ok":true,"user":{"id":10,"student_id":105,"name":"سارا محمدی","phone":"09120000001","level":"Upper-Intermediate"}}""")

                method == "GET" && path == "/api/campus" && auth == "Bearer expired_tok" ->
                    Triple(401, "application/json", """{"error":"توکن نامعتبر است"}""")

                else -> Triple(404, "application/json", "{}")
            }
        }

        val regResult = repo.register("سارا", "محمدی", "09120000001", "pass123", "pass123")
        assertTrue(regResult is AuthResult.Pending)
        assertNull(tokenStore.getValidToken())
        assertNull(repo.currentStudent.firstOrNull())

        val pendingLogin = repo.login("09120000001", "pass123")
        assertTrue(pendingLogin is AuthResult.Pending)
        assertNull(tokenStore.getValidToken())

        val disabledLogin = repo.login("09120000002", "pass123")
        assertTrue(disabledLogin is AuthResult.Error)
        assertEquals("حساب شما توسط مدیریت غیرفعال شده است.", (disabledLogin as AuthResult.Error).message)

        approved = true
        val okLogin = repo.login("09120000001", "pass123")
        assertTrue(okLogin is AuthResult.Success)
        assertEquals("tok_approved_999", tokenStore.getValidToken())
        assertEquals("سارا محمدی", repo.currentStudent.firstOrNull()?.fullName)
        assertTrue(repo.restoreAndVerifySession() is SessionCheckResult.Authenticated)

        tokenStore.saveSession("tok_approved_999", expiresAtMillis = System.currentTimeMillis() - 1000L)
        assertNull(tokenStore.getValidToken())
        assertTrue(repo.restoreAndVerifySession() is SessionCheckResult.Unauthenticated)

        tokenStore.saveSession("expired_tok")
        val campusFail = repo.fetchNotices()
        assertTrue(campusFail is CampusResult.Error)
        assertTrue(unauthorizedTriggered)
        assertNull(tokenStore.getValidToken())

        repo.logout()
        assertNull(tokenStore.getValidToken())
        assertNull(repo.currentStudent.firstOrNull())
    }

    @Test
    fun `campus resources parsing and binary file download work end to end`() = runBlocking {
        tokenStore.saveSession("tok_campus_1")
        val repo = buildRepo { method, path, query, _, _ ->
            when {
                path == "/api/campus" && query == "resource=me" ->
                    Triple(200, "application/json", """{"type":"student","id":105}""")
                path == "/api/campus" && query == "resource=messages" && method == "GET" ->
                    Triple(200, "application/json", """{"items":[{"id":1,"sender_type":"admin","sender_id":1,"sender_name":"مدیر آموزش","subject":"خوش آمدید","message":"سلام","is_read":0,"created_at":"2026-12-11T08:00:00Z"}],"unread":1}""")
                path == "/api/campus" && query == "resource=notices" && method == "GET" ->
                    Triple(200, "application/json", """{"items":[{"id":2,"title":"اطلاعیه مهم","body":"شروع ترم","priority":"high","is_read":false,"created_at":"2026-12-11T09:00:00Z"}]}""")
                path == "/api/campus" && query == "resource=calendar" ->
                    Triple(200, "application/json", """{"items":[{"id":3,"title":"جلسه گرامر","details":"فصل ۱","event_type":"class","starts_at":"2026-12-12T16:00:00Z","ends_at":"2026-12-12T17:30:00Z","class_id":11,"class_title":"IELTS A"}]}""")
                path == "/api/campus" && query == "resource=tickets" ->
                    Triple(200, "application/json", """{"items":[{"id":4,"subject":"مشکل صوتی","message":"صدا قطع بود","category":"فنی","priority":"high","status":"answered"}]}""")
                path == "/api/campus" && query == "resource=tickets&ticket_id=4" ->
                    Triple(200, "application/json", """{"ticket":{"id":4,"subject":"مشکل صوتی","message":"صدا قطع بود","status":"answered"},"items":[{"id":1,"sender_type":"admin","message":"بررسی شد"}]}""")
                path == "/api/campus" && query == "resource=library" ->
                    Triple(200, "application/json", """{"items":[{"id":5,"title":"کتاب گرامر","mime":"application/pdf","class_id":11,"class_title":"IELTS A"}]}""")
                path == "/api/campus" && query == "resource=archives" ->
                    Triple(200, "application/json", """{"items":[{"id":6,"class_id":11,"title":"ویدیو جلسه ۱","mime":"video/mp4","duration_minutes":60,"class_title":"IELTS A"}]}""")
                path == "/api/campus" && query == "resource=certificates" ->
                    Triple(200, "application/json", """{"items":[{"id":7,"title":"مدرک پایان دوره","course_title":"IELTS A","certificate_code":"SHK-2026-77","issued_at":"2026-12-10"}]}""")
                path == "/api/campus" && query == "resource=board&class_id=11" ->
                    Triple(200, "application/json", """{"board":{"pages":[{"title":"صفحه اول","elements":[{"text":"Past Simple"}]}],"activePage":0},"updated_at":"2026-12-11T11:00:00Z","read_only":true}""")
                path == "/api/campus" && query == "resource=library&file=5" ->
                    Triple(200, "application/pdf", "%PDF-1.4 dummy-pdf-stream")
                else -> Triple(404, "application/json", "{}")
            }
        }

        val me = (repo.fetchMe() as CampusResult.Success).data
        assertEquals("student", me.type)
        assertEquals(105, me.id)

        val msgs = (repo.fetchMessages(105) as CampusResult.Success).data
        assertEquals(1, msgs.unread)
        assertEquals(false, msgs.items[0].isRead)

        val notices = (repo.fetchNotices() as CampusResult.Success).data
        assertTrue(notices[0].isImportant)

        val cal = (repo.fetchCalendar() as CampusResult.Success).data
        assertEquals(11, cal[0].classId)

        val tickets = (repo.fetchTickets() as CampusResult.Success).data
        assertEquals("مشکل صوتی", tickets[0].subject)

        val detail = (repo.fetchTicketDetail(4) as CampusResult.Success).data
        assertEquals("بررسی شد", detail.replies[0].message)

        val lib = (repo.fetchLibrary() as CampusResult.Success).data
        assertEquals(ResourceType.PDF, lib[0].type)

        val arch = (repo.fetchArchives() as CampusResult.Success).data
        assertEquals(ResourceType.VIDEO, arch[0].type)

        val certs = (repo.fetchCertificates() as CampusResult.Success).data
        assertEquals("SHK-2026-77", certs[0].certificateCode)

        val board = (repo.fetchBoard(11, "IELTS A") as CampusResult.Success).data
        assertTrue(board.readOnly)
        assertEquals(1, board.pages.size)
        assertEquals("Past Simple", board.pages[0].lines[0])

        val deferred = async(Dispatchers.IO) {
            repo.openCampusFile(
                context = context,
                resource = "library",
                fileId = 5,
                mimeHint = "application/pdf",
                titleHint = "کتاب گرامر",
                fallbackUrl = ""
            )
        }
        while (!deferred.isCompleted) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        val fileOutcome = deferred.await()
        val cachedFiles = File(context.cacheDir, "campus_downloads").listFiles().orEmpty()
        assertTrue(cachedFiles.any { it.name.endsWith("_5.pdf") && it.length() > 0 })
        assertNotNull(fileOutcome)
    }
}
