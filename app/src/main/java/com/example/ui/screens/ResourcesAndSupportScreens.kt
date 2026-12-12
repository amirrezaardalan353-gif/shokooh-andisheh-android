package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AnnouncementItem
import com.example.data.model.CampusTicketDetail
import com.example.data.model.CampusTicketSummary
import com.example.data.model.CertificateItem
import com.example.data.model.FileOpenOutcome
import com.example.data.model.LibraryCategory
import com.example.data.model.LibraryResource
import com.example.data.model.ResourceType
import com.example.data.model.ResourceUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.LtrContent
import com.example.ui.components.ShokoohEmptyStateCard
import com.example.ui.components.ShokoohErrorStateCard
import com.example.ui.components.ShokoohLoadingStateCard
import com.example.ui.components.ShokoohTopBar
import com.example.ui.components.StatusPillBadge
import com.example.ui.motion.FeedbackKind
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.motion.ShokoohAnimatedExpandable
import com.example.ui.motion.ShokoohButton
import com.example.ui.motion.ShokoohLoadingDots
import com.example.ui.motion.ShokoohMotionSpecs
import com.example.ui.motion.ShokoohPulseDot
import com.example.ui.motion.ShokoohSnackbarHost
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.shokoohClickable
import com.example.ui.theme.ShokoohTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DigitalLibraryScreen(
    libraryState: ResourceUiState<List<LibraryResource>>,
    searchQuery: String,
    selectedCategory: LibraryCategory,
    openingFileKeys: Set<String>,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (LibraryCategory) -> Unit,
    onOpenFile: (LibraryResource, (FileOpenOutcome) -> Unit) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val snackbarHostState = remember { SnackbarHostState() }
    var feedbackKind by remember { mutableStateOf(FeedbackKind.SUCCESS) }
    val scope = rememberCoroutineScope()
    var expandedResourceId by rememberSaveable { mutableStateOf<Int?>(null) }

    val filteredItems = libraryState.data.filter { item ->
        val matchesCategory = when (selectedCategory) {
            LibraryCategory.ALL -> true
            LibraryCategory.BOOKS_PDF -> item.type == ResourceType.PDF || item.type == ResourceType.OTHER
            LibraryCategory.AUDIO_VIDEO -> item.type == ResourceType.AUDIO || item.type == ResourceType.VIDEO
        }
        val matchesQuery = searchQuery.isBlank() ||
            item.title.contains(searchQuery, ignoreCase = true) ||
            item.description.contains(searchQuery, ignoreCase = true) ||
            item.classTitle.contains(searchQuery, ignoreCase = true) ||
            item.category.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { ShokoohSnackbarHost(hostState = snackbarHostState, kind = feedbackKind) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ShokoohTopBar(
                title = "کتابخانه دیجیتال",
                onBackClick = onBackClick,
                backTestTag = "library_back_button",
                trailingContent = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی منابع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    StaggeredEntrance(index = 0) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            placeholder = { Text("جستجوی کتاب، جزوه PDF یا فایل چندرسانه‌ای...") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                unfocusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                            )
                        )
                    }
                }

                item {
                    StaggeredEntrance(index = 1) {
                        val categories = listOf(
                            LibraryCategory.ALL to "همه منابع",
                            LibraryCategory.BOOKS_PDF to "کتاب‌ها و PDF",
                            LibraryCategory.AUDIO_VIDEO to "صوتی و ویدیویی"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { (cat, label) ->
                                val selected = cat == selectedCategory
                                val chipBg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.primary else ShokoohTheme.colors.surfaceCard,
                                    animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
                                    label = "lib_chip_bg"
                                )
                                val chipFg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
                                    label = "lib_chip_fg"
                                )
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .shokoohClickable(pressedScale = 0.94f) { onSelectCategory(cat) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chipBg,
                                    border = if (selected) null else BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = chipFg,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                when {
                    libraryState.isLoading && libraryState.data.isEmpty() -> {
                        item { ShokoohLoadingStateCard("در حال دریافت منابع کتابخانه از سرور...") }
                    }
                    libraryState.error != null && libraryState.data.isEmpty() -> {
                        item {
                            ShokoohErrorStateCard(
                                message = libraryState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    filteredItems.isEmpty() -> {
                        item {
                            ShokoohEmptyStateCard(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = if (libraryState.data.isEmpty()) "منبعی در کتابخانه ثبت نشده است" else "موردی پیدا نشد",
                                subtitle = if (libraryState.data.isEmpty()) {
                                    "پس از انتشار جزوات یا فایل‌های آموزشی توسط آموزشگاه، در این بخش نمایش داده می‌شوند."
                                } else {
                                    "عبارت جستجو یا دسته‌بندی انتخاب‌شده را تغییر دهید."
                                }
                            )
                        }
                    }
                    else -> {
                        if (libraryState.error != null) {
                            item {
                                ShokoohErrorStateCard(
                                    message = libraryState.error,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        itemsIndexed(filteredItems, key = { _, item -> item.id }) { idx, res ->
                            val isExpanded = expandedResourceId == res.id
                            val isOpening = "library:${res.id}" in openingFileKeys
                            val (icon, bg, tint) = when (res.type) {
                                ResourceType.PDF -> Triple(
                                    Icons.Filled.PictureAsPdf,
                                    MaterialTheme.colorScheme.errorContainer,
                                    MaterialTheme.colorScheme.onErrorContainer
                                )
                                ResourceType.AUDIO -> Triple(
                                    Icons.Filled.Headphones,
                                    ShokoohTheme.colors.turquoiseSoft,
                                    MaterialTheme.colorScheme.tertiary
                                )
                                ResourceType.VIDEO -> Triple(
                                    Icons.Filled.SmartDisplay,
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    MaterialTheme.colorScheme.secondary
                                )
                                ResourceType.OTHER -> Triple(
                                    Icons.Filled.Description,
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    MaterialTheme.colorScheme.primary
                                )
                            }

                            StaggeredEntrance(index = idx) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                        .clip(RoundedCornerShape(18.dp))
                                        .shokoohClickable(pressedScale = 0.985f) {
                                            expandedResourceId = if (isExpanded) null else res.id
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isExpanded) ShokoohTheme.colors.turquoise else ShokoohTheme.colors.outlineVariant
                                    ),
                                    shadowElevation = 2.dp
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    modifier = Modifier.size(44.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = bg
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = icon,
                                                            contentDescription = null,
                                                            tint = tint,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                }
                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text(
                                                        text = res.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    val meta = listOfNotNull(
                                                        res.classTitle.takeIf { it.isNotBlank() },
                                                        res.category.takeIf { it.isNotBlank() },
                                                        res.mime.takeIf { it.isNotBlank() }
                                                    ).joinToString(" • ")
                                                    if (meta.isNotBlank()) {
                                                        Text(
                                                            text = meta,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                contentDescription = "جزئیات منبع",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        ShokoohAnimatedExpandable(visible = isExpanded) {
                                            Column(
                                                modifier = Modifier.padding(top = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                                                if (res.description.isNotBlank()) {
                                                    Text(
                                                        text = res.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (res.createdAt.isNotBlank()) {
                                                    Text(
                                                        text = "تاریخ انتشار: ${res.createdAt}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                ShokoohButton(
                                                    onClick = {
                                                        onOpenFile(res) { outcome ->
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
                                                            imageVector = if (res.url.isNotBlank()) Icons.AutoMirrored.Filled.OpenInNew else Icons.Filled.Download,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("دریافت و باز کردن فایل", style = MaterialTheme.typography.labelMedium)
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
fun AnnouncementsScreen(
    noticesState: ResourceUiState<List<AnnouncementItem>>,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onMarkRead: (Int) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var expandedId by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ShokoohTopBar(
            title = "اطلاعیه‌ها و اخبار",
            onBackClick = onBackClick,
            backTestTag = "announcements_back_button",
            trailingContent = {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "به‌روزرسانی اطلاعیه‌ها",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                noticesState.isLoading && noticesState.data.isEmpty() -> {
                    item { ShokoohLoadingStateCard("در حال دریافت اطلاعیه‌ها...") }
                }
                noticesState.error != null && noticesState.data.isEmpty() -> {
                    item {
                        ShokoohErrorStateCard(
                            message = noticesState.error,
                            onRetry = onRefresh
                        )
                    }
                }
                noticesState.data.isEmpty() -> {
                    item {
                        ShokoohEmptyStateCard(
                            icon = Icons.Filled.Campaign,
                            title = "اطلاعیه‌ای ثبت نشده است",
                            subtitle = "اعلان‌ها و اخبار جدید آموزشگاه در این بخش نمایش داده می‌شوند."
                        )
                    }
                }
                else -> {
                    if (noticesState.error != null) {
                        item {
                            ShokoohErrorStateCard(
                                message = noticesState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    itemsIndexed(noticesState.data, key = { _, ann -> ann.id }) { idx, ann ->
                        val isRead = ann.isRead
                        val isExpanded = expandedId == ann.id
                        val borderColor by animateColorAsState(
                            targetValue = if (!isRead && ann.isImportant) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else ShokoohTheme.colors.outlineVariant,
                            animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
                            label = "ann_border_color"
                        )
                        val borderWidth by animateDpAsState(
                            targetValue = if (!isRead && ann.isImportant) 1.5.dp else 1.dp,
                            animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
                            label = "ann_border_width"
                        )

                        StaggeredEntrance(index = idx) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize()
                                    .clip(RoundedCornerShape(20.dp))
                                    .shokoohClickable(pressedScale = 0.98f) {
                                        onMarkRead(ann.id)
                                        expandedId = if (isExpanded) null else ann.id
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = ShokoohTheme.colors.surfaceCard,
                                border = BorderStroke(borderWidth, borderColor),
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            StatusPillBadge(
                                                text = ann.categoryLabel,
                                                tone = if (ann.isImportant) BadgeTone.ERROR else BadgeTone.TURQUOISE
                                            )
                                            AnimatedVisibility(
                                                visible = !isRead,
                                                enter = if (reduceMotion) EnterTransition.None else fadeIn(),
                                                exit = if (reduceMotion) ExitTransition.None else fadeOut()
                                            ) {
                                                ShokoohPulseDot(
                                                    color = if (ann.isImportant) MaterialTheme.colorScheme.error else ShokoohTheme.colors.turquoise,
                                                    size = 7.dp
                                                )
                                            }
                                        }
                                        if (ann.dateLabel.isNotBlank()) {
                                            Text(
                                                text = ann.dateLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = ann.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (ann.body.isNotBlank()) {
                                        Text(
                                            text = ann.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    ShokoohAnimatedExpandable(visible = isExpanded || isRead) {
                                        if (isRead) {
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

@Composable
fun SupportCenterScreen(
    ticketsState: ResourceUiState<List<CampusTicketSummary>>,
    ticketDetails: Map<Int, ResourceUiState<CampusTicketDetail?>>,
    isCreating: Boolean,
    replyingTicketIds: Set<Int>,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadTicketDetail: (Int) -> Unit,
    onCreateTicket: (subject: String, message: String, category: String, priority: String, onOutcome: (Boolean, String) -> Unit) -> Unit,
    onReplyTicket: (ticketId: Int, message: String, onOutcome: (Boolean, String) -> Unit) -> Unit
) {
    var subject by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("عمومی") }
    var selectedPriority by rememberSaveable { mutableStateOf("normal") }
    var expandedTicketId by rememberSaveable { mutableStateOf<Int?>(null) }
    var replyDrafts by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var feedbackKind by remember { mutableStateOf(FeedbackKind.SUCCESS) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val categories = listOf("عمومی", "آموزشی", "فنی", "مالی")
    val priorities = listOf("normal" to "عادی", "high" to "فوری")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { ShokoohSnackbarHost(hostState = snackbarHostState, kind = feedbackKind) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            ShokoohTopBar(
                title = "مرکز پشتیبانی",
                onBackClick = onBackClick,
                backTestTag = "support_back_button",
                trailingContent = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی تیکت‌ها",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    StaggeredEntrance(index = 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = ShokoohTheme.colors.surfaceCard,
                            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "ارسال تیکت جدید",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    placeholder = { Text("موضوع درخواست (مثال: تغییر ساعت کلاس)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("support_subject_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        unfocusedContainerColor = ShokoohTheme.colors.surfaceSubtle,
                                        focusedBorderColor = ShokoohTheme.colors.turquoise,
                                        unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                                    )
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(categories) { cat ->
                                        val selected = cat == selectedCategory
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .shokoohClickable(pressedScale = 0.94f) { selectedCategory = cat },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primary else ShokoohTheme.colors.surfaceSubtle,
                                            border = if (selected) null else BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                        ) {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                    items(priorities) { (key, label) ->
                                        val selected = key == selectedPriority
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .shokoohClickable(pressedScale = 0.94f) { selectedPriority = key },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (selected) ShokoohTheme.colors.turquoise else ShokoohTheme.colors.surfaceSubtle,
                                            border = if (selected) null else BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                                        ) {
                                            Text(
                                                text = "اولویت: $label",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) ShokoohTheme.colors.navyDeep else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    placeholder = { Text("توضیحات خود را بنویسید...") },
                                    minLines = 3,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("support_description_input"),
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
                                        if (subject.isNotBlank() && description.isNotBlank()) {
                                            onCreateTicket(subject, description, selectedCategory, selectedPriority) { ok, msg ->
                                                scope.launch {
                                                    if (ok) {
                                                        subject = ""
                                                        description = ""
                                                        feedbackKind = FeedbackKind.SUCCESS
                                                    } else {
                                                        feedbackKind = FeedbackKind.ERROR
                                                    }
                                                    snackbarHostState.showSnackbar(msg)
                                                }
                                            }
                                        } else {
                                            feedbackKind = FeedbackKind.WARNING
                                            scope.launch {
                                                snackbarHostState.showSnackbar("لطفاً موضوع و توضیحات را تکمیل کنید")
                                            }
                                        }
                                    },
                                    enabled = !isCreating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("support_submit_button")
                                ) {
                                    if (isCreating) {
                                        ShokoohLoadingDots(color = MaterialTheme.colorScheme.onPrimary)
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "ثبت تیکت پشتیبانی", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    StaggeredEntrance(index = 1) {
                        Text(
                            text = "تیکت‌های ثبت‌شده",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                when {
                    ticketsState.isLoading && ticketsState.data.isEmpty() -> {
                        item { ShokoohLoadingStateCard("در حال دریافت تیکت‌ها...") }
                    }
                    ticketsState.error != null && ticketsState.data.isEmpty() -> {
                        item {
                            ShokoohErrorStateCard(
                                message = ticketsState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    ticketsState.data.isEmpty() -> {
                        item {
                            ShokoohEmptyStateCard(
                                icon = Icons.Filled.SupportAgent,
                                title = "تیکتی ثبت نشده است",
                                subtitle = "برای ارتباط با واحد پشتیبانی آموزشگاه از فرم بالا تیکت جدید ثبت کنید."
                            )
                        }
                    }
                    else -> {
                        if (ticketsState.error != null) {
                            item {
                                ShokoohErrorStateCard(
                                    message = ticketsState.error,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        itemsIndexed(ticketsState.data, key = { _, t -> t.id }) { idx, ticket ->
                            val isExpanded = expandedTicketId == ticket.id
                            val detailState = ticketDetails[ticket.id]
                            val isReplying = ticket.id in replyingTicketIds
                            val (statusLabel, statusTone) = mapTicketStatus(ticket.status)

                            StaggeredEntrance(index = idx + 2) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .shokoohClickable(pressedScale = 0.985f) {
                                            if (isExpanded) {
                                                expandedTicketId = null
                                            } else {
                                                expandedTicketId = ticket.id
                                                onLoadTicketDetail(ticket.id)
                                            }
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isExpanded) ShokoohTheme.colors.turquoise else ShokoohTheme.colors.outlineVariant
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
                                            Text(
                                                text = ticket.subject,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StatusPillBadge(text = statusLabel, tone = statusTone)
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ticket.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                            if (ticket.createdAt.isNotBlank()) {
                                                Text(
                                                    text = "• ${ticket.createdAt}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (ticket.message.isNotBlank()) {
                                            Text(
                                                text = ticket.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        ShokoohAnimatedExpandable(visible = isExpanded) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                                                when {
                                                    detailState?.isLoading == true && detailState.data == null -> {
                                                        ShokoohLoadingDots(color = ShokoohTheme.colors.turquoise)
                                                    }
                                                    detailState?.error != null && detailState.data == null -> {
                                                        Text(
                                                            text = detailState.error,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                    else -> {
                                                        val replies = detailState?.data?.replies.orEmpty()
                                                        if (replies.isEmpty()) {
                                                            Text(
                                                                text = "هنوز پاسخی در این گفتگو ثبت نشده است.",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        } else {
                                                            replies.forEach { reply ->
                                                                Surface(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    shape = RoundedCornerShape(12.dp),
                                                                    color = if (reply.isFromStudent) {
                                                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                                    } else {
                                                                        ShokoohTheme.colors.surfaceSubtle
                                                                    }
                                                                ) {
                                                                    Column(
                                                                        modifier = Modifier.padding(10.dp),
                                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                                    ) {
                                                                        Row(
                                                                            modifier = Modifier.fillMaxWidth(),
                                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                                        ) {
                                                                            Text(
                                                                                text = reply.senderName,
                                                                                style = MaterialTheme.typography.labelSmall,
                                                                                color = MaterialTheme.colorScheme.primary
                                                                            )
                                                                            if (reply.createdAt.isNotBlank()) {
                                                                                Text(
                                                                                    text = reply.createdAt,
                                                                                    style = MaterialTheme.typography.labelSmall,
                                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                                )
                                                                            }
                                                                        }
                                                                        Text(
                                                                            text = reply.message,
                                                                            style = MaterialTheme.typography.bodySmall,
                                                                            color = MaterialTheme.colorScheme.onSurface
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                val draft = replyDrafts[ticket.id].orEmpty()
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = draft,
                                                        onValueChange = { text ->
                                                            replyDrafts = replyDrafts + (ticket.id to text)
                                                        },
                                                        placeholder = { Text("ارسال پیام تکمیلی...") },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    ShokoohButton(
                                                        onClick = {
                                                            if (draft.isNotBlank()) {
                                                                onReplyTicket(ticket.id, draft) { ok, msg ->
                                                                    scope.launch {
                                                                        if (ok) {
                                                                            replyDrafts = replyDrafts - ticket.id
                                                                            feedbackKind = FeedbackKind.SUCCESS
                                                                        } else {
                                                                            feedbackKind = FeedbackKind.ERROR
                                                                        }
                                                                        snackbarHostState.showSnackbar(msg)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        enabled = !isReplying && draft.isNotBlank(),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        if (isReplying) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(16.dp),
                                                                strokeWidth = 2.dp,
                                                                color = MaterialTheme.colorScheme.onPrimary
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Filled.Send,
                                                                contentDescription = "ارسال پاسخ",
                                                                modifier = Modifier.size(18.dp)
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
    }
}

private fun mapTicketStatus(rawStatus: String): Pair<String, BadgeTone> {
    return when (rawStatus.lowercase()) {
        "answered", "replied", "resolved" -> "پاسخ داده‌شده" to BadgeTone.SUCCESS
        "closed" -> "بسته‌شده" to BadgeTone.SECONDARY
        "in_progress", "pending" -> "در حال بررسی" to BadgeTone.WARNING
        else -> "باز" to BadgeTone.TURQUOISE
    }
}

@Composable
fun CertificatesScreen(
    certificatesState: ResourceUiState<List<CertificateItem>>,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var copiedCode by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedCode) {
        if (copiedCode != null) {
            delay(1600L)
            copiedCode = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { ShokoohSnackbarHost(hostState = snackbarHostState, kind = FeedbackKind.SUCCESS) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ShokoohTopBar(
                title = "گواهینامه‌های پایان دوره",
                onBackClick = onBackClick,
                backTestTag = "certificates_back_button",
                trailingContent = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی گواهینامه‌ها",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    certificatesState.isLoading && certificatesState.data.isEmpty() -> {
                        item { ShokoohLoadingStateCard("در حال دریافت گواهینامه‌ها...") }
                    }
                    certificatesState.error != null && certificatesState.data.isEmpty() -> {
                        item {
                            ShokoohErrorStateCard(
                                message = certificatesState.error,
                                onRetry = onRefresh
                            )
                        }
                    }
                    certificatesState.data.isEmpty() -> {
                        item {
                            ShokoohEmptyStateCard(
                                icon = Icons.Filled.WorkspacePremium,
                                title = "گواهینامه‌ای صادر نشده است",
                                subtitle = "پس از پایان دوره و صدور گواهینامه توسط آموزشگاه، در این بخش نمایش داده می‌شود."
                            )
                        }
                    }
                    else -> {
                        if (certificatesState.error != null) {
                            item {
                                ShokoohErrorStateCard(
                                    message = certificatesState.error,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        itemsIndexed(certificatesState.data, key = { _, cert -> cert.id }) { idx, cert ->
                            val isCopied = copiedCode != null && copiedCode == cert.certificateCode
                            StaggeredEntrance(index = idx) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (idx == 0) MaterialTheme.colorScheme.primary else ShokoohTheme.colors.surfaceCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx == 0) ShokoohTheme.colors.turquoise.copy(alpha = 0.45f) else ShokoohTheme.colors.outlineVariant
                                    ),
                                    shadowElevation = if (idx == 0) 6.dp else 2.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = if (idx == 0) ShokoohTheme.colors.turquoise else ShokoohTheme.colors.turquoiseSoft
                                                ) {
                                                    Text(
                                                        text = "معتبر و تأییدشده",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (idx == 0) ShokoohTheme.colors.navyDeep else MaterialTheme.colorScheme.tertiary,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Text(
                                                    text = cert.title,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = if (idx == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                                )
                                                if (cert.courseTitle.isNotBlank()) {
                                                    Text(
                                                        text = cert.courseTitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (idx == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Icon(
                                                imageVector = if (idx == 0) Icons.Filled.WorkspacePremium else Icons.Filled.Verified,
                                                contentDescription = null,
                                                tint = if (idx == 0) ShokoohTheme.colors.turquoise else MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .shokoohClickable(
                                                    enabled = cert.certificateCode.isNotBlank(),
                                                    pressedScale = 0.97f
                                                ) {
                                                    clipboard.setText(AnnotatedString(cert.certificateCode))
                                                    copiedCode = cert.certificateCode
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("کد استعلام ${cert.certificateCode} کپی شد")
                                                    }
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (idx == 0) ShokoohTheme.colors.navyDeep.copy(alpha = 0.6f) else ShokoohTheme.colors.surfaceSubtle
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "تاریخ صدور",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (idx == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = cert.issuedAt.ifBlank { "ثبت‌شده در سیستم" },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (idx == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                if (cert.certificateCode.isNotBlank()) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.End) {
                                                            Text(
                                                                text = "کد استعلام",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (idx == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                            LtrContent {
                                                                Text(
                                                                    text = cert.certificateCode,
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    color = if (idx == 0) ShokoohTheme.colors.turquoise else MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        }
                                                        AnimatedContent(
                                                            targetState = isCopied,
                                                            transitionSpec = {
                                                                if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None
                                                                else (fadeIn(tween(180)) + scaleIn(initialScale = 0.8f))
                                                                    .togetherWith(fadeOut(tween(120)))
                                                            },
                                                            label = "cert_copy_icon"
                                                        ) { copied ->
                                                            Icon(
                                                                imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                                                contentDescription = "کپی کد استعلام",
                                                                tint = if (copied) ShokoohTheme.colors.success else if (idx == 0) ShokoohTheme.colors.turquoise else MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(18.dp)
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
    }
}
