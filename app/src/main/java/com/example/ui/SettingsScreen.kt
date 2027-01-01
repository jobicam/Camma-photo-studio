package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.model.CameraBeautyMode
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraResolutionTier
import com.example.model.CameraWhiteBalance
import com.example.model.CropGridStyle
import com.example.model.ExportFormat
import com.example.model.LegalNoticeCategory
import com.example.model.OpenSourceLicenseCatalog
import com.example.model.SettingsCategory
import com.example.model.StudioStampStyle
import com.example.model.UpdateStatus
import com.example.model.UserSettings
import com.example.processing.AppUpdateChecker
import com.example.security.AppLockManager
import com.example.ui.components.EditorTabOrderList
import com.example.ui.components.LicensesSheetTab
import com.example.ui.components.OpenSourceAndLegalSheet
import com.example.ui.components.ResetPreferencesConfirmDialog
import com.example.ui.components.SettingsCategoryChip
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsHairlineDivider
import com.example.ui.components.SettingsIconBadge
import com.example.ui.components.SettingsRailCategoryItem
import com.example.ui.components.SettingsSectionHeader
import com.example.ui.components.SettingsSwitchRow
import com.example.ui.components.StudioPinSetupDialog
import com.example.ui.components.StudioProfileHeroCard
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.components.WhatsNewModal
import com.example.ui.components.bounceClickable
import com.example.ui.components.editorTabIcon
import com.example.ui.components.editorTabLabel
import com.example.ui.components.pressBounce
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import com.example.viewmodel.AppScreen
import com.example.viewmodel.PhotoEditorViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: PhotoEditorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val lang = settings.appLanguage
    val selectedCategory = uiState.settingsCategory
    var showWhatsNew by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showLicensesSheet by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var licensesInitialTab by remember { mutableStateOf(LicensesSheetTab.OPEN_SOURCE) }
    var isTabOrderExpanded by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()
    val isHeaderElevated by remember {
        derivedStateOf { scrollState.value > 12 }
    }
    val headerBgAlpha by animateFloatAsState(
        targetValue = if (isHeaderElevated) 0.94f else 0f,
        animationSpec = tween(200),
        label = "settings_header_bg_alpha"
    )
    val headerBorderDp by animateDpAsState(
        targetValue = if (isHeaderElevated) 1.dp else 0.dp,
        animationSpec = tween(200),
        label = "settings_header_border"
    )

    BackHandler(enabled = !uiState.isCameraOpen) {
        viewModel.navigateTo(AppScreen.HOME)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.04f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.04f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentPurple.copy(alpha = 0.07f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.55f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.55f),
                    radius = size.width * 0.65f
                )
            }
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 700.dp || (maxWidth > maxHeight && maxWidth >= 600.dp)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = if (isWideScreen) 1080.dp else 640.dp)
                    .fillMaxSize()
            ) {
                if (isWideScreen) {
                    Column(
                        modifier = Modifier
                            .width(228.dp)
                            .fillMaxHeight()
                            .background(StudioSurface.copy(alpha = 0.72f))
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_wide_sidebar"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            val sideBackInteraction = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { viewModel.navigateTo(AppScreen.HOME) },
                                interactionSource = sideBackInteraction,
                                modifier = Modifier
                                    .size(48.dp)
                                    .pressBounce(sideBackInteraction, pressedScale = 0.90f)
                                    .testTag("settings_back_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(StudioCard)
                                        .border(1.dp, StudioBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = AppStrings.backToHome(lang),
                                        tint = TextPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.tabSettings(lang),
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = AccentCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_category_tabs"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SettingsRailCategoryItem(
                                label = AppStrings.settingsCategoryAll(lang),
                                icon = Icons.Default.Tune,
                                selected = selectedCategory == SettingsCategory.ALL,
                                onClick = { viewModel.selectSettingsCategory(SettingsCategory.ALL) },
                                testTag = "settings_category_all"
                            )
                            SettingsRailCategoryItem(
                                label = AppStrings.settingsCategoryCamera(lang),
                                icon = Icons.Default.Camera,
                                selected = selectedCategory == SettingsCategory.CAMERA,
                                onClick = { viewModel.selectSettingsCategory(SettingsCategory.CAMERA) },
                                testTag = "settings_category_camera"
                            )
                            SettingsRailCategoryItem(
                                label = AppStrings.settingsCategoryExport(lang),
                                icon = Icons.Default.SaveAlt,
                                selected = selectedCategory == SettingsCategory.EXPORT,
                                onClick = { viewModel.selectSettingsCategory(SettingsCategory.EXPORT) },
                                testTag = "settings_category_export"
                            )
                            SettingsRailCategoryItem(
                                label = AppStrings.settingsCategoryStudio(lang),
                                icon = Icons.Default.AutoAwesome,
                                selected = selectedCategory == SettingsCategory.STUDIO,
                                onClick = { viewModel.selectSettingsCategory(SettingsCategory.STUDIO) },
                                testTag = "settings_category_studio"
                            )
                            SettingsRailCategoryItem(
                                label = AppStrings.settingsCategorySystem(lang),
                                icon = Icons.Default.Security,
                                selected = selectedCategory == SettingsCategory.SYSTEM,
                                onClick = { viewModel.selectSettingsCategory(SettingsCategory.SYSTEM) },
                                testTag = "settings_category_system"
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(11.dp))
                                .background(AccentCyan.copy(alpha = 0.12f))
                                .border(1.dp, AccentCyan.copy(alpha = 0.34f), RoundedCornerShape(11.dp))
                                .bounceClickable(pressedScale = 0.96f, haptic = true) { showWhatsNew = true }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("settings_version_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.whatsNew(lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(StudioBorder.copy(alpha = 0.72f))
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    if (!isWideScreen) {
                        // ----------------------------------------------------
                        // 1. STICKY FROSTED HEADER + QUICK CATEGORY CHIPS
                        // ----------------------------------------------------
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StudioSurface.copy(alpha = headerBgAlpha))
                                .padding(horizontal = 20.dp)
                        ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val backInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.HOME) },
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .pressBounce(backInteraction, pressedScale = 0.90f)
                                .testTag("settings_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(StudioCard)
                                    .border(1.dp, StudioBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = AppStrings.backToHome(lang),
                                    tint = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.tabSettings(lang),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = AppStrings.preferences(lang),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentCyan.copy(alpha = 0.14f))
                                .border(1.dp, AccentCyan.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .bounceClickable(pressedScale = 0.94f) { showWhatsNew = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("settings_version_pill")
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan
                            )
                        }
                    }

                    // Category filter chips bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 12.dp)
                            .testTag("settings_category_tabs"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsCategoryChip(
                            label = AppStrings.settingsCategoryAll(lang),
                            selected = selectedCategory == SettingsCategory.ALL,
                            onClick = { viewModel.selectSettingsCategory(SettingsCategory.ALL) },
                            testTag = "settings_category_all"
                        )
                        SettingsCategoryChip(
                            label = AppStrings.settingsCategoryCamera(lang),
                            selected = selectedCategory == SettingsCategory.CAMERA,
                            onClick = { viewModel.selectSettingsCategory(SettingsCategory.CAMERA) },
                            testTag = "settings_category_camera"
                        )
                        SettingsCategoryChip(
                            label = AppStrings.settingsCategoryExport(lang),
                            selected = selectedCategory == SettingsCategory.EXPORT,
                            onClick = { viewModel.selectSettingsCategory(SettingsCategory.EXPORT) },
                            testTag = "settings_category_export"
                        )
                        SettingsCategoryChip(
                            label = AppStrings.settingsCategoryStudio(lang),
                            selected = selectedCategory == SettingsCategory.STUDIO,
                            onClick = { viewModel.selectSettingsCategory(SettingsCategory.STUDIO) },
                            testTag = "settings_category_studio"
                        )
                        SettingsCategoryChip(
                            label = AppStrings.settingsCategorySystem(lang),
                            selected = selectedCategory == SettingsCategory.SYSTEM,
                            onClick = { viewModel.selectSettingsCategory(SettingsCategory.SYSTEM) },
                            testTag = "settings_category_system"
                        )
                    }
                }

                        if (headerBorderDp > 0.dp) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(headerBorderDp)
                                    .background(StudioBorder.copy(alpha = 0.8f))
                            )
                        }
                    }

                // ----------------------------------------------------
                // 2. SCROLLABLE SETTINGS CONTENT
                // ----------------------------------------------------
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .testTag("settings_screen_content")
                ) {
                    // Overview Hero Card (shown in ALL)
                    AnimatedVisibility(
                        visible = selectedCategory == SettingsCategory.ALL,
                        enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                    ) {
                        Column {
                            StudioProfileHeroCard(
                                settings = settings,
                                updateStatus = uiState.updateStatus,
                                lang = lang,
                                onOpenWhatsNew = { showWhatsNew = true },
                                onCheckUpdates = { viewModel.checkForUpdates(openDialog = true) }
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    // ----------------------------------------------------
                    // CAMERA CAPTURE, PHOTO QUALITY & HARDWARE SECTION
                    // ----------------------------------------------------
                    AnimatedVisibility(
                        visible = selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.CAMERA,
                        enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                    ) {
                        Column {
                            SettingsSectionHeader(
                                title = AppStrings.cameraCaptureSection(lang),
                                accentColor = AccentCyan,
                                trailingBadge = "${settings.cameraCaptureMode.shortBadge} · ${settings.cameraResolutionTier.badge}"
                            )

                            SettingsGroupCard {
                                SettingsSegmentedSelector(
                                    icon = Icons.Default.Camera,
                                    iconTint = AccentCyan,
                                    title = AppStrings.cameraCapturePriorityTitle(lang),
                                    subtitle = AppStrings.cameraCapturePrioritySub(lang),
                                    options = CameraCaptureMode.values().toList(),
                                    selected = settings.cameraCaptureMode,
                                    labelFor = { AppStrings.cameraCaptureModeLabel(it, lang) },
                                    tagFor = { "settings_cam_mode_${it.name.lowercase()}" },
                                    onSelect = { mode ->
                                        viewModel.updateSettings { it.copy(cameraCaptureMode = mode) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSegmentedSelector(
                                    icon = Icons.Default.AutoAwesome,
                                    iconTint = AccentPurple,
                                    title = AppStrings.cameraPolishSettingTitle(lang),
                                    subtitle = AppStrings.cameraPolishSettingSub(lang),
                                    options = CameraEnhanceLevel.values().toList(),
                                    selected = settings.cameraEnhanceLevel,
                                    labelFor = { AppStrings.cameraEnhanceLabel(it, lang) },
                                    tagFor = { "settings_cam_enhance_${it.name.lowercase()}" },
                                    onSelect = { level ->
                                        viewModel.updateSettings { it.copy(cameraEnhanceLevel = level) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSegmentedSelector(
                                    icon = Icons.Default.FaceRetouchingNatural,
                                    iconTint = AccentPurple,
                                    title = AppStrings.cameraBeautyDefaultTitle(lang),
                                    subtitle = AppStrings.cameraBeautyDefaultSub(lang),
                                    options = CameraBeautyMode.values().toList(),
                                    selected = CameraBeautyMode.fromIntensity(settings.cameraBeautyIntensity),
                                    labelFor = { AppStrings.cameraBeautyModeLabel(it, lang) },
                                    tagFor = { "settings_cam_beauty_${it.name.lowercase()}" },
                                    onSelect = { mode ->
                                        viewModel.updateSettings { it.copy(cameraBeautyIntensity = mode.defaultIntensity) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSegmentedSelector(
                                    icon = Icons.Default.Hd,
                                    iconTint = AccentAmber,
                                    title = AppStrings.cameraSensorResTitle(lang),
                                    subtitle = AppStrings.cameraSensorResSub(lang),
                                    options = CameraResolutionTier.values().toList(),
                                    selected = settings.cameraResolutionTier,
                                    labelFor = { AppStrings.cameraResolutionLabel(it, lang) },
                                    tagFor = { "settings_cam_res_${it.name.lowercase()}" },
                                    onSelect = { tier ->
                                        viewModel.updateSettings { it.copy(cameraResolutionTier = tier) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSegmentedSelector(
                                    icon = Icons.Default.WbSunny,
                                    iconTint = AccentAmber,
                                    title = AppStrings.cameraWhiteBalanceSettingTitle(lang),
                                    subtitle = AppStrings.cameraWhiteBalanceSettingSub(lang),
                                    options = CameraWhiteBalance.values().toList(),
                                    selected = settings.cameraWhiteBalance,
                                    labelFor = { AppStrings.cameraWhiteBalanceLabel(it, lang) },
                                    tagFor = { "settings_cam_wb_${it.name.lowercase()}" },
                                    onSelect = { wb ->
                                        viewModel.updateSettings { it.copy(cameraWhiteBalance = wb) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSwitchRow(
                                    icon = Icons.Default.Visibility,
                                    iconTint = AccentCyan,
                                    title = AppStrings.cameraQuickReviewSettingTitle(lang),
                                    subtitle = AppStrings.cameraQuickReviewSettingSub(lang),
                                    checked = settings.cameraQuickReview,
                                    onCheckedChange = { checked ->
                                        viewModel.updateSettings { it.copy(cameraQuickReview = checked) }
                                    },
                                    testTag = "settings_cam_quick_review_switch"
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            SettingsGroupCard {
                                SettingsSwitchRow(
                                    icon = Icons.Default.CameraFront,
                                    iconTint = AccentPurple,
                                    title = AppStrings.defaultFrontCam(lang),
                                    subtitle = AppStrings.defaultFrontCamSub(lang),
                                    checked = settings.defaultFrontCamera,
                                    onCheckedChange = { checked ->
                                        viewModel.updateSettings { it.copy(defaultFrontCamera = checked) }
                                    }
                                )

                                SettingsHairlineDivider()

                                SettingsSwitchRow(
                                    icon = Icons.Default.Flip,
                                    iconTint = AccentCyan,
                                    title = AppStrings.mirrorFrontCam(lang),
                                    subtitle = AppStrings.mirrorFrontCamSub(lang),
                                    checked = settings.mirrorFrontCamera,
                                    onCheckedChange = { checked ->
                                        viewModel.updateSettings { it.copy(mirrorFrontCamera = checked) }
                                    },
                                    testTag = "settings_mirror_front_camera_switch"
                                )

                                SettingsHairlineDivider()

                                SettingsSwitchRow(
                                    icon = Icons.Default.Verified,
                                    iconTint = AccentAmber,
                                    title = AppStrings.cameraShotOnSetting(lang),
                                    subtitle = AppStrings.cameraShotOnSettingSub(settings.cameraStamp, lang),
                                    checked = settings.cameraStamp.hasVisibleEffect,
                                    onCheckedChange = { checked ->
                                        viewModel.updateSettings { s ->
                                            val nextStyle = if (checked) StudioStampStyle.EXIF_BADGE else StudioStampStyle.NONE
                                            val nextLabel = com.example.model.StudioStampState.resolveCameraStampLabel(
                                                existingLabel = s.cameraStamp.label,
                                                context = context
                                            )
                                            s.copy(
                                                cameraStamp = s.cameraStamp.copy(
                                                    style = nextStyle,
                                                    label = nextLabel
                                                )
                                            )
                                        }
                                    },
                                    testTag = "settings_camera_stamp_switch"
                                )

                                SettingsHairlineDivider()

                                SettingsSwitchRow(
                                    icon = Icons.Default.Grid4x4,
                                    iconTint = AccentCyan,
                                    title = AppStrings.gridLines(lang),
                                    subtitle = AppStrings.gridLinesSub(lang),
                                    checked = settings.showGridOverlay,
                                    onCheckedChange = { checked ->
                                        viewModel.updateSettings { it.copy(showGridOverlay = checked) }
                                    },
                                    testTag = "settings_grid_overlay_switch"
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                // ----------------------------------------------------
                // LANGUAGE & EXPORT SECTION
                // ----------------------------------------------------
                AnimatedVisibility(
                    visible = selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.EXPORT,
                    enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        SettingsSectionHeader(
                            title = AppStrings.languageSection(lang),
                            accentColor = AccentCyan,
                            trailingBadge = settings.appLanguage.nativeName
                        )

                        SettingsGroupCard {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.Language, tint = AccentCyan)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = AppStrings.appDisplayLanguage(lang),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.values().forEach { l ->
                                        val isSelected = settings.appLanguage == l
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioSurfaceVariant,
                                            animationSpec = tween(180),
                                            label = "lang_pill_bg"
                                        )
                                        val pillBorder by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                                            animationSpec = tween(180),
                                            label = "lang_pill_border"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(pillBg)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = pillBorder,
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .bounceClickable(pressedScale = 0.95f) {
                                                    viewModel.updateSettings { it.copy(appLanguage = l) }
                                                }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = l.nativeName,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color.Black else TextPrimary
                                                )
                                                Text(
                                                    text = l.displayName,
                                                    fontSize = 9.sp,
                                                    color = if (isSelected) Color.Black.copy(alpha = 0.72f) else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        SettingsSectionHeader(
                            title = AppStrings.exportAndFormat(lang),
                            accentColor = AccentPurple,
                            trailingBadge = "${settings.exportFormat.extension.uppercase()} · ${settings.maxResolution}px"
                        )

                        SettingsGroupCard {
                            // Export Format
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SettingsIconBadge(icon = Icons.Default.SaveAlt, tint = AccentPurple)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = AppStrings.saveFormat(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = settings.exportFormat.extension.uppercase(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExportFormat.values().forEach { fmt ->
                                        val isSelected = settings.exportFormat == fmt
                                        val fmtBg by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioSurfaceVariant,
                                            animationSpec = tween(180),
                                            label = "fmt_pill_bg"
                                        )
                                        val fmtBorder by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                                            animationSpec = tween(180),
                                            label = "fmt_pill_border"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(fmtBg)
                                                .border(1.dp, fmtBorder, RoundedCornerShape(11.dp))
                                                .bounceClickable(pressedScale = 0.95f) {
                                                    viewModel.updateSettings { it.copy(exportFormat = fmt) }
                                                }
                                                .padding(vertical = 10.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = fmt.displayName,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.Black else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            // JPEG Quality Slider + Quick Preset Chips
                            AnimatedVisibility(
                                visible = settings.exportFormat == ExportFormat.JPEG,
                                enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                            ) {
                                Column {
                                    SettingsHairlineDivider()
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                SettingsIconBadge(icon = Icons.Default.Tune, tint = AccentCyan)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = AppStrings.qualityHeader(lang),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = AppStrings.qualityTierLabel(settings.jpegQuality, lang),
                                                        fontSize = 11.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(AccentCyan.copy(alpha = 0.14f))
                                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${settings.jpegQuality}%",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AccentCyan
                                                )
                                            }
                                        }
                                        Slider(
                                            value = settings.jpegQuality.toFloat(),
                                            onValueChange = { q ->
                                                viewModel.updateSettings { it.copy(jpegQuality = q.toInt()) }
                                            },
                                            valueRange = 70f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = AccentCyan,
                                                activeTrackColor = AccentCyan,
                                                inactiveTrackColor = StudioBorder
                                            ),
                                            modifier = Modifier.testTag("settings_jpeg_quality_slider")
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(80, 90, 95, 100).forEach { preset ->
                                                val isPresetActive = settings.jpegQuality == preset
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            if (isPresetActive) AccentCyan.copy(alpha = 0.18f)
                                                            else StudioSurfaceVariant.copy(alpha = 0.65f)
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isPresetActive) AccentCyan else StudioBorder,
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .bounceClickable(pressedScale = 0.94f) {
                                                            viewModel.updateSettings { it.copy(jpegQuality = preset) }
                                                        }
                                                        .padding(vertical = 8.dp)
                                                        .testTag("settings_quality_preset_$preset"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "$preset%",
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isPresetActive) AccentCyan else TextSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsHairlineDivider()

                            // Max Processing Resolution Cards
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SettingsIconBadge(icon = Icons.Default.PhotoSizeSelectLarge, tint = AccentPurple)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = AppStrings.maxResolution(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple(1600, "1600 px", AppStrings.resSubFast(lang)),
                                        Triple(2048, "2048 px", AppStrings.resSubBalanced(lang)),
                                        Triple(3200, "3200 px", AppStrings.resSubUltra(lang))
                                    ).forEach { (res, title, sub) ->
                                        val isSelected = settings.maxResolution == res
                                        val resBg by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan.copy(alpha = 0.15f) else StudioBackground,
                                            animationSpec = tween(180),
                                            label = "res_pill_bg"
                                        )
                                        val resBorder by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                                            animationSpec = tween(180),
                                            label = "res_pill_border"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(resBg)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = resBorder,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .bounceClickable(pressedScale = 0.95f) {
                                                    viewModel.updateSettings { it.copy(maxResolution = res) }
                                                }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = title,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                    color = if (isSelected) AccentCyan else TextPrimary
                                                )
                                                Text(
                                                    text = sub,
                                                    fontSize = 9.sp,
                                                    color = if (isSelected) AccentCyan.copy(alpha = 0.85f) else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsHairlineDivider()

                            // Destination Album Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.FolderOpen, tint = AccentAmber)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.galleryAlbumLocation(lang),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = AppStrings.visibleInGallery(lang),
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StudioSurfaceVariant)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Pictures/Camma",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // ----------------------------------------------------
                // WORKSPACE & EDITOR TAB ORDER SECTION
                // ----------------------------------------------------
                AnimatedVisibility(
                    visible = selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.STUDIO,
                    enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        SettingsSectionHeader(
                            title = AppStrings.cameraAndWorkspace(lang),
                            accentColor = AccentCyan
                        )

                        SettingsGroupCard {
                            SettingsSwitchRow(
                                icon = Icons.Default.Vibration,
                                iconTint = AccentAmber,
                                title = AppStrings.hapticFeedback(lang),
                                subtitle = AppStrings.hapticFeedbackSub(lang),
                                checked = settings.hapticFeedback,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings { it.copy(hapticFeedback = checked) }
                                }
                            )

                            SettingsHairlineDivider()

                            SettingsSwitchRow(
                                icon = Icons.Default.History,
                                iconTint = AccentCyan,
                                title = AppStrings.autoSaveDraftsLabel(lang),
                                subtitle = AppStrings.autoSaveDraftsSub(lang),
                                checked = settings.autoSaveDrafts,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings { it.copy(autoSaveDrafts = checked) }
                                }
                            )

                            SettingsHairlineDivider()

                            // Default Crop Guide Style selector
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.GridOn, tint = AccentCyan)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.defaultCropGridSetting(lang),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = AppStrings.defaultCropGridSettingSub(lang),
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CropGridStyle.values().forEach { style ->
                                        val isSelected = settings.defaultCropGridStyle == style
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioSurfaceVariant,
                                            animationSpec = tween(180),
                                            label = "crop_grid_pill_bg_${style.name}"
                                        )
                                        val pillBorder by animateColorAsState(
                                            targetValue = if (isSelected) AccentCyan else StudioBorder,
                                            animationSpec = tween(180),
                                            label = "crop_grid_pill_border_${style.name}"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .heightIn(min = 42.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(pillBg)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = pillBorder,
                                                    shape = RoundedCornerShape(9.dp)
                                                )
                                                .bounceClickable(pressedScale = 0.95f) {
                                                    viewModel.updateSettings { it.copy(defaultCropGridStyle = style) }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                .testTag("settings_crop_grid_${style.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = AppStrings.cropGridStyleLabel(style, lang),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.Black else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Editor Tab Order Section with Live Preview Strip + Expand/Collapse
                        val normalizedTabs = remember(settings.editorTabOrder) {
                            UserSettings.normalizeTabOrder(settings.editorTabOrder)
                        }
                        val isCustomOrder = normalizedTabs != UserSettings.DEFAULT_EDITOR_TAB_ORDER
                        SettingsSectionHeader(
                            title = AppStrings.editorToolbarSection(lang),
                            accentColor = AccentPurple,
                            trailingBadge = if (isCustomOrder) {
                                AppStrings.customTabOrderBadge(lang)
                            } else {
                                AppStrings.defaultTabOrderBadge(lang)
                            }
                        )

                        SettingsGroupCard {
                            val tabChevronRotation by animateFloatAsState(
                                targetValue = if (isTabOrderExpanded) 180f else 0f,
                                animationSpec = tween(220),
                                label = "tab_order_chevron"
                            )

                            // Compact live preview strip + toggle header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClickable(pressedScale = 0.99f) {
                                        isTabOrderExpanded = !isTabOrderExpanded
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    normalizedTabs.forEachIndexed { idx, tab ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (idx < 4) AccentCyan.copy(alpha = 0.12f)
                                                    else StudioSurfaceVariant.copy(alpha = 0.65f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (idx < 4) AccentCyan.copy(alpha = 0.30f) else StudioBorder,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = editorTabIcon(tab),
                                                contentDescription = null,
                                                tint = if (idx < 4) AccentCyan else TextSecondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = editorTabLabel(tab, lang),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (idx < 4) TextPrimary else TextSecondary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StudioSurfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = AppStrings.tapToExpandOrder(lang, isTabOrderExpanded),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = AccentCyan,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .graphicsLayer { rotationZ = tabChevronRotation }
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isTabOrderExpanded,
                                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                            ) {
                                Column {
                                    SettingsHairlineDivider()
                                    EditorTabOrderList(
                                        orderedTabs = normalizedTabs,
                                        lang = lang,
                                        onMoveTab = { tab, delta -> viewModel.moveEditorTab(tab, delta) },
                                        onResetOrder = { viewModel.resetEditorTabOrder() }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // ----------------------------------------------------
                // STORAGE, UPDATES & PRIVACY SECTION
                // ----------------------------------------------------
                AnimatedVisibility(
                    visible = selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.SYSTEM,
                    enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        SettingsSectionHeader(
                            title = AppStrings.storageAndMemory(lang),
                            accentColor = AccentAmber,
                            trailingBadge = uiState.cacheSizeDisplay
                        )

                        SettingsGroupCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.DeleteSweep, tint = ErrorRed)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.tempCache(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${AppStrings.cacheSizePrefix(lang)} ${uiState.cacheSizeDisplay}",
                                            fontSize = 12.sp,
                                            color = AccentCyan
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                val clearCacheInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = { viewModel.clearCache() },
                                    interactionSource = clearCacheInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioSurfaceVariant),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .pressBounce(clearCacheInteraction, pressedScale = 0.94f)
                                        .testTag("clear_cache_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Clear cache",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(AppStrings.clear(lang), color = TextPrimary, fontSize = 12.sp)
                                }
                            }

                            SettingsHairlineDivider()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.RestartAlt, tint = AccentAmber)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.resetSettingsLabel(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = AppStrings.resetSettingsSub(lang),
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                val resetPrefsInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = { showResetConfirm = true },
                                    interactionSource = resetPrefsInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioSurfaceVariant),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .pressBounce(resetPrefsInteraction, pressedScale = 0.94f)
                                        .testTag("reset_all_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = AppStrings.resetSettingsLabel(lang),
                                        tint = AccentAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(AppStrings.resetCrop(lang), color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        SettingsSectionHeader(
                            title = AppStrings.securityAndPrivacyHeader(lang),
                            accentColor = AccentCyan,
                            trailingBadge = if (settings.appLockEnabled) {
                                AppStrings.securityShieldBadge(lang)
                            } else if (settings.stripSensitiveExif) {
                                AppStrings.exifPrivacyCleanBadge(lang)
                            } else null
                        )

                        SettingsGroupCard(modifier = Modifier.testTag("settings_security_card")) {
                            SettingsSwitchRow(
                                icon = Icons.Default.Lock,
                                iconTint = AccentCyan,
                                title = AppStrings.appLockTitle(lang),
                                subtitle = AppStrings.appLockSubtitle(lang),
                                checked = settings.appLockEnabled,
                                onCheckedChange = { enabled ->
                                    if (!viewModel.setAppLockEnabled(enabled) && enabled) {
                                        showPinSetupDialog = true
                                    }
                                },
                                testTag = "settings_app_lock_switch"
                            )

                            SettingsHairlineDivider()

                            // Studio PIN Configure / Change Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .bounceClickable(pressedScale = 0.98f) {
                                        showPinSetupDialog = true
                                    }
                                    .padding(14.dp)
                                    .testTag("settings_set_pin_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(
                                        icon = Icons.Default.Security,
                                        tint = if (uiState.hasStudioPin) SuccessGreen else AccentAmber
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.studioPinActionTitle(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = if (uiState.hasStudioPin) {
                                                AppStrings.studioPinConfiguredSub(lang)
                                            } else {
                                                AppStrings.studioPinNotSetSub(lang)
                                            },
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentCyan.copy(alpha = 0.14f))
                                        .border(1.dp, AccentCyan.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (uiState.hasStudioPin) {
                                            AppStrings.studioPinButtonChange(lang)
                                        } else {
                                            AppStrings.studioPinButtonSet(lang)
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            SettingsHairlineDivider()

                            SettingsSwitchRow(
                                icon = Icons.Default.Fingerprint,
                                iconTint = AccentPurple,
                                title = AppStrings.biometricUnlockTitle(lang),
                                subtitle = AppStrings.biometricUnlockSubtitle(lang),
                                checked = settings.biometricUnlockEnabled,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings { it.copy(biometricUnlockEnabled = checked) }
                                    if (!checked && settings.appLockEnabled && !AppLockManager.hasStudioPin(context)) {
                                        viewModel.setAppLockEnabled(false)
                                    }
                                },
                                testTag = "settings_biometric_unlock_switch"
                            )

                            AnimatedVisibility(
                                visible = settings.appLockEnabled,
                                enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                                exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
                            ) {
                                Column {
                                    SettingsHairlineDivider()
                                    SettingsSwitchRow(
                                        icon = Icons.Default.Shield,
                                        iconTint = AccentAmber,
                                        title = AppStrings.lockOnBackgroundTitle(lang),
                                        subtitle = AppStrings.lockOnBackgroundSubtitle(lang),
                                        checked = settings.lockOnBackground,
                                        onCheckedChange = { checked ->
                                            viewModel.updateSettings { it.copy(lockOnBackground = checked) }
                                        },
                                        testTag = "settings_lock_background_switch"
                                    )
                                }
                            }

                            SettingsHairlineDivider()

                            SettingsSwitchRow(
                                icon = Icons.Default.Verified,
                                iconTint = SuccessGreen,
                                title = AppStrings.stripSensitiveExifTitle(lang),
                                subtitle = AppStrings.stripSensitiveExifSubtitle(lang),
                                checked = settings.stripSensitiveExif,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings { it.copy(stripSensitiveExif = checked) }
                                },
                                testTag = "settings_strip_exif_switch"
                            )

                            SettingsHairlineDivider()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("settings_update_security_note"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SettingsIconBadge(icon = Icons.Default.Shield, tint = SuccessGreen)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = AppStrings.updateHttpsVerifiedNote(lang),
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        SettingsSectionHeader(
                            title = AppStrings.aboutAndPrivacy(lang),
                            accentColor = SuccessGreen
                        )

                        SettingsGroupCard(modifier = Modifier.testTag("settings_about_card")) {
                            // Redesigned Identity, Copyright & Changelog Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClickable(pressedScale = 0.98f) { showWhatsNew = true }
                                    .padding(14.dp)
                                    .testTag("settings_about_identity_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.AutoAwesome, tint = AccentCyan)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Camma Photo Studio",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(AccentAmber.copy(alpha = 0.16f))
                                                    .border(1.dp, AccentAmber.copy(alpha = 0.42f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = AppStrings.proprietaryRightsBadge(lang),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AccentAmber,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                            fontSize = 12.sp,
                                            color = AccentCyan,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = AppStrings.proprietaryAppSub(lang),
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StudioSurfaceVariant)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = AppStrings.whatsNew(lang),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            SettingsHairlineDivider()

                            // Check for Updates Row
                            val updateBadgeText = when (val st = uiState.updateStatus) {
                                is UpdateStatus.Checking -> AppStrings.checkingForUpdates(lang)
                                is UpdateStatus.UpdateAvailable -> "v${st.latestVersionName}"
                                is UpdateStatus.UpToDate -> AppStrings.upToDateTitle(lang)
                                is UpdateStatus.Error -> AppStrings.updateCheckFailedTitle(lang)
                                is UpdateStatus.Idle -> AppStrings.checkForUpdates(lang)
                            }
                            val updateBadgeColor = when (uiState.updateStatus) {
                                is UpdateStatus.UpdateAvailable -> AccentAmber
                                is UpdateStatus.UpToDate -> SuccessGreen
                                is UpdateStatus.Error -> ErrorRed
                                else -> AccentCyan
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClickable(pressedScale = 0.98f) {
                                        viewModel.checkForUpdates(openDialog = true)
                                    }
                                    .padding(14.dp)
                                    .testTag("settings_check_updates_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.SystemUpdate, tint = updateBadgeColor)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.checkForUpdates(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = if (uiState.lastUpdateCheckMillis > 0L) {
                                                "${AppStrings.lastCheckedLabel(lang)}: " +
                                                    java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT)
                                                        .format(java.util.Date(uiState.lastUpdateCheckMillis))
                                            } else {
                                                "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                                            },
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(updateBadgeColor.copy(alpha = 0.16f))
                                        .border(1.dp, updateBadgeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = updateBadgeText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = updateBadgeColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            SettingsHairlineDivider()

                            val upcomingMilestones = remember {
                                BetaReleaseSchedule.upcomingMilestones(
                                    currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                                    currentVersionName = BuildConfig.VERSION_NAME,
                                    compareSemVer = AppUpdateChecker::compareSemanticVersions
                                )
                            }
                            if (upcomingMilestones.isNotEmpty()) {
                                upcomingMilestones.forEach { milestone ->
                                    val daysLeft = remember(milestone.id) { BetaReleaseSchedule.daysUntil(milestone) }
                                    val schedColor = com.example.ui.components.ReleaseStatusHelper.milestoneBadgeColor(milestone, daysLeft)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .bounceClickable(pressedScale = 0.98f) {
                                                viewModel.checkForUpdates(openDialog = true)
                                            }
                                            .padding(14.dp)
                                            .testTag("settings_${milestone.id}_schedule_row"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            SettingsIconBadge(icon = Icons.Default.Schedule, tint = schedColor)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = AppStrings.betaMilestoneTitle(milestone, lang),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = AppStrings.betaMilestoneDateLabel(milestone, lang),
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(schedColor.copy(alpha = 0.16f))
                                                .border(1.dp, schedColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = AppStrings.beta2CountdownBadge(daysLeft, lang),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = schedColor,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    SettingsHairlineDivider()
                                }
                            }
                            if (com.example.ui.components.ReleaseStatusHelper.shouldShowActiveReleaseRow()) {
                                val releaseInfo = com.example.ui.components.ReleaseStatusHelper.activeReleaseInfo(lang)
                                val activeRowTag = releaseInfo.settingsRowTag
                                val activeRowTitle = releaseInfo.title
                                val activeRowDate = releaseInfo.dateLabel
                                val activeRowBadge = releaseInfo.badge
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .bounceClickable(pressedScale = 0.98f) {
                                            showWhatsNew = true
                                        }
                                        .padding(14.dp)
                                        .testTag(activeRowTag),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        SettingsIconBadge(icon = Icons.Default.Verified, tint = SuccessGreen)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = activeRowTitle,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = activeRowDate,
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SuccessGreen.copy(alpha = 0.16f))
                                            .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = activeRowBadge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                SettingsHairlineDivider()
                            }

                            SettingsSwitchRow(
                                icon = Icons.Default.SystemUpdate,
                                iconTint = AccentCyan,
                                title = AppStrings.autoCheckUpdates(lang),
                                subtitle = AppStrings.autoCheckUpdatesSub(lang),
                                checked = settings.autoCheckUpdates,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings { it.copy(autoCheckUpdates = checked) }
                                }
                            )

                            SettingsHairlineDivider()

                            // Open-Source Licenses & Legal Notices Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .bounceClickable(pressedScale = 0.98f) {
                                        licensesInitialTab = LicensesSheetTab.OPEN_SOURCE
                                        showLicensesSheet = true
                                    }
                                    .padding(14.dp)
                                    .testTag("settings_open_source_licenses_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.Gavel, tint = AccentPurple)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.openSourceLicensesTitle(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = AppStrings.openSourceLicensesSummary(
                                                runtimeCount = OpenSourceLicenseCatalog.RUNTIME_COUNT,
                                                legalCount = LegalNoticeCategory.entries.size,
                                                lang = lang
                                            ),
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = AppStrings.openSourceLicensesTitle(lang),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            SettingsHairlineDivider()

                            // On-Device Privacy & Biometric Guard Row (opens Legal & Laws tab)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClickable(pressedScale = 0.98f) {
                                        licensesInitialTab = LicensesSheetTab.LEGAL_LAWS
                                        showLicensesSheet = true
                                    }
                                    .padding(14.dp)
                                    .testTag("settings_privacy_biometrics_row"),
                                verticalAlignment = Alignment.Top
                            ) {
                                SettingsIconBadge(icon = Icons.Default.Shield, tint = SuccessGreen)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppStrings.privacyBiometricsTitle(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = AppStrings.privacyNote(lang),
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = AppStrings.privacyBiometricsTitle(lang),
                                    tint = TextSecondary,
                                    modifier = Modifier
                                        .padding(top = 8.dp)
                                        .size(20.dp)
                                )
                            }

                            SettingsHairlineDivider()

                            // Google Play & Release Readiness Summary Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .bounceClickable(pressedScale = 0.98f) {
                                        licensesInitialTab = LicensesSheetTab.LEGAL_LAWS
                                        showLicensesSheet = true
                                    }
                                    .padding(14.dp)
                                    .testTag("settings_play_readiness_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsIconBadge(icon = Icons.Default.Verified, tint = SuccessGreen)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = AppStrings.playReadinessTitle(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = AppStrings.playReadinessSub(lang),
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SuccessGreen.copy(alpha = 0.16f))
                                        .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = AppStrings.playReadinessPassBadge(lang),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
        }
        }

        // What's New Modal
        if (showWhatsNew) {
            WhatsNewModal(
                lang = lang,
                upgradedFromVersion = uiState.upgradedFromVersion,
                onCheckUpdates = {
                    showWhatsNew = false
                    viewModel.checkForUpdates(openDialog = true)
                },
                onDismiss = { showWhatsNew = false }
            )
        }

        // Update Checker Modal
        if (uiState.showUpdateDialog) {
            UpdateCheckerModal(
                updateStatus = uiState.updateStatus,
                lastCheckedMillis = uiState.lastUpdateCheckMillis,
                lang = lang,
                onCheckAgain = { viewModel.checkForUpdates(openDialog = true) },
                onOpenWhatsNew = { showWhatsNew = true },
                onBeforeExternalLaunch = { viewModel.suppressNextBackgroundLock() },
                onDismiss = { viewModel.dismissUpdateDialog() }
            )
        }

        // Open-Source Licenses & Legal Notices Sheet
        if (showLicensesSheet) {
            OpenSourceAndLegalSheet(
                lang = lang,
                initialTab = licensesInitialTab,
                onDismiss = { showLicensesSheet = false }
            )
        }

        // Studio PIN Setup Dialog
        if (showPinSetupDialog) {
            StudioPinSetupDialog(
                hasExistingPin = uiState.hasStudioPin,
                lang = lang,
                onSavePin = { newPin ->
                    viewModel.setStudioPin(newPin)
                    showPinSetupDialog = false
                },
                onClearPin = {
                    viewModel.clearStudioPin()
                    showPinSetupDialog = false
                },
                onDismiss = { showPinSetupDialog = false }
            )
        }

        // Reset Preferences Confirmation Dialog
        if (showResetConfirm) {
            ResetPreferencesConfirmDialog(
                lang = lang,
                onConfirm = {
                    showResetConfirm = false
                    viewModel.resetAllSettingsToDefaults()
                },
                onDismiss = { showResetConfirm = false }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> SettingsSegmentedSelector(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    tagFor: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(modifier = Modifier.padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(icon = icon, tint = iconTint)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) AccentCyan else StudioSurfaceVariant,
                    animationSpec = tween(180),
                    label = "seg_bg_${tagFor(option)}"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (isSelected) AccentCyan else StudioBorder,
                    animationSpec = tween(180),
                    label = "seg_border_${tagFor(option)}"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = pillBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.95f) { onSelect(option) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag(tagFor(option)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(option),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
