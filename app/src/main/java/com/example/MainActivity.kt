
package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.repository.AuthResult
import com.example.ui.components.ShokoohLogoMark
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.motion.ShokoohLoadingDots
import com.example.ui.navigation.Routes
import com.example.ui.screens.AccountStatusScreen
import com.example.ui.screens.AdminHomeScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AssignmentsScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.DigitalLibraryScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.GradesProgressScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MessengerScreen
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
import com.example.ui.theme.ShokoohTheme
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.AdminAuthViewModel
import com.example.ui.viewmodel.MessengerViewModel
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        requestNotificationPermission()

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener {
                Log.d("ShokoohFCM", "FCM token received successfully")
            }
            .addOnFailureListener { error ->
                Log.e("ShokoohFCM", "FCM token retrieval failed", error)
            }

        setContent {
            MyApplicationTheme {
                ShokoohAndishehApp()
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
}

@Composable
fun ShokoohAndishehApp(
    viewModel: AcademyViewModel = viewModel(),
    adminViewModel: AdminAuthViewModel = viewModel(),
    messengerViewModel: MessengerViewModel = viewModel()
) {
    val initialRoute by viewModel.initialRoute.collectAsStateWithLifecycle()
    val reduceMotion = LocalReduceMotion.current

    if (initialRoute == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                ShokoohLogoMark(size = 84.dp, animatePulse = true)
                Text(
                    text = "آموزشگاه زبان شکوه اندیشه",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                ShokoohLoadingDots(color = ShokoohTheme.colors.turquoise)
            }
        }
        return
    }

    val context = LocalContext.current
    val navController = rememberNavController()
    val currentStudent by viewModel.currentStudent.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val pendingMobile by viewModel.pendingMobile.collectAsStateWithLifecycle()
    val pendingMessage by viewModel.pendingMessage.collectAsStateWithLifecycle()
    val sessionExpiredEvent by viewModel.sessionExpiredEvent.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val isAdminLoading by adminViewModel.loading.collectAsStateWithLifecycle()
    val adminError by adminViewModel.error.collectAsStateWithLifecycle()
    val isAdminAuthenticated by adminViewModel.authenticated.collectAsStateWithLifecycle()
    val adminDashboardStats by adminViewModel.dashboardStats.collectAsStateWithLifecycle()
    val isAdminDashboardLoading by adminViewModel.dashboardLoading.collectAsStateWithLifecycle()
    val adminDashboardError by adminViewModel.dashboardError.collectAsStateWithLifecycle()
    val notifyClassStart by viewModel.notifyClassStart.collectAsStateWithLifecycle()
    val notifyDeadline by viewModel.notifyDeadline.collectAsStateWithLifecycle()

    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val unreadMessagesCount by viewModel.unreadMessagesCount.collectAsStateWithLifecycle()
    val messengerConversations by messengerViewModel.conversations.collectAsStateWithLifecycle()
    val messengerMessages by messengerViewModel.messages.collectAsStateWithLifecycle()
    val messengerActiveConversation by messengerViewModel.activeConversation.collectAsStateWithLifecycle()
    val isSendingMessage by viewModel.isSendingMessage.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val calendarState by viewModel.calendarState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.ticketsState.collectAsStateWithLifecycle()
    val ticketDetails by viewModel.ticketDetails.collectAsStateWithLifecycle()
    val isCreatingTicket by viewModel.isCreatingTicket.collectAsStateWithLifecycle()
    val replyingTicketIds by viewModel.replyingTicketIds.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val libraryQuery by viewModel.libraryQuery.collectAsStateWithLifecycle()
    val libraryCategory by viewModel.libraryCategory.collectAsStateWithLifecycle()
    val archivesState by viewModel.archivesState.collectAsStateWithLifecycle()
    val certificatesState by viewModel.certificatesState.collectAsStateWithLifecycle()
    val boardState by viewModel.boardState.collectAsStateWithLifecycle()
    val selectedBoardClassId by viewModel.selectedBoardClassId.collectAsStateWithLifecycle()
    val openingFileKeys by viewModel.openingFileKeys.collectAsStateWithLifecycle()
    val derivedCourses by viewModel.derivedCourses.collectAsStateWithLifecycle()

    LaunchedEffect(sessionExpiredEvent) {
        if (sessionExpiredEvent) {
            viewModel.consumeSessionExpiredEvent()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val tabRoutes = setOf(
        Routes.STUDENT_HOME,
        Routes.MY_CLASSES,
        Routes.WEEKLY_SCHEDULE,
        Routes.MESSAGES,
        Routes.STUDENT_PROFILE
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.STUDENT_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val routeHandler: (String) -> Unit = { route ->
        if (route in tabRoutes) {
            navigateTab(route)
        } else {
            navController.navigate(route)
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialRoute!!,
        enterTransition = {
            if (reduceMotion) {
                EnterTransition.None
            } else if (
                initialState.destination.route in tabRoutes &&
                targetState.destination.route in tabRoutes
            ) {
                fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.985f,
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )
            } else {
                slideInHorizontally(
                    tween(280, easing = FastOutSlowInEasing)
                ) { -it / 5 } +
                    fadeIn(tween(240, easing = FastOutSlowInEasing))
            }
        },
        exitTransition = {
            if (reduceMotion) {
                ExitTransition.None
            } else if (
                initialState.destination.route in tabRoutes &&
                targetState.destination.route in tabRoutes
            ) {
                fadeOut(tween(170, easing = FastOutSlowInEasing))
            } else {
                slideOutHorizontally(
                    tween(260, easing = FastOutSlowInEasing)
                ) { it / 6 } +
                    fadeOut(tween(200, easing = FastOutSlowInEasing))
            }
        },
        popEnterTransition = {
            if (reduceMotion) {
                EnterTransition.None
            } else {
                slideInHorizontally(
                    tween(260, easing = FastOutSlowInEasing)
                ) { it / 6 } +
                    fadeIn(tween(220, easing = FastOutSlowInEasing))
            }
        },
        popExitTransition = {
            if (reduceMotion) {
                ExitTransition.None
            } else {
                slideOutHorizontally(
                    tween(260, easing = FastOutSlowInEasing)
                ) { -it / 5 } +
                    fadeOut(tween(200, easing = FastOutSlowInEasing))
            }
        }
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onNavigateToLogin = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.LOGIN)
                },
                onNavigateToRegister = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToAdminLogin = {
                    adminViewModel.clearError()
                    navController.navigate(Routes.ADMIN_LOGIN)
                }
            )
        }

        composable(Routes.ADMIN_LOGIN) {
            AdminLoginScreen(
                loading = isAdminLoading,
                errorMessage = adminError,
                onBack = { navController.popBackStack() },
                onClearError = adminViewModel::clearError,
                onLogin = adminViewModel::login
            )
            LaunchedEffect(isAdminAuthenticated) {
                if (isAdminAuthenticated && navController.currentDestination?.route == Routes.ADMIN_LOGIN) {
                    navController.navigate(Routes.ADMIN_HOME) {
                        popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }

        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                stats = adminDashboardStats,
                loading = isAdminDashboardLoading,
                errorMessage = adminDashboardError,
                onRefresh = adminViewModel::loadDashboard,
                onLogout = {
                    adminViewModel.logout()
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                initialMobile = pendingMobile,
                errorMessage = authError,
                isLoading = isAuthLoading,
                onBackClick = {
                    viewModel.clearAuthError()
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onLoginSubmit = { mobile, password ->
                    viewModel.login(mobile, password) { result ->
                        when (result) {
                            is AuthResult.Success -> {
                                navController.navigate(Routes.STUDENT_HOME) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                            is AuthResult.Pending ->
                                navController.navigate(Routes.PENDING_APPROVAL)
                            is AuthResult.Error -> Unit
                        }
                    }
                },
                onClearError = viewModel::clearAuthError,
                onNavigateToRegister = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                errorMessage = authError,
                isLoading = isAuthLoading,
                onBackClick = {
                    viewModel.clearAuthError()
                    navController.popBackStack()
                },
                onRegisterSubmit = {
                    firstName, lastName, mobile, password, confirmPassword ->
                    viewModel.register(
                        firstName,
                        lastName,
                        mobile,
                        password,
                        confirmPassword
                    ) { result ->
                        when (result) {
                            is AuthResult.Success -> {
                                navController.navigate(Routes.STUDENT_HOME) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                            is AuthResult.Pending -> {
                                navController.navigate(Routes.PENDING_APPROVAL) {
                                    popUpTo(Routes.REGISTER) { inclusive = true }
                                }
                            }
                            is AuthResult.Error -> Unit
                        }
                    }
                },
                onClearError = viewModel::clearAuthError,
                onNavigateToLogin = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME)
                    }
                }
            )
        }

        composable(Routes.PENDING_APPROVAL) {
            PendingApprovalScreen(
                pendingMobile = pendingMobile,
                statusMessage = pendingMessage,
                isLoading = isAuthLoading,
                errorMessage = authError,
                onCheckStatus = { mobile, password ->
                    viewModel.login(mobile, password) { result ->
                        when (result) {
                            is AuthResult.Success -> {
                                navController.navigate(Routes.STUDENT_HOME) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                            is AuthResult.Pending -> Unit
                            is AuthResult.Error -> Unit
                        }
                    }
                },
                onClearError = viewModel::clearAuthError,
                onBackToLogin = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME)
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Routes.ACCOUNT_STATUS_WITH_ARG,
            arguments = listOf(navArgument("mode") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "rejected"
            AccountStatusScreen(
                initialMode = mode,
                onBackToLogin = {
                    viewModel.clearAuthError()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.WELCOME)
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.STUDENT_HOME) {
            StudentHomeScreen(
                student = currentStudent,
                calendarState = calendarState,
                noticesState = noticesState,
                unreadMessagesCount = unreadMessagesCount,
                libraryCount = libraryState.data.size,
                coursesCount = derivedCourses.size,
                onRefreshPortal = viewModel::refreshPortalData,
                onOpenBoardForClass = viewModel::openBoardForClass,
                onNavigate = routeHandler
            )
        }

        composable(Routes.STUDENT_PROFILE) {
            StudentProfileScreen(
                student = currentStudent,
                coursesCount = derivedCourses.size,
                certificatesCount = certificatesState.data.size,
                notifyClassStart = notifyClassStart,
                notifyDeadline = notifyDeadline,
                onToggleNotifyClassStart = viewModel::setNotifyClassStart,
                onToggleNotifyDeadline = viewModel::setNotifyDeadline,
                onNavigate = routeHandler,
                onLogout = {
                    viewModel.logout {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.MY_CLASSES) {
            MyClassesScreen(
                courses = derivedCourses,
                archivesState = archivesState,
                calendarIsLoading = calendarState.isLoading,
                calendarError = calendarState.error,
                openingFileKeys = openingFileKeys,
                onRefresh = {
                    viewModel.loadCalendar()
                    viewModel.loadArchives()
                    viewModel.loadLibrary()
                },
                onOpenBoardForClass = viewModel::openBoardForClass,
                onOpenArchiveFile = { item, onOutcome ->
                    viewModel.openCampusFile(
                        context = context,
                        resource = "archives",
                        fileId = item.id,
                        mimeHint = item.mime,
                        titleHint = item.title,
                        fallbackUrl = item.url,
                        onOutcome = onOutcome
                    )
                },
                onNavigate = routeHandler
            )
        }

        composable(Routes.WEEKLY_SCHEDULE) {
            WeeklyScheduleScreen(
                calendarState = calendarState,
                onRefresh = viewModel::loadCalendar,
                onOpenBoardForClass = viewModel::openBoardForClass,
                onNavigate = routeHandler
            )
        }

        composable(Routes.MESSAGES) {
            MessengerScreen(
                viewModel = messengerViewModel,
                currentStudentId = currentStudent?.studentId ?: 0,
                onNavigate = routeHandler
            )
        }

        composable(Routes.ONLINE_CLASSROOM) {
            LaunchedEffect(Unit) {
                if (selectedBoardClassId == null && derivedCourses.isNotEmpty()) {
                    viewModel.openBoardForClass(derivedCourses.first().classId)
                }
            }
            OnlineClassroomScreen(
                boardState = boardState,
                availableCourses = derivedCourses,
                selectedClassId = selectedBoardClassId,
                onSelectClass = viewModel::openBoardForClass,
                onSelectPage = viewModel::selectBoardPage,
                onRefreshBoard = {
                    viewModel.openBoardForClass(selectedBoardClassId)
                },
                onExitClick = { navController.popBackStack() }
            )
        }

        composable(Routes.ASSIGNMENTS) {
            AssignmentsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Routes.EXAMS) {
            ExamsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Routes.GRADES_PROGRESS) {
            GradesProgressScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Routes.ATTENDANCE) {
            AttendanceScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Routes.DIGITAL_LIBRARY) {
            DigitalLibraryScreen(
                libraryState = libraryState,
                searchQuery = libraryQuery,
                selectedCategory = libraryCategory,
                openingFileKeys = openingFileKeys,
                onBackClick = { navController.popBackStack() },
                onRefresh = viewModel::loadLibrary,
                onQueryChange = viewModel::setLibraryQuery,
                onSelectCategory = viewModel::setLibraryCategory,
                onOpenFile = { item, onOutcome ->
                    viewModel.openCampusFile(
                        context = context,
                        resource = "library",
                        fileId = item.id,
                        mimeHint = item.mime,
                        titleHint = item.title,
                        fallbackUrl = item.url,
                        onOutcome = onOutcome
                    )
                }
            )
        }

        composable(Routes.ANNOUNCEMENTS) {
            AnnouncementsScreen(
                noticesState = noticesState,
                onBackClick = { navController.popBackStack() },
                onRefresh = viewModel::loadNotices,
                onMarkRead = viewModel::markNoticeRead
            )
        }

        composable(Routes.SUPPORT_CENTER) {
            SupportCenterScreen(
                ticketsState = ticketsState,
                ticketDetails = ticketDetails,
                isCreating = isCreatingTicket,
                replyingTicketIds = replyingTicketIds,
                onBackClick = { navController.popBackStack() },
                onRefresh = viewModel::loadTickets,
                onLoadTicketDetail = viewModel::loadTicketDetail,
                onCreateTicket = viewModel::createSupportTicket,
                onReplyTicket = viewModel::replySupportTicket
            )
        }

        composable(Routes.CERTIFICATES) {
            CertificatesScreen(
                certificatesState = certificatesState,
                onBackClick = { navController.popBackStack() },
                onRefresh = viewModel::loadCertificates
            )
        }
    }
}
