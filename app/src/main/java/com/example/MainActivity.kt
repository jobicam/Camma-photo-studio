package com.example

import android.app.Activity
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.security.AppLockManager
import com.example.ui.HomeScreen
import com.example.ui.PhotoEditorScreen
import com.example.ui.SettingsScreen
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.IntroLoadingScreen
import com.example.ui.components.StudioLockScreen
import com.example.ui.components.StudioMotion
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.AppScreen
import com.example.viewmodel.PhotoEditorViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: PhotoEditorViewModel by viewModels()
    private var volumeShutterNonce by mutableIntStateOf(0)
    private var wentToBackground = false

    override fun onStart() {
        super.onStart()
        if (wentToBackground) {
            wentToBackground = false
            viewModel.lockStudioIfEnabled()
        }
    }

    override fun onResume() {
        super.onResume()
        // If an external dialog/share sheet only triggered onPause() without onStop(),
        // clear the one-shot flag so future real background transitions still lock.
        viewModel.clearBackgroundLockSuppression()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            wentToBackground = true
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (viewModel.uiState.value.isCameraOpen &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            if (event?.repeatCount == 0) {
                volumeShutterNonce += 1
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (viewModel.uiState.value.isCameraOpen &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CammaTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var visibleStatus by remember { mutableStateOf<String?>(null) }
                var bannerSequence by remember { mutableLongStateOf(0L) }
                var activeBiometricCancel by remember { mutableStateOf<CancellationSignal?>(null) }
                var lockPromptAttempted by remember(uiState.isAppLocked) { mutableStateOf(false) }

                val cameraGalleryLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri: Uri? ->
                    if (uri != null) {
                        viewModel.loadFromUri(uri)
                    }
                }

                val legacyCredentialLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        viewModel.unlockStudio()
                    }
                }

                val launchSystemUnlock = remember(uiState.settings.appLanguage, uiState.hasStudioPin) {
                    {
                        val lang = uiState.settings.appLanguage
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            activeBiometricCancel?.cancel()
                            activeBiometricCancel = AppLockManager.launchBiometricPrompt(
                                activity = this@MainActivity,
                                title = AppStrings.lockScreenBioPromptTitle(lang),
                                subtitle = AppStrings.lockScreenBioPromptSub(lang),
                                fallbackLabel = AppStrings.lockScreenUsePin(lang),
                                hasCustomPin = uiState.hasStudioPin,
                                onSuccess = {
                                    activeBiometricCancel = null
                                    viewModel.unlockStudio()
                                },
                                onFallbackPin = {
                                    activeBiometricCancel = null
                                },
                                onError = { _ ->
                                    activeBiometricCancel = null
                                }
                            )
                        } else {
                            val credentialIntent = AppLockManager.createLegacyCredentialConfirmIntent(
                                context = this@MainActivity,
                                title = AppStrings.lockScreenBioPromptTitle(lang),
                                subtitle = AppStrings.lockScreenBioPromptSub(lang)
                            )
                            if (credentialIntent != null) {
                                viewModel.suppressNextBackgroundLock()
                                legacyCredentialLauncher.launch(credentialIntent)
                            }
                        }
                    }
                }

                LaunchedEffect(uiState.isAppLocked, uiState.settings.biometricUnlockEnabled) {
                    if (uiState.isAppLocked &&
                        !lockPromptAttempted &&
                        uiState.settings.biometricUnlockEnabled &&
                        AppLockManager.isBiometricHardwareEnrolled(this@MainActivity)
                    ) {
                        lockPromptAttempted = true
                        delay(120L)
                        launchSystemUnlock()
                    }
                }

                LaunchedEffect(uiState.statusMessage, uiState.statusMessageId) {
                    val msg = uiState.statusMessage
                    if (msg != null) {
                        visibleStatus = msg
                        bannerSequence += 1L
                        viewModel.clearStatusMessage()
                    }
                }

                LaunchedEffect(bannerSequence) {
                    if (bannerSequence > 0L) {
                        delay(2400L)
                        visibleStatus = null
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isCompactHeight = maxHeight < 480.dp
                    Crossfade(
                        targetState = !uiState.hasCompletedIntro,
                        animationSpec = tween(durationMillis = 320),
                        label = "intro_to_studio_crossfade"
                    ) { showingIntro ->
                        if (showingIntro) {
                            IntroLoadingScreen(
                                isWorkspaceReady = uiState.isWorkspaceWarmedUp,
                                areLutsLoaded = uiState.areLutsLoaded,
                                areProjectsLoaded = uiState.areProjectsLoaded,
                                isSampleEngineReady = uiState.isSampleEngineReady,
                                lang = uiState.settings.appLanguage,
                                onFinished = { viewModel.completeIntro() },
                                onOpenCamera = {
                                    viewModel.completeIntro()
                                    viewModel.openCamera()
                                },
                                onOpenEditor = {
                                    viewModel.completeIntro()
                                    viewModel.navigateTo(AppScreen.EDITOR)
                                },
                                onOpenCollage = {
                                    viewModel.completeIntro()
                                    viewModel.openCollageModal()
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AnimatedContent(
                                targetState = uiState.currentScreen,
                                transitionSpec = {
                                    val forward = targetState != AppScreen.HOME
                                    val slideIn = slideInHorizontally(
                                        animationSpec = StudioMotion.SlideSpring
                                    ) { fullWidth -> if (forward) fullWidth / 10 else -fullWidth / 10 }
                                    val slideOut = slideOutHorizontally(
                                        animationSpec = tween(StudioMotion.FADE_OUT_MS)
                                    ) { fullWidth -> if (forward) -fullWidth / 12 else fullWidth / 12 }
                                    (fadeIn(tween(220)) + slideIn) togetherWith (fadeOut(tween(StudioMotion.FADE_OUT_MS)) + slideOut)
                                },
                                modifier = Modifier.fillMaxSize(),
                                label = "screen_animated_transition"
                            ) { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    AppScreen.EDITOR -> PhotoEditorScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    AppScreen.SETTINGS -> SettingsScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    // Full-bleed Camera Studio hosted above screen navigation so rotations never pop back to Home
                    AnimatedVisibility(
                        visible = uiState.isCameraOpen && !uiState.isAppLocked,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(150))
                    ) {
                        CameraCaptureView(
                            onPhotoCaptured = { bitmap, preset, intensity, stamp ->
                                viewModel.loadCapturedBitmap(bitmap, preset, intensity, stamp)
                            },
                            onClose = { viewModel.closeCamera() },
                            defaultFrontCamera = uiState.settings.defaultFrontCamera,
                            defaultMirrorFrontCamera = uiState.settings.mirrorFrontCamera,
                            defaultCaptureMode = uiState.settings.cameraCaptureMode,
                            defaultEnhanceLevel = uiState.settings.cameraEnhanceLevel,
                            defaultWhiteBalance = uiState.settings.cameraWhiteBalance,
                            defaultResolutionTier = uiState.settings.cameraResolutionTier,
                            defaultQuickReviewEnabled = uiState.settings.cameraQuickReview,
                            defaultGridMode = if (uiState.settings.showGridOverlay) {
                                com.example.model.CameraGridMode.RULE_OF_THIRDS
                            } else {
                                com.example.model.CameraGridMode.OFF
                            },
                            defaultBeautyIntensity = uiState.settings.cameraBeautyIntensity,
                            volumeShutterTrigger = volumeShutterNonce,
                            onMirrorFrontCameraChanged = { mirror ->
                                viewModel.updateSettings { it.copy(mirrorFrontCamera = mirror) }
                            },
                            defaultCameraStamp = uiState.settings.cameraStamp,
                            onCameraStampChanged = { stamp ->
                                viewModel.updateSettings { it.copy(cameraStamp = stamp) }
                            },
                            onCaptureModeChanged = { mode ->
                                viewModel.updateSettings { it.copy(cameraCaptureMode = mode) }
                            },
                            onEnhanceLevelChanged = { level ->
                                viewModel.updateSettings { it.copy(cameraEnhanceLevel = level) }
                            },
                            onWhiteBalanceChanged = { wb ->
                                viewModel.updateSettings { it.copy(cameraWhiteBalance = wb) }
                            },
                            onResolutionTierChanged = { tier ->
                                viewModel.updateSettings { it.copy(cameraResolutionTier = tier) }
                            },
                            onQuickReviewChanged = { review ->
                                viewModel.updateSettings { it.copy(cameraQuickReview = review) }
                            },
                            onGridModeChanged = { mode ->
                                viewModel.updateSettings {
                                    it.copy(showGridOverlay = mode != com.example.model.CameraGridMode.OFF)
                                }
                            },
                            onBeautyIntensityChanged = { beauty ->
                                viewModel.updateSettings { it.copy(cameraBeautyIntensity = beauty) }
                            },
                            favoritePresetIds = uiState.settings.favoritePresetIds,
                            onToggleFavoritePreset = { presetId ->
                                viewModel.toggleFavoritePreset(presetId)
                            },
                            onSavePhotoDirectly = { bitmap, preset, intensity, stamp ->
                                viewModel.saveCameraCaptureDirectly(bitmap, preset, intensity, stamp)
                            },
                            onOpenGallery = {
                                viewModel.closeCamera()
                                if (uiState.currentScreen == AppScreen.EDITOR) {
                                    viewModel.openEditorPhotoPicker()
                                } else {
                                    viewModel.suppressNextBackgroundLock()
                                    try {
                                        cameraGalleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    } catch (e: Exception) {
                                        viewModel.clearBackgroundLockSuppression()
                                        throw e
                                    }
                                }
                            },
                            onSuppressNextBackgroundLock = { viewModel.suppressNextBackgroundLock() },
                            lang = uiState.settings.appLanguage,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.isAppLocked,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(180))
                    ) {
                        BackHandler(enabled = uiState.isAppLocked) {
                            moveTaskToBack(true)
                        }
                        StudioLockScreen(
                            hasCustomPin = uiState.hasStudioPin,
                            biometricAvailable = AppLockManager.canUseSystemUnlock(this@MainActivity),
                            biometricEnabled = uiState.settings.biometricUnlockEnabled,
                            hapticFeedback = uiState.settings.hapticFeedback,
                            lang = uiState.settings.appLanguage,
                            onRequestBiometricUnlock = { launchSystemUnlock() },
                            onUnlocked = { viewModel.unlockStudio() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    StudioStatusBanner(
                        message = visibleStatus,
                        onDismiss = { visibleStatus = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(
                                WindowInsets.statusBars
                                    .union(WindowInsets.displayCutout)
                                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                            .padding(
                                top = if (isCompactHeight) 28.dp else 56.dp,
                                start = 16.dp,
                                end = 16.dp
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioStatusBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically(animationSpec = StudioMotion.SlideSpring) { -it / 2 },
        exit = fadeOut(tween(160)) + slideOutVertically(animationSpec = tween(160)) { -it / 2 },
        modifier = modifier
    ) {
        val text = message ?: ""
        Row(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(StudioSurface.copy(alpha = 0.94f))
                .border(1.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("studio_status_banner"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AccentCyan.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(13.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

