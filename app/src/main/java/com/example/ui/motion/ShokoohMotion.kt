package com.example.ui.motion

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ShokoohTheme
import kotlinx.coroutines.delay

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isSystemReduceMotionEnabled(context) }
}

fun isSystemReduceMotionEnabled(context: Context): Boolean {
    val animatorScale = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    }.getOrDefault(1f)
    return animatorScale == 0f || !ValueAnimator.areAnimatorsEnabled()
}

object ShokoohMotionSpecs {
    const val DURATION_FAST = 160
    const val DURATION_NORMAL = 250
    const val DURATION_GENTLE = 340

    fun <T> snappySpring(reduceMotion: Boolean) =
        if (reduceMotion) snap<T>()
        else spring<T>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )

    fun <T> bouncySpring(reduceMotion: Boolean) =
        if (reduceMotion) snap<T>()
        else spring<T>(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        )

    fun <T> fastTween(reduceMotion: Boolean) =
        if (reduceMotion) snap<T>()
        else tween<T>(durationMillis = DURATION_FAST, easing = FastOutSlowInEasing)

    fun <T> normalTween(reduceMotion: Boolean) =
        if (reduceMotion) snap<T>()
        else tween<T>(durationMillis = DURATION_NORMAL, easing = FastOutSlowInEasing)

    fun <T> gentleTween(reduceMotion: Boolean) =
        if (reduceMotion) snap<T>()
        else tween<T>(durationMillis = DURATION_GENTLE, easing = FastOutSlowInEasing)
}

fun Modifier.shokoohPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f,
    enabled: Boolean = true
): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "shokooh_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.shokoohClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .shokoohPressScale(
            interactionSource = interactionSource,
            pressedScale = pressedScale,
            enabled = enabled
        )
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

@Composable
fun ShokoohButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(12.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.shokoohPressScale(
            interactionSource = interactionSource,
            pressedScale = 0.965f,
            enabled = enabled
        ),
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ShokoohOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(12.dp),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = ShokoohTheme.colors.surfaceCard,
        contentColor = MaterialTheme.colorScheme.primary
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.shokoohPressScale(
            interactionSource = interactionSource,
            pressedScale = 0.965f,
            enabled = enabled
        ),
        enabled = enabled,
        shape = shape,
        border = border,
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    slideOffsetDp: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) {
        Box(modifier = modifier) { content() }
        return
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 7) * 38L)
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val v = progress.value
            alpha = v
            translationY = (1f - v) * slideOffsetDp.toPx()
        }
    ) {
        content()
    }
}

@Composable
fun ShokoohAnimatedBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduceMotion) EnterTransition.None else (
            fadeIn(tween(200)) +
                expandVertically(tween(240), expandFrom = Alignment.Top) +
                slideInVertically(tween(240)) { -it / 4 }
            ),
        exit = if (reduceMotion) ExitTransition.None else (
            fadeOut(tween(160)) +
                shrinkVertically(tween(200), shrinkTowards = Alignment.Top) +
                slideOutVertically(tween(200)) { -it / 4 }
            ),
        content = content
    )
}

@Composable
fun ShokoohAnimatedExpandable(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduceMotion) EnterTransition.None else (
            fadeIn(tween(220)) + expandVertically(tween(260), expandFrom = Alignment.Top)
            ),
        exit = if (reduceMotion) ExitTransition.None else (
            fadeOut(tween(170)) + shrinkVertically(tween(210), shrinkTowards = Alignment.Top)
            ),
        content = content
    )
}

@Composable
fun ShokoohAnimatedDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val p = progress.value
                alpha = p.coerceIn(0f, 1f)
                val s = 0.92f + (0.08f * p)
                scaleX = s
                scaleY = s
            }
        ) {
            content()
        }
    }
}

@Composable
fun <S> ShokoohDirectionalContent(
    targetState: S,
    isForward: Boolean,
    modifier: Modifier = Modifier,
    label: String = "directional_content",
    content: @Composable (S) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            if (reduceMotion) {
                ContentTransform(EnterTransition.None, ExitTransition.None)
            } else {
                // In RTL: forward moves slightly left->right or right->left consistently
                val enterOffset = if (isForward) { full: Int -> -full / 5 } else { full: Int -> full / 5 }
                val exitOffset = if (isForward) { full: Int -> full / 5 } else { full: Int -> -full / 5 }
                (fadeIn(tween(220)) + slideInHorizontally(tween(260), initialOffsetX = enterOffset))
                    .togetherWith(
                        fadeOut(tween(160)) + slideOutHorizontally(tween(220), targetOffsetX = exitOffset)
                    )
            }
        },
        label = label
    ) { state ->
        content(state)
    }
}

@Composable
fun ShokoohPulseDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
    active: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val pulseScale = if (active && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "pulse_dot")
        val s by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_dot_scale"
        )
        s
    } else {
        1f
    }
    val pulseAlpha = if (active && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "pulse_dot_alpha")
        val a by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_dot_ring_alpha"
        )
        a
    } else {
        0f
    }

    Box(
        modifier = modifier.size(size * 2),
        contentAlignment = Alignment.Center
    ) {
        if (active && !reduceMotion) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun ShokoohAudioEqualizer(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    if (!isPlaying || reduceMotion) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            listOf(8.dp, 13.dp, 10.dp).forEach { h ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(h)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "audio_eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(bar1, bar2, bar3).forEach { ratio ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((16 * ratio).dp.coerceAtLeast(4.dp))
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun ShokoohLoadingDots(
    color: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "loading_dots")
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "d1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, delayMillis = 150), RepeatMode.Reverse),
        label = "d2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, delayMillis = 300), RepeatMode.Reverse),
        label = "d3"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(dot1, dot2, dot3).forEach { ratio ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        val scale = 0.75f + (0.35f * ratio)
                        scaleX = scale
                        scaleY = scale
                        alpha = ratio
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

enum class FeedbackKind {
    SUCCESS,
    ERROR,
    WARNING,
    INFO
}

@Composable
fun ShokoohSnackbarHost(
    hostState: SnackbarHostState,
    kind: FeedbackKind = FeedbackKind.SUCCESS,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data: SnackbarData ->
        val progress = remember(data) { Animatable(if (reduceMotion) 1f else 0f) }
        LaunchedEffect(data, reduceMotion) {
            if (!reduceMotion) {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }

        val (bg, fg, icon) = when (kind) {
            FeedbackKind.SUCCESS -> Triple(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.onPrimary,
                Icons.Filled.CheckCircle
            )
            FeedbackKind.ERROR -> Triple(
                MaterialTheme.colorScheme.errorContainer,
                MaterialTheme.colorScheme.onErrorContainer,
                Icons.Filled.Error
            )
            FeedbackKind.WARNING -> Triple(
                ShokoohTheme.colors.warningContainer,
                ShokoohTheme.colors.onWarningContainer,
                Icons.Filled.Warning
            )
            FeedbackKind.INFO -> Triple(
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.onSecondaryContainer,
                Icons.Filled.Info
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    val p = progress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 24.dp.toPx()
                },
            shape = RoundedCornerShape(14.dp),
            color = bg,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, ShokoohTheme.colors.turquoise.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (kind == FeedbackKind.SUCCESS) ShokoohTheme.colors.turquoise else fg,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ProvideReduceMotion(
    reduceMotion: Boolean = rememberReduceMotion(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion, content = content)
}
