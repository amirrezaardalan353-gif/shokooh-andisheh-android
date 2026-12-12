package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BadgeTone
import com.example.ui.components.LtrContent
import com.example.ui.components.SegmentedTwoTabs
import com.example.ui.components.ShokoohLogoMark
import com.example.ui.components.ShokoohTopBar
import com.example.ui.components.StatusPillBadge
import com.example.ui.motion.LocalReduceMotion
import com.example.ui.motion.ShokoohAnimatedBanner
import com.example.ui.motion.ShokoohAnimatedDialog
import com.example.ui.motion.ShokoohButton
import com.example.ui.motion.ShokoohLoadingDots
import com.example.ui.motion.ShokoohOutlinedButton
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.shokoohPressScale
import com.example.ui.theme.ShokoohTheme

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToAdminLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Brand Stage (Full-bleed Navy Header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .offset(x = (-48).dp, y = (-48).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(160.dp)
                    .offset(x = (-40).dp, y = 64.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(2.dp, ShokoohTheme.colors.turquoise.copy(alpha = 0.3f))
                ) {}
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StaggeredEntrance(index = 0) {
                    ShokoohLogoMark(size = 80.dp, animatePulse = true)
                }

                StaggeredEntrance(index = 1) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LtrContent {
                            Text(
                                text = "SHOKOOH ANDISHEH",
                                style = MaterialTheme.typography.labelMedium,
                                letterSpacing = 1.2.sp,
                                color = ShokoohTheme.colors.turquoise
                            )
                        }
                        Text(
                            text = "آموزشگاه زبان شکوه اندیشه",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Value Proposition & Features
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            StaggeredEntrance(index = 2) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "همراه هوشمند یادگیری زبان",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "برنامه کلاسی، تکالیف، آزمون‌ها و منابع دیجیتال خود را در یک محیط اختصاصی و امن دنبال کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            StaggeredEntrance(index = 3) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ShokoohTheme.colors.surfaceCard,
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        WelcomeHighlightRow(
                            icon = Icons.Filled.VerifiedUser,
                            iconBg = ShokoohTheme.colors.turquoiseSoft,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            title = "دسترسی اختصاصی با تأیید مدیر",
                            subtitle = "امنیت کامل حساب‌های دانش‌آموزی"
                        )
                        HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                        WelcomeHighlightRow(
                            icon = Icons.Filled.CalendarMonth,
                            iconBg = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            title = "مدیریت یکپارچه کلاس‌ها و تکالیف",
                            subtitle = "برنامه هفتگی، آزمون‌ها و کتابخانه دیجیتال"
                        )
                    }
                }
            }
        }

        // Primary & Secondary Actions
        StaggeredEntrance(
            index = 4,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShokoohButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("welcome_login_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "ورود به حساب", style = MaterialTheme.typography.labelLarge)
                }

                ShokoohOutlinedButton(
                    onClick = onNavigateToAdminLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("welcome_admin_login_button"),
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "ورود مدیر", style = MaterialTheme.typography.labelLarge)
                }

                ShokoohOutlinedButton(
                    onClick = onNavigateToRegister,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("welcome_register_button"),
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "ثبت‌نام دانش‌آموز", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun WelcomeHighlightRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = iconBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LoginScreen(
    initialMobile: String = "",
    errorMessage: String?,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onLoginSubmit: (mobile: String, password: String) -> Unit,
    onClearError: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var mobile by rememberSaveable(initialMobile) { mutableStateOf(initialMobile) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .imePadding()
    ) {
        ShokoohTopBar(
            title = "آموزشگاه شکوه اندیشه",
            onBackClick = onBackClick,
            backTestTag = "login_back_button"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .animateContentSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                StaggeredEntrance(index = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ورود به حساب کاربری",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "برای ورود، شماره موبایل و رمز عبور تأییدشده خود را وارد کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Animated Error Banner
                ShokoohAnimatedBanner(visible = !errorMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_error_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "خطا در ورود به حساب",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Form
                StaggeredEntrance(index = 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "شماره موبایل",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LtrContent {
                                OutlinedTextField(
                                    value = mobile,
                                    onValueChange = {
                                        mobile = it
                                        if (errorMessage != null) onClearError()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_mobile_input"),
                                    placeholder = { Text("0912 345 6789") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Smartphone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "رمز عبور",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val toggleInteraction = remember { MutableInteractionSource() }
                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    if (errorMessage != null) onClearError()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input"),
                                placeholder = { Text("رمز عبور خود را وارد کنید") },
                                singleLine = true,
                                isError = errorMessage != null,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        interactionSource = toggleInteraction,
                                        modifier = Modifier
                                            .shokoohPressScale(toggleInteraction, pressedScale = 0.88f)
                                            .testTag("toggle_password_visibility")
                                    ) {
                                        AnimatedContent(
                                            targetState = passwordVisible,
                                            transitionSpec = {
                                                if (reduceMotion) {
                                                    EnterTransition.None togetherWith ExitTransition.None
                                                } else {
                                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.8f))
                                                        .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
                                                }
                                            },
                                            label = "password_eye_anim"
                                        ) { visible ->
                                            Icon(
                                                imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "نمایش یا مخفی کردن رمز عبور",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                    unfocusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                                )
                            )
                        }

                        ShokoohButton(
                            onClick = { onLoginSubmit(mobile, password) },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_submit_button")
                        ) {
                            AnimatedContent(
                                targetState = isLoading,
                                transitionSpec = {
                                    if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None
                                    else fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                                },
                                label = "login_btn_state"
                            ) { loading ->
                                if (loading) {
                                    ShokoohLoadingDots(color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text(text = "ورود", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Footer Link to Register
            StaggeredEntrance(index = 2) {
                val regInteraction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = ShokoohTheme.colors.outlineVariant.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "هنوز در اپلیکیشن شکوه اندیشه ثبت‌نام نکرده‌اید؟",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        interactionSource = regInteraction,
                        modifier = Modifier
                            .shokoohPressScale(regInteraction, pressedScale = 0.95f)
                            .testTag("login_to_register_button")
                    ) {
                        Text(
                            text = "ثبت‌نام دانش‌آموز جدید",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    errorMessage: String?,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onRegisterSubmit: (firstName: String, lastName: String, mobile: String, password: String, confirmPassword: String) -> Unit,
    onClearError: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .imePadding()
    ) {
        ShokoohTopBar(
            title = "ایجاد حساب دانش‌آموز",
            onBackClick = onBackClick,
            backTestTag = "register_back_button"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .animateContentSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StaggeredEntrance(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ثبت‌نام دانش‌آموز",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "مشخصات خود را وارد کنید. پس از ارسال درخواست، حساب شما توسط مدیر آموزشگاه بررسی و فعال می‌شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ShokoohAnimatedBanner(visible = !errorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            StaggeredEntrance(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "نام", style = MaterialTheme.typography.labelMedium)
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it; onClearError() },
                                placeholder = { Text("مثال: علی") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_first_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                    unfocusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                                )
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "نام خانوادگی", style = MaterialTheme.typography.labelMedium)
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it; onClearError() },
                                placeholder = { Text("مثال: رضایی") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_last_name_input"),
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

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "شماره موبایل", style = MaterialTheme.typography.labelMedium)
                        LtrContent {
                            OutlinedTextField(
                                value = mobile,
                                onValueChange = { mobile = it; onClearError() },
                                placeholder = { Text("0912 345 6789") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Smartphone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_mobile_input"),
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

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "رمز عبور", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; onClearError() },
                            placeholder = { Text("حداقل ۶ کاراکتر") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_password_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                unfocusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                            )
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "تکرار رمز عبور", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; onClearError() },
                            placeholder = { Text("رمز عبور را دوباره وارد کنید") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.LockReset,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_confirm_password_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                unfocusedContainerColor = ShokoohTheme.colors.surfaceCard,
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = ShokoohTheme.colors.outlineVariant
                            )
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ShokoohTheme.colors.turquoiseSoft.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ShokoohTheme.colors.turquoise.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "تا زمان تأیید مدیر آموزشگاه، دسترسی به بخش‌های داخلی بسته خواهد بود.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    ShokoohButton(
                        onClick = { onRegisterSubmit(firstName, lastName, mobile, password, confirmPassword) },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("register_submit_button")
                    ) {
                        AnimatedContent(
                            targetState = isLoading,
                            transitionSpec = {
                                if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None
                                else fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                            },
                            label = "reg_btn_state"
                        ) { loading ->
                            if (loading) {
                                ShokoohLoadingDots(color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Text(text = "ارسال درخواست ثبت‌نام", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            StaggeredEntrance(index = 2) {
                val loginLinkInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "قبلاً ثبت‌نام کرده‌اید؟",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        interactionSource = loginLinkInteraction,
                        modifier = Modifier.shokoohPressScale(loginLinkInteraction, pressedScale = 0.95f)
                    ) {
                        Text(
                            text = "ورود به حساب",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingApprovalScreen(
    pendingMobile: String = "",
    statusMessage: String? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onCheckStatus: (mobile: String, password: String) -> Unit = { _, _ -> },
    onClearError: () -> Unit = {},
    onBackToLogin: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var showVerifyDialog by rememberSaveable { mutableStateOf(false) }
    var checkMobile by rememberSaveable(pendingMobile) { mutableStateOf(pendingMobile) }
    var checkPassword by remember { mutableStateOf("") }
    var wasChecking by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading) {
        if (isLoading && showVerifyDialog) {
            wasChecking = true
        } else if (!isLoading && wasChecking) {
            wasChecking = false
            if (errorMessage.isNullOrBlank()) {
                showVerifyDialog = false
            }
        }
    }

    val hourglassPulse = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "pending_pulse")
        val alpha by transition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pending_alpha"
        )
        alpha
    } else 1f

    if (showVerifyDialog) {
        ShokoohAnimatedDialog(
            onDismissRequest = {
                if (!isLoading) {
                    checkPassword = ""
                    onClearError()
                    showVerifyDialog = false
                }
            }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                color = ShokoohTheme.colors.surfaceCard,
                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "استعلام وضعیت حساب",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "برای امنیت حساب، رمز عبور خود را وارد کنید تا وضعیت تأیید از سرور بررسی شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ShokoohAnimatedBanner(visible = !errorMessage.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    LtrContent {
                        OutlinedTextField(
                            value = checkMobile,
                            onValueChange = { checkMobile = it; onClearError() },
                            label = { Text("شماره موبایل") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = checkPassword,
                        onValueChange = { checkPassword = it; onClearError() },
                        label = { Text("رمز عبور") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShokoohOutlinedButton(
                            onClick = {
                                checkPassword = ""
                                onClearError()
                                showVerifyDialog = false
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("انصراف", style = MaterialTheme.typography.labelMedium)
                        }
                        ShokoohButton(
                            onClick = {
                                val pwd = checkPassword
                                checkPassword = ""
                                onCheckStatus(checkMobile, pwd)
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pending_verify_submit_button")
                        ) {
                            if (isLoading) {
                                ShokoohLoadingDots(color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Text("بررسی", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            StaggeredEntrance(index = 0) {
                StatusPillBadge(
                    text = "در انتظار بررسی آموزشگاه",
                    tone = BadgeTone.WARNING,
                    leadingIcon = Icons.Filled.Schedule
                )
            }

            StaggeredEntrance(index = 1) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 280.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = ShokoohTheme.colors.surfaceCard,
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                    shadowElevation = 6.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pending_approval_1797007516585),
                        contentDescription = "تصویرسازی بررسی درخواست ثبت‌نام در آموزشگاه شکوه اندیشه",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            }

            StaggeredEntrance(index = 2) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "درخواست شما ثبت شده است",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = statusMessage?.takeIf { it.isNotBlank() }
                            ?: "حساب کاربری شما پس از بررسی مشخصات و تأیید مدیر آموزشگاه شکوه اندیشه فعال خواهد شد و امکان ورود به محیط دانش‌آموز فراهم می‌شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            ShokoohAnimatedBanner(visible = !errorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        StaggeredEntrance(
            index = 3,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                shape = RoundedCornerShape(16.dp),
                color = ShokoohTheme.colors.surfaceCard,
                border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VerificationStepRow(
                        icon = Icons.Filled.Check,
                        circleBg = ShokoohTheme.colors.successContainer,
                        circleFg = ShokoohTheme.colors.onSuccessContainer,
                        title = "۱. ثبت درخواست ثبت‌نام",
                        subtitle = "اطلاعات شما با موفقیت ارسال شد",
                        titleColor = MaterialTheme.colorScheme.onSurface
                    )
                    VerificationStepRow(
                        icon = Icons.Filled.HourglassTop,
                        circleBg = ShokoohTheme.colors.turquoiseSoft,
                        circleFg = MaterialTheme.colorScheme.tertiary,
                        title = "۲. بررسی و تأیید مدیر آموزشگاه",
                        subtitle = "در حال تطبیق با لیست زبان‌آموزان",
                        titleColor = MaterialTheme.colorScheme.primary,
                        iconAlpha = hourglassPulse
                    )
                    VerificationStepRow(
                        icon = Icons.Filled.LockOpen,
                        circleBg = MaterialTheme.colorScheme.surfaceContainer,
                        circleFg = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "۳. فعال‌سازی حساب و ورود",
                        subtitle = "دسترسی به کلاس‌ها، برنامه و تکالیف",
                        titleColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        StaggeredEntrance(
            index = 4,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShokoohButton(
                    onClick = {
                        onClearError()
                        showVerifyDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pending_check_status_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "بررسی وضعیت تأیید", style = MaterialTheme.typography.labelLarge)
                }

                ShokoohOutlinedButton(
                    onClick = onBackToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pending_back_to_login_button"),
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "بازگشت به ورود", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun VerificationStepRow(
    icon: ImageVector,
    circleBg: Color,
    circleFg: Color,
    title: String,
    subtitle: String,
    titleColor: Color,
    iconAlpha: Float = 1f
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(34.dp)
                .graphicsLayer { alpha = iconAlpha },
            shape = CircleShape,
            color = circleBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = circleFg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = titleColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AccountStatusScreen(
    initialMode: String,
    onBackToLogin: () -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    var selectedTab by rememberSaveable { mutableIntStateOf(if (initialMode == "inactive") 1 else 0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SegmentedTwoTabs(
                firstLabel = "درخواست ردشده",
                secondLabel = "حساب غیرفعال",
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                firstTestTag = "status_tab_rejected",
                secondTestTag = "status_tab_inactive"
            )

            AnimatedContent(
                targetState = selectedTab == 0,
                transitionSpec = {
                    if (reduceMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val toRejected = targetState
                        (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { if (toRejected) it / 6 else -it / 6 })
                            .togetherWith(
                                fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { if (toRejected) -it / 6 else it / 6 }
                            )
                    }
                },
                label = "account_status_content"
            ) { isRejected ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(84.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(4.dp, ShokoohTheme.colors.surfaceCard),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isRejected) Icons.Filled.GppBad else Icons.Filled.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    StatusPillBadge(
                        text = if (isRejected) "درخواست ثبت‌نام رد شد" else "حساب کاربری غیرفعال است",
                        tone = BadgeTone.ERROR,
                        leadingIcon = Icons.Filled.Cancel
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isRejected) "امکان فعال‌سازی حساب وجود ندارد" else "دسترسی این حساب موقتاً مسدود شده است",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isRejected) {
                                "اطلاعات ثبت‌نامی شما با پرونده زبان‌آموزان آموزشگاه شکوه اندیشه مطابقت نداشت. برای بررسی مجدد و اصلاح مشخصات با واحد آموزش تماس بگیرید."
                            } else {
                                "حساب دانش‌آموزی شما توسط مدیریت آموزشگاه غیرفعال شده است. برای فعال‌سازی مجدد یا پیگیری وضعیت ترم با پذیرش تماس بگیرید."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Contact Institute Card
            StaggeredEntrance(index = 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = ShokoohTheme.colors.surfaceCard,
                    border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = ShokoohTheme.colors.turquoiseSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.SupportAgent,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "راه ارتباط با آموزشگاه",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "پاسخگویی شنبه تا پنج‌شنبه • ۹ تا ۲۰",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ShokoohTheme.colors.surfaceSubtle
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "تلفن واحد آموزش",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                LtrContent {
                                    Text(
                                        text = "021-88776655",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        ShokoohButton(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:02188776655"))
                                runCatching { context.startActivity(dialIntent) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("contact_institute_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "تماس با آموزشگاه", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ShokoohOutlinedButton(
            onClick = onBackToLogin,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .height(50.dp)
                .testTag("account_status_back_button"),
            border = BorderStroke(1.dp, ShokoohTheme.colors.outlineVariant)
        ) {
            Text(text = "بازگشت به صفحه ورود", style = MaterialTheme.typography.labelLarge)
        }
    }
}
