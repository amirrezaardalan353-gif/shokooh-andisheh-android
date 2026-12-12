package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.motion.ShokoohMotionSpecs
import com.example.ui.motion.shokoohClickable
import com.example.ui.navigation.Routes
import com.example.ui.theme.ShokoohTheme

@Composable
fun ShokoohLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    animatePulse: Boolean = false
) {
    val reduceMotion = LocalReduceMotion.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val turquoiseColor = ShokoohTheme.colors.turquoise
    val cardColor = ShokoohTheme.colors.surfaceCard

    val pulseScale = if (animatePulse && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "logo_pulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "logo_scale"
        )
        value
    } else {
        1f
    }

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            },
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = BorderStroke(1.dp, turquoiseColor.copy(alpha = 0.45f)),
        shadowElevation = 10.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size * 0.6f)) {
                val w = this.size.width
                val h = this.size.height
                val sx = w / 48f
                val sy = h / 48f

                // Open book outline
                val bookPath = Path().apply {
                    moveTo(24f * sx, 8f * sy)
                    cubicTo(19.5f * sx, 8f * sy, 15f * sx, 10.2f * sy, 12f * sx, 13.5f * sy)
                    lineTo(12f * sx, 35.5f * sy)
                    cubicTo(15f * sx, 32.5f * sy, 19.5f * sx, 31f * sy, 24f * sx, 31f * sy)
                    cubicTo(28.5f * sx, 31f * sy, 33f * sx, 32.5f * sy, 36f * sx, 35.5f * sy)
                    lineTo(36f * sx, 13.5f * sy)
                    cubicTo(33f * sx, 10.2f * sy, 28.5f * sx, 8f * sy, 24f * sx, 8f * sy)
                    close()
                }
                drawPath(
                    path = bookPath,
                    color = primaryColor,
                    style = Stroke(width = 2.6f * sx, join = StrokeJoin.Round)
                )

                // Center spine
                drawLine(
                    color = secondaryColor,
                    start = Offset(24f * sx, 8f * sy),
                    end = Offset(24f * sx, 31f * sy),
                    strokeWidth = 2.4f * sx,
                    cap = StrokeCap.Round
                )

                // Bottom turquoise diamond
                val diamondPath = Path().apply {
                    moveTo(24f * sx, 37f * sy)
                    lineTo(27.5f * sx, 39.5f * sy)
                    lineTo(24f * sx, 42f * sy)
                    lineTo(20.5f * sx, 39.5f * sy)
                    close()
                }
                drawPath(path = diamondPath, color = turquoiseColor)

                // Center spark dot
                drawCircle(
                    color = turquoiseColor,
                    radius = 3f * sx,
                    center = Offset(24f * sx, 18f * sy)
                )
            }
        }
    }
}

@Composable
fun ShokoohTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    backTestTag: String = "top_bar_back_button",
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .shokoohClickable(pressedScale = 0.92f, onClick = onBackClick)
                .testTag(backTestTag),
            shape = CircleShape,
            color = ShokoohTheme.colors.surfaceCard,
            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (trailingContent != null) {
            trailingContent()
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

enum class BadgeTone {
    SUCCESS,
    WARNING,
    ERROR,
    TURQUOISE,
    SECONDARY,
    PRIMARY
}

@Composable
fun StatusPillBadge(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val (targetBg, targetFg) = when (tone) {
        BadgeTone.SUCCESS -> ShokoohTheme.colors.successContainer to ShokoohTheme.colors.onSuccessContainer
        BadgeTone.WARNING -> ShokoohTheme.colors.warningContainer to ShokoohTheme.colors.onWarningContainer
        BadgeTone.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        BadgeTone.TURQUOISE -> ShokoohTheme.colors.turquoiseSoft to MaterialTheme.colorScheme.tertiary
        BadgeTone.SECONDARY -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        BadgeTone.PRIMARY -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
    }

    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
        label = "badge_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = targetFg,
        animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
        label = "badge_fg"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        AnimatedContent(
            targetState = text to leadingIcon,
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)))
                        .togetherWith(fadeOut(tween(120)))
                }
            },
            label = "badge_content"
        ) { (badgeText, badgeIcon) ->
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (badgeIcon != null) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = fgColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SegmentedTwoTabs(
    firstLabel: String,
    secondLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    firstTestTag: String = "segment_tab_0",
    secondTestTag: String = "segment_tab_1"
) {
    val reduceMotion = LocalReduceMotion.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ShokoohTheme.colors.surfaceSubtle,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(4.dp)
        ) {
            val spacing = 4.dp
            val tabWidth = ((maxWidth - spacing) / 2f).coerceAtLeast(0.dp)
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedIndex == 0) 0.dp else tabWidth + spacing,
                animationSpec = ShokoohMotionSpecs.snappySpring(reduceMotion),
                label = "segment_indicator_offset"
            )

            // Smooth sliding active pill
            Surface(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(8.dp),
                color = ShokoohTheme.colors.surfaceCard,
                shadowElevation = 2.dp
            ) {}

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                SegmentTabItem(
                    label = firstLabel,
                    selected = selectedIndex == 0,
                    onClick = { onSelect(0) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(firstTestTag)
                )
                SegmentTabItem(
                    label = secondLabel,
                    selected = selectedIndex == 1,
                    onClick = { onSelect(1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(secondTestTag)
                )
            }
        }
    }
}

@Composable
private fun SegmentTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val textColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
        label = "segment_tab_text"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .shokoohClickable(pressedScale = 0.97f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val BottomNavDestinations = listOf(
    BottomNavDestination(Routes.STUDENT_HOME, "خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavDestination(Routes.MY_CLASSES, "کلاس‌ها", Icons.Filled.School, Icons.Outlined.School, "nav_classes"),
    BottomNavDestination(Routes.WEEKLY_SCHEDULE, "برنامه", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_schedule"),
    BottomNavDestination(Routes.MESSAGES, "پیام‌ها", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    BottomNavDestination(Routes.STUDENT_PROFILE, "پروفایل", Icons.Filled.Person, Icons.Outlined.PersonOutline, "nav_profile")
)

@Composable
fun StudentBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ShokoohTheme.colors.surfaceCard,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                BottomNavItem(
                    destination = dest,
                    selected = selected,
                    onClick = { if (!selected) onNavigate(dest.route) }
                )
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    destination: BottomNavDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val pillBg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
        label = "nav_pill_bg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = ShokoohMotionSpecs.fastTween(reduceMotion),
        label = "nav_content_tint"
    )
    val pillHorizontalPad by animateDpAsState(
        targetValue = if (selected) 16.dp else 8.dp,
        animationSpec = ShokoohMotionSpecs.bouncySpring(reduceMotion),
        label = "nav_pill_pad"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .shokoohClickable(pressedScale = 0.93f, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(destination.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(pillBg)
                .padding(horizontal = pillHorizontalPad, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                contentDescription = destination.label,
                tint = contentTint,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentTint,
            maxLines = 1
        )
    }
}

@Composable
fun LtrContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        content()
    }
}

@Composable
fun ShokoohLoadingStateCard(
    message: String = "در حال دریافت اطلاعات از سرور شکوه اندیشه...",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ShokoohTheme.colors.surfaceCard,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            com.example.ui.motion.ShokoohLoadingDots(color = ShokoohTheme.colors.turquoise)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun ShokoohErrorStateCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            com.example.ui.motion.ShokoohButton(
                onClick = onRetry,
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = "تلاش مجدد",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ShokoohEmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ShokoohTheme.colors.surfaceCard,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = ShokoohTheme.colors.turquoiseSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun ComingSoonFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ShokoohTheme.colors.surfaceCard,
        border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = ShokoohTheme.colors.turquoiseSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            StatusPillBadge(
                text = "به‌زودی",
                tone = BadgeTone.TURQUOISE
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            com.example.ui.motion.ShokoohOutlinedButton(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
            ) {
                Text(
                    text = "بازگشت",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
