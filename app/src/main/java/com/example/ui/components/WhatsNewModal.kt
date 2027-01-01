package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropOriginal
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LensBlur
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.processing.AppUpdateChecker
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSheetSurface
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewModal(
    lang: AppLanguage = AppLanguage.SYSTEM,
    upgradedFromVersion: String? = null,
    onCheckUpdates: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val versionName = BuildConfig.VERSION_NAME
    val versionCode = BuildConfig.VERSION_CODE
    val isKhmer = AppStrings.isKhmer(lang)
    var showPreviousVersions by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSheetSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
                .testTag("whats_new_modal")
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.20f))
            )
            // Header: Title & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(StudioSurfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = AppStrings.whatsNew(lang),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AccentCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "v$versionName (Build $versionCode)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.latestRelease(lang),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                val closeWhatsNewInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = onDismiss,
                    interactionSource = closeWhatsNewInteraction,
                    modifier = Modifier
                        .pressBounce(closeWhatsNewInteraction, pressedScale = 0.90f)
                        .testTag("close_whats_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visible = !upgradedFromVersion.isNullOrBlank(),
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
            ) {
                upgradedFromVersion?.takeIf { it.isNotBlank() }?.let { prevVer ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1B4332).copy(alpha = 0.65f))
                                .border(1.dp, Color(0xFF52B788).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("upgraded_from_banner"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = Color(0xFF74C69D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.updatedFromLabel(prevVer, versionName, lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD8F3DC)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            // Section 1: CURRENT VERSION HIGHLIGHT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AccentCyan.copy(alpha = 0.10f))
                    .border(1.dp, AccentCyan.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isKhmer) {
                        when {
                            versionName.equals("1.0.0", ignoreCase = true) || !versionName.contains("-") ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែផ្លូវការ"
                            versionName.contains("rc.4", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែត្រៀមចេញផ្សាយ RC4"
                            versionName.contains("rc.3", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែត្រៀមចេញផ្សាយ RC3"
                            versionName.contains("rc.2", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែត្រៀមចេញផ្សាយ RC2"
                            versionName.contains("rc.", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែត្រៀមចេញផ្សាយ RC1"
                            versionName.contains("beta.5", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែ Beta 5 ផ្លូវការ"
                            versionName.contains("beta.4", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែ Beta 4 ផ្លូវការ"
                            versionName.contains("beta.3", ignoreCase = true) ->
                                "កំណែថ្មី v$versionName (Build $versionCode) — កំណែសាកល្បង Beta 3"
                            else -> "កំណែថ្មី v$versionName (Build $versionCode) — Major Updates 3.0 Preview"
                        }
                    } else {
                        when {
                            versionName.equals("1.0.0", ignoreCase = true) || !versionName.contains("-") ->
                                "What's New in v$versionName — Stable Release"
                            versionName.contains("rc.4", ignoreCase = true) ->
                                "What's New in v$versionName — Release Candidate 4"
                            versionName.contains("rc.3", ignoreCase = true) ->
                                "What's New in v$versionName — Release Candidate 3"
                            versionName.contains("rc.2", ignoreCase = true) ->
                                "What's New in v$versionName — Release Candidate 2"
                            versionName.contains("rc.", ignoreCase = true) ->
                                "What's New in v$versionName — Release Candidate 1"
                            versionName.contains("beta.5", ignoreCase = true) ->
                                "What's New in v$versionName — Beta 5 Release"
                            versionName.contains("beta.4", ignoreCase = true) ->
                                "What's New in v$versionName — Beta 4 Release"
                            versionName.contains("beta.3", ignoreCase = true) ->
                                "What's New in v$versionName — Beta 3 Preview"
                            else -> "What's New in v$versionName — Studio UI 3.0 Preview"
                        }
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WhatsNewItem(
                    icon = Icons.Default.Palette,
                    iconTint = AccentAmber,
                    title = if (isKhmer) "តម្រងហ្វីលហត្ថលេខាថ្មី 6 ប្រភេទ" else "6 New Signature Film Looks",
                    description = if (isKhmer)
                        "បន្ថែម Amber Dusk 160, Silver Gelatin 100, Harbor Cyan 400, Matinee Fade 200, Botanical Mist 80 និង Porcelain Bloom 50 នៅលើ Camera, Editor, Batch និង Collage។"
                    else
                        "Introducing Amber Dusk 160, Silver Gelatin 100, Harbor Cyan 400, Matinee Fade 200, Botanical Mist 80, and Porcelain Bloom 50 across Camera, Editor, Batch Export, and Collage."
                )

                WhatsNewItem(
                    icon = Icons.Default.CropOriginal,
                    iconTint = AccentPurple,
                    title = if (isKhmer) "ស៊ុមរូប Editorial ថ្មី 4 ប្រភេទ" else "4 Editorial Studio Borders",
                    description = if (isKhmer)
                        "ស៊ុម Editorial Matte, 35mm Filmstrip, Warm Sepia និង Midnight Brass គាំទ្រស្លាក Shot-On 2 បន្ទាត់ស្វ័យប្រវត្តិ និងពណ៌អក្សរឆ្លាតវៃ។"
                    else
                        "New Editorial Matte, 35mm Filmstrip, Warm Sepia, and Midnight Brass frames with automatic light/dark polarity for adaptive 2-line Shot-On stamps."
                )

                WhatsNewItem(
                    icon = Icons.Default.GridView,
                    iconTint = AccentCyan,
                    title = if (isKhmer) "ស្ទូឌីយោផ្គុំរូប Collage & ក្រឡា (2–6 រូប)" else "Collage & Grid Studio (2–6 Photos)",
                    description = if (isKhmer)
                        "ផ្គុំរូប 2–6 សន្លឹកជាមួយ 7 គំរូក្រឡា, កែគម្លាត/គែម/កោងជ្រុង, Fit/Fill, ចុចដើម្បីប្តូរទីតាំង, តម្រងរួម និង Photo Picker គ្មានការសុំសិទ្ធិ។"
                    else
                        "Compose 2–6 photos in 7 studio layouts with spacing, margin, corner radius, Fit/Fill, tap-to-swap tiles, unified film looks, and zero-permission Photo Picker."
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val upcomingMilestones = remember(versionCode, versionName) {
                BetaReleaseSchedule.upcomingMilestones(
                    currentVersionCode = versionCode.toLong(),
                    currentVersionName = versionName,
                    compareSemVer = AppUpdateChecker::compareSemanticVersions
                )
            }
            if (!versionName.contains("-") ||
                versionName.contains("rc.", ignoreCase = true) ||
                versionName.contains("beta.5", ignoreCase = true) ||
                versionName.contains("beta.4", ignoreCase = true)
            ) {
                ActiveBetaReleaseCard(
                    lang = lang,
                    onClick = onCheckUpdates
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (upcomingMilestones.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcomingMilestones.forEach { milestone ->
                        BetaMilestoneCard(
                            milestone = milestone,
                            lang = lang,
                            onClick = onCheckUpdates
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Expandable: PREVIOUS UPDATES
            val chevronRotation by animateFloatAsState(
                targetValue = if (showPreviousVersions) 180f else 0f,
                animationSpec = tween(220),
                label = "previous_updates_chevron"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                    .bounceClickable(pressedScale = 0.98f) { showPreviousVersions = !showPreviousVersions }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.previousUpdates(lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }

            AnimatedVisibility(
                visible = showPreviousVersions,
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WhatsNewItem(
                            icon = Icons.Default.Speed,
                            iconTint = AccentCyan,
                            title = "v3.0.0-rc.4: CameraX Polish, Dual Compare & EXIF Streaming",
                            description = "CameraX ResolutionSelector & Quick Review polish, dual Tap/Hold Original compare, bounded 5-step Undo/Redo memory, streaming JPEG EXIF scrubbing, App Lock intent guards, and 48dp touch targets."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.FaceRetouchingNatural,
                            iconTint = AccentPurple,
                            title = "v3.0.0-rc.3: Camera Beauty Mode & Upgraded Night Mode",
                            description = "Beauty Mode (Off/Subtle/Pro + 0–100% glow/blemish slider), dedicated Night Mode toggle, low-light YCbCr chroma denoising, shadow color-cast neutralization, highlight protection, and steady-hold HUD."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Security,
                            iconTint = AccentCyan,
                            title = "v3.0.0-rc.2: 2-Line Frame Stamps, UI/UX Polish & Security Hardening",
                            description = "Auto-scaling 2-line Shot-On stamps in Classic/Obsidian frames, Biometric & Studio PIN App Lock, JPEG EXIF/GPS privacy scrubbing, hardened backups, and strict HTTPS update validation."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.CenterFocusStrong,
                            iconTint = AccentCyan,
                            title = "v3.0.0-rc.1: Dual-Region AF-C/AF-S Autofocus & Play Compliance",
                            description = "Camera2Interop 0.12f AF + 0.22f AE/AWB metering zones, AE Spot fallback, haptic focus lock, removed REQUEST_INSTALL_PACKAGES for Play compliance, and 5-point Release Readiness audit."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Verified,
                            iconTint = AccentCyan,
                            title = "v3.0.0-beta.5: Redesigned About Hub, Legal Notices & Clean Looks",
                            description = "Searchable Open-Source Licenses sheet (Apache 2.0, MIT, EPL 1.0, SIL OFL 1.1), plain-language biometric & camera consent disclosures, proprietary All Rights Reserved protection, and trademark-clean presets."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.LensBlur,
                            iconTint = AccentPink,
                            title = "v3.0.0-beta.4: Fast Capture, Film Looks & Optical Halation",
                            description = "Hardware viewfinder without live filter lag, instant shutter unlock, multi-core strip polish, Tungsten 800T / Vivid Chrome 50 / Archival 400 / Golden 200 presets, 3D LUTs, and 35mm Halation & Anamorphic Streak."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.AutoAwesome,
                            iconTint = AccentCyan,
                            title = "v3.0.0-beta.3: Camma Intro, Landscape Cockpit & Darkroom 3.0",
                            description = "Camma rebrand, animated orbital lens Intro loading screen, 3-zone landscape Camera Studio, Android 17 adaptive multi-window support, Room Projects library, Batch watermark export, and offline Smart Enhance."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Speed,
                            iconTint = AccentCyan,
                            title = "v2.12.4: Speed, Memory & Android 10–16 Polish",
                            description = "1080p interactive proxy scrubbing with instant full-res save promotion, zero-JNI HSV & 1024-LUT pipelines, subsampled import, Android 10+ Scoped Storage fixes, cutouts & predictive back while preserving Android 7+ support."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Palette,
                            iconTint = AccentCyan,
                            title = "v2.12.3: Pro Color Grade & Grading Fixes",
                            description = "Fixed mid-drag wheel gesture drops, added double-tap-to-center, ghost harmony dots, live Hue°/Sat% badges, partition-of-unity tonal weights, global Mix slider, and 1-tap Grade looks."
                        )

                        WhatsNewItem(
                            icon = Icons.AutoMirrored.Filled.ShowChart,
                            iconTint = AccentCyan,
                            title = "v2.12.2: Pro Tone Curves & Live Histogram",
                            description = "Fritsch-Carlson monotonic cubic spline engine, 64-bin per-channel histogram backdrop, ghost channel overlays, 1-tap Curve Presets, live In → Out coordinates, and Reset All Channels."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Speed,
                            iconTint = AccentCyan,
                            title = "v2.12.1: Stability & 60fps Smoothness",
                            description = "Frame-paced 60fps slider coalescing, neutral fast-path rendering, memoized ImageBitmaps across Canvas/Home/Camera, Magic Enhance race fix, and Reset All Edits geometry tracking."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.PhotoCamera,
                            iconTint = AccentCyan,
                            title = "v2.12.0: Pro Camera Studio & Live Filters",
                            description = "Tap-to-focus AF/AE reticle, pinch & preset zoom pills, live EV exposure slider, aspect framing (Full/4:3/16:9/1:1), 3s/10s timer, 3x3/Golden/Level grids, rear Torch & selfie screen flash, live filter categories & Shot-On stamp."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Verified,
                            iconTint = AccentPurple,
                            title = "v2.11.0: Studio Stamps, Upgraded Crop & Custom Tab Order",
                            description = "5 vector Studio Stamps with Quick Looks, 7-point placement & tilt, -45°..+45° Straighten Crop Studio, reorderable editor tabs, and direct in-app APK install."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.AutoFixHigh,
                            iconTint = AccentPink,
                            title = "v2.10.1: Retouch Upgrade & Refined Studio UI/UX",
                            description = "Brush edge hardness, Nudge/Slim/Plump sculpt modes, per-tool memory, frosted banners, tonal gradient swatches, and active edit dots."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.Palette,
                            iconTint = AccentCyan,
                            title = "v2.10.0: Motion Blur, Depth Lens Bokeh, Colour Grade & LUTs",
                            description = "Directional Motion Blur (Scene/Background/Subject), optical circular bokeh, 3-way tonal wheels, and custom Presets & 3D .cube LUTs."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.TouchApp,
                            iconTint = AccentCyan,
                            title = "v2.9.0: Smooth Layout Transitions & Press Physics",
                            description = "Directional screen slides, animated editor drawers, spring button feedback, and built-in GitHub release checks."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.AutoFixHigh,
                            iconTint = AccentPink,
                            title = "v2.8.0: Redesigned Retouch Studio & Restore Brush",
                            description = "Accent-coded brush dock, live nib preview with S/M/L presets, directional Sculpt & Warp, and Restore Brush."
                        )

                        WhatsNewItem(
                            icon = Icons.Default.ZoomIn,
                            iconTint = AccentCyan,
                            title = "v2.7.0: Background Blur (Bokeh) & Photo Zoom (1.0x–6.0x)",
                            description = "Optical portrait background blur with tap-to-focus, Subject Protection, and pinch/zoom controls."
                        )

                    WhatsNewItem(
                        icon = Icons.Default.Face,
                        iconTint = AccentPink,
                        title = "v2.5.0: Gaussian Mask Skin Smoothing & Detail Slider",
                        description = "Feathered YCbCr/HSV Gaussian skin smoothing with 0%-75% micro-texture preservation and streamlined update checks."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.SystemUpdate,
                        iconTint = AccentCyan,
                        title = "v2.4.0: Built-In Update Checker & Release Feed Support",
                        description = "Version & build verifier, custom JSON / GitHub Releases API checker, auto-check toggle, and last-checked timestamps."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Crop,
                        iconTint = AccentCyan,
                        title = "v2.3.0: Interactive Canvas Cropping & Aspect Ratios",
                        description = "Draggable crop handles, Rule-of-Thirds grid, 1:1 / 4:5 / 16:9 presets, live pixel badge, and Undo/Redo support."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.PhotoCamera,
                        iconTint = AccentCyan,
                        title = "v2.2.0: Live Camera Filter Preview",
                        description = "Real-time viewfinder filter preview across 20+ presets with live thumbnail strip and automatic editor handoff."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = AccentCyan,
                        title = "v2.1.0: 1-Tap Auto Enhance, Studio Frames & Soft Glow",
                        description = "Histogram-based Smart Auto Enhance, White/Instant/Cinema/Obsidian frames, Soft Dream Glow, and 4 new film presets."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.TouchApp,
                        iconTint = AccentCyan,
                        title = "v2.0.1: Full-App Bug Fix & Stability Polish",
                        description = "Fixed CameraX lifecycle rebinding, enlarged Curves hit targets, array-buffered retouch speedups, and complete Khmer localization."
                    )

                    WhatsNewItem(
                        icon = Icons.AutoMirrored.Filled.ShowChart,
                        iconTint = AccentCyan,
                        title = "v2.0.0: Pro Tonal Engine & Live RGB Histogram HUD",
                        description = "Live RGB + Luminance histogram HUD, Curves histogram underlay, Highlights/Shadows/Whites/Blacks/Clarity/Sharpness, and Rule-of-Thirds grid."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Face,
                        iconTint = AccentPink,
                        title = "v1.3.0: Portrait Skin Smoothing & Tone Detection",
                        description = "YCbCr + HSV skin segmentation, edge-preserving bilateral blur, and 1-tap Auto Smooth."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Language,
                        iconTint = AccentCyan,
                        title = "v1.2.0: Khmer Language & Performance Boost",
                        description = "Bundled Kantumruy Pro font, full Khmer UI translation, 30x faster curve processing LUT, and canvas gesture fix."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.SaveAlt,
                        iconTint = Color(0xFF40C4FF),
                        title = "v1.1.0: Gallery Album Export & Save Options",
                        description = "Direct export to Pictures/Camma with custom filename, JPEG quality, resolution presets, and direct Gallery opening."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.PhotoCamera,
                        iconTint = AccentCyan,
                        title = "v1.0.5: CameraX In-App Viewfinder Capture",
                        description = "Integrated full-screen CameraX live preview with flash toggles and front/back lens switching."
                    )

                    WhatsNewItem(
                        icon = Icons.Default.Filter,
                        iconTint = AccentAmber,
                        title = "v1.0.0: Pro Retouching & 15+ Cinematic Filters",
                        description = "Bilateral skin smoothing, teeth whitening, eye pop, RGB tone curves, 8-channel HSL, and split-screen comparison."
                    )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (onCheckUpdates != null) {
                val whatsNewUpdateInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onCheckUpdates,
                    interactionSource = whatsNewUpdateInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .pressBounce(whatsNewUpdateInteraction, pressedScale = 0.96f)
                        .testTag("whats_new_check_updates_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = AppStrings.checkForUpdates(lang),
                        tint = AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.checkForUpdates(lang),
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Got It Button
            val dismissInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onDismiss,
                interactionSource = dismissInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pressBounce(dismissInteraction, pressedScale = 0.96f)
                    .testTag("dismiss_whats_new_button")
            ) {
                Text(
                    text = AppStrings.gotItLetsEdit(lang),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun WhatsNewItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioCard)
            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}
