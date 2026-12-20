package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Cinema Darkroom loading screen shown strictly while core engines warm up:
 * 3D LUTs & film presets, Room projects library, and the Darkroom bitmap engine.
 * Features an animated 8-blade aperture iris, film grain, light sweep, and
 * one-tap quick-action shortcuts when ready.
 */
@Composable
fun IntroLoadingScreen(
    isWorkspaceReady: Boolean,
    areLutsLoaded: Boolean = isWorkspaceReady,
    areProjectsLoaded: Boolean = isWorkspaceReady,
    isSampleEngineReady: Boolean = isWorkspaceReady,
    lang: AppLanguage = AppLanguage.SYSTEM,
    revealHoldMs: Long = 340L,
    autoDismiss: Boolean = true,
    onFinished: () -> Unit,
    onOpenCamera: (() -> Unit)? = null,
    onOpenEditor: (() -> Unit)? = null,
    onOpenCollage: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    val latestAllReady by rememberUpdatedState(
        isWorkspaceReady || (areLutsLoaded && areProjectsLoaded && isSampleEngineReady)
    )

    var entranceTriggered by rememberSaveable { mutableStateOf(false) }
    var hasDismissed by remember { mutableStateOf(false) }

    val dispatchOnce: (() -> Unit) -> Unit = { action ->
        if (!hasDismissed) {
            hasDismissed = true
            action()
        }
    }

    val allMilestonesReady = areLutsLoaded && areProjectsLoaded && isSampleEngineReady
    val targetProgress = when {
        allMilestonesReady || isWorkspaceReady -> 1.0f
        else -> {
            var score = 0.10f
            if (areLutsLoaded) score += 0.30f
            if (areProjectsLoaded) score += 0.30f
            if (isSampleEngineReady) score += 0.30f
            score.coerceAtMost(0.96f)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "intro_loading_progress"
    )
    val apertureOpen by animateFloatAsState(
        targetValue = if (allMilestonesReady || isWorkspaceReady) 1f else (targetProgress * 0.72f),
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 240f),
        label = "intro_aperture_open"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (entranceTriggered) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "intro_emblem_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (entranceTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "intro_content_alpha"
    )

    LaunchedEffect(Unit) {
        entranceTriggered = true
    }

    // Engine-driven dismissal: exits right after real milestones complete + short iris-open reveal.
    // Includes a generous fail-safe ceiling so startup can never stall indefinitely.
    LaunchedEffect(autoDismiss, revealHoldMs) {
        if (!autoDismiss) return@LaunchedEffect
        var waitedMs = 0L
        val maxWaitMs = 4500L
        while (!latestAllReady && waitedMs < maxWaitMs) {
            delay(50L)
            waitedMs += 50L
        }
        delay(revealHoldMs.coerceAtLeast(0L))
        if (!hasDismissed) {
            hasDismissed = true
            latestOnFinished()
        }
    }

    val statusText = when {
        allMilestonesReady || isWorkspaceReady -> AppStrings.introWorkspaceReady(lang)
        !areLutsLoaded -> AppStrings.introLoadingPresets(lang)
        !areProjectsLoaded -> AppStrings.introLoadingRoom(lang)
        else -> AppStrings.introWarmingEngine(lang)
    }

    val showQuickActions = (allMilestonesReady || isWorkspaceReady) &&
        (onOpenCamera != null || onOpenEditor != null || onOpenCollage != null)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
            .testTag("intro_loading_screen")
    ) {
        // Full-bleed darkroom atmosphere extending edge-to-edge under system bars
        FilmGrainAndSweepOverlay(
            isReady = allMilestonesReady || isWorkspaceReady,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            val adaptiveEmblemSize = (maxHeight * 0.42f).coerceIn(96.dp, 136.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .graphicsLayer { alpha = contentAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IntroReleaseBadge(lang = lang)
                    IntroSkipAction(lang = lang, onSkip = { dispatchOnce(onFinished) })
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 820.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ApertureIrisEmblem(
                                emblemSize = adaptiveEmblemSize,
                                openRatio = apertureOpen,
                                isReady = allMilestonesReady || isWorkspaceReady,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = emblemScale
                                    scaleY = emblemScale
                                }
                            )
                            ApertureTelemetryPill(
                                isReady = allMilestonesReady || isWorkspaceReady,
                                lang = lang
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IntroBrandHeader(lang = lang, centered = false, showBadge = false)
                            IntroWarmupPanel(
                                progress = animatedProgress,
                                statusText = statusText,
                                areLutsLoaded = areLutsLoaded || isWorkspaceReady,
                                areProjectsLoaded = areProjectsLoaded || isWorkspaceReady,
                                isSampleEngineReady = isSampleEngineReady || isWorkspaceReady,
                                lang = lang,
                                compact = true,
                                onSkip = null
                            )
                            IntroQuickActionRow(
                                visible = showQuickActions,
                                lang = lang,
                                onOpenCamera = onOpenCamera?.let { cb -> { dispatchOnce(cb) } },
                                onOpenEditor = onOpenEditor?.let { cb -> { dispatchOnce(cb) } },
                                onOpenCollage = onOpenCollage?.let { cb -> { dispatchOnce(cb) } }
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp)
                    .graphicsLayer { alpha = contentAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IntroReleaseBadge(lang = lang)
                    IntroSkipAction(lang = lang, onSkip = { dispatchOnce(onFinished) })
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ApertureIrisEmblem(
                        emblemSize = 164.dp,
                        openRatio = apertureOpen,
                        isReady = allMilestonesReady || isWorkspaceReady,
                        modifier = Modifier.graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                    )
                    ApertureTelemetryPill(
                        isReady = allMilestonesReady || isWorkspaceReady,
                        lang = lang
                    )
                    IntroBrandHeader(lang = lang, centered = true)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IntroWarmupPanel(
                        progress = animatedProgress,
                        statusText = statusText,
                        areLutsLoaded = areLutsLoaded || isWorkspaceReady,
                        areProjectsLoaded = areProjectsLoaded || isWorkspaceReady,
                        isSampleEngineReady = isSampleEngineReady || isWorkspaceReady,
                        lang = lang,
                        compact = false,
                        onSkip = null
                    )
                    IntroQuickActionRow(
                        visible = showQuickActions,
                        lang = lang,
                        onOpenCamera = onOpenCamera?.let { cb -> { dispatchOnce(cb) } },
                        onOpenEditor = onOpenEditor?.let { cb -> { dispatchOnce(cb) } },
                        onOpenCollage = onOpenCollage?.let { cb -> { dispatchOnce(cb) } }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun IntroReleaseBadge(lang: AppLanguage) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(StudioSurface.copy(alpha = 0.88f))
            .border(1.dp, AccentCyan.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("intro_beta3_badge"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = AccentCyan,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = AppStrings.introReleaseBadge(lang = lang),
            color = AccentCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun ApertureTelemetryPill(
    isReady: Boolean,
    lang: AppLanguage
) {
    val accent = if (isReady) SuccessGreen else AccentAmber
    Text(
        text = AppStrings.introApertureState(isReady = isReady, lang = lang),
        color = accent,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(StudioSurface.copy(alpha = 0.84f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("intro_aperture_fstop")
    )
}

@Composable
private fun IntroSkipAction(
    lang: AppLanguage,
    onSkip: () -> Unit
) {
    val skipInteraction = remember { MutableInteractionSource() }
    TextButton(
        onClick = onSkip,
        interactionSource = skipInteraction,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .pressBounce(skipInteraction, pressedScale = 0.94f)
            .testTag("intro_skip_button")
    ) {
        Text(
            text = AppStrings.introSkipButton(lang),
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = AppStrings.introSkipButton(lang),
            tint = TextSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun IntroBrandHeader(
    lang: AppLanguage,
    centered: Boolean,
    showBadge: Boolean = !centered
) {
    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(if (centered) 5.dp else 3.dp)
    ) {
        if (showBadge) {
            IntroReleaseBadge(lang = lang)
            Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
            text = "CAMMA",
            color = TextPrimary,
            fontSize = if (centered) 34.sp else 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 5.5.sp,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.testTag("intro_brand_title")
        )
        Text(
            text = AppStrings.introBrandSubtitle(lang),
            color = TextSecondary,
            fontSize = if (centered) 13.sp else 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "v${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
            color = AccentAmber.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun IntroWarmupPanel(
    progress: Float,
    statusText: String,
    areLutsLoaded: Boolean,
    areProjectsLoaded: Boolean,
    isSampleEngineReady: Boolean,
    lang: AppLanguage,
    compact: Boolean = false,
    onSkip: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val percent = (clamped * 100f).roundToInt().coerceIn(0, 100)
    val allReady = areLutsLoaded && areProjectsLoaded && isSampleEngineReady

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(StudioCard.copy(alpha = 0.88f))
            .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = if (compact) 10.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = statusText,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier.weight(1f),
                label = "intro_status_anim"
            ) { label ->
                Text(
                    text = label,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("intro_status_text")
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "$percent%",
                color = if (allReady) SuccessGreen else AccentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(StudioSurface)
                .testTag("intro_progress_bar")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.05f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (allReady) listOf(AccentCyan, SuccessGreen)
                            else listOf(AccentCyan, AccentPurple)
                        )
                    )
            )
        }

        // Three real engine warmup milestone rows
        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
            WarmupMilestoneRow(
                label = AppStrings.introMilestoneLuts(lang),
                isDone = areLutsLoaded,
                tag = "intro_milestone_luts"
            )
            WarmupMilestoneRow(
                label = AppStrings.introMilestoneRoom(lang),
                isDone = areProjectsLoaded,
                tag = "intro_milestone_room"
            )
            WarmupMilestoneRow(
                label = AppStrings.introMilestoneEngine(lang),
                isDone = isSampleEngineReady,
                tag = "intro_milestone_engine"
            )
        }

        if (onSkip != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IntroSkipAction(lang = lang, onSkip = onSkip)
            }
        }
    }
}

@Composable
private fun WarmupMilestoneRow(
    label: String,
    isDone: Boolean,
    tag: String
) {
    val pulseInfinite = rememberInfiniteTransition(label = "milestone_pulse")
    val dotAlpha by pulseInfinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "milestone_dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isDone) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = label,
                tint = SuccessGreen,
                modifier = Modifier.size(14.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AccentCyan.copy(alpha = dotAlpha))
                )
            }
        }
        Text(
            text = label,
            color = if (isDone) TextPrimary else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isDone) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun IntroQuickActionRow(
    visible: Boolean,
    lang: AppLanguage,
    onOpenCamera: (() -> Unit)?,
    onOpenEditor: (() -> Unit)?,
    onOpenCollage: (() -> Unit)?
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(animationSpec = spring(dampingRatio = 0.78f)) { it / 3 },
        exit = fadeOut(tween(140))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("intro_quick_actions"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onOpenCamera != null) {
                QuickActionChip(
                    icon = Icons.Default.PhotoCamera,
                    label = AppStrings.introQuickCamera(lang),
                    accent = AccentCyan,
                    tag = "intro_quick_camera",
                    onClick = onOpenCamera,
                    modifier = Modifier.weight(1f)
                )
            }
            if (onOpenEditor != null) {
                QuickActionChip(
                    icon = Icons.Default.Tune,
                    label = AppStrings.introQuickEditor(lang),
                    accent = AccentAmber,
                    tag = "intro_quick_editor",
                    onClick = onOpenEditor,
                    modifier = Modifier.weight(1f)
                )
            }
            if (onOpenCollage != null) {
                QuickActionChip(
                    icon = Icons.Default.GridView,
                    label = AppStrings.introQuickCollage(lang),
                    accent = AccentPurple,
                    tag = "intro_quick_collage",
                    onClick = onOpenCollage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        color = StudioSurface.copy(alpha = 0.90f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .pressBounce(interaction, pressedScale = 0.95f)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
