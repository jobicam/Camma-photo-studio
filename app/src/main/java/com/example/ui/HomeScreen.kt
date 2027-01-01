package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.model.CameraCaptureMode
import com.example.model.SettingsCategory
import com.example.model.UserSettings
import com.example.ui.components.BatchExportModal
import com.example.ui.components.CollageStudioModal
import com.example.ui.components.ProjectsLibrarySection
import com.example.ui.components.SaveOptionsModal
import com.example.ui.components.SaveProjectDialog
import com.example.ui.components.SaveSuccessModal
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.components.WhatsNewModal
import com.example.ui.components.bounceClickable
import com.example.ui.components.darkroomSurface
import com.example.ui.components.pressBounce
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EditorTab
import com.example.viewmodel.PhotoEditorViewModel
import com.example.viewmodel.PhotoSessionSource
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun HomeScreen(
    viewModel: PhotoEditorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lang = uiState.settings.appLanguage
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    var showSaveProjectDialog by rememberSaveable { mutableStateOf(false) }

    // Automatically show What's New modal whenever the app is updated to a new version or build
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("camma_version_prefs", android.content.Context.MODE_PRIVATE)
        val currentVer = "${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}"
        val lastSeenVer = prefs.getString("last_seen_version", "")
        if (lastSeenVer != currentVer) {
            showWhatsNew = true
            prefs.edit().putString("last_seen_version", currentVer).apply()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.loadFromUri(uri)
        }
    }

    val storagePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.openSaveModal()
        } else {
            Toast.makeText(context, com.example.util.AppStrings.storagePermDeniedToast(lang), Toast.LENGTH_SHORT).show()
        }
    }

    val requestSaveAction: () -> Unit = {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            storagePermLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            viewModel.openSaveModal()
        }
    }

    val activeEditBadges = remember(
        uiState.activePreset,
        uiState.activeLut,
        uiState.hasRetouchEdits,
        uiState.adjustments,
        uiState.colorGrade,
        uiState.curves,
        uiState.hsl,
        uiState.hasGeometryEdits,
        uiState.pendingCropRect,
        uiState.pendingStraightenDegrees,
        uiState.activeFrame,
        uiState.stamp,
        uiState.watermark,
        uiState.smartEnhance,
        lang
    ) {
        buildList {
            val lut = uiState.activeLut
            if (lut != null) {
                add(lut.name to AccentCyan)
            } else if (uiState.activePreset != com.example.model.FilterPresets.NONE) {
                add(uiState.activePreset.name to AccentCyan)
            }
            if (uiState.smartEnhance.hasVisibleEffect) {
                add(com.example.util.AppStrings.smartModeLabel(uiState.smartEnhance.mode, lang) to AccentCyan)
            }
            if (uiState.hasRetouchEdits) add(com.example.util.AppStrings.tabRetouchLabel(lang) to AccentPink)
            if (!uiState.adjustments.isDefault) add(com.example.util.AppStrings.tabAdjustLabel(lang) to AccentCyan)
            if (!uiState.colorGrade.isDefault) add(
                (if (com.example.util.AppStrings.isKhmer(lang)) "ពណ៌ Grade" else "Grade") to AccentPurple
            )
            if (!uiState.curves.isDefault) add(com.example.util.AppStrings.tabCurvesLabel(lang) to Color(0xFF69F0AE))
            if (!uiState.hsl.isDefault) add(com.example.util.AppStrings.tabHslLabel(lang) to AccentAmber)
            if (uiState.hasGeometryEdits ||
                !uiState.pendingCropRect.isFull ||
                kotlin.math.abs(uiState.pendingStraightenDegrees) >= 0.1f
            ) {
                add(com.example.util.AppStrings.tabCropLabel(lang) to AccentCyan)
            }
            if (uiState.activeFrame != com.example.model.FrameStyle.NONE) {
                add(com.example.util.AppStrings.frameLabel(uiState.activeFrame, lang) to AccentAmber)
            }
            if (uiState.stamp.hasVisibleEffect) add(com.example.util.AppStrings.tabStampsLabel(lang) to AccentPurple)
            if (uiState.watermark.hasVisibleEffect) add(com.example.util.AppStrings.stampTabWatermark(lang) to AccentCyan)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.18f, 0f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentPurple.copy(alpha = 0.07f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.58f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.58f
                )
            }
    ) {
        val navigateToEditor: () -> Unit = {
            if (uiState.workingBitmap != null) {
                viewModel.navigateTo(AppScreen.EDITOR)
            } else {
                viewModel.loadSamplePhoto(isPortrait = true, autoNavigate = true)
            }
        }

        val studioHeaderBlock: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(AccentCyan, AccentPurple))
                            )
                            .padding(1.75.dp)
                            .clip(CircleShape)
                            .background(StudioBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camma Logo",
                            tint = AccentCyan,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Camma",
                                fontFamily = DisplayFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                letterSpacing = (-0.3).sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Studio",
                                fontFamily = DisplayFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Light,
                                color = AccentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = AppStrings.appSubtitle(lang),
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.settings.appLockEnabled) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentCyan.copy(alpha = 0.14f))
                                .border(1.dp, AccentCyan.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .bounceClickable(pressedScale = 0.94f, haptic = true) {
                                    viewModel.openSettings(SettingsCategory.SYSTEM)
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("home_security_badge")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = AppStrings.securityShieldBadge(lang),
                                    tint = AccentCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.securityShieldBadge(lang),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    // Version & What's New pill (48dp touch target via minimumInteractiveComponentSize)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .darkroomSurface(shape = RoundedCornerShape(10.dp))
                            .bounceClickable(pressedScale = 0.94f, haptic = true) { showWhatsNew = true }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("home_version_badge")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "What's New",
                                tint = AccentCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Direct Check for Updates button
                    val hasAvailableUpdate = uiState.updateStatus is com.example.model.UpdateStatus.UpdateAvailable
                    val updatesInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = { viewModel.checkForUpdates(openDialog = true) },
                        interactionSource = updatesInteraction,
                        modifier = Modifier
                            .size(48.dp)
                            .pressBounce(updatesInteraction, pressedScale = 0.90f)
                            .testTag("home_check_updates_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (hasAvailableUpdate) AccentAmber.copy(alpha = 0.18f) else StudioCard)
                                .border(
                                    width = 1.dp,
                                    color = if (hasAvailableUpdate) AccentAmber else StudioBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = AppStrings.checkForUpdates(lang),
                                tint = if (hasAvailableUpdate) AccentAmber else AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Settings Button
                    val settingsInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = { viewModel.openSettings(SettingsCategory.ALL) },
                        interactionSource = settingsInteraction,
                        modifier = Modifier
                            .size(48.dp)
                            .pressBounce(settingsInteraction, pressedScale = 0.90f)
                            .testTag("home_settings_button")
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
                                imageVector = Icons.Default.Settings,
                                contentDescription = AppStrings.tabSettings(lang),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        val workspaceAndActionsBlock: @Composable () -> Unit = {
            AnimatedVisibility(
                visible = uiState.workingBitmap != null,
                enter = fadeIn(tween(220)) + expandVertically(tween(240)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(200))
            ) {
                (uiState.displayBitmap ?: uiState.workingBitmap)?.let { previewBmp ->
                    Column {
                        ActiveSessionCard(
                            previewBitmap = previewBmp,
                            originalBitmap = uiState.originalBitmap,
                            sessionSource = uiState.sessionSource,
                            activeTab = uiState.activeTab,
                            hasEnteredEditor = uiState.hasEnteredEditor,
                            lastEditedAtMillis = uiState.lastEditedAtMillis,
                            editBadges = activeEditBadges,
                            lang = lang,
                            onResume = { viewModel.navigateTo(AppScreen.EDITOR) },
                            onSave = requestSaveAction,
                            onSaveProject = { showSaveProjectDialog = true },
                            onResetEdits = { viewModel.resetAllEdits() }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }

            Text(
                text = AppStrings.createAndEdit(lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            CameraStudioHeroCard(
                settings = uiState.settings,
                lang = lang,
                onOpenCamera = { viewModel.openCamera() },
                onOpenCameraSettings = { viewModel.openSettings(SettingsCategory.CAMERA) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Action: Gallery Import
                StudioActionCard(
                    title = AppStrings.importPhoto(lang),
                    subtitle = AppStrings.importSubtitle(lang),
                    icon = Icons.Default.AddPhotoAlternate,
                    accentColor = AccentAmber,
                    onClick = {
                        viewModel.suppressNextBackgroundLock()
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_gallery_card")
                )

                // Action: Smart Enhance Studio
                StudioActionCard(
                    title = AppStrings.smartEnhanceTitle(lang),
                    subtitle = AppStrings.smartEnhanceSubtitle(lang),
                    icon = Icons.Default.AutoAwesome,
                    accentColor = AccentCyan,
                    onClick = {
                        if (uiState.workingBitmap != null) {
                            viewModel.navigateTo(AppScreen.EDITOR)
                            viewModel.magicEnhance()
                        } else {
                            viewModel.loadSamplePhoto(
                                isPortrait = true,
                                autoNavigate = true,
                                initialTab = EditorTab.ADJUST
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_smart_enhance_card")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (AppStrings.isKhmer(lang)) "ឧបករណ៍ស្ទូឌីយោ" else "STUDIO TOOLS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.1.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioCompactToolCard(
                    title = AppStrings.faceRetouch(lang),
                    subtitle = AppStrings.faceRetouchSubtitle(lang),
                    icon = Icons.Default.Face,
                    accentColor = AccentPink,
                    onClick = {
                        viewModel.loadSamplePhoto(
                            isPortrait = true,
                            autoNavigate = true,
                            initialTab = EditorTab.RETOUCH
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_retouch_card")
                )

                StudioCompactToolCard(
                    title = AppStrings.curvesAndFilters(lang),
                    subtitle = AppStrings.curvesSubtitle(lang),
                    icon = Icons.AutoMirrored.Filled.ShowChart,
                    accentColor = AccentPurple,
                    onClick = {
                        viewModel.loadSamplePhoto(
                            isPortrait = false,
                            autoNavigate = true,
                            initialTab = EditorTab.CURVES
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_curves_card")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioCompactToolCard(
                    title = AppStrings.collageCardTitle(lang),
                    subtitle = AppStrings.collageCardSubtitle(lang),
                    icon = Icons.Default.GridView,
                    accentColor = AccentCyan,
                    onClick = { viewModel.openCollageModal() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_collage_studio_card")
                )

                StudioCompactToolCard(
                    title = AppStrings.batchExportCardTitle(lang),
                    subtitle = AppStrings.batchExportCardSubtitle(lang),
                    icon = Icons.Default.Collections,
                    accentColor = AccentPurple,
                    onClick = { viewModel.openBatchExportModal() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_batch_export_card")
                )
            }
        }

        val libraryAndSamplesBlock: @Composable () -> Unit = {
            ProjectsLibrarySection(
                projects = uiState.savedProjects,
                lang = lang,
                onOpenProject = { viewModel.openSavedProject(it) },
                onRenameProject = { id, newTitle -> viewModel.renameSavedProject(id, newTitle) },
                onDuplicateProject = { viewModel.duplicateSavedProject(it) },
                onDeleteProject = { viewModel.deleteSavedProject(it) },
                onCopyRecipe = { viewModel.copyProjectRecipe(it) },
                onOpenCamera = { viewModel.openCamera() },
                onImportPhoto = {
                    viewModel.suppressNextBackgroundLock()
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = AppStrings.trySamplePhotos(lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SamplePhotoHomeCard(
                    title = AppStrings.naturalPortrait(lang),
                    badge = AppStrings.portraitBadge(lang),
                    imageRes = R.drawable.sample_portrait,
                    icon = Icons.Default.Face,
                    onClick = {
                        viewModel.loadSamplePhoto(
                            isPortrait = true,
                            autoNavigate = true,
                            initialTab = EditorTab.RETOUCH
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_sample_portrait")
                )

                SamplePhotoHomeCard(
                    title = AppStrings.mountainSunset(lang),
                    badge = AppStrings.sunsetBadge(lang),
                    imageRes = R.drawable.sample_landscape,
                    icon = Icons.Default.Landscape,
                    onClick = {
                        viewModel.loadSamplePhoto(
                            isPortrait = false,
                            autoNavigate = true,
                            initialTab = EditorTab.FILTERS
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_sample_landscape")
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = AppStrings.studioCapabilities(lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureBanner(
                    title = AppStrings.smartEnhanceBannerTitle(lang),
                    description = AppStrings.smartEnhanceBannerDesc(lang),
                    icon = Icons.Default.AutoAwesome,
                    accent = AccentCyan
                )

                FeatureBanner(
                    title = AppStrings.darkroomBannerTitle(lang),
                    description = AppStrings.darkroomBannerDesc(lang),
                    icon = Icons.Default.Tune,
                    accent = AccentPink
                )

                FeatureBanner(
                    title = AppStrings.projectsBannerTitle(lang),
                    description = AppStrings.projectsBannerDesc(lang),
                    icon = Icons.Default.BookmarkAdd,
                    accent = AccentAmber
                )

                FeatureBanner(
                    title = AppStrings.batchWatermarkBannerTitle(lang),
                    description = AppStrings.batchWatermarkBannerDesc(lang),
                    icon = Icons.Default.Collections,
                    accent = AccentPurple
                )

                FeatureBanner(
                    title = AppStrings.cameraFilterBannerTitle(lang),
                    description = AppStrings.cameraFilterBannerDesc(lang),
                    icon = Icons.Default.PhotoCamera,
                    accent = AccentCyan
                )

                FeatureBanner(
                    title = AppStrings.curvesTitle(lang),
                    description = AppStrings.curvesDesc(lang),
                    icon = Icons.AutoMirrored.Filled.ShowChart,
                    accent = Color(0xFF69F0AE)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideOrLandscape = maxWidth >= 700.dp || (maxWidth > maxHeight && maxWidth >= 560.dp)

            if (isWideOrLandscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = StudioSurface,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Start + WindowInsetsSides.Vertical
                        ),
                        header = {
                            IconButton(
                                onClick = { viewModel.openCamera() },
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentCyan)
                                    .testTag("home_rail_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = AppStrings.openCameraAction(lang),
                                    tint = Color.Black
                                )
                            }
                        },
                        modifier = Modifier.testTag("home_navigation_rail")
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        NavigationRailItem(
                            selected = true,
                            onClick = {},
                            icon = { Icon(Icons.Default.Home, contentDescription = AppStrings.tabStudio(lang)) },
                            label = {
                                Text(
                                    AppStrings.tabStudio(lang),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = AccentCyan,
                                indicatorColor = AccentCyan,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = navigateToEditor,
                            icon = { Icon(Icons.Default.Tune, contentDescription = AppStrings.tabEditor(lang)) },
                            label = { Text(AppStrings.tabEditor(lang), fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = AccentCyan,
                                indicatorColor = AccentCyan,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { viewModel.openSettings(SettingsCategory.ALL) },
                            icon = { Icon(Icons.Default.Settings, contentDescription = AppStrings.tabSettings(lang)) },
                            label = { Text(AppStrings.tabSettings(lang), fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = AccentCyan,
                                indicatorColor = AccentCyan,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(StudioBorder)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .windowInsetsPadding(
                                WindowInsets.statusBars
                                    .union(WindowInsets.displayCutout)
                                    .only(WindowInsetsSides.Top + WindowInsetsSides.End)
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .testTag("home_screen_content"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.widthIn(max = 1120.dp).fillMaxWidth()) {
                            studioHeaderBlock()
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .widthIn(max = 1120.dp)
                                .fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.04f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 16.dp)
                            ) {
                                workspaceAndActionsBlock()
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.96f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 16.dp)
                            ) {
                                libraryAndSamplesBlock()
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.statusBars
                                .union(WindowInsets.displayCutout)
                                .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .testTag("home_screen_content")
                    ) {
                        studioHeaderBlock()

                        Spacer(modifier = Modifier.height(16.dp))

                        workspaceAndActionsBlock()

                        Spacer(modifier = Modifier.height(24.dp))

                        libraryAndSamplesBlock()

                        Spacer(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .height(96.dp)
                        )
                    }

                    // Bottom Navigation Bar with subtle top studio hairline divider
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(StudioBorder)
                        )
                        NavigationBar(
                            containerColor = StudioSurface,
                            contentColor = TextPrimary,
                            tonalElevation = 0.dp,
                            windowInsets = androidx.compose.material3.NavigationBarDefaults.windowInsets.union(
                                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                            ),
                            modifier = Modifier.testTag("home_bottom_navigation")
                        ) {
                            NavigationBarItem(
                                selected = true,
                                onClick = { /* Already on Studio Home */ },
                                icon = { Icon(Icons.Default.Home, contentDescription = AppStrings.tabStudio(lang)) },
                                label = { Text(AppStrings.tabStudio(lang), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = AccentCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )

                            NavigationBarItem(
                                selected = false,
                                onClick = navigateToEditor,
                                icon = { Icon(Icons.Default.Tune, contentDescription = AppStrings.tabEditor(lang)) },
                                label = { Text(AppStrings.tabEditor(lang), fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = AccentCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )

                            NavigationBarItem(
                                selected = false,
                                onClick = { viewModel.openSettings(SettingsCategory.ALL) },
                                icon = { Icon(Icons.Default.Settings, contentDescription = AppStrings.tabSettings(lang)) },
                                label = { Text(AppStrings.tabSettings(lang), fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = AccentCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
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

        // Save Options Modal
        val homeSaveBitmap = uiState.displayBitmap
        if (uiState.showSaveModal && homeSaveBitmap != null) {
            SaveOptionsModal(
                displayBitmap = homeSaveBitmap,
                initialFormat = uiState.settings.exportFormat,
                initialQuality = uiState.settings.jpegQuality,
                hasStamp = uiState.stamp.hasVisibleEffect,
                activeFrame = uiState.activeFrame,
                stripSensitiveExif = uiState.settings.stripSensitiveExif,
                lang = lang,
                onSave = { filename, format, quality, resolution ->
                    viewModel.saveToGallery(
                        customFilename = filename,
                        format = format,
                        quality = quality,
                        targetMaxDimension = resolution
                    )
                },
                onDismiss = { viewModel.closeSaveModal() }
            )
        }

        // Save Editable Project Dialog
        if (showSaveProjectDialog) {
            val defaultProjectName = uiState.currentProjectTitle.ifBlank {
                "${com.example.util.AppStrings.sessionSourceLabel(uiState.sessionSource, lang)} Project"
            }
            SaveProjectDialog(
                dialogTitle = com.example.util.AppStrings.saveProjectDialogTitle(lang),
                initialTitle = defaultProjectName,
                confirmLabel = com.example.util.AppStrings.save(lang),
                lang = lang,
                onConfirm = { title ->
                    showSaveProjectDialog = false
                    viewModel.saveCurrentProject(title)
                },
                onDismiss = { showSaveProjectDialog = false }
            )
        }

        // Batch Filter & Watermark Export Modal
        if (uiState.showBatchExportModal) {
            BatchExportModal(
                batchState = uiState.batchExport,
                customPresets = uiState.customPresets,
                availableLuts = uiState.availableLuts,
                favoritePresetIds = uiState.settings.favoritePresetIds,
                lang = lang,
                onPickPhotos = { viewModel.setBatchUris(it) },
                onUpdateConfig = { viewModel.updateBatchConfig(it) },
                onStartExport = { viewModel.startBatchExport() },
                onCancelExport = { viewModel.cancelBatchExport() },
                onBeforeOpenPicker = { viewModel.suppressNextBackgroundLock() },
                onDismiss = { viewModel.closeBatchExportModal() }
            )
        }

        // Collage & Grid Studio Modal (v1.0.0)
        if (uiState.showCollageModal) {
            CollageStudioModal(
                collageState = uiState.collageState,
                lang = lang,
                hapticFeedback = uiState.settings.hapticFeedback,
                favoritePresetIds = uiState.settings.favoritePresetIds,
                onUpdateState = { viewModel.updateCollageState(it) },
                onSaveCollage = { viewModel.saveCollageBitmap(it) },
                onEditInDarkroom = { viewModel.editCollageInDarkroom(it) },
                onBeforeOpenPicker = { viewModel.suppressNextBackgroundLock() },
                onDismiss = { viewModel.closeCollageModal() }
            )
        }

        // Save Success Modal
        val homeSavedInfo = uiState.savedImageInfo
        if (uiState.showSaveSuccessModal && homeSavedInfo != null) {
            SaveSuccessModal(
                savedInfo = homeSavedInfo,
                lang = lang,
                onBeforeExternalLaunch = { viewModel.suppressNextBackgroundLock() },
                onShare = {
                    viewModel.shareImage { shareIntent ->
                        try {
                            viewModel.suppressNextBackgroundLock()
                            context.startActivity(shareIntent)
                        } catch (_: Exception) {
                            viewModel.clearBackgroundLockSuppression()
                            Toast.makeText(
                                context,
                                com.example.util.AppStrings.statusShareFailed(lang, null),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onDismiss = { viewModel.closeSaveSuccessModal() }
            )
        }
    }
}

@Composable
private fun ActiveSessionCard(
    previewBitmap: Bitmap,
    originalBitmap: Bitmap?,
    sessionSource: PhotoSessionSource,
    activeTab: EditorTab,
    hasEnteredEditor: Boolean,
    lastEditedAtMillis: Long,
    editBadges: List<Pair<String, Color>>,
    lang: com.example.model.AppLanguage,
    onResume: () -> Unit,
    onSave: () -> Unit,
    onSaveProject: () -> Unit,
    onResetEdits: () -> Unit
) {
    val activeEditsCount = editBadges.size
    val isResumeSession = activeEditsCount > 0 ||
        hasEnteredEditor ||
        sessionSource == PhotoSessionSource.CAMERA ||
        sessionSource == PhotoSessionSource.GALLERY
    val canCompare = originalBitmap != null && activeEditsCount > 0
    var isPeekingOriginal by remember { mutableStateOf(false) }

    val sourceLabel = com.example.util.AppStrings.sessionSourceLabel(sessionSource, lang)
    val relTime = remember(lastEditedAtMillis, lang) {
        com.example.util.AppStrings.formatRelativeSessionTime(
            editedAtMillis = lastEditedAtMillis,
            nowMillis = System.currentTimeMillis(),
            lang = lang
        )
    }
    val metaLine = buildString {
        append(sourceLabel)
        if (relTime.isNotEmpty()) {
            append(" • ")
            append(relTime)
        } else {
            append(" • ")
            append("${previewBitmap.width}×${previewBitmap.height}")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(StudioCard, StudioSurfaceVariant)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AccentCyan.copy(alpha = if (isResumeSession) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.25f),
                        radius = size.width * 0.60f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.25f),
                    radius = size.width * 0.60f
                )
            }
            .border(
                width = 1.dp,
                color = if (isResumeSession) AccentCyan.copy(alpha = 0.48f) else StudioBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .bounceClickable(pressedScale = 0.985f, onClick = onResume)
            .padding(14.dp)
            .testTag("home_active_session_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Edited Thumbnail with Press-and-Hold Original Peek
            Box(
                modifier = Modifier
                    .width(86.dp)
                    .height(108.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioBackground)
                    .border(
                        width = 1.dp,
                        color = if (isPeekingOriginal) AccentAmber else AccentCyan.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .pointerInput(canCompare, onResume) {
                        var didPeek = false
                        detectTapGestures(
                            onTap = {
                                if (!didPeek) onResume()
                            },
                            onLongPress = { /* keep user on Home after comparing */ },
                            onPress = {
                                didPeek = false
                                if (canCompare) {
                                    try {
                                        val releasedQuickly = withTimeoutOrNull(140L) {
                                            tryAwaitRelease()
                                        } != null
                                        if (!releasedQuickly) {
                                            didPeek = true
                                            isPeekingOriginal = true
                                            tryAwaitRelease()
                                        }
                                    } finally {
                                        isPeekingOriginal = false
                                    }
                                }
                            }
                        )
                    }
                    .testTag("home_session_thumbnail")
            ) {
                val previewImageBmp = remember(previewBitmap) { previewBitmap.asImageBitmap() }
                val originalImageBmp = remember(originalBitmap) {
                    originalBitmap?.takeIf { !it.isRecycled }?.asImageBitmap()
                }
                Crossfade(
                    targetState = isPeekingOriginal && originalImageBmp != null,
                    animationSpec = tween(140),
                    label = "home_thumbnail_compare"
                ) { showOriginal ->
                    Image(
                        bitmap = if (showOriginal && originalImageBmp != null) originalImageBmp else previewImageBmp,
                        contentDescription = com.example.util.AppStrings.continueEditing(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Bottom gradient scrim for crisp status pill readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                if (canCompare) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isPeekingOriginal) AccentAmber.copy(alpha = 0.92f)
                                else Color.Black.copy(alpha = 0.70f)
                            )
                            .border(
                                width = 0.75.dp,
                                color = if (isPeekingOriginal) AccentAmber else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isPeekingOriginal) {
                                com.example.util.AppStrings.originalPreviewBadge(lang)
                            } else {
                                com.example.util.AppStrings.editedPreviewBadge(lang)
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = if (isPeekingOriginal) Color.Black else AccentCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Editorial Metadata, Edit Badges & Primary Actions
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Eyebrow + Source / Timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = if (isResumeSession) AccentCyan else AccentPurple,
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = if (isResumeSession) {
                                com.example.util.AppStrings.activeSession(lang)
                            } else {
                                com.example.util.AppStrings.studioWorkspace(lang)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isResumeSession) AccentCyan else AccentPurple,
                            letterSpacing = 0.7.sp,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = metaLine,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Main Title + Last Tab Context
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isResumeSession) {
                            com.example.util.AppStrings.continueEditing(lang)
                        } else {
                            com.example.util.AppStrings.startEditing(lang)
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (activeEditsCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentCyan.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = com.example.util.AppStrings.activeEditsCount(activeEditsCount, lang),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Applied Edit Badges Strip or Clean Hint
                if (editBadges.isNotEmpty()) {
                    val visibleBadges = editBadges.take(3)
                    val overflowCount = editBadges.size - visibleBadges.size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        visibleBadges.forEach { (label, accent) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(0.75.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(7.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (overflowCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(StudioBackground.copy(alpha = 0.7f))
                                    .border(0.75.dp, StudioBorder, RoundedCornerShape(7.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "+$overflowCount",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (isResumeSession) {
                            "${com.example.util.AppStrings.lastEditedInTab(activeTab, lang)} • ${previewBitmap.width}×${previewBitmap.height}"
                        } else {
                            com.example.util.AppStrings.sessionReadySubtitle(lang)
                        },
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Action Row: Primary Continue Pill + Save + Conditional Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentCyan)
                            .bounceClickable(pressedScale = 0.94f, onClick = onResume)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("home_continue_editing_button")
                    ) {
                        Text(
                            text = if (isResumeSession) {
                                com.example.util.AppStrings.continueCta(lang)
                            } else {
                                com.example.util.AppStrings.openStudioCta(lang)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Save Editable Project to Library
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioBackground.copy(alpha = 0.72f))
                            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                            .bounceClickable(pressedScale = 0.90f, onClick = onSaveProject)
                            .testTag("home_active_session_save_project"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = AppStrings.saveProjectBtn(lang),
                            tint = AccentAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Quick Export / Save
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioBackground.copy(alpha = 0.72f))
                            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                            .bounceClickable(pressedScale = 0.90f, onClick = onSave)
                            .testTag("home_active_session_save"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = AppStrings.save(lang),
                            tint = AccentCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Reset All Edits (only shown when edits are active)
                    AnimatedVisibility(visible = activeEditsCount > 0) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioBackground.copy(alpha = 0.72f))
                                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                                .bounceClickable(pressedScale = 0.90f, onClick = onResetEdits)
                                .testTag("home_active_session_reset"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = AppStrings.resetEditsShort(lang),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CameraStudioHeroCard(
    settings: UserSettings,
    lang: com.example.model.AppLanguage,
    onOpenCamera: () -> Unit,
    onOpenCameraSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeAccent = if (settings.cameraCaptureMode == CameraCaptureMode.HDR_STUDIO) AccentAmber else AccentCyan

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        AccentCyan.copy(alpha = 0.16f),
                        StudioCard,
                        AccentPurple.copy(alpha = 0.14f)
                    )
                )
            )
            .border(1.dp, AccentCyan.copy(alpha = 0.36f), RoundedCornerShape(20.dp))
            .bounceClickable(pressedScale = 0.98f, onClick = onOpenCamera)
            .padding(16.dp)
            .testTag("home_camera_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(AccentCyan.copy(alpha = 0.28f), AccentPurple.copy(alpha = 0.24f))
                            )
                        )
                        .border(1.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = AppStrings.cameraCapture(lang),
                        tint = AccentCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = AppStrings.cameraStudioHeroTitle(lang),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.cameraStudioHeroSubtitle(lang),
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onOpenCameraSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_camera_settings_shortcut")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(StudioBackground.copy(alpha = 0.78f))
                        .border(1.dp, StudioBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = AppStrings.cameraSettingsAction(lang),
                        tint = AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CameraHeroTelemetryPill(
                    text = "${settings.cameraCaptureMode.shortBadge} · ${settings.cameraResolutionTier.badge}",
                    accentColor = modeAccent,
                    testTag = "home_camera_telemetry_badge"
                )
                CameraHeroTelemetryPill(
                    text = AppStrings.cameraEnhanceLabel(settings.cameraEnhanceLevel, lang),
                    accentColor = AccentPurple
                )
                if (settings.cameraStamp.hasVisibleEffect) {
                    CameraHeroTelemetryPill(
                        text = AppStrings.cameraShotOnBadge(lang),
                        accentColor = AccentCyan
                    )
                }
                if (settings.cameraQuickReview) {
                    CameraHeroTelemetryPill(
                        text = AppStrings.cameraQuickReviewLabel(lang),
                        accentColor = AccentAmber
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentCyan)
                    .padding(horizontal = 13.dp, vertical = 9.dp)
            ) {
                Text(
                    text = AppStrings.openCameraAction(lang),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CameraHeroTelemetryPill(
    text: String,
    accentColor: Color,
    testTag: String? = null
) {
    Box(
        modifier = Modifier
            .semantics(mergeDescendants = true) {}
            .clip(RoundedCornerShape(8.dp))
            .background(StudioBackground.copy(alpha = 0.72f))
            .border(1.dp, accentColor.copy(alpha = 0.34f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontFamily = MonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.let { if (testTag != null) it.testTag(testTag) else it }
        )
    }
}

@Composable
private fun StudioActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .darkroomSurface(shape = RoundedCornerShape(18.dp))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(34.dp.toPx(), 34.dp.toPx()),
                        radius = 90.dp.toPx()
                    ),
                    center = Offset(34.dp.toPx(), 34.dp.toPx()),
                    radius = 90.dp.toPx()
                )
            }
            .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(accentColor.copy(alpha = 0.16f))
                .border(1.dp, accentColor.copy(alpha = 0.34f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun StudioCompactToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .darkroomSurface(shape = RoundedCornerShape(15.dp))
            .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accentColor.copy(alpha = 0.14f))
                .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun SamplePhotoHomeCard(
    title: String,
    badge: String,
    imageRes: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .darkroomSurface(shape = RoundedCornerShape(18.dp))
            .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom gradient vignette for contrast
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                        )
                    )
            )
            // Badge tag
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AccentCyan,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FeatureBanner(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color
) {
    Row(
        modifier = Modifier
            .width(256.dp)
            .darkroomSurface(shape = RoundedCornerShape(15.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
