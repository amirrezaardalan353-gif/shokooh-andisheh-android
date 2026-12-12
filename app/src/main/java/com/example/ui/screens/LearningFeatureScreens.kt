package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CampusBoardState
import com.example.data.model.CourseClassSummary
import com.example.data.model.ResourceUiState
import com.example.data.repository.AcademyRepository
import com.example.ui.components.BadgeTone
import com.example.ui.components.ComingSoonFeatureCard
import com.example.ui.components.ShokoohEmptyStateCard
import com.example.ui.components.ShokoohErrorStateCard
import com.example.ui.components.ShokoohLoadingStateCard
import com.example.ui.components.ShokoohTopBar
import com.example.ui.components.StatusPillBadge
import com.example.ui.motion.ShokoohDirectionalContent
import com.example.ui.motion.ShokoohOutlinedButton
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.shokoohClickable
import com.example.ui.theme.ShokoohTheme

@Composable
fun OnlineClassroomScreen(
    boardState: ResourceUiState<CampusBoardState>,
    availableCourses: List<CourseClassSummary>,
    selectedClassId: Int?,
    onSelectClass: (Int) -> Unit,
    onSelectPage: (Int) -> Unit,
    onRefreshBoard: () -> Unit,
    onExitClick: () -> Unit
) {
    val navyDeep = ShokoohTheme.colors.navyDeep
    val navyCard = MaterialTheme.colorScheme.primary
    val secondaryBlue = MaterialTheme.colorScheme.secondary
    val turquoise = ShokoohTheme.colors.turquoise
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    val board = boardState.data
    val activePage = board.pages.getOrNull(board.activePage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(navyDeep)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPillBadge(
                        text = "فقط مشاهده",
                        tone = BadgeTone.TURQUOISE,
                        leadingIcon = Icons.Filled.Lock
                    )
                    Text(
                        text = board.classTitle.ifBlank { "تخته کلاس آنلاین" },
                        style = MaterialTheme.typography.titleSmall,
                        color = onPrimary
                    )
                }
                val updatedLabel = board.updatedAt?.let { "آخرین به‌روزرسانی: $it" }
                    ?: "وضعیت همگام‌سازی زنده صدا و تصویر: به‌زودی"
                Text(
                    text = updatedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryContainer
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onRefreshBoard) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "به‌روزرسانی تخته کلاس",
                        tint = turquoise
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .shokoohClickable(pressedScale = 0.92f, onClick = onExitClick)
                        .testTag("classroom_exit_button"),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.error
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "خروج",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onError
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = secondaryBlue.copy(alpha = 0.35f))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (availableCourses.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(availableCourses, key = { it.classId }) { course ->
                        val selected = course.classId == (selectedClassId ?: board.classId)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .shokoohClickable(pressedScale = 0.94f) {
                                    onSelectClass(course.classId)
                                },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) turquoise else navyCard,
                            border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = course.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) navyDeep else onPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            when {
                boardState.isLoading && board.pages.isEmpty() -> {
                    ShokoohLoadingStateCard("در حال دریافت محتوای تخته سفید از سرور...")
                }
                boardState.error != null && board.pages.isEmpty() -> {
                    ShokoohErrorStateCard(
                        message = boardState.error,
                        onRetry = onRefreshBoard
                    )
                }
                board.classId == null -> {
                    ShokoohEmptyStateCard(
                        icon = Icons.Filled.Draw,
                        title = "کلاس فعالی برای تخته یافت نشد",
                        subtitle = "هنوز کلاسی در تقویم یا آرشیو سرور برای حساب شما ثبت نشده است."
                    )
                }
                board.pages.isEmpty() -> {
                    ShokoohEmptyStateCard(
                        icon = Icons.Filled.Draw,
                        title = "تخته سفید این کلاس خالی است",
                        subtitle = "هنوز صفحه‌ای توسط استاد روی تخته سفید این کلاس ثبت نشده است."
                    )
                }
                else -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = ShokoohTheme.colors.surfaceCard,
                        border = BorderStroke(1.dp, turquoise.copy(alpha = 0.45f))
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
                                StatusPillBadge(
                                    text = "صفحه ${AcademyRepository.toPersianDigits((board.activePage + 1).toString())} از ${AcademyRepository.toPersianDigits(board.pages.size.toString())}",
                                    tone = BadgeTone.TURQUOISE
                                )
                                StatusPillBadge(
                                    text = "فقط مشاهده",
                                    tone = BadgeTone.SECONDARY
                                )
                            }

                            ShokoohDirectionalContent(
                                targetState = activePage,
                                isForward = true,
                                label = "board_page_content"
                            ) { page ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = page?.title ?: "تخته سفید",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (page == null || (page.lines.isEmpty() && page.elementCount == 0)) {
                                        Text(
                                            text = "این صفحه از تخته سفید بدون محتوای متنی است.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        if (page.lines.isNotEmpty()) {
                                            page.lines.forEach { line ->
                                                Text(
                                                    text = "• $line",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "تعداد ${AcademyRepository.toPersianDigits(page.elementCount.toString())} المان ترسیمی روی این صفحه ثبت شده است.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            if (board.pages.size > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ShokoohOutlinedButton(
                                        onClick = { onSelectPage(board.activePage - 1) },
                                        enabled = board.activePage > 0,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("صفحه قبل", style = MaterialTheme.typography.labelMedium)
                                    }
                                    ShokoohOutlinedButton(
                                        onClick = { onSelectPage(board.activePage + 1) },
                                        enabled = board.activePage < board.pages.lastIndex,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text("صفحه بعد", style = MaterialTheme.typography.labelMedium)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = navyCard,
                border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تماس زنده صوتی، تصویری و گفتگوی هم‌زمان کلاس",
                            style = MaterialTheme.typography.labelMedium,
                            color = onPrimary
                        )
                        StatusPillBadge(text = "به‌زودی", tone = BadgeTone.TURQUOISE)
                    }
                    Text(
                        text = "در نسخه فعلی، مشاهده محتوای تخته سفید کلاس به‌صورت فقط‌خواندنی از سرور دریافت می‌شود و پخش زنده صدا و تصویر به‌زودی فعال خواهد شد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryContainer
                    )
                }
            }
        }

        // Disabled Coming-Soon Bottom Controls Bar (never fakes live A/V state)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = navyCard,
            border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DisabledClassroomControl(
                    icon = Icons.Filled.MicOff,
                    label = "میکروفون (به‌زودی)",
                    testTag = "classroom_mic_button"
                )
                DisabledClassroomControl(
                    icon = Icons.Filled.VideocamOff,
                    label = "دوربین (به‌زودی)",
                    testTag = "classroom_camera_button"
                )
                DisabledClassroomControl(
                    icon = Icons.Filled.FrontHand,
                    label = "اجازه صحبت (به‌زودی)",
                    testTag = "classroom_hand_button"
                )
            }
        }
    }
}

@Composable
private fun DisabledClassroomControl(
    icon: ImageVector,
    label: String,
    testTag: String
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = ShokoohTheme.colors.navyDeep.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun AssignmentsScreen(
    onBackClick: () -> Unit
) {
    UnbackedComingSoonScreen(
        topBarTitle = "تکالیف و تمرین‌ها",
        backTestTag = "assignments_back_button",
        icon = Icons.AutoMirrored.Filled.Assignment,
        featureTitle = "بخش تکالیف و تمرین‌ها",
        featureDescription = "ارسال فایل تکلیف، پیگیری وضعیت تحویل و مشاهده بازخورد اساتید پس از راه‌اندازی سرویس تکالیف در سرور فعال خواهد شد.",
        onBackClick = onBackClick
    )
}

@Composable
fun ExamsScreen(
    onBackClick: () -> Unit
) {
    UnbackedComingSoonScreen(
        topBarTitle = "آزمون‌ها و کوییزها",
        backTestTag = "exams_back_button",
        icon = Icons.Filled.Quiz,
        featureTitle = "بخش آزمون‌های آنلاین",
        featureDescription = "شرکت در آزمون‌های زمان‌بندی‌شده و مشاهده پاسخ‌نامه رسمی آموزشگاه به‌زودی از طریق سرور در دسترس قرار می‌گیرد.",
        onBackClick = onBackClick
    )
}

@Composable
fun GradesProgressScreen(
    onBackClick: () -> Unit
) {
    UnbackedComingSoonScreen(
        topBarTitle = "نمرات و پیشرفت تحصیلی",
        backTestTag = "grades_back_button",
        icon = Icons.Filled.BarChart,
        featureTitle = "کارنامه و پیشرفت تحصیلی",
        featureDescription = "مشاهده ریزنمرات مهارت‌ها، معدل ترمی و ارزیابی رسمی مدرسان به‌زودی با اتصال سرویس کارنامه فعال می‌شود.",
        onBackClick = onBackClick
    )
}

@Composable
fun AttendanceScreen(
    onBackClick: () -> Unit
) {
    UnbackedComingSoonScreen(
        topBarTitle = "حضور و غیاب",
        backTestTag = "attendance_back_button",
        icon = Icons.AutoMirrored.Filled.FactCheck,
        featureTitle = "گزارش حضور و غیاب",
        featureDescription = "سوابق حضور و غیاب جلسات کلاسی پس از تکمیل سرویس حضور و غیاب سرور در این بخش نمایش داده خواهد شد.",
        onBackClick = onBackClick
    )
}

@Composable
private fun UnbackedComingSoonScreen(
    topBarTitle: String,
    backTestTag: String,
    icon: ImageVector,
    featureTitle: String,
    featureDescription: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        ShokoohTopBar(
            title = topBarTitle,
            onBackClick = onBackClick,
            backTestTag = backTestTag
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StaggeredEntrance(index = 0) {
                ComingSoonFeatureCard(
                    icon = icon,
                    title = featureTitle,
                    description = featureDescription,
                    onBackClick = onBackClick
                )
            }
        }
    }
}
