package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentAccountEntity
import com.example.data.model.AnnouncementItem
import com.example.data.model.ArchiveSessionItem
import com.example.data.model.CalendarEventItem
import com.example.data.model.CampusMessageItem
import com.example.data.model.CourseClassSummary
import com.example.data.model.FileOpenOutcome
import com.example.data.model.ResourceUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.LtrContent
import com.example.ui.components.SegmentedTwoTabs
import com.example.ui.components.ShokoohEmptyStateCard
import com.example.ui.components.ShokoohErrorStateCard
import com.example.ui.components.ShokoohLoadingStateCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.StudentBottomNavBar
import com.example.ui.motion.FeedbackKind
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.motion.ShokoohAnimatedDialog
import com.example.ui.motion.ShokoohAnimatedExpandable
import com.example.ui.motion.ShokoohButton
import com.example.ui.motion.ShokoohDirectionalContent
import com.example.ui.motion.ShokoohLoadingDots
import com.example.ui.motion.ShokoohOutlinedButton
import com.example.ui.motion.ShokoohPulseDot
import com.example.ui.motion.ShokoohSnackbarHost
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.shokoohClickable
import com.example.ui.navigation.Routes
import com.example.ui.theme.ShokoohTheme
import kotlinx.coroutines.launch

@Composable
fun StudentHomeScreen(
    student: StudentAccountEntity?,
    calendarState: ResourceUiState<List<CalendarEventItem>>,
    noticesState: ResourceUiState<List<AnnouncementItem>>,
    unreadMessagesCount: Int,
    libraryCount: Int,
    coursesCount: Int,
    onRefreshPortal: () -> Unit,
    onOpenBoardForClass: (Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val unreadNoticesCount = noticesState.data.count { !it.isRead }
    val nextEvent = calendarState.data.firstOrNull()
    val latestNotice = noticesState.data.firstOrNull()
    val greetingName = student?.firstName?.takeIf { it.isNotBlank() }
        ?: student?.fullName?.takeIf { it.isNotBlank() }
        ?: "زبان‌آموز"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = Routes.STUDENT_HOME,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Greeting Header
            item {
                StaggeredEntrance(index = 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .shokoohClickable(pressedScale = 0.92f) {
                                        onNavigate(Routes.STUDENT_PROFILE)
                                    }
                                    .testTag("home_profile_avatar"),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(2.dp, ShokoohTheme.colors.turquoise)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = greetingName.take(1),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "سلام، $greetingName",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subLabel = student?.level?.takeIf { it.isNotBlank() }
                                    ?: "پورتال دانش‌آموز شکوه اندیشه"
                                Text(
                                    text = subLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .shokoohClickable(pressedScale = 0.92f, onClick = onRefreshPortal),
                                shape = CircleShape,
                                color = ShokoohTheme.colors.surfaceCard,
                                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "به‌روزرسانی پورتال",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Box {
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .shokoohClickable(pressedScale = 0.92f) {
                                            onNavigate(Routes.ANNOUNCEMENTS)
                                        }
                                        .testTag("home_notifications_button"),
                                    shape = CircleShape,
                                    color = ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Notifications,
                                            contentDescription = "اطلاعیه‌ها",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                if (unreadNoticesCount > 0) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.error
                                    ) {
                                        Text(
                                            text = unreadNoticesCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onError,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hero Card (Real Next Calendar Event + Board Entry)
            item {
                StaggeredEntrance(index = 1) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            ShokoohTheme.colors.navyDeep,
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPillBadge(
                                        text = when {
                                            nextEvent != null -> nextEvent.eventType
                                            calendarState.isLoading -> "در حال همگام‌سازی"
                                            else -> "تقویم آموزشی"
                                        },
                                        tone = BadgeTone.TURQUOISE,
                                        leadingIcon = Icons.Filled.CalendarMonth
                                    )
                                    if (coursesCount > 0) {
                                        Text(
                                            text = "$coursesCount کلاس فعال",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    }
                                }

                                when {
                                    calendarState.isLoading && calendarState.data.isEmpty() -> {
                                        ShokoohLoadingDots(color = ShokoohTheme.colors.turquoise)
                                        Text(
                                            text = "در حال دریافت برنامه و رویدادها از سرور...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    }
                                    calendarState.error != null && calendarState.data.isEmpty() -> {
                                        Text(
                                            text = "خطا در دریافت تقویم آموزشی",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = calendarState.error,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    }
                                    nextEvent != null -> {
                                        Text(
                                            text = nextEvent.title,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        val metaLine = buildString {
                                            if (nextEvent.classTitle.isNotBlank()) append(nextEvent.classTitle)
                                            if (nextEvent.startsAt.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append(nextEvent.startsAt)
                                            }
                                        }
                                        if (metaLine.isNotBlank()) {
                                            Text(
                                                text = metaLine,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        }
                                        if (nextEvent.details.isNotBlank()) {
                                            Text(
                                                text = nextEvent.details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    else -> {
                                        Text(
                                            text = "رویداد جدیدی در تقویم ثبت نشده است",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = "پس از ثبت برنامه توسط آموزشگاه، رویداد پیش‌رو در این کارت نمایش داده می‌شود.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    }
                                }

                                ShokoohButton(
                                    onClick = {
                                        onOpenBoardForClass(nextEvent?.classId)
                                        onNavigate(Routes.ONLINE_CLASSROOM)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("home_join_classroom_button"),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = ShokoohTheme.colors.turquoise,
                                        contentColor = ShokoohTheme.colors.navyDeep
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "مشاهده تخته کلاس آنلاین",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Portal Summary Card (Real Server Counts)
            item {
                StaggeredEntrance(index = 2) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .shokoohClickable(pressedScale = 0.985f) {
                                onNavigate(Routes.GRADES_PROGRESS)
                            }
                            .testTag("home_weekly_progress_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = ShokoohTheme.colors.surfaceCard,
                        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "خلاصه وضعیت پورتال",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusPillBadge(
                                    text = "کارنامه به‌زودی",
                                    tone = BadgeTone.SECONDARY
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeStatMiniCard(
                                    label = "پیام خوانده‌نشده",
                                    value = unreadMessagesCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                HomeStatMiniCard(
                                    label = "اعلان جدید",
                                    value = unreadNoticesCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                HomeStatMiniCard(
                                    label = "منابع کتابخانه",
                                    value = libraryCount.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Access 3x2 Grid (Preserves all 6 routes & testTags)
            item {
                StaggeredEntrance(index = 3) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "دسترسی سریع آموزشی",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAccessTile(
                                icon = Icons.AutoMirrored.Filled.Assignment,
                                title = "تکالیف",
                                badge = "به‌زودی",
                                isComingSoon = true,
                                testTag = "quick_assignments",
                                onClick = { onNavigate(Routes.ASSIGNMENTS) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessTile(
                                icon = Icons.Filled.Quiz,
                                title = "آزمون‌ها",
                                badge = "به‌زودی",
                                isComingSoon = true,
                                testTag = "quick_exams",
                                onClick = { onNavigate(Routes.EXAMS) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessTile(
                                icon = Icons.Filled.BarChart,
                                title = "نمرات",
                                badge = "به‌زودی",
                                isComingSoon = true,
                                testTag = "quick_grades",
                                onClick = { onNavigate(Routes.GRADES_PROGRESS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAccessTile(
                                icon = Icons.AutoMirrored.Filled.FactCheck,
                                title = "حضور و غیاب",
                                badge = "به‌زودی",
                                isComingSoon = true,
                                testTag = "quick_attendance",
                                onClick = { onNavigate(Routes.ATTENDANCE) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessTile(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = "کتابخانه",
                                badge = if (libraryCount > 0) "$libraryCount فایل" else null,
                                isComingSoon = false,
                                testTag = "quick_library",
                                onClick = { onNavigate(Routes.DIGITAL_LIBRARY) },
                                modifier = Modifier.weight(1f)
                            )
                            QuickAccessTile(
                                icon = Icons.Filled.WorkspacePremium,
                                title = "گواهینامه‌ها",
                                badge = "معتبر",
                                isComingSoon = false,
                                testTag = "quick_certificates",
                                onClick = { onNavigate(Routes.CERTIFICATES) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Latest Notice Preview Card (Real server data)
            item {
                StaggeredEntrance(index = 4) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "آخرین اطلاعیه آموزشگاه",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "مشاهده همه",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .shokoohClickable { onNavigate(Routes.ANNOUNCEMENTS) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        when {
                            noticesState.isLoading && noticesState.data.isEmpty() -> {
                                ShokoohLoadingStateCard("در حال دریافت اطلاعیه‌ها...")
                            }
                            noticesState.error != null && noticesState.data.isEmpty() -> {
                                ShokoohErrorStateCard(
                                    message = noticesState.error,
                                    onRetry = onRefreshPortal
                                )
                            }
                            latestNotice != null -> {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .shokoohClickable(pressedScale = 0.985f) {
                                            onNavigate(Routes.ANNOUNCEMENTS)
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPillBadge(
                                                text = latestNotice.categoryLabel,
                                                tone = if (latestNotice.isImportant) BadgeTone.ERROR else BadgeTone.TURQUOISE
                                            )
                                            if (latestNotice.dateLabel.isNotBlank()) {
                                                Text(
                                                    text = latestNotice.dateLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = latestNotice.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (latestNotice.body.isNotBlank()) {
                                            Text(
                                                text = latestNotice.body,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                ShokoohEmptyStateCard(
                                    icon = Icons.Filled.Campaign,
                                    title = "اطلاعیه‌ای منتشر نشده است",
                                    subtitle = "اعلان‌های رسمی آموزشگاه به محض انتشار در این بخش نمایش داده می‌شوند."
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatMiniCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ShokoohTheme.colors.surfaceSubtle,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickAccessTile(
    icon: ImageVector,
    title: String,
    badge: String?,
    isComingSoon: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .shokoohClickable(pressedScale = 0.95f, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = ShokoohTheme.colors.surfaceCard,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = if (isComingSoon) ShokoohTheme.colors.surfaceSubtle else ShokoohTheme.colors.turquoiseSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isComingSoon) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isComingSoon) MaterialTheme.colorScheme.secondaryContainer else ShokoohTheme.colors.turquoiseSoft
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isComingSoon) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen(
    student: StudentAccountEntity?,
    coursesCount: Int,
    certificatesCount: Int,
    notifyClassStart: Boolean,
    notifyDeadline: Boolean,
    onToggleNotifyClassStart: (Boolean) -> Unit,
    onToggleNotifyDeadline: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showProfileEditInfoDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val displayName = student?.fullName?.takeIf { it.isNotBlank() } ?: "زبان‌آموز"
    val displayCode = student?.studentCode?.takeIf { it.isNotBlank() } ?: "ثبت‌نشده"
    val displayLevel = student?.level?.takeIf { it.isNotBlank() } ?: "در حال تعیین سطح"
    val displayMobile = student?.mobile?.takeIf { it.isNotBlank() } ?: "ثبت‌نشده"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = Routes.STUDENT_PROFILE,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StaggeredEntrance(index = 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ShokoohTheme.colors.navyDeep,
                                        MaterialTheme.colorScheme.primary
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(74.dp),
                                shape = CircleShape,
                                color = ShokoohTheme.colors.turquoiseSoft,
                                border = BorderStroke(2.dp, ShokoohTheme.colors.turquoise)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayName.take(1),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            StatusPillBadge(
                                text = displayLevel,
                                tone = BadgeTone.TURQUOISE
                            )
                            ShokoohOutlinedButton(
                                onClick = { showProfileEditInfoDialog = true },
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("profile_edit_button"),
                                border = BorderStroke(1.dp, ShokoohTheme.colors.turquoise.copy(alpha = 0.7f)),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ویرایش مشخصات (به‌زودی)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                StaggeredEntrance(index = 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeStatMiniCard(
                            label = "کلاس‌های ثبت‌شده",
                            value = coursesCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        HomeStatMiniCard(
                            label = "گواهینامه‌ها",
                            value = certificatesCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Account Info Card
            item {
                StaggeredEntrance(index = 2) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = ShokoohTheme.colors.surfaceCard,
                        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "اطلاعات حساب دانش‌آموز",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            ProfileInfoRow(label = "کد زبان‌آموز", value = displayCode, isLtr = true)
                            HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                            ProfileInfoRow(label = "شماره موبایل", value = displayMobile, isLtr = true)
                            HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                            ProfileInfoRow(label = "سطح آموزشی", value = displayLevel, isLtr = false)
                        }
                    }
                }
            }

            // Notification Preferences
            item {
                StaggeredEntrance(index = 3) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = ShokoohTheme.colors.surfaceCard,
                        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "تنظیمات دستگاه",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "یادآوری شروع کلاس",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = notifyClassStart,
                                    onCheckedChange = onToggleNotifyClassStart,
                                    colors = SwitchDefaults.colors(checkedTrackColor = ShokoohTheme.colors.turquoise)
                                )
                            }
                            HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "یادآوری اطلاعیه‌های مهم",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = notifyDeadline,
                                    onCheckedChange = onToggleNotifyDeadline,
                                    colors = SwitchDefaults.colors(checkedTrackColor = ShokoohTheme.colors.turquoise)
                                )
                            }
                        }
                    }
                }
            }

            // Actions (Support + Logout)
            item {
                StaggeredEntrance(index = 4) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .shokoohClickable(pressedScale = 0.985f) {
                                    onNavigate(Routes.SUPPORT_CENTER)
                                }
                                .testTag("profile_support_row"),
                            shape = RoundedCornerShape(18.dp),
                            color = ShokoohTheme.colors.surfaceCard,
                            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SupportAgent,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Column {
                                        Text(
                                            text = "مرکز پشتیبانی و تیکت‌ها",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "ارتباط مستقیم با تیم پشتیبانی آموزشگاه",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Filled.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        ShokoohOutlinedButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("profile_logout_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("خروج از حساب کاربری", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showProfileEditInfoDialog) {
        ShokoohAnimatedDialog(onDismissRequest = { showProfileEditInfoDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ShokoohTheme.colors.surfaceCard,
                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(32.dp)
                    )
                    StatusPillBadge(text = "به‌زودی", tone = BadgeTone.TURQUOISE)
                    Text(
                        text = "ویرایش مشخصات از طریق اپلیکیشن",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "اطلاعات پروفایل شما به‌صورت مستقیم از سرور آموزشگاه خوانده می‌شود. امکان درخواست تغییر مشخصات در نسخه‌های بعدی فعال خواهد شد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ShokoohButton(
                        onClick = { showProfileEditInfoDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("متوجه شدم")
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        ShokoohAnimatedDialog(onDismissRequest = { showLogoutDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ShokoohTheme.colors.surfaceCard,
                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "خروج از حساب کاربری",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "آیا مطمئن هستید که می‌خواهید از حساب خود خارج شوید؟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShokoohOutlinedButton(
                            onClick = { showLogoutDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("انصراف")
                        }
                        ShokoohButton(
                            onClick = {
                                showLogoutDialog = false
                                onLogout()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("خروج")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    isLtr: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (isLtr) {
            LtrContent {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun MyClassesScreen(
    courses: List<CourseClassSummary>,
    archivesState: ResourceUiState<List<ArchiveSessionItem>>,
    calendarIsLoading: Boolean,
    calendarError: String?,
    openingFileKeys: Set<String>,
    onRefresh: () -> Unit,
    onOpenBoardForClass: (Int?) -> Unit,
    onOpenArchiveFile: (ArchiveSessionItem, (FileOpenOutcome) -> Unit) -> Unit,
    onNavigate: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var previousTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    var feedbackKind by remember { mutableStateOf(FeedbackKind.SUCCESS) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { ShokoohSnackbarHost(hostState = snackbarHostState, kind = feedbackKind) },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = Routes.MY_CLASSES,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "کلاس‌ها و جلسات من",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "به‌روزرسانی کلاس‌ها و آرشیو",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            SegmentedTwoTabs(
                firstLabel = "کلاس‌های فعال",
                secondLabel = "آرشیو جلسات",
                selectedIndex = selectedTab,
                onSelect = { idx ->
                    previousTab = selectedTab
                    selectedTab = idx
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            ShokoohDirectionalContent(
                targetState = selectedTab,
                isForward = selectedTab >= previousTab,
                label = "classes_tabs",
                modifier = Modifier.weight(1f)
            ) { tab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (tab == 0) {
                        when {
                            calendarIsLoading && courses.isEmpty() -> {
                                item { ShokoohLoadingStateCard("در حال دریافت اطلاعات کلاس‌ها از سرور...") }
                            }
                            calendarError != null && courses.isEmpty() -> {
                                item {
                                    ShokoohErrorStateCard(
                                        message = calendarError,
                                        onRetry = onRefresh
                                    )
                                }
                            }
                            courses.isEmpty() -> {
                                item {
                                    ShokoohEmptyStateCard(
                                        icon = Icons.Filled.School,
                                        title = "کلاسی برای شما ثبت نشده است",
                                        subtitle = "پس از ثبت کلاس یا رویداد آموزشی توسط آموزشگاه، کلاس‌های شما در اینجا نمایش داده می‌شوند."
                                    )
                                }
                            }
                            else -> {
                                itemsIndexed(courses, key = { _, c -> c.classId }) { idx, course ->
                                    StaggeredEntrance(index = idx) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(20.dp),
                                            color = ShokoohTheme.colors.surfaceCard,
                                            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                                            shadowElevation = 2.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(18.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = course.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    StatusPillBadge(
                                                        text = "کد ${course.classId}",
                                                        tone = BadgeTone.TURQUOISE
                                                    )
                                                }
                                                if (!course.nextEventTitle.isNullOrBlank()) {
                                                    Text(
                                                        text = "رویداد: ${course.nextEventTitle}" +
                                                            if (!course.nextEventTime.isNullOrBlank()) " (${course.nextEventTime})" else "",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    if (course.archiveCount > 0) {
                                                        StatusPillBadge(
                                                            text = "${course.archiveCount} فایل آرشیو",
                                                            tone = BadgeTone.SECONDARY
                                                        )
                                                    }
                                                    if (course.libraryCount > 0) {
                                                        StatusPillBadge(
                                                            text = "${course.libraryCount} منبع کتابخانه",
                                                            tone = BadgeTone.SECONDARY
                                                        )
                                                    }
                                                }

                                                ShokoohButton(
                                                    onClick = {
                                                        onOpenBoardForClass(course.classId)
                                                        onNavigate(Routes.ONLINE_CLASSROOM)
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .let { m ->
                                                            if (idx == 0) m.testTag("classes_join_online_button") else m
                                                        }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.School,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("مشاهده تخته کلاس", style = MaterialTheme.typography.labelLarge)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        when {
                            archivesState.isLoading && archivesState.data.isEmpty() -> {
                                item { ShokoohLoadingStateCard("در حال دریافت آرشیو جلسات...") }
                            }
                            archivesState.error != null && archivesState.data.isEmpty() -> {
                                item {
                                    ShokoohErrorStateCard(
                                        message = archivesState.error,
                                        onRetry = onRefresh
                                    )
                                }
                            }
                            archivesState.data.isEmpty() -> {
                                item {
                                    ShokoohEmptyStateCard(
                                        icon = Icons.Filled.VideoLibrary,
                                        title = "آرشیو جلسه‌ای ثبت نشده است",
                                        subtitle = "فایل‌ها و جلسات ضبط‌شده کلاس‌ها در این بخش قرار می‌گیرند."
                                    )
                                }
                            }
                            else -> {
                                if (archivesState.error != null) {
                                    item {
                                        ShokoohErrorStateCard(
                                            message = archivesState.error,
                                            onRetry = onRefresh
                                        )
                                    }
                                }
                                itemsIndexed(archivesState.data, key = { _, arch -> arch.id }) { idx, archive ->
                                    val isOpening = "archives:${archive.id}" in openingFileKeys
                                    StaggeredEntrance(index = idx) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(20.dp),
                                            color = ShokoohTheme.colors.surfaceCard,
                                            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(18.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    StatusPillBadge(
                                                        text = archive.classTitle.ifBlank { "جلسه ضبط‌شده" },
                                                        tone = BadgeTone.TURQUOISE,
                                                        leadingIcon = Icons.Filled.PlayCircle
                                                    )
                                                    val metaRight = listOfNotNull(
                                                        archive.sessionDate.takeIf { it.isNotBlank() },
                                                        archive.durationMinutes?.let { "$it دقیقه" }
                                                    ).joinToString(" • ")
                                                    if (metaRight.isNotBlank()) {
                                                        Text(
                                                            text = metaRight,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = archive.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                if (archive.description.isNotBlank()) {
                                                    Text(
                                                        text = archive.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                ShokoohButton(
                                                    onClick = {
                                                        onOpenArchiveFile(archive) { outcome ->
                                                            scope.launch {
                                                                when (outcome) {
                                                                    is FileOpenOutcome.Success -> {
                                                                        feedbackKind = FeedbackKind.SUCCESS
                                                                        snackbarHostState.showSnackbar(outcome.message)
                                                                    }
                                                                    is FileOpenOutcome.Error -> {
                                                                        feedbackKind = FeedbackKind.ERROR
                                                                        snackbarHostState.showSnackbar(outcome.message)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    enabled = !isOpening,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                ) {
                                                    if (isOpening) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(18.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.onPrimary
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("در حال دریافت فایل...", style = MaterialTheme.typography.labelMedium)
                                                    } else {
                                                        Icon(
                                                            imageVector = if (archive.url.isNotBlank()) Icons.AutoMirrored.Filled.OpenInNew else Icons.Filled.Download,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("دریافت و باز کردن جلسه", style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyScheduleScreen(
    calendarState: ResourceUiState<List<CalendarEventItem>>,
    onRefresh: () -> Unit,
    onOpenBoardForClass: (Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Classes, 2=Exams/Events

    val filteredEvents = calendarState.data.filter { item ->
        when (selectedFilter) {
            1 -> !item.isExam
            2 -> item.isExam
            else -> true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = Routes.WEEKLY_SCHEDULE,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "برنامه و تقویم آموزشی",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "به‌روزرسانی تقویم",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(0 to "همه رویدادها", 1 to "کلاس‌ها و جلسات", 2 to "آزمون‌ها")
                items(filters) { (idx, label) ->
                    val selected = idx == selectedFilter
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .shokoohClickable(pressedScale = 0.94f) { selectedFilter = idx },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else ShokoohTheme.colors.surfaceCard,
                        border = if (selected) null else BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when {
                    calendarState.isLoading && calendarState.data.isEmpty() -> {
                        item { ShokoohLoadingStateCard("در حال دریافت تقویم آموزشی...") }
                    }
                    calendarState.error != null && calendarState.data.isEmpty() -> {
                        item {
                            ShokoohErrorStateCard(
                                message = calendarState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    filteredEvents.isEmpty() -> {
                        item {
                            ShokoohEmptyStateCard(
                                icon = Icons.Filled.Event,
                                title = "رویدادی در این بخش ثبت نشده است",
                                subtitle = "برنامه‌های کلاسی و رویدادهای آموزشی ثبت‌شده در سرور در این صفحه نمایش داده می‌شوند."
                            )
                        }
                    }
                    else -> {
                        if (calendarState.error != null) {
                            item {
                                ShokoohErrorStateCard(
                                    message = calendarState.error,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        itemsIndexed(filteredEvents, key = { _, ev -> ev.id }) { idx, event ->
                            StaggeredEntrance(index = idx) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (event.isExam) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                        else ShokoohTheme.colors.outlineVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPillBadge(
                                                text = event.eventType,
                                                tone = if (event.isExam) BadgeTone.WARNING else BadgeTone.TURQUOISE
                                            )
                                            if (event.classTitle.isNotBlank()) {
                                                Text(
                                                    text = event.classTitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }
                                        }
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        val timeRange = buildString {
                                            if (event.startsAt.isNotBlank()) append("شروع: ${event.startsAt}")
                                            if (event.endsAt.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append("پایان: ${event.endsAt}")
                                            }
                                        }
                                        if (timeRange.isNotBlank()) {
                                            Text(
                                                text = timeRange,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        if (event.details.isNotBlank()) {
                                            Text(
                                                text = event.details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (event.classId != null && event.classId > 0) {
                                            ShokoohOutlinedButton(
                                                onClick = {
                                                    onOpenBoardForClass(event.classId)
                                                    onNavigate(Routes.ONLINE_CLASSROOM)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(44.dp)
                                            ) {
                                                Text("مشاهده تخته این کلاس", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    messagesState: ResourceUiState<List<CampusMessageItem>>,
    unreadCount: Int,
    isSending: Boolean,
    onRefresh: () -> Unit,
    onMarkRead: (Int) -> Unit,
    onSendMessage: (subject: String, message: String, onOutcome: (Boolean, String) -> Unit) -> Unit,
    onNavigate: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var subjectText by rememberSaveable { mutableStateOf("") }
    var messageText by rememberSaveable { mutableStateOf("") }
    var expandedId by rememberSaveable { mutableStateOf<Int?>(null) }
    var feedbackKind by remember { mutableStateOf(FeedbackKind.SUCCESS) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { ShokoohSnackbarHost(hostState = snackbarHostState, kind = feedbackKind) },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = Routes.MESSAGES,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "پیام‌های آموزشی",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (unreadCount > 0) {
                        StatusPillBadge(
                            text = "$unreadCount خوانده‌نشده",
                            tone = BadgeTone.TURQUOISE
                        )
                    }
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "به‌روزرسانی پیام‌ها",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // New message composer card
                item {
                    StaggeredEntrance(index = 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = ShokoohTheme.colors.surfaceCard,
                            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ارسال پیام به واحد آموزش",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedTextField(
                                    value = subjectText,
                                    onValueChange = { subjectText = it },
                                    placeholder = { Text("موضوع پیام (اختیاری)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        unfocusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        focusedBorderColor = ShokoohTheme.colors.turquoise,
                                        unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                                    )
                                )
                                OutlinedTextField(
                                    value = messageText,
                                    onValueChange = { messageText = it },
                                    placeholder = { Text("متن پیام خود را بنویسید...") },
                                    minLines = 2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("messages_chat_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        unfocusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        focusedBorderColor = ShokoohTheme.colors.turquoise,
                                        unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                                    )
                                )
                                ShokoohButton(
                                    onClick = {
                                        if (messageText.isBlank()) {
                                            feedbackKind = FeedbackKind.WARNING
                                            scope.launch {
                                                snackbarHostState.showSnackbar("لطفاً متن پیام را وارد کنید")
                                            }
                                        } else {
                                            onSendMessage(subjectText, messageText) { ok, msg ->
                                                scope.launch {
                                                    if (ok) {
                                                        subjectText = ""
                                                        messageText = ""
                                                        feedbackKind = FeedbackKind.SUCCESS
                                                    } else {
                                                        feedbackKind = FeedbackKind.ERROR
                                                    }
                                                    snackbarHostState.showSnackbar(msg)
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isSending,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("messages_send_button")
                                ) {
                                    if (isSending) {
                                        ShokoohLoadingDots(color = MaterialTheme.colorScheme.onPrimary)
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("ارسال پیام", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }

                when {
                    messagesState.isLoading && messagesState.data.isEmpty() -> {
                        item { ShokoohLoadingStateCard("در حال دریافت پیام‌ها...") }
                    }
                    messagesState.error != null && messagesState.data.isEmpty() -> {
                        item {
                            ShokoohErrorStateCard(
                                message = messagesState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    messagesState.data.isEmpty() -> {
                        item {
                            ShokoohEmptyStateCard(
                                icon = Icons.Filled.ChatBubbleOutline,
                                title = "پیامی در صندوق شما نیست",
                                subtitle = "پیام‌های ارسالی و دریافتی با واحد آموزش در این بخش نمایش داده می‌شوند."
                            )
                        }
                    }
                    else -> {
                        if (messagesState.error != null) {
                            item {
                                ShokoohErrorStateCard(
                                    message = messagesState.error,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        itemsIndexed(messagesState.data, key = { _, msg -> msg.id }) { idx, msg ->
                            val isExpanded = expandedId == msg.id
                            StaggeredEntrance(index = idx + 1) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                        .clip(RoundedCornerShape(18.dp))
                                        .shokoohClickable(pressedScale = 0.985f) {
                                            if (!msg.isRead) {
                                                onMarkRead(msg.id)
                                            }
                                            expandedId = if (isExpanded) null else msg.id
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (msg.isFromStudent) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                                    } else {
                                        ShokoohTheme.colors.surfaceCard
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (!msg.isRead && !msg.isFromStudent) ShokoohTheme.colors.turquoise
                                        else ShokoohTheme.colors.outlineVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                StatusPillBadge(
                                                    text = if (msg.isFromStudent) "ارسالی شما" else msg.senderName,
                                                    tone = if (msg.isFromStudent) BadgeTone.SECONDARY else BadgeTone.TURQUOISE
                                                )
                                                AnimatedVisibility(
                                                    visible = !msg.isRead && !msg.isFromStudent,
                                                    enter = if (reduceMotion) EnterTransition.None else fadeIn(),
                                                    exit = if (reduceMotion) ExitTransition.None else fadeOut()
                                                ) {
                                                    ShokoohPulseDot(color = ShokoohTheme.colors.turquoise, size = 7.dp)
                                                }
                                            }
                                            if (msg.createdAt.isNotBlank()) {
                                                Text(
                                                    text = msg.createdAt,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = msg.subject,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = msg.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ShokoohAnimatedExpandable(visible = isExpanded) {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (!msg.attachmentUrl.isNullOrBlank()) {
                                                    LtrContent {
                                                        Text(
                                                            text = "Attachment: ${msg.attachmentUrl}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.tertiary
                                                        )
                                                    }
                                                }
                                                if (msg.isRead) {
                                                    StatusPillBadge(
                                                        text = "خوانده شده",
                                                        tone = BadgeTone.SUCCESS,
                                                        leadingIcon = Icons.Filled.CheckCircle
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
