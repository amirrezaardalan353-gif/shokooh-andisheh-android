package com.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.local.AccountStatusType
import com.example.data.local.StudentAccountEntity
import com.example.data.model.AnnouncementItem
import com.example.data.model.ArchiveSessionItem
import com.example.data.model.BoardPage
import com.example.data.model.CalendarEventItem
import com.example.data.model.CampusBoardState
import com.example.data.model.CampusMessageItem
import com.example.data.model.CampusTicketSummary
import com.example.data.model.CertificateItem
import com.example.data.model.CourseClassSummary
import com.example.data.model.FileOpenOutcome
import com.example.data.model.LibraryCategory
import com.example.data.model.LibraryResource
import com.example.data.model.ResourceType
import com.example.data.model.ResourceUiState
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.screens.AccountStatusScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AssignmentsScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.DigitalLibraryScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.GradesProgressScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MyClassesScreen
import com.example.ui.screens.OnlineClassroomScreen
import com.example.ui.screens.PendingApprovalScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.StudentHomeScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.SupportCenterScreen
import com.example.ui.screens.WeeklyScheduleScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class RobolectricComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleStudent = StudentAccountEntity(
        mobile = "09123456789",
        serverUserId = 10,
        studentId = 105,
        fullName = "سارا محمدی",
        firstName = "سارا",
        lastName = "محمدی",
        studentCode = "105",
        level = "Intermediate",
        status = AccountStatusType.APPROVED.name
    )

    private val courses = listOf(CourseClassSummary(11, "IELTS A", "جلسه گرامر", "۱۶:۰۰", 1, 1))
    private val notices = ResourceUiState(
        data = listOf(AnnouncementItem(1, "آموزشی", true, "۱۴۰۵/۰۹/۲۱", "اطلاعیه شروع ترم", "متن اطلاعیه", false)),
        hasLoaded = true
    )
    private val calendar = ResourceUiState(
        data = listOf(CalendarEventItem(1, "جلسه گرامر", "جزئیات", "class", "۱۶:۰۰", "۱۷:۳۰", 11, "IELTS A", "", false)),
        hasLoaded = true
    )
    private val messages = ResourceUiState(
        data = listOf(CampusMessageItem(1, "admin", 1, "واحد آموزش", "student", 105, "خوش آمدید", "سلام", null, false, "۱۰:۰۰", false)),
        hasLoaded = true
    )
    private val library = ResourceUiState(
        data = listOf(LibraryResource(1, "کتاب گرامر", "شرح", "PDF", "application/pdf", "", 11, 1, "", "IELTS A", ResourceType.PDF)),
        hasLoaded = true
    )
    private val archives = ResourceUiState(
        data = listOf(ArchiveSessionItem(1, 11, "فیلم جلسه ۱", "توضیح", "video/mp4", "", 60, "۱۴۰۵/۰۹/۲۰", "", "IELTS A", ResourceType.VIDEO)),
        hasLoaded = true
    )
    private val tickets = ResourceUiState(
        data = listOf(CampusTicketSummary(1, "تیکت تست", "پیام", "عمومی", "normal", "open", "", "")),
        hasLoaded = true
    )
    private val certs = ResourceUiState(
        data = listOf(CertificateItem(1, "گواهینامه", "IELTS A", "SHK-1", "")),
        hasLoaded = true
    )
    private val board = ResourceUiState(
        data = CampusBoardState(11, "IELTS A", listOf(BoardPage(0, "صفحه ۱", listOf("Hello"), 1)), 0, "۱۰:۰۰", true),
        hasLoaded = true
    )

    @Test
    fun `welcome and auth 5 screens render in RTL and handle actions`() {
        var step by mutableIntStateOf(0)
        var layoutDirection: LayoutDirection? = null
        var actionFired = ""

        composeRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    layoutDirection = LocalLayoutDirection.current
                    when (step) {
                        0 -> WelcomeScreen(
                            onNavigateToLogin = { actionFired = "welcome_login" },
                            onNavigateToRegister = { actionFired = "welcome_register" }
                        )
                        1 -> LoginScreen(
                            errorMessage = null,
                            isLoading = false,
                            onBackClick = {},
                            onLoginSubmit = { _, _ -> actionFired = "login_submit" },
                            onClearError = {},
                            onNavigateToRegister = {}
                        )
                        2 -> RegisterScreen(
                            errorMessage = null,
                            isLoading = false,
                            onBackClick = {},
                            onRegisterSubmit = { _, _, _, _, _ -> },
                            onClearError = {},
                            onNavigateToLogin = {}
                        )
                        3 -> PendingApprovalScreen(
                            onBackToLogin = { actionFired = "pending_back" }
                        )
                        4 -> AccountStatusScreen(
                            initialMode = "rejected",
                            onBackToLogin = { actionFired = "status_back" }
                        )
                    }
                }
            }
        }

        // 1. WelcomeScreen
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, layoutDirection)
        composeRule.onNodeWithTag("welcome_login_button").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("welcome_login", actionFired)
        composeRule.onNodeWithTag("welcome_register_button").performScrollTo().assertIsDisplayed()

        // 2. LoginScreen
        step = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_mobile_input").assertIsDisplayed()
        composeRule.onNodeWithTag("login_password_input").assertIsDisplayed()
        composeRule.onNodeWithTag("login_submit_button").performScrollTo().assertIsEnabled()

        // 3. RegisterScreen
        step = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("register_first_name_input").assertIsDisplayed()
        composeRule.onNodeWithTag("register_mobile_input").assertIsDisplayed()
        composeRule.onNodeWithTag("register_submit_button").performScrollTo().assertIsDisplayed()

        // 4. PendingApprovalScreen
        step = 3
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_check_status_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pending_back_to_login_button").performScrollTo().performClick()
        assertEquals("pending_back", actionFired)

        // 5. AccountStatusScreen
        step = 4
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("contact_institute_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("account_status_back_button").performScrollTo().performClick()
        assertEquals("status_back", actionFired)
    }

    @Test
    fun `unbacked 4 coming soon screens show badge and handle back`() {
        var step by mutableIntStateOf(0)
        var backCalls = 0

        composeRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    when (step) {
                        0 -> AssignmentsScreen(onBackClick = { backCalls++ })
                        1 -> ExamsScreen(onBackClick = { backCalls++ })
                        2 -> GradesProgressScreen(onBackClick = { backCalls++ })
                        3 -> AttendanceScreen(onBackClick = { backCalls++ })
                    }
                }
            }
        }

        val tags = listOf(
            "assignments_back_button",
            "exams_back_button",
            "grades_back_button",
            "attendance_back_button"
        )
        tags.forEachIndexed { index, backTag ->
            step = index
            composeRule.waitForIdle()
            composeRule.onNodeWithText("به‌زودی").assertIsDisplayed()
            composeRule.onNodeWithTag(backTag).assertIsDisplayed().performClick()
            assertEquals(index + 1, backCalls)
        }
    }

    @Test
    fun `main 5 student portal screens render real state cleanly`() {
        var step by mutableIntStateOf(0)

        composeRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    when (step) {
                        0 -> StudentHomeScreen(sampleStudent, calendar, notices, 1, 1, 1, {}, {}, {})
                        1 -> MyClassesScreen(courses, archives, false, null, emptySet(), {}, {}, { _, cb -> cb(FileOpenOutcome.Success("ok")) }, {})
                        2 -> WeeklyScheduleScreen(calendar, {}, {}, {})
                        3 -> MessagesScreen(messages, 1, false, {}, {}, { _, _, _ -> }, {})
                        4 -> StudentProfileScreen(sampleStudent, 1, 1, true, true, {}, {}, {}, {})
                    }
                }
            }
        }

        // 1. StudentHomeScreen
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_notifications_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_join_classroom_button").performScrollTo().assertIsDisplayed()

        // 2. MyClassesScreen
        step = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("classes_join_online_button").assertIsDisplayed()

        // 3. WeeklyScheduleScreen
        step = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithText("برنامه و تقویم آموزشی").assertIsDisplayed()
        composeRule.onNodeWithText("جلسه گرامر").assertIsDisplayed()

        // 4. MessagesScreen
        step = 3
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("messages_chat_input").assertIsDisplayed()
        composeRule.onNodeWithTag("messages_send_button").assertIsDisplayed()

        // 5. StudentProfileScreen
        step = 4
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_edit_button").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_logout_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `learning and resource 5 screens render and wire controls`() {
        var step by mutableIntStateOf(0)

        composeRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    when (step) {
                        0 -> OnlineClassroomScreen(board, courses, 11, {}, {}, {}, {})
                        1 -> DigitalLibraryScreen(library, "", LibraryCategory.ALL, emptySet(), {}, {}, {}, {}, { _, _ -> })
                        2 -> AnnouncementsScreen(notices, {}, {}, {})
                        3 -> SupportCenterScreen(tickets, emptyMap(), false, emptySet(), {}, {}, {}, { _, _, _, _, _ -> }, { _, _, _ -> })
                        4 -> CertificatesScreen(certs, {}, {})
                    }
                }
            }
        }

        // 1. OnlineClassroomScreen
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("classroom_exit_button").assertIsDisplayed()

        // 2. DigitalLibraryScreen
        step = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_search_input").assertIsDisplayed()
        composeRule.onNodeWithText("کتاب گرامر").assertIsDisplayed()

        // 3. AnnouncementsScreen
        step = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("announcements_back_button").assertIsDisplayed()
        composeRule.onNodeWithText("اطلاعیه شروع ترم").assertIsDisplayed()

        // 4. SupportCenterScreen
        step = 3
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("support_subject_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("support_submit_button").performScrollTo().assertIsDisplayed()

        // 5. CertificatesScreen
        step = 4
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("certificates_back_button").assertIsDisplayed()
        composeRule.onNodeWithText("SHK-1").assertIsDisplayed()
    }
}
