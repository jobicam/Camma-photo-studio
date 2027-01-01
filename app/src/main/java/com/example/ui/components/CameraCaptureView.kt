package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CaptureRequest
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.media.MediaActionSound
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.OrientationEventListener
import android.view.Surface
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalZeroShutterLag
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraBeautyMode
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraFlashMode
import com.example.model.CameraFocusMode
import com.example.model.CameraFocusPoint
import com.example.model.CameraFocusStatus
import com.example.model.CameraGridMode
import com.example.model.CameraResolutionTier
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.CameraWhiteBalance
import com.example.model.FilterCategory
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.processing.BitmapProcessor
import com.example.processing.CameraBeautyProcessor
import com.example.processing.CameraPhotoQualityProcessor
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.DarkroomGlassStrong
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalCamera2Interop::class)
private fun applyLiveCamera2Options(
    camera: Camera,
    whiteBalance: CameraWhiteBalance,
    focusMode: CameraFocusMode,
    isAfSupported: Boolean
) {
    val c2Control = Camera2CameraControl.from(camera.cameraControl)
    c2Control.setCaptureRequestOptions(
        CaptureRequestOptions.Builder()
            .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, whiteBalance.awbMetadataMode)
            .setCaptureRequestOption(
                CaptureRequest.CONTROL_AF_MODE,
                CameraStudioUtils.autoFocusControlMode(focusMode, isAfSupported)
            )
            .build()
    )
}

private data class PendingCameraShot(
    val bitmap: Bitmap,
    val preset: FilterPreset,
    val intensity: Float,
    val stamp: StudioStampState,
    val captureMode: CameraCaptureMode = CameraCaptureMode.MAX_QUALITY,
    val beautyIntensity: Float = 0f
)

private val StudioStampSaver = listSaver<StudioStampState, Any?>(
    save = {
        listOf(
            it.style.name,
            it.label,
            it.position.name,
            it.color.name,
            it.includeDate
        )
    },
    restore = { saved ->
        StudioStampState(
            style = StudioStampStyle.values().firstOrNull { it.name == saved.getOrNull(0) as? String }
                ?: StudioStampStyle.NONE,
            label = (saved.getOrNull(1) as? String) ?: StudioStampState.DEFAULT_STAMP_LABEL,
            position = com.example.model.StampPosition.values().firstOrNull { it.name == saved.getOrNull(2) as? String }
                ?: com.example.model.StampPosition.BOTTOM_LEFT,
            color = com.example.model.StampInkColor.values().firstOrNull { it.name == saved.getOrNull(3) as? String }
                ?: com.example.model.StampInkColor.WHITE,
            includeDate = (saved.getOrNull(4) as? Boolean) ?: true
        )
    }
)

private fun resolveDisplayRotation(
    context: Context,
    previewView: PreviewView,
    isLandscapeConfig: Boolean
): Int {
    previewView.display?.rotation?.let { return it }
    val defaultDisplayRotation = runCatching {
        ContextCompat.getDisplayOrDefault(context).rotation
    }.getOrNull()
    if (defaultDisplayRotation != null) return defaultDisplayRotation
    return if (isLandscapeConfig) Surface.ROTATION_90 else Surface.ROTATION_0
}

@OptIn(ExperimentalCamera2Interop::class, ExperimentalZeroShutterLag::class)
private fun buildProPreviewUseCase(
    initialRotation: Int,
    aspectRatio: CameraAspectRatio,
    whiteBalance: CameraWhiteBalance,
    focusMode: CameraFocusMode,
    isAfSupported: Boolean = true,
    enableStabilization: Boolean,
    isNightMode: Boolean = false,
    surfaceProvider: Preview.SurfaceProvider
): Preview {
    val aspectStrategy = if (aspectRatio == CameraAspectRatio.RATIO_16_9) {
        AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
    } else {
        AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
    }
    val builder = Preview.Builder()
        .setTargetRotation(initialRotation)
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setAspectRatioStrategy(aspectStrategy)
                .build()
        )
    if (enableStabilization) {
        runCatching { builder.setPreviewStabilizationEnabled(true) }
    }
    runCatching {
        val extender = Camera2Interop.Extender(builder)
            .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, whiteBalance.awbMetadataMode)
            .setCaptureRequestOption(
                CaptureRequest.CONTROL_AF_MODE,
                CameraStudioUtils.autoFocusControlMode(focusMode, isAfSupported)
            )
        if (isNightMode) {
            extender.setCaptureRequestOption(
                CaptureRequest.NOISE_REDUCTION_MODE,
                CaptureRequest.NOISE_REDUCTION_MODE_HIGH_QUALITY
            )
        }
    }
    return builder.build().also { it.setSurfaceProvider(surfaceProvider) }
}

@OptIn(ExperimentalCamera2Interop::class, ExperimentalZeroShutterLag::class)
private fun buildProImageCaptureUseCase(
    initialRotation: Int,
    captureFlash: Int,
    captureMode: CameraCaptureMode,
    aspectRatio: CameraAspectRatio,
    whiteBalance: CameraWhiteBalance,
    focusMode: CameraFocusMode,
    isAfSupported: Boolean = true,
    allowZsl: Boolean = true,
    allowExtendedCamera2: Boolean = true
): ImageCapture {
    val aspectStrategy = if (aspectRatio == CameraAspectRatio.RATIO_16_9) {
        AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
    } else {
        AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
    }
    val resolutionSelector = ResolutionSelector.Builder()
        .setAspectRatioStrategy(aspectStrategy)
        .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
        .build()

    val resolvedCaptureMode = when (captureMode) {
        CameraCaptureMode.MAX_QUALITY,
        CameraCaptureMode.HDR_STUDIO,
        CameraCaptureMode.NIGHT -> ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        CameraCaptureMode.FAST_ZSL -> if (allowZsl) {
            ImageCapture.CAPTURE_MODE_ZERO_SHUTTER_LAG
        } else {
            ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }
    }

    val builder = ImageCapture.Builder()
        .setCaptureMode(resolvedCaptureMode)
        .setFlashMode(captureFlash)
        .setTargetRotation(initialRotation)
        .setResolutionSelector(resolutionSelector)
        .setJpegQuality(if (captureMode == CameraCaptureMode.FAST_ZSL) 92 else 96)

    runCatching {
        val extender = Camera2Interop.Extender(builder)
            .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, whiteBalance.awbMetadataMode)
            .setCaptureRequestOption(
                CaptureRequest.CONTROL_AF_MODE,
                CameraStudioUtils.autoFocusControlMode(focusMode, isAfSupported)
            )
        if (allowExtendedCamera2 && captureMode != CameraCaptureMode.FAST_ZSL) {
            extender
                .setCaptureRequestOption(CaptureRequest.EDGE_MODE, CaptureRequest.EDGE_MODE_HIGH_QUALITY)
                .setCaptureRequestOption(
                    CaptureRequest.NOISE_REDUCTION_MODE,
                    CaptureRequest.NOISE_REDUCTION_MODE_HIGH_QUALITY
                )
                .setCaptureRequestOption(
                    CaptureRequest.COLOR_CORRECTION_ABERRATION_MODE,
                    CaptureRequest.COLOR_CORRECTION_ABERRATION_MODE_HIGH_QUALITY
                )
                .setCaptureRequestOption(
                    CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE,
                    CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON
                )
            if (captureMode == CameraCaptureMode.HDR_STUDIO) {
                extender
                    .setCaptureRequestOption(
                        CaptureRequest.CONTROL_MODE,
                        CaptureRequest.CONTROL_MODE_USE_SCENE_MODE
                    )
                    .setCaptureRequestOption(
                        CaptureRequest.CONTROL_SCENE_MODE,
                        CaptureRequest.CONTROL_SCENE_MODE_HDR
                    )
            } else if (captureMode == CameraCaptureMode.NIGHT) {
                extender
                    .setCaptureRequestOption(
                        CaptureRequest.CONTROL_MODE,
                        CaptureRequest.CONTROL_MODE_USE_SCENE_MODE
                    )
                    .setCaptureRequestOption(
                        CaptureRequest.CONTROL_SCENE_MODE,
                        CaptureRequest.CONTROL_SCENE_MODE_NIGHT
                    )
            }
        }
    }
    return builder.build()
}

@Composable
fun CameraCaptureView(
    onPhotoCaptured: (Bitmap, FilterPreset, Float, StudioStampState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    defaultFrontCamera: Boolean = false,
    defaultMirrorFrontCamera: Boolean = true,
    defaultCameraStamp: StudioStampState = StudioStampState(),
    defaultCaptureMode: CameraCaptureMode = CameraCaptureMode.MAX_QUALITY,
    defaultEnhanceLevel: CameraEnhanceLevel = CameraEnhanceLevel.NATURAL,
    defaultWhiteBalance: CameraWhiteBalance = CameraWhiteBalance.AUTO,
    defaultResolutionTier: CameraResolutionTier = CameraResolutionTier.ULTRA_4K,
    defaultQuickReviewEnabled: Boolean = false,
    defaultGridMode: CameraGridMode = CameraGridMode.OFF,
    defaultBeautyIntensity: Float = 0f,
    volumeShutterTrigger: Int = 0,
    onMirrorFrontCameraChanged: ((Boolean) -> Unit)? = null,
    onCameraStampChanged: ((StudioStampState) -> Unit)? = null,
    onCaptureModeChanged: ((CameraCaptureMode) -> Unit)? = null,
    onEnhanceLevelChanged: ((CameraEnhanceLevel) -> Unit)? = null,
    onWhiteBalanceChanged: ((CameraWhiteBalance) -> Unit)? = null,
    onResolutionTierChanged: ((CameraResolutionTier) -> Unit)? = null,
    onQuickReviewChanged: ((Boolean) -> Unit)? = null,
    onGridModeChanged: ((CameraGridMode) -> Unit)? = null,
    onBeautyIntensityChanged: ((Float) -> Unit)? = null,
    onSavePhotoDirectly: (suspend (Bitmap, FilterPreset, Float, StudioStampState) -> Result<*>)? = null,
    onOpenGallery: (() -> Unit)? = null,
    onSuppressNextBackgroundLock: (() -> Unit)? = null,
    favoritePresetIds: Set<String> = emptySet(),
    onToggleFavoritePreset: ((String) -> Unit)? = null,
    lang: AppLanguage = AppLanguage.SYSTEM
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, AppStrings.cameraPermToast(lang), Toast.LENGTH_SHORT).show()
        }
    }

    // Automatically recover camera preview when returning from Android System Settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        BackHandler { onClose() }
        // Permission Request Fallback Screen (adaptive & scrollable in landscape)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(StudioBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(StudioCard, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = AppStrings.cameraPermTitle(lang),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = AppStrings.cameraPermDesc(lang),
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(AppStrings.grantPermission(lang), color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onSuppressNextBackgroundLock?.invoke()
                        runCatching {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_camera_app_settings_button")
                ) {
                    Text(AppStrings.openAppSettings(lang), color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cancel_camera_button")
                ) {
                    Text(AppStrings.cancel(lang), color = TextSecondary)
                }
            }
        }
        return
    }

    // Core CameraX State (preserved across Android 17 rotations & multi-window resizes)
    val configuration = LocalConfiguration.current
    val isLandscapeConfig = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val initialLens = if (defaultFrontCamera) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
    var lensFacing by rememberSaveable(defaultFrontCamera) { mutableIntStateOf(initialLens) }
    var flashMode by rememberSaveable { mutableStateOf(CameraFlashMode.OFF) }
    var previewUseCase by remember { mutableStateOf<Preview?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var captureSessionToken by remember { mutableIntStateOf(0) }
    var viewfinderSize by remember { mutableStateOf(IntSize.Zero) }
    var lastPhysicalRotation by remember { mutableStateOf<Int?>(null) }
    var availableBackCamera by remember { mutableStateOf(true) }
    var availableFrontCamera by remember { mutableStateOf(true) }
    var cameraAvailabilityResolved by remember { mutableStateOf(false) }

    // Pro Controls & Shot-On Stamp State
    var showProDrawer by rememberSaveable { mutableStateOf(false) }
    var showStampDrawer by rememberSaveable { mutableStateOf(false) }
    var cameraStamp by rememberSaveable(defaultCameraStamp, stateSaver = StudioStampSaver) {
        mutableStateOf(
            defaultCameraStamp.copy(
                label = StudioStampState.resolveCameraStampLabel(defaultCameraStamp.label, context)
            )
        )
    }
    var aspectRatio by rememberSaveable { mutableStateOf(CameraAspectRatio.FULL) }
    var timerMode by rememberSaveable { mutableStateOf(CameraTimerMode.OFF) }
    var gridMode by rememberSaveable { mutableStateOf(defaultGridMode) }
    var lastExternalGrid by remember { mutableStateOf(defaultGridMode) }
    LaunchedEffect(defaultGridMode) {
        if (defaultGridMode != lastExternalGrid) {
            lastExternalGrid = defaultGridMode
            if (defaultGridMode == CameraGridMode.OFF) {
                gridMode = CameraGridMode.OFF
            } else if (gridMode == CameraGridMode.OFF) {
                gridMode = defaultGridMode
            }
        }
    }
    var mirrorFrontCamera by rememberSaveable(defaultMirrorFrontCamera) { mutableStateOf(defaultMirrorFrontCamera) }
    var quickReviewEnabled by rememberSaveable(defaultQuickReviewEnabled) { mutableStateOf(defaultQuickReviewEnabled) }
    var captureMode by rememberSaveable(defaultCaptureMode) { mutableStateOf(defaultCaptureMode) }
    var enhanceLevel by rememberSaveable(defaultEnhanceLevel) { mutableStateOf(defaultEnhanceLevel) }
    var whiteBalance by rememberSaveable(defaultWhiteBalance) { mutableStateOf(defaultWhiteBalance) }
    var resolutionTier by rememberSaveable(defaultResolutionTier) { mutableStateOf(defaultResolutionTier) }
    var focusMode by rememberSaveable { mutableStateOf(CameraFocusMode.CONTINUOUS_AF) }
    var beautyIntensity by rememberSaveable(defaultBeautyIntensity) {
        mutableFloatStateOf(defaultBeautyIntensity.coerceIn(0f, 1f))
    }
    val beautyMode = remember(beautyIntensity) { CameraBeautyMode.fromIntensity(beautyIntensity) }
    var showBeautyQuickSlider by rememberSaveable { mutableStateOf(false) }
    var previousNonNightCaptureMode by rememberSaveable {
        mutableStateOf(
            if (defaultCaptureMode == CameraCaptureMode.NIGHT) CameraCaptureMode.MAX_QUALITY else defaultCaptureMode
        )
    }
    var previousNonNightEnhanceLevel by rememberSaveable {
        mutableStateOf(
            if (defaultEnhanceLevel == CameraEnhanceLevel.NIGHT_CLEAN) CameraEnhanceLevel.NATURAL else defaultEnhanceLevel
        )
    }
    var ambientLuma by remember { mutableFloatStateOf(128f) }
    val isLowLightScene = remember(ambientLuma) { CameraStudioUtils.isLowLightLuma(ambientLuma) }
    var isDeviceSteady by remember { mutableStateOf(true) }
    var isCapturingNightFrame by remember { mutableStateOf(false) }
    var isAfSupported by remember { mutableStateOf(true) }
    var horizonRollDegrees by remember { mutableStateOf<Float?>(null) }
    var wasHorizonAligned by remember { mutableStateOf(false) }

    // Optical Zoom & Hardware Exposure State (scoped cleanly per lens)
    var zoomRatio by rememberSaveable(lensFacing) { mutableFloatStateOf(1.0f) }
    var minZoomRatio by remember { mutableFloatStateOf(1.0f) }
    var maxZoomRatio by remember { mutableFloatStateOf(4.0f) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var exposureSupported by remember { mutableStateOf(false) }
    var exposureIndex by rememberSaveable(lensFacing) { mutableIntStateOf(0) }
    var exposureMin by remember { mutableIntStateOf(0) }
    var exposureMax by remember { mutableIntStateOf(0) }
    var exposureStep by remember { mutableFloatStateOf(0.33f) }

    // Interactive Gesture & Capture Feedback State
    var focusPoint by remember { mutableStateOf<CameraFocusPoint?>(null) }
    var focusRequestToken by remember { mutableIntStateOf(0) }
    var countdownSeconds by remember { mutableIntStateOf(0) }
    var showFrontScreenFlash by remember { mutableStateOf(false) }
    var showShutterBlink by remember { mutableStateOf(false) }
    var pendingProcessingJobs by remember { mutableIntStateOf(0) }
    var latestShotSequence by remember { mutableLongStateOf(0L) }
    var lastCompletedShotSequence by remember { mutableLongStateOf(0L) }
    var isSavingReviewPhoto by remember { mutableStateOf(false) }
    var lensSwitchTurns by remember { mutableIntStateOf(0) }
    var pendingReviewShot by remember { mutableStateOf<PendingCameraShot?>(null) }
    var lastShotThumbnail by remember { mutableStateOf<Bitmap?>(null) }

    // Selected Filter Look (applied cleanly in Quick Review & Editor without live viewfinder frame overhead)
    var selectedCategory by rememberSaveable { mutableStateOf(FilterCategory.ALL) }
    var showFavoritesOnly by rememberSaveable { mutableStateOf(false) }
    var selectedPresetId by rememberSaveable { mutableStateOf(FilterPresets.NONE.id) }
    val selectedPreset = remember(selectedPresetId) {
        FilterPresets.ALL_PRESETS.firstOrNull { it.id == selectedPresetId } ?: FilterPresets.NONE
    }
    var filterIntensity by rememberSaveable { mutableFloatStateOf(1.0f) }
    var showFilterStrip by rememberSaveable { mutableStateOf(true) }
    var isViewActive by remember { mutableStateOf(true) }

    val updateSessionThumbnail: (Bitmap) -> Unit = { source ->
        if (!source.isRecycled && source.width > 1 && source.height > 1) {
            try {
                val scaled = BitmapProcessor.downscaleIfNeeded(source, 160)
                val safeThumb = if (scaled === source) {
                    source.copy(source.config ?: Bitmap.Config.ARGB_8888, false)
                } else {
                    scaled
                }
                if (safeThumb != null) {
                    val oldThumb = lastShotThumbnail
                    lastShotThumbnail = safeThumb
                    if (oldThumb != null && oldThumb !== safeThumb && !oldThumb.isRecycled) {
                        oldThumb.recycle()
                    }
                }
            } catch (_: OutOfMemoryError) {
                // Skip optional thumbnail refresh cleanly when memory is tight
            }
        }
    }

    // Cancel active countdowns, fill-flash, and torch cleanly whenever app goes to background
    DisposableEffect(lifecycleOwner) {
        val pauseObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                countdownSeconds = 0
                showFrontScreenFlash = false
                showShutterBlink = false
                runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(pauseObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(pauseObserver)
        }
    }

    BackHandler {
        when {
            isSavingReviewPhoto -> Unit
            pendingReviewShot != null -> {
                val bmp = pendingReviewShot?.bitmap
                pendingReviewShot = null
                if (bmp != null && !bmp.isRecycled) bmp.recycle()
            }
            countdownSeconds > 0 -> countdownSeconds = 0
            showStampDrawer -> showStampDrawer = false
            showProDrawer -> showProDrawer = false
            else -> onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isViewActive = false
            captureSessionToken += 1
            isCapturing = false
            pendingProcessingJobs = 0
            showFrontScreenFlash = false
            showShutterBlink = false
            val pending = pendingReviewShot?.bitmap
            pendingReviewShot = null
            if (!isSavingReviewPhoto && pending != null && !pending.isRecycled) {
                pending.recycle()
            }
            val thumb = lastShotThumbnail
            lastShotThumbnail = null
            if (thumb != null && !thumb.isRecycled) thumb.recycle()
        }
    }

    // Parallel non-blocking shutter flash feedback
    LaunchedEffect(showShutterBlink) {
        if (showShutterBlink) {
            delay(85L)
            showShutterBlink = false
        }
    }

    // Temporarily boost window brightness for effective front-camera fill flash and always restore
    val hostWindow = remember(context) { context.findActivity()?.window }
    val savedScreenBrightness = remember(hostWindow) {
        hostWindow?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    LaunchedEffect(showFrontScreenFlash, hostWindow) {
        val window = hostWindow ?: return@LaunchedEffect
        runCatching {
            val lp = window.attributes
            lp.screenBrightness = if (showFrontScreenFlash) {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
            } else {
                savedScreenBrightness
            }
            window.attributes = lp
        }
    }
    DisposableEffect(hostWindow) {
        onDispose {
            val window = hostWindow ?: return@onDispose
            runCatching {
                val lp = window.attributes
                lp.screenBrightness = savedScreenBrightness
                window.attributes = lp
            }
        }
    }

    // Preload native camera shutter sound cleanly and release on dispose
    val shutterSound = remember { runCatching { MediaActionSound() }.getOrNull() }
    var shutterSoundReady by remember { mutableStateOf(false) }
    LaunchedEffect(shutterSound) {
        val sound = shutterSound ?: return@LaunchedEffect
        val loaded = withContext(Dispatchers.Default) {
            runCatching {
                sound.load(MediaActionSound.SHUTTER_CLICK)
                true
            }.getOrDefault(false)
        }
        shutterSoundReady = loaded
    }
    DisposableEffect(shutterSound) {
        onDispose {
            runCatching { shutterSound?.release() }
        }
    }

    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val processingExecutor = remember { Executors.newFixedThreadPool(2) }
    DisposableEffect(captureExecutor, analysisExecutor, processingExecutor) {
        onDispose {
            captureExecutor.shutdownNow()
            analysisExecutor.shutdownNow()
            processingExecutor.shutdown()
        }
    }

    val categoryPresets = remember(selectedCategory, showFavoritesOnly, favoritePresetIds) {
        when {
            showFavoritesOnly -> {
                val favs = FilterPresets.ALL_PRESETS.filter { it.id in favoritePresetIds }
                if (favs.isEmpty()) listOf(FilterPresets.NONE) else listOf(FilterPresets.NONE) + favs
            }
            selectedCategory == FilterCategory.ALL -> FilterPresets.ALL_PRESETS
            else -> listOf(FilterPresets.NONE) + FilterPresets.ALL_PRESETS.filter { it.category == selectedCategory }
        }
    }

    val zoomPresets = remember(minZoomRatio, maxZoomRatio) {
        CameraStudioUtils.buildZoomPresets(minZoomRatio, maxZoomRatio)
    }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val applyZoomRatio: (Float) -> Unit = { target ->
        val clamped = target.coerceIn(minZoomRatio, maxZoomRatio)
        zoomRatio = clamped
        boundCamera?.cameraControl?.setZoomRatio(clamped)
    }

    val applyExposureIndex: (Int) -> Unit = { targetIndex ->
        val clamped = targetIndex.coerceIn(exposureMin, exposureMax)
        exposureIndex = clamped
        val effectiveBias = CameraStudioUtils.resolveNightPreviewExposureBias(
            userExposureIndex = clamped,
            exposureMin = exposureMin,
            exposureMax = exposureMax,
            exposureStep = exposureStep,
            isNightMode = captureMode == CameraCaptureMode.NIGHT,
            isLowLight = isLowLightScene
        )
        boundCamera?.cameraControl?.setExposureCompensationIndex(effectiveBias)
    }

    // Automatically balance dark viewfinder exposure in Night Mode without overriding manual EV
    LaunchedEffect(captureMode, isLowLightScene, exposureIndex, exposureSupported, exposureMin, exposureMax, exposureStep, boundCamera) {
        val cam = boundCamera ?: return@LaunchedEffect
        if (!exposureSupported) return@LaunchedEffect
        val effectiveBias = CameraStudioUtils.resolveNightPreviewExposureBias(
            userExposureIndex = exposureIndex,
            exposureMin = exposureMin,
            exposureMax = exposureMax,
            exposureStep = exposureStep,
            isNightMode = captureMode == CameraCaptureMode.NIGHT,
            isLowLight = isLowLightScene
        )
        runCatching { cam.cameraControl.setExposureCompensationIndex(effectiveBias) }
    }

    // Auto-clear tap-to-focus reticle using status-aware dwell timing (locked stays visible)
    LaunchedEffect(focusPoint?.timestampMs, focusPoint?.status) {
        val currentPoint = focusPoint ?: return@LaunchedEffect
        val clearDelay = CameraStudioUtils.focusClearDelayMs(currentPoint.status) ?: return@LaunchedEffect
        val ts = currentPoint.timestampMs
        delay(clearDelay)
        if (focusPoint?.timestampMs == ts && !currentPoint.isAeAfLocked) {
            focusPoint = null
        }
    }

    // Live White Balance & AF Mode updates without tearing down CameraX session
    LaunchedEffect(whiteBalance, focusMode, isAfSupported, boundCamera) {
        val cam = boundCamera ?: return@LaunchedEffect
        runCatching {
            applyLiveCamera2Options(cam, whiteBalance, focusMode, isAfSupported)
        }
    }

    // Live Digital Horizon Level sensor when Grid is set to Level
    DisposableEffect(gridMode, hasCameraPermission, context, previewView, isLandscapeConfig) {
        if (!hasCameraPermission || gridMode != CameraGridMode.CROSSHAIR) {
            horizonRollDegrees = null
            wasHorizonAligned = false
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || accelSensor == null) {
            horizonRollDegrees = 0f
            return@DisposableEffect onDispose {}
        }
        var smoothedRoll: Float? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val displayRot = resolveDisplayRotation(context, previewView, isLandscapeConfig)
                val rawRoll = CameraStudioUtils.computeHorizonRollDegrees(
                    ax = event.values[0],
                    ay = event.values[1],
                    az = event.values[2],
                    displayRotation = displayRot
                )
                if (rawRoll == null) {
                    horizonRollDegrees = null
                    wasHorizonAligned = false
                } else {
                    val next = smoothedRoll?.let { prev -> prev + 0.22f * (rawRoll - prev) } ?: rawRoll
                    smoothedRoll = next
                    horizonRollDegrees = next
                    val alignedNow = CameraStudioUtils.isHorizonLevel(next)
                    if (alignedNow && !wasHorizonAligned) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    wasHorizonAligned = alignedNow
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
            horizonRollDegrees = null
            wasHorizonAligned = false
        }
    }

    // Handheld stability monitor for Night Mode & Low-Light capture indicator
    DisposableEffect(captureMode, isLowLightScene, hasCameraPermission, context) {
        if (!hasCameraPermission || (captureMode != CameraCaptureMode.NIGHT && !isLowLightScene)) {
            isDeviceSteady = true
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || accelSensor == null) {
            isDeviceSteady = true
            return@DisposableEffect onDispose {}
        }
        var lastMag: Float? = null
        var smoothedDelta = 0f
        val steadyListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val (mag, delta) = CameraStudioUtils.computeAccelerationDelta(ax, ay, az, lastMag)
                lastMag = mag
                smoothedDelta = smoothedDelta * 0.65f + delta * 0.35f
                isDeviceSteady = CameraStudioUtils.isCameraSteady(smoothedDelta)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sensorManager.registerListener(steadyListener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(steadyListener) }
            isDeviceSteady = true
        }
    }

    // Sync Flash & Torch mode with bound CameraX session
    LaunchedEffect(flashMode, imageCapture, boundCamera, lensFacing, hasFlashUnit) {
        val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
        val captureFlash = when (flashMode) {
            CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
            CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            CameraFlashMode.ON, CameraFlashMode.TORCH -> ImageCapture.FLASH_MODE_ON
        }
        imageCapture?.flashMode = captureFlash
        val enableTorch = !isFront && hasFlashUnit && flashMode == CameraFlashMode.TORCH
        runCatching { boundCamera?.cameraControl?.enableTorch(enableTorch) }
    }

    // Keep Preview aligned with display rotation while driving ImageCapture cleanly from persistent physical orientation
    DisposableEffect(context, previewView, isLandscapeConfig) {
        val syncPreviewRotation: (Int) -> Unit = { rotation ->
            runCatching {
                if (previewUseCase?.targetRotation != rotation) {
                    previewUseCase?.targetRotation = rotation
                }
                val resolvedCaptureRotation = lastPhysicalRotation ?: rotation
                if (imageCapture?.targetRotation != resolvedCaptureRotation) {
                    imageCapture?.targetRotation = resolvedCaptureRotation
                }
            }
        }
        val syncDisplayRotation = {
            val rotation = resolveDisplayRotation(context, previewView, isLandscapeConfig)
            syncPreviewRotation(rotation)
        }

        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val displayListener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
            override fun onDisplayChanged(displayId: Int) {
                val viewDisplay = previewView.display
                    ?: runCatching { ContextCompat.getDisplayOrDefault(context) }.getOrNull()
                if (viewDisplay != null && viewDisplay.displayId == displayId) {
                    syncPreviewRotation(viewDisplay.rotation)
                }
            }
        }
        runCatching { displayManager?.registerDisplayListener(displayListener, android.os.Handler(android.os.Looper.getMainLooper())) }

        val attachListener = object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) = syncDisplayRotation()
            override fun onViewDetachedFromWindow(v: android.view.View) = Unit
        }
        val layoutListener = android.view.View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            syncDisplayRotation()
        }
        previewView.addOnAttachStateChangeListener(attachListener)
        previewView.addOnLayoutChangeListener(layoutListener)

        val orientationListener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                val targetRot = CameraStudioUtils.surfaceRotationForOrientationDegrees(orientation) ?: return
                lastPhysicalRotation = targetRot
                runCatching {
                    if (imageCapture?.targetRotation != targetRot) {
                        imageCapture?.targetRotation = targetRot
                    }
                }
            }
        }
        runCatching {
            if (orientationListener.canDetectOrientation()) {
                orientationListener.enable()
            }
        }

        syncDisplayRotation()

        onDispose {
            runCatching { displayManager?.unregisterDisplayListener(displayListener) }
            previewView.removeOnAttachStateChangeListener(attachListener)
            previewView.removeOnLayoutChangeListener(layoutListener)
            runCatching { orientationListener.disable() }
        }
    }

    val effectiveStreamAspect = CameraStudioUtils.effectiveSensorAspectRatio(aspectRatio)
    LaunchedEffect(aspectRatio, previewView) {
        val targetScaleType = if (aspectRatio == CameraAspectRatio.FULL) {
            PreviewView.ScaleType.FILL_CENTER
        } else {
            PreviewView.ScaleType.FIT_CENTER
        }
        if (previewView.scaleType != targetScaleType) {
            previewView.scaleType = targetScaleType
        }
    }

    // Bind 2-stream hardware CameraX session (Preview + ImageCapture only for instant lag-free framing)
    DisposableEffect(lensFacing, captureMode, effectiveStreamAspect, lifecycleOwner) {
        var activeProvider: ProcessCameraProvider? = null
        var disposed = false
        val mainExecutor = ContextCompat.getMainExecutor(context)
        focusPoint = null
        if (lensFacing == CameraSelector.LENS_FACING_FRONT && flashMode == CameraFlashMode.TORCH) {
            flashMode = CameraFlashMode.OFF
        }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = cameraProviderFuture.get()
                activeProvider = cameraProvider
                val initialRotation = resolveDisplayRotation(context, previewView, isLandscapeConfig)
                val initialCaptureRotation = lastPhysicalRotation ?: initialRotation

                val backSelector = CameraSelector.Builder()
                    .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                    .build()
                val frontSelector = CameraSelector.Builder()
                    .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                    .build()
                val hasBack = runCatching { cameraProvider.hasCamera(backSelector) }.getOrDefault(false)
                val hasFront = runCatching { cameraProvider.hasCamera(frontSelector) }.getOrDefault(false)
                availableBackCamera = hasBack
                availableFrontCamera = hasFront
                cameraAvailabilityResolved = hasBack || hasFront

                val wantsFront = lensFacing == CameraSelector.LENS_FACING_FRONT
                val hasRequested = if (wantsFront) hasFront else hasBack
                val hasFallback = if (wantsFront) hasBack else hasFront
                val fallbackLens = if (wantsFront) {
                    CameraSelector.LENS_FACING_BACK
                } else {
                    CameraSelector.LENS_FACING_FRONT
                }

                if (!hasRequested && hasFallback) {
                    lensFacing = fallbackLens
                    return@addListener
                }
                if (!hasRequested && !hasFallback) {
                    runCatching { cameraProvider.unbindAll() }
                    boundCamera = null
                    previewUseCase = null
                    imageCapture = null
                    Toast.makeText(
                        context,
                        AppStrings.cameraUnavailableToast(lang),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addListener
                }

                val resolvedSelector = if (wantsFront) frontSelector else backSelector

                val captureFlash = when (flashMode) {
                    CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
                    CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
                    CameraFlashMode.ON, CameraFlashMode.TORCH -> ImageCapture.FLASH_MODE_ON
                }

                var boundPreview = buildProPreviewUseCase(
                    initialRotation = initialRotation,
                    aspectRatio = effectiveStreamAspect,
                    whiteBalance = whiteBalance,
                    focusMode = focusMode,
                    isAfSupported = isAfSupported,
                    enableStabilization = true,
                    isNightMode = captureMode == CameraCaptureMode.NIGHT,
                    surfaceProvider = previewView.surfaceProvider
                )
                var boundCapture = buildProImageCaptureUseCase(
                    initialRotation = initialCaptureRotation,
                    captureFlash = captureFlash,
                    captureMode = captureMode,
                    aspectRatio = effectiveStreamAspect,
                    whiteBalance = whiteBalance,
                    focusMode = focusMode,
                    isAfSupported = isAfSupported,
                    allowZsl = true,
                    allowExtendedCamera2 = true
                )
                var lastLumaSampleMs = 0L
                var reusableYBytes = ByteArray(0)
                val analysisResolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            android.util.Size(320, 240),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
                val boundAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setResolutionSelector(analysisResolutionSelector)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                    .build().apply {
                        setAnalyzer(analysisExecutor) { image ->
                            try {
                                val now = android.os.SystemClock.elapsedRealtime()
                                if (now - lastLumaSampleMs >= 450L && image.planes.isNotEmpty()) {
                                    lastLumaSampleMs = now
                                    val yPlane = image.planes[0]
                                    val yBuffer = yPlane.buffer
                                    val remaining = yBuffer.remaining()
                                    if (remaining > 0) {
                                        if (reusableYBytes.size != remaining) {
                                            reusableYBytes = ByteArray(remaining)
                                        }
                                        yBuffer.get(reusableYBytes, 0, remaining)
                                        val sceneLuma = CameraStudioUtils.computeLowLightSceneLuma(
                                            yBytes = reusableYBytes,
                                            width = image.width,
                                            height = image.height,
                                            rowStride = yPlane.rowStride
                                        )
                                        mainExecutor.execute {
                                            if (isViewActive && !disposed) {
                                                ambientLuma = sceneLuma
                                            }
                                        }
                                    }
                                }
                            } catch (_: Throwable) {
                                // Ignore transient frame sampling errors
                            } finally {
                                runCatching { image.close() }
                            }
                        }
                    }

                val camera = try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        resolvedSelector,
                        boundPreview,
                        boundCapture,
                        boundAnalysis
                    )
                } catch (_: Exception) {
                    // Fallback: 2-stream bind without ImageAnalysis, preview stabilization, ZSL & extended Camera2 metadata
                    boundPreview = buildProPreviewUseCase(
                        initialRotation = initialRotation,
                        aspectRatio = effectiveStreamAspect,
                        whiteBalance = whiteBalance,
                        focusMode = focusMode,
                        isAfSupported = isAfSupported,
                        enableStabilization = false,
                        isNightMode = captureMode == CameraCaptureMode.NIGHT,
                        surfaceProvider = previewView.surfaceProvider
                    )
                    boundCapture = buildProImageCaptureUseCase(
                        initialRotation = initialCaptureRotation,
                        captureFlash = captureFlash,
                        captureMode = captureMode,
                        aspectRatio = effectiveStreamAspect,
                        whiteBalance = whiteBalance,
                        focusMode = focusMode,
                        isAfSupported = isAfSupported,
                        allowZsl = false,
                        allowExtendedCamera2 = false
                    )
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        resolvedSelector,
                        boundPreview,
                        boundCapture
                    )
                }

                previewUseCase = boundPreview
                boundCapture.targetRotation = lastPhysicalRotation ?: initialRotation
                imageCapture = boundCapture
                boundCamera = camera
                val afProbePoint = SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(0.5f, 0.5f)
                val afProbeAction = FocusMeteringAction.Builder(afProbePoint, FocusMeteringAction.FLAG_AF).build()
                isAfSupported = runCatching { camera.cameraInfo.isFocusMeteringSupported(afProbeAction) }
                    .getOrDefault(true)
                val zs = camera.cameraInfo.zoomState.value
                minZoomRatio = zs?.minZoomRatio ?: 1.0f
                maxZoomRatio = (zs?.maxZoomRatio ?: 4.0f).coerceAtLeast(minZoomRatio)
                val restoredZoom = zoomRatio.coerceIn(minZoomRatio, maxZoomRatio)
                zoomRatio = restoredZoom
                camera.cameraControl.setZoomRatio(restoredZoom)

                hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                val exp = camera.cameraInfo.exposureState
                exposureSupported = exp.isExposureCompensationSupported
                exposureMin = exp.exposureCompensationRange.lower
                exposureMax = exp.exposureCompensationRange.upper
                exposureStep = exp.exposureCompensationStep.toFloat()
                val restoredExposure = exposureIndex.coerceIn(exposureMin, exposureMax)
                exposureIndex = restoredExposure
                if (exposureSupported) {
                    val effectiveEv = CameraStudioUtils.resolveNightPreviewExposureBias(
                        userExposureIndex = restoredExposure,
                        exposureMin = exposureMin,
                        exposureMax = exposureMax,
                        exposureStep = exposureStep,
                        isNightMode = captureMode == CameraCaptureMode.NIGHT,
                        isLowLight = isLowLightScene
                    )
                    if (effectiveEv != 0) {
                        camera.cameraControl.setExposureCompensationIndex(effectiveEv)
                    }
                }
            } catch (e: Exception) {
                Log.w("CameraCaptureView", "Failed to bind camera use cases", e)
                if (!disposed) {
                    boundCamera = null
                    previewUseCase = null
                    imageCapture = null
                    Toast.makeText(
                        context,
                        AppStrings.cameraUnavailableToast(lang),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }, mainExecutor)

        onDispose {
            disposed = true
            captureSessionToken += 1
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            boundCamera = null
            previewUseCase = null
            imageCapture = null
            isCapturing = false
            pendingProcessingJobs = 0
            showFrontScreenFlash = false
            runCatching { activeProvider?.unbindAll() }
        }
    }

    val executeCapture: () -> Unit = rememberUpdatedState {
        val capture = imageCapture
        if (capture != null && !isCapturing) {
            isCapturing = true
            val requestToken = captureSessionToken
            val shotSequence = ++latestShotSequence
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val appliedPreset = selectedPreset
            val appliedIntensity = filterIntensity
            val appliedAspect = aspectRatio
            val appliedViewfinderSize = viewfinderSize
            val appliedStamp = cameraStamp
            val appliedCaptureMode = captureMode
            val appliedEnhanceLevel = enhanceLevel
            val appliedResolutionTier = resolutionTier
            val appliedBeautyIntensity = beautyIntensity
            isCapturingNightFrame = appliedCaptureMode == CameraCaptureMode.NIGHT || isLowLightScene
            val isFrontCapture = lensFacing == CameraSelector.LENS_FACING_FRONT
            val shouldMirrorSelfie = isFrontCapture && mirrorFrontCamera
            val needScreenFillFlash = isFrontCapture &&
                (flashMode == CameraFlashMode.ON || flashMode == CameraFlashMode.AUTO)

            coroutineScope.launch {
                try {
                    if (needScreenFillFlash) {
                        showFrontScreenFlash = true
                        delay(80L)
                        if (!isViewActive || captureSessionToken != requestToken) {
                            showFrontScreenFlash = false
                            isCapturing = false
                            isCapturingNightFrame = false
                            return@launch
                        }
                    }

                    val mainExec = ContextCompat.getMainExecutor(context)
                    capture.takePicture(
                        captureExecutor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureStarted() {
                                mainExec.execute {
                                    if (!isViewActive || captureSessionToken != requestToken) return@execute
                                    showShutterBlink = true
                                    if (shutterSoundReady) {
                                        val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                        if (audioMgr?.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                                            runCatching { shutterSound?.play(MediaActionSound.SHUTTER_CLICK) }
                                        }
                                    }
                                }
                            }

                            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                if (needScreenFillFlash) {
                                    mainExec.execute { showFrontScreenFlash = false }
                                }
                                val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                                var jpegBytes: ByteArray? = null
                                var fallbackBitmap: Bitmap? = null
                                try {
                                    if (imageProxy.format == ImageFormat.JPEG && imageProxy.planes.isNotEmpty()) {
                                        val buffer = imageProxy.planes[0].buffer
                                        jpegBytes = ByteArray(buffer.remaining()).also { buffer.get(it) }
                                    } else {
                                        fallbackBitmap = runCatching { imageProxy.toBitmap() }.getOrNull()
                                    }
                                } catch (_: OutOfMemoryError) {
                                    jpegBytes = null
                                    fallbackBitmap = null
                                } finally {
                                    runCatching { imageProxy.close() }
                                }

                                val hasPayload = jpegBytes != null ||
                                    (fallbackBitmap != null && !fallbackBitmap.isRecycled)

                                // Unlock shutter and viewfinder immediately once sensor exposure is captured
                                mainExec.execute {
                                    showFrontScreenFlash = false
                                    isCapturing = false
                                    isCapturingNightFrame = false
                                    if (!isViewActive) {
                                        return@execute
                                    }
                                    if (!hasPayload) {
                                        if (captureSessionToken == requestToken) {
                                            Toast.makeText(
                                                context,
                                                AppStrings.cameraCaptureFailed(lang, "Unable to decode frame"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        pendingProcessingJobs += 1
                                    }
                                }

                                if (!isViewActive || !hasPayload) {
                                    if (fallbackBitmap != null && !fallbackBitmap.isRecycled) {
                                        fallbackBitmap.recycle()
                                    }
                                    return
                                }

                                processingExecutor.execute {
                                    var decodedBitmap: Bitmap? = null
                                    var boundedBitmap: Bitmap? = null
                                    var finalBitmap: Bitmap? = null
                                    try {
                                        decodedBitmap = if (jpegBytes != null) {
                                            CameraStudioUtils.decodeJpegBytesWithOomFallback(
                                                jpegBytes = jpegBytes,
                                                maxDimension = appliedResolutionTier.maxDimension
                                            )
                                        } else {
                                            fallbackBitmap
                                        }

                                        val rawBitmap = decodedBitmap
                                        if (rawBitmap == null || rawBitmap.isRecycled) {
                                            mainExec.execute {
                                                if (isViewActive) {
                                                    Toast.makeText(
                                                        context,
                                                        AppStrings.cameraCaptureFailed(lang, "Unable to decode frame"),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            return@execute
                                        }

                                        if (!isViewActive) {
                                            if (!rawBitmap.isRecycled) rawBitmap.recycle()
                                            return@execute
                                        }

                                        // Single-pass orientation, selfie mirror, Full/ratio WYSIWYG crop & resolution bound transform
                                        boundedBitmap = CameraStudioUtils.transformCapturedBitmap(
                                            source = rawBitmap,
                                            rotationDegrees = rotationDegrees,
                                            mirrorHorizontal = shouldMirrorSelfie,
                                            aspectRatio = appliedAspect,
                                            maxDimension = appliedResolutionTier.maxDimension,
                                            viewfinderWidth = appliedViewfinderSize.width,
                                            viewfinderHeight = appliedViewfinderSize.height
                                        )
                                        if (boundedBitmap !== rawBitmap && !rawBitmap.isRecycled) {
                                            rawBitmap.recycle()
                                        }
                                        decodedBitmap = null

                                        val nonNullBounded = boundedBitmap
                                        val qualityProcessed = if (appliedCaptureMode == CameraCaptureMode.FAST_ZSL &&
                                            appliedEnhanceLevel == CameraEnhanceLevel.OFF
                                        ) {
                                            nonNullBounded
                                        } else {
                                            val enhanced = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
                                                source = nonNullBounded,
                                                captureMode = appliedCaptureMode,
                                                enhanceLevel = appliedEnhanceLevel
                                            )
                                            if (enhanced !== nonNullBounded && !nonNullBounded.isRecycled) {
                                                nonNullBounded.recycle()
                                            }
                                            enhanced
                                        }
                                        boundedBitmap = null

                                        finalBitmap = if (appliedBeautyIntensity > 0.01f && !qualityProcessed.isRecycled) {
                                            val beautified = CameraBeautyProcessor.applyBeauty(
                                                source = qualityProcessed,
                                                intensity = appliedBeautyIntensity
                                            )
                                            if (beautified !== qualityProcessed && !qualityProcessed.isRecycled) {
                                                qualityProcessed.recycle()
                                            }
                                            beautified
                                        } else {
                                            qualityProcessed
                                        }

                                        val outputBitmap = finalBitmap
                                        if (outputBitmap.isRecycled) return@execute
                                        finalBitmap = null

                                        mainExec.execute {
                                            if (!isViewActive || outputBitmap.isRecycled) {
                                                if (!outputBitmap.isRecycled) outputBitmap.recycle()
                                                return@execute
                                            }
                                            if (shotSequence >= lastCompletedShotSequence) {
                                                lastCompletedShotSequence = shotSequence
                                                updateSessionThumbnail(outputBitmap)
                                            }
                                            if (quickReviewEnabled) {
                                                val old = pendingReviewShot?.bitmap
                                                pendingReviewShot = PendingCameraShot(
                                                    bitmap = outputBitmap,
                                                    preset = appliedPreset,
                                                    intensity = appliedIntensity,
                                                    stamp = appliedStamp,
                                                    captureMode = appliedCaptureMode,
                                                    beautyIntensity = appliedBeautyIntensity
                                                )
                                                if (old != null && old !== outputBitmap && !old.isRecycled && !isSavingReviewPhoto) {
                                                    old.recycle()
                                                }
                                            } else if (shotSequence == latestShotSequence) {
                                                onPhotoCaptured(outputBitmap, appliedPreset, appliedIntensity, appliedStamp)
                                            } else {
                                                if (!outputBitmap.isRecycled) outputBitmap.recycle()
                                            }
                                        }
                                    } catch (t: Throwable) {
                                        if (finalBitmap != null && !finalBitmap.isRecycled) finalBitmap.recycle()
                                        if (boundedBitmap != null && !boundedBitmap.isRecycled) boundedBitmap.recycle()
                                        if (decodedBitmap != null && !decodedBitmap.isRecycled) decodedBitmap.recycle()
                                        mainExec.execute {
                                            if (isViewActive) {
                                                Toast.makeText(
                                                    context,
                                                    AppStrings.cameraCaptureFailed(lang, t.localizedMessage),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    } finally {
                                        mainExec.execute {
                                            pendingProcessingJobs = (pendingProcessingJobs - 1).coerceAtLeast(0)
                                        }
                                    }
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                mainExec.execute {
                                    showFrontScreenFlash = false
                                    isCapturing = false
                                    isCapturingNightFrame = false
                                    if (!isViewActive || captureSessionToken != requestToken) return@execute
                                    Toast.makeText(
                                        context,
                                        AppStrings.cameraCaptureFailed(lang, exception.localizedMessage),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                } catch (t: Throwable) {
                    showFrontScreenFlash = false
                    showShutterBlink = false
                    isCapturing = false
                    isCapturingNightFrame = false
                    if (t is CancellationException) throw t
                    if (isViewActive && captureSessionToken == requestToken) {
                        Toast.makeText(
                            context,
                            AppStrings.cameraCaptureFailed(lang, t.localizedMessage),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }.value

    // Countdown Timer Driver
    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(1000L)
            if (countdownSeconds > 1) {
                countdownSeconds -= 1
            } else if (countdownSeconds == 1) {
                countdownSeconds = 0
                executeCapture()
            }
        }
    }

    val triggerFocusAt: (Float, Float, Boolean) -> Unit = { x, y, lockAeAf ->
        val cam = boundCamera
        if (cam != null) {
            val tapSessionToken = captureSessionToken
            val reqToken = ++focusRequestToken
            val factory = previewView.meteringPointFactory
            val afPoint = factory.createPoint(x, y, CameraStudioUtils.AF_POINT_SIZE)
            val aePoint = factory.createPoint(x, y, CameraStudioUtils.AE_AWB_POINT_SIZE)

            val candidateBuilder = if (isAfSupported) {
                FocusMeteringAction.Builder(afPoint, FocusMeteringAction.FLAG_AF)
                    .addPoint(aePoint, FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB)
            } else {
                FocusMeteringAction.Builder(aePoint, FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB)
            }
            if (lockAeAf) {
                candidateBuilder.disableAutoCancel()
            } else {
                candidateBuilder.setAutoCancelDuration(3, TimeUnit.SECONDS)
            }
            val candidateAction = candidateBuilder.build()
            val effectiveAf = isAfSupported && runCatching {
                cam.cameraInfo.isFocusMeteringSupported(candidateAction)
            }.getOrDefault(isAfSupported)

            val action = if (effectiveAf == isAfSupported) {
                candidateAction
            } else {
                val aeOnlyBuilder = FocusMeteringAction.Builder(
                    aePoint,
                    FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB
                )
                if (lockAeAf) {
                    aeOnlyBuilder.disableAutoCancel()
                } else {
                    aeOnlyBuilder.setAutoCancelDuration(3, TimeUnit.SECONDS)
                }
                aeOnlyBuilder.build()
            }

            val tapTimestamp = System.currentTimeMillis()
            val initialStatus = when {
                lockAeAf -> CameraFocusStatus.AE_AF_LOCKED
                !effectiveAf -> CameraFocusStatus.AE_METERING_ONLY
                else -> CameraFocusStatus.HUNTING
            }
            focusPoint = CameraFocusPoint(
                x = x,
                y = y,
                locked = false,
                isAeAfLocked = lockAeAf,
                timestampMs = tapTimestamp,
                status = initialStatus,
                isAfSupported = effectiveAf
            )

            val future = cam.cameraControl.startFocusAndMetering(action)
            future.addListener({
                runCatching {
                    val res = future.get()
                    if (isViewActive && captureSessionToken == tapSessionToken && focusRequestToken == reqToken) {
                        val nextStatus = CameraStudioUtils.resolveFocusStatusAfterMetering(
                            isAfSupported = effectiveAf,
                            isFocusSuccessful = res.isFocusSuccessful,
                            isAeAfLocked = lockAeAf
                        )
                        if (nextStatus == CameraFocusStatus.LOCKED) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        focusPoint = focusPoint?.copy(
                            locked = res.isFocusSuccessful || !effectiveAf,
                            status = nextStatus,
                            isAfSupported = effectiveAf,
                            timestampMs = System.currentTimeMillis()
                        )
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    val recenterAutofocus: () -> Unit = {
        val cam = boundCamera
        if (cam != null) {
            focusRequestToken += 1
            runCatching { cam.cameraControl.cancelFocusAndMetering() }
            if (viewfinderSize.width > 1 && viewfinderSize.height > 1) {
                triggerFocusAt(viewfinderSize.width / 2f, viewfinderSize.height / 2f, false)
            } else {
                focusPoint = null
            }
        }
    }

    val currentApplyZoom by rememberUpdatedState(applyZoomRatio)
    val currentZoomRatio by rememberUpdatedState(zoomRatio)
    val currentBoundCamera by rememberUpdatedState(boundCamera)
    val currentSessionToken by rememberUpdatedState(captureSessionToken)
    val currentTriggerFocus by rememberUpdatedState(triggerFocusAt)
    val currentTapFocusBlocked by rememberUpdatedState(
        isCapturing || countdownSeconds > 0 || pendingReviewShot != null
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_capture_screen")
    ) {
        val isLandscape = maxWidth > maxHeight
        val landscapeDrawerMaxH = (maxHeight - 62.dp).coerceAtLeast(160.dp)

        // 1. Hardware CameraX Preview + Gesture Surface (Zero CPU live-filter frame overhead)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { newSize ->
                    if (newSize != viewfinderSize) {
                        viewfinderSize = newSize
                        focusPoint = null
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoomChange, _ ->
                        if (zoomChange != 1f && currentBoundCamera != null && !currentTapFocusBlocked) {
                            currentApplyZoom(currentZoomRatio * zoomChange)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (showProDrawer || showStampDrawer) {
                                showProDrawer = false
                                showStampDrawer = false
                                return@detectTapGestures
                            }
                            if (currentTapFocusBlocked) return@detectTapGestures
                            val cam = currentBoundCamera ?: return@detectTapGestures
                            if (focusPoint?.isAeAfLocked == true) {
                                focusRequestToken += 1
                                runCatching { cam.cameraControl.cancelFocusAndMetering() }
                                focusPoint = null
                                return@detectTapGestures
                            }
                            currentTriggerFocus(offset.x, offset.y, false)
                        },
                        onLongPress = { offset ->
                            if (showProDrawer || showStampDrawer || currentTapFocusBlocked) return@detectTapGestures
                            if (currentBoundCamera == null) return@detectTapGestures
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentTriggerFocus(offset.x, offset.y, true)
                        }
                    )
                }
        ) {
            AndroidView(
                factory = { previewView },
                update = { view ->
                    val targetScaleType = if (aspectRatio == CameraAspectRatio.FULL) {
                        PreviewView.ScaleType.FILL_CENTER
                    } else {
                        PreviewView.ScaleType.FIT_CENTER
                    }
                    if (view.scaleType != targetScaleType) {
                        view.scaleType = targetScaleType
                    }
                    val rot = resolveDisplayRotation(context, view, isLandscapeConfig)
                    runCatching {
                        if (previewUseCase?.targetRotation != rot) previewUseCase?.targetRotation = rot
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Aspect Ratio Letterbox Mask & Viewfinder Guides
            CameraAspectRatioMask(aspectRatio = aspectRatio)

            // Composition Grid & Dynamic Digital Horizon Level Overlay
            CameraGridOverlay(
                gridMode = gridMode,
                aspectRatio = aspectRatio,
                horizonRollDegrees = horizonRollDegrees
            )

            // Live WYSIWYG Shot-On Stamp Overlay
            CameraShotOnStampOverlay(stamp = cameraStamp, aspectRatio = aspectRatio)

            // Animated Tap-to-Focus, AF/AE Lock & Inline EV Reticle
            FocusReticleOverlay(
                focusPoint = focusPoint,
                lang = lang,
                exposureSupported = exposureSupported,
                exposureIndex = exposureIndex,
                exposureMin = exposureMin,
                exposureMax = exposureMax,
                exposureStep = exposureStep,
                onAdjustExposure = { nextEv ->
                    applyExposureIndex(nextEv)
                    focusPoint = focusPoint?.copy(timestampMs = System.currentTimeMillis())
                },
                onToggleAeAfLock = {
                    val current = focusPoint ?: return@FocusReticleOverlay
                    val cam = currentBoundCamera
                    if (current.isAeAfLocked) {
                        focusRequestToken += 1
                        runCatching { cam?.cameraControl?.cancelFocusAndMetering() }
                        focusPoint = null
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentTriggerFocus(current.x, current.y, true)
                    }
                }
            )
        }

        // Front Screen Fill-Flash Overlay
        AnimatedVisibility(
            visible = showFrontScreenFlash,
            enter = fadeIn(tween(80)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5FFF8EA))
            )
        }

        // Brief Shutter Blink Feedback
        AnimatedVisibility(
            visible = showShutterBlink,
            enter = fadeIn(tween(40)),
            exit = fadeOut(tween(110))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.55f))
            )
        }

        val flashToggleAction = {
            val isRearWithFlash = lensFacing == CameraSelector.LENS_FACING_BACK && hasFlashUnit
            flashMode = when (flashMode) {
                CameraFlashMode.OFF -> CameraFlashMode.AUTO
                CameraFlashMode.AUTO -> CameraFlashMode.ON
                CameraFlashMode.ON -> if (isRearWithFlash) CameraFlashMode.TORCH else CameraFlashMode.OFF
                CameraFlashMode.TORCH -> CameraFlashMode.OFF
            }
        }
        val toggleProDrawerAction = {
            val next = !showProDrawer
            showProDrawer = next
            if (next) {
                showStampDrawer = false
                showBeautyQuickSlider = false
            }
        }
        val toggleStampDrawerAction = {
            if (!cameraStamp.hasVisibleEffect) {
                val enabledStamp = cameraStamp.copy(
                    style = StudioStampStyle.EXIF_BADGE,
                    label = StudioStampState.resolveCameraStampLabel(cameraStamp.label, context)
                )
                cameraStamp = enabledStamp
                onCameraStampChanged?.invoke(enabledStamp)
                showStampDrawer = true
                showProDrawer = false
                showBeautyQuickSlider = false
            } else {
                val next = !showStampDrawer
                showStampDrawer = next
                if (next) {
                    showProDrawer = false
                    showBeautyQuickSlider = false
                }
            }
        }
        val toggleNightModeAction: () -> Unit = {
            if (captureMode == CameraCaptureMode.NIGHT) {
                val restoredMode = previousNonNightCaptureMode
                val restoredEnhance = previousNonNightEnhanceLevel
                captureMode = restoredMode
                enhanceLevel = restoredEnhance
                onCaptureModeChanged?.invoke(restoredMode)
                onEnhanceLevelChanged?.invoke(restoredEnhance)
            } else {
                previousNonNightCaptureMode = captureMode
                previousNonNightEnhanceLevel = enhanceLevel
                captureMode = CameraCaptureMode.NIGHT
                enhanceLevel = CameraEnhanceLevel.NIGHT_CLEAN
                onCaptureModeChanged?.invoke(CameraCaptureMode.NIGHT)
                onEnhanceLevelChanged?.invoke(CameraEnhanceLevel.NIGHT_CLEAN)
            }
        }
        val selectCaptureModeSmart: (CameraCaptureMode) -> Unit = { nextMode ->
            if (nextMode == CameraCaptureMode.NIGHT) {
                if (captureMode != CameraCaptureMode.NIGHT) {
                    previousNonNightCaptureMode = captureMode
                    previousNonNightEnhanceLevel = enhanceLevel
                }
                captureMode = CameraCaptureMode.NIGHT
                enhanceLevel = CameraEnhanceLevel.NIGHT_CLEAN
                onCaptureModeChanged?.invoke(CameraCaptureMode.NIGHT)
                onEnhanceLevelChanged?.invoke(CameraEnhanceLevel.NIGHT_CLEAN)
            } else {
                previousNonNightCaptureMode = nextMode
                captureMode = nextMode
                onCaptureModeChanged?.invoke(nextMode)
                if (enhanceLevel == CameraEnhanceLevel.NIGHT_CLEAN) {
                    val restoredEnhance = previousNonNightEnhanceLevel
                    enhanceLevel = restoredEnhance
                    onEnhanceLevelChanged?.invoke(restoredEnhance)
                }
            }
        }
        val updateBeautyIntensityAction: (Float) -> Unit = { nextIntensity ->
            val clamped = nextIntensity.coerceIn(0f, 1f)
            beautyIntensity = clamped
            onBeautyIntensityChanged?.invoke(clamped)
        }
        val toggleBeautyQuickSliderAction = {
            val next = !showBeautyQuickSlider
            showBeautyQuickSlider = next
            if (next) {
                showProDrawer = false
                showStampDrawer = false
            }
        }
        val shutterClickAction = {
            if (countdownSeconds > 0) {
                countdownSeconds = 0
            } else if (timerMode != CameraTimerMode.OFF) {
                countdownSeconds = timerMode.seconds
            } else {
                executeCapture()
            }
        }
        val currentShutterClick by rememberUpdatedState(shutterClickAction)
        var lastHandledVolumeNonce by remember { mutableIntStateOf(volumeShutterTrigger) }
        LaunchedEffect(volumeShutterTrigger) {
            if (volumeShutterTrigger > lastHandledVolumeNonce) {
                lastHandledVolumeNonce = volumeShutterTrigger
                if (pendingReviewShot == null && !isCapturing && !showStampDrawer) {
                    currentShutterClick()
                }
            }
        }
        val canSwitchLens = !cameraAvailabilityResolved || (availableBackCamera && availableFrontCamera)
        val switchLensAction = {
            if (canSwitchLens && !isCapturing && !isSavingReviewPhoto) {
                countdownSeconds = 0
                showFrontScreenFlash = false
                focusPoint = null
                runCatching { boundCamera?.cameraControl?.enableTorch(false) }
                captureSessionToken += 1
                isCapturing = false
                lensSwitchTurns += 1
                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                    CameraSelector.LENS_FACING_FRONT
                } else {
                    CameraSelector.LENS_FACING_BACK
                }
                zoomRatio = 1.0f
            }
        }
        val proHighlighted = showProDrawer ||
            aspectRatio != CameraAspectRatio.FULL ||
            timerMode != CameraTimerMode.OFF ||
            gridMode != CameraGridMode.OFF ||
            exposureIndex != 0 ||
            captureMode == CameraCaptureMode.HDR_STUDIO ||
            captureMode == CameraCaptureMode.NIGHT ||
            beautyIntensity > 0.01f ||
            whiteBalance != CameraWhiteBalance.AUTO

        if (isLandscape) {
            // Landscape Left Utility Rail: Close, Flash, Pro Tools, Filters, Shot-On Stamp
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
                    )
                    .padding(start = 10.dp, top = 8.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.Black.copy(alpha = 0.44f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("camera_landscape_left_rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CameraCloseButton(lang = lang, onClick = onClose)
                CameraFlashButton(flashMode = flashMode, lang = lang, onClick = flashToggleAction)
                CameraProToolsButton(
                    showProDrawer = showProDrawer,
                    proHighlighted = proHighlighted,
                    lang = lang,
                    onClick = toggleProDrawerAction
                )
                CameraFiltersToggleButton(
                    showFilterStrip = showFilterStrip,
                    lang = lang,
                    onClick = { showFilterStrip = !showFilterStrip }
                )
                val stampActive = cameraStamp.hasVisibleEffect
                IconButton(
                    onClick = toggleStampDrawerAction,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            when {
                                showStampDrawer -> AccentCyan.copy(alpha = 0.90f)
                                stampActive -> AccentCyan.copy(alpha = 0.22f)
                                else -> Color.Black.copy(alpha = 0.55f)
                            },
                            CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                showStampDrawer -> AccentCyan
                                stampActive -> AccentCyan.copy(alpha = 0.75f)
                                else -> Color.Transparent
                            },
                            shape = CircleShape
                        )
                        .testTag("toggle_camera_stamp_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = AppStrings.cameraShotOnTitle(lang),
                        tint = when {
                            showStampDrawer -> Color.Black
                            stampActive -> AccentCyan
                            else -> Color.White
                        }
                    )
                }
            }

            // Landscape Right Shutter Rail: Lens Switch, Primary Shutter, Gallery
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                    )
                    .padding(end = 12.dp, top = 8.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.Black.copy(alpha = 0.44f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(32.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("camera_landscape_right_rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CameraLensSwitchButton(
                    lensSwitchTurns = lensSwitchTurns,
                    enabled = canSwitchLens && !isCapturing,
                    onClick = switchLensAction
                )
                CameraShutterButton(
                    buttonSize = 72.dp,
                    countdownSeconds = countdownSeconds,
                    hasActiveFilter = selectedPreset != FilterPresets.NONE,
                    isCapturing = isCapturing,
                    timerMode = timerMode,
                    lang = lang,
                    onClick = shutterClickAction
                )
                if (onOpenGallery != null) {
                    CameraGalleryButton(
                        lang = lang,
                        lastShotThumbnail = lastShotThumbnail,
                        onClick = onOpenGallery
                    )
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            val showBottomControls = !showProDrawer && !showStampDrawer

            // Landscape Top-Center Status & Night/Beauty HUD Quick Pills
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(start = 76.dp, end = 98.dp, top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraStatusPillsRow(
                        selectedPreset = selectedPreset,
                        aspectRatio = aspectRatio,
                        timerMode = timerMode,
                        captureMode = captureMode,
                        resolutionTier = resolutionTier,
                        whiteBalance = whiteBalance,
                        exposureIndex = exposureIndex,
                        exposureStep = exposureStep,
                        focusMode = focusMode,
                        isAfSupported = isAfSupported,
                        focusStatus = focusPoint?.status,
                        isAfAeLocked = focusPoint?.isAeAfLocked == true,
                        lang = lang,
                        onToggleFilterStrip = { showFilterStrip = !showFilterStrip },
                        onToggleProDrawer = toggleProDrawerAction,
                        onUnlockAfAe = {
                            focusRequestToken += 1
                            runCatching { currentBoundCamera?.cameraControl?.cancelFocusAndMetering() }
                            focusPoint = null
                        },
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    CameraNightHudPill(
                        isNightMode = captureMode == CameraCaptureMode.NIGHT,
                        isLowLight = isLowLightScene,
                        lang = lang,
                        onClick = toggleNightModeAction
                    )

                    CameraBeautyHudPill(
                        beautyMode = beautyMode,
                        beautyIntensity = beautyIntensity,
                        expanded = showBeautyQuickSlider,
                        lang = lang,
                        onClick = toggleBeautyQuickSliderAction
                    )
                }

                if (showBeautyQuickSlider && !showProDrawer && !showStampDrawer) {
                    CameraHudBeautyQuickBar(
                        beautyIntensity = beautyIntensity,
                        lang = lang,
                        onBeautyIntensityChange = updateBeautyIntensityAction
                    )
                }

                CameraNightSteadyIndicator(
                    captureMode = captureMode,
                    isLowLightScene = isLowLightScene,
                    isDeviceSteady = isDeviceSteady,
                    isCapturingNightFrame = isCapturingNightFrame,
                    lang = lang,
                    onEnableNightMode = {
                        if (captureMode != CameraCaptureMode.NIGHT) toggleNightModeAction()
                    }
                )
            }

            // Landscape Floating Pro & Shot-On Drawers inside center safe zone
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 76.dp, end = 98.dp, top = 56.dp, bottom = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                CameraProControlDrawer(
                    visible = showProDrawer,
                    aspectRatio = aspectRatio,
                    timerMode = timerMode,
                    gridMode = gridMode,
                    exposureSupported = exposureSupported,
                    exposureIndex = exposureIndex,
                    exposureMin = exposureMin,
                    exposureMax = exposureMax,
                    exposureStep = exposureStep,
                    mirrorFrontCamera = mirrorFrontCamera,
                    quickReviewEnabled = quickReviewEnabled,
                    captureMode = captureMode,
                    enhanceLevel = enhanceLevel,
                    whiteBalance = whiteBalance,
                    resolutionTier = resolutionTier,
                    focusMode = focusMode,
                    afSupported = isAfSupported,
                    beautyIntensity = beautyIntensity,
                    lang = lang,
                    onSelectAspectRatio = { aspectRatio = it },
                    onSelectTimerMode = { timerMode = it },
                    onSelectGridMode = {
                        gridMode = it
                        onGridModeChanged?.invoke(it)
                    },
                    onExposureChange = { applyExposureIndex(it) },
                    onToggleMirrorFront = {
                        val updated = !mirrorFrontCamera
                        mirrorFrontCamera = updated
                        onMirrorFrontCameraChanged?.invoke(updated)
                    },
                    onToggleQuickReview = {
                        val updated = !quickReviewEnabled
                        quickReviewEnabled = updated
                        onQuickReviewChanged?.invoke(updated)
                    },
                    onSelectCaptureMode = selectCaptureModeSmart,
                    onSelectEnhanceLevel = {
                        enhanceLevel = it
                        if (it != CameraEnhanceLevel.NIGHT_CLEAN) {
                            previousNonNightEnhanceLevel = it
                        }
                        onEnhanceLevelChanged?.invoke(it)
                    },
                    onSelectWhiteBalance = {
                        whiteBalance = it
                        onWhiteBalanceChanged?.invoke(it)
                    },
                    onSelectResolutionTier = {
                        resolutionTier = it
                        onResolutionTierChanged?.invoke(it)
                    },
                    onSelectFocusMode = { nextMode ->
                        focusMode = nextMode
                        if (nextMode == CameraFocusMode.CONTINUOUS_AF && focusPoint?.isAeAfLocked != true) {
                            recenterAutofocus()
                        }
                    },
                    onResetFocusCenter = {
                        showProDrawer = false
                        recenterAutofocus()
                    },
                    onBeautyIntensityChange = updateBeautyIntensityAction,
                    onToggleNightMode = toggleNightModeAction,
                    modifier = Modifier.heightIn(max = landscapeDrawerMaxH)
                )

                CameraShotOnStampDrawer(
                    visible = showStampDrawer,
                    stamp = cameraStamp,
                    lang = lang,
                    onStampChange = { updated ->
                        cameraStamp = updated
                        onCameraStampChanged?.invoke(updated)
                    },
                    modifier = Modifier.heightIn(max = landscapeDrawerMaxH)
                )
            }

            // Landscape Center-Bottom Stack: Zoom Pills + Compact Filter Strip (yields to open drawers)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(start = 76.dp, end = 98.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showBottomControls) {
                    CameraZoomPillBar(
                        zoomRatio = zoomRatio,
                        presets = zoomPresets,
                        onSelectZoom = applyZoomRatio,
                        modifier = Modifier.padding(bottom = if (showFilterStrip) 6.dp else 4.dp)
                    )
                }

                CameraLiveFilterStrip(
                    visible = showFilterStrip && showBottomControls,
                    compact = true,
                    selectedPreset = selectedPreset,
                    filterIntensity = filterIntensity,
                    selectedCategory = selectedCategory,
                    showFavoritesOnly = showFavoritesOnly,
                    favoritePresetIds = favoritePresetIds,
                    categoryPresets = categoryPresets,
                    lang = lang,
                    onIntensityChange = { filterIntensity = it },
                    onToggleFavorites = { showFavoritesOnly = !showFavoritesOnly },
                    onSelectCategory = {
                        showFavoritesOnly = false
                        selectedCategory = it
                    },
                    onSelectPreset = { selectedPresetId = it.id }
                )
            }
        } else {
            // 2. Portrait Bottom Stack: Zoom Bar + Live Filter Controls + Bottom Shutter Dock
            // Drawn before Top Studio Column so expandable Pro/Stamp/Beauty drawers always float above bottom trays.
            val showPortraitBottomOverlays = !showProDrawer && !showStampDrawer && !showBeautyQuickSlider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showPortraitBottomOverlays) {
                    CameraZoomPillBar(
                        zoomRatio = zoomRatio,
                        presets = zoomPresets,
                        onSelectZoom = applyZoomRatio,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                CameraLiveFilterStrip(
                    visible = showFilterStrip && showPortraitBottomOverlays,
                    compact = false,
                    selectedPreset = selectedPreset,
                    filterIntensity = filterIntensity,
                    selectedCategory = selectedCategory,
                    showFavoritesOnly = showFavoritesOnly,
                    favoritePresetIds = favoritePresetIds,
                    categoryPresets = categoryPresets,
                    lang = lang,
                    onIntensityChange = { filterIntensity = it },
                    onToggleFavorites = { showFavoritesOnly = !showFavoritesOnly },
                    onSelectCategory = {
                        showFavoritesOnly = false
                        selectedCategory = it
                    },
                    onSelectPreset = { selectedPresetId = it.id },
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, start = 28.dp, end = 28.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onOpenGallery != null) {
                        CameraGalleryButton(
                            lang = lang,
                            lastShotThumbnail = lastShotThumbnail,
                            onClick = onOpenGallery
                        )
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    CameraShutterButton(
                        buttonSize = 78.dp,
                        countdownSeconds = countdownSeconds,
                        hasActiveFilter = selectedPreset != FilterPresets.NONE,
                        isCapturing = isCapturing,
                        timerMode = timerMode,
                        lang = lang,
                        onClick = shutterClickAction
                    )

                    CameraLensSwitchButton(
                        lensSwitchTurns = lensSwitchTurns,
                        enabled = canSwitchLens && !isCapturing,
                        onClick = switchLensAction
                    )
                }
            }

            // 3. Portrait Top Studio Bar + Expandable Pro, Beauty & Stamp Drawers
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraCloseButton(lang = lang, onClick = onClose)

                    CameraStatusPillsRow(
                        selectedPreset = selectedPreset,
                        aspectRatio = aspectRatio,
                        timerMode = timerMode,
                        captureMode = captureMode,
                        resolutionTier = resolutionTier,
                        whiteBalance = whiteBalance,
                        exposureIndex = exposureIndex,
                        exposureStep = exposureStep,
                        focusMode = focusMode,
                        isAfSupported = isAfSupported,
                        focusStatus = focusPoint?.status,
                        isAfAeLocked = focusPoint?.isAeAfLocked == true,
                        lang = lang,
                        onToggleFilterStrip = { showFilterStrip = !showFilterStrip },
                        onToggleProDrawer = toggleProDrawerAction,
                        onUnlockAfAe = {
                            focusRequestToken += 1
                            runCatching { currentBoundCamera?.cameraControl?.cancelFocusAndMetering() }
                            focusPoint = null
                        },
                        modifier = Modifier.weight(1f, fill = false).padding(horizontal = 6.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CameraProToolsButton(
                            showProDrawer = showProDrawer,
                            proHighlighted = proHighlighted,
                            lang = lang,
                            onClick = toggleProDrawerAction
                        )
                        CameraFiltersToggleButton(
                            showFilterStrip = showFilterStrip,
                            lang = lang,
                            onClick = { showFilterStrip = !showFilterStrip }
                        )
                        CameraFlashButton(
                            flashMode = flashMode,
                            lang = lang,
                            onClick = flashToggleAction
                        )
                    }
                }

                CameraProControlDrawer(
                    visible = showProDrawer,
                    aspectRatio = aspectRatio,
                    timerMode = timerMode,
                    gridMode = gridMode,
                    exposureSupported = exposureSupported,
                    exposureIndex = exposureIndex,
                    exposureMin = exposureMin,
                    exposureMax = exposureMax,
                    exposureStep = exposureStep,
                    mirrorFrontCamera = mirrorFrontCamera,
                    quickReviewEnabled = quickReviewEnabled,
                    captureMode = captureMode,
                    enhanceLevel = enhanceLevel,
                    whiteBalance = whiteBalance,
                    resolutionTier = resolutionTier,
                    focusMode = focusMode,
                    afSupported = isAfSupported,
                    beautyIntensity = beautyIntensity,
                    lang = lang,
                    onSelectAspectRatio = { aspectRatio = it },
                    onSelectTimerMode = { timerMode = it },
                    onSelectGridMode = {
                        gridMode = it
                        onGridModeChanged?.invoke(it)
                    },
                    onExposureChange = { applyExposureIndex(it) },
                    onToggleMirrorFront = {
                        val updated = !mirrorFrontCamera
                        mirrorFrontCamera = updated
                        onMirrorFrontCameraChanged?.invoke(updated)
                    },
                    onToggleQuickReview = {
                        val updated = !quickReviewEnabled
                        quickReviewEnabled = updated
                        onQuickReviewChanged?.invoke(updated)
                    },
                    onSelectCaptureMode = selectCaptureModeSmart,
                    onSelectEnhanceLevel = {
                        enhanceLevel = it
                        if (it != CameraEnhanceLevel.NIGHT_CLEAN) {
                            previousNonNightEnhanceLevel = it
                        }
                        onEnhanceLevelChanged?.invoke(it)
                    },
                    onSelectWhiteBalance = {
                        whiteBalance = it
                        onWhiteBalanceChanged?.invoke(it)
                    },
                    onSelectResolutionTier = {
                        resolutionTier = it
                        onResolutionTierChanged?.invoke(it)
                    },
                    onSelectFocusMode = { nextMode ->
                        focusMode = nextMode
                        if (nextMode == CameraFocusMode.CONTINUOUS_AF && focusPoint?.isAeAfLocked != true) {
                            recenterAutofocus()
                        }
                    },
                    onResetFocusCenter = {
                        showProDrawer = false
                        recenterAutofocus()
                    },
                    onBeautyIntensityChange = updateBeautyIntensityAction,
                    onToggleNightMode = toggleNightModeAction
                )

                // Compact Sub-Row: Shot-On Camera Stamp Pill + Night Mode & Beauty Quick Pills
                if (!showProDrawer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val stampActive = cameraStamp.hasVisibleEffect
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    when {
                                        showStampDrawer -> AccentCyan.copy(alpha = 0.90f)
                                        stampActive -> Color(0xCC121722)
                                        else -> Color.Black.copy(alpha = 0.52f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        showStampDrawer -> AccentCyan
                                        stampActive -> AccentCyan.copy(alpha = 0.72f)
                                        else -> Color.White.copy(alpha = 0.20f)
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable(onClick = toggleStampDrawerAction)
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("toggle_camera_stamp_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = AppStrings.cameraShotOnTitle(lang),
                                tint = when {
                                    showStampDrawer -> Color.Black
                                    stampActive -> AccentCyan
                                    else -> Color.White.copy(alpha = 0.85f)
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (stampActive) {
                                    cameraStamp.resolvedStampLabel()
                                } else {
                                    AppStrings.cameraShotOnBadge(lang)
                                },
                                color = when {
                                    showStampDrawer -> Color.Black
                                    stampActive -> AccentCyan
                                    else -> Color.White
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        CameraNightHudPill(
                            isNightMode = captureMode == CameraCaptureMode.NIGHT,
                            isLowLight = isLowLightScene,
                            lang = lang,
                            onClick = toggleNightModeAction
                        )

                        CameraBeautyHudPill(
                            beautyMode = beautyMode,
                            beautyIntensity = beautyIntensity,
                            expanded = showBeautyQuickSlider,
                            lang = lang,
                            onClick = toggleBeautyQuickSliderAction
                        )
                    }

                    if (showBeautyQuickSlider && !showStampDrawer) {
                        CameraHudBeautyQuickBar(
                            beautyIntensity = beautyIntensity,
                            lang = lang,
                            onBeautyIntensityChange = updateBeautyIntensityAction,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }

                    if (!showStampDrawer) {
                        CameraNightSteadyIndicator(
                            captureMode = captureMode,
                            isLowLightScene = isLowLightScene,
                            isDeviceSteady = isDeviceSteady,
                            isCapturingNightFrame = isCapturingNightFrame,
                            lang = lang,
                            onEnableNightMode = {
                                if (captureMode != CameraCaptureMode.NIGHT) toggleNightModeAction()
                            },
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                CameraShotOnStampDrawer(
                    visible = showStampDrawer,
                    stamp = cameraStamp,
                    lang = lang,
                    onStampChange = { updated ->
                        cameraStamp = updated
                        onCameraStampChanged?.invoke(updated)
                    }
                )
            }
        }

        // 4. Non-Blocking Background Quality Processing Pill (unobstructed center viewfinder)
        AnimatedVisibility(
            visible = pendingProcessingJobs > 0,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .padding(top = if (isLandscape) 46.dp else 64.dp)
                .testTag("camera_enhancing_pill")
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(DarkroomGlassStrong)
                    .border(1.dp, AccentCyan.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    color = AccentCyan,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (pendingProcessingJobs > 1) {
                        "${AppStrings.cameraEnhancingPhoto(lang)} ($pendingProcessingJobs)"
                    } else {
                        AppStrings.cameraEnhancingPhoto(lang)
                    },
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 5. Countdown Overlay
        if (countdownSeconds > 0) {
            CameraCountdownOverlay(
                secondsRemaining = countdownSeconds,
                lang = lang,
                onCancel = { countdownSeconds = 0 }
            )
        }

        // 6. Post-Capture Quick Review Overlay (with Pinch-Zoom Inspect + Direct Gallery Save)
        val reviewShot = pendingReviewShot
        if (reviewShot != null && !reviewShot.bitmap.isRecycled) {
            val reviewFilter = remember(reviewShot.preset, reviewShot.intensity) {
                if (reviewShot.preset == FilterPresets.NONE || reviewShot.intensity <= 0.01f) {
                    null
                } else {
                    val m = BitmapProcessor.buildPresetColorMatrix(reviewShot.preset, reviewShot.intensity)
                    ColorFilter.colorMatrix(ColorMatrix(m.array))
                }
            }
            CameraQuickReviewOverlay(
                bitmap = reviewShot.bitmap,
                colorFilter = reviewFilter,
                aspectRatio = aspectRatio,
                stamp = reviewShot.stamp,
                lang = lang,
                isSavingPhoto = isSavingReviewPhoto,
                captureMode = reviewShot.captureMode,
                beautyIntensity = reviewShot.beautyIntensity,
                onRetake = {
                    if (!isSavingReviewPhoto) {
                        val bmp = reviewShot.bitmap
                        pendingReviewShot = null
                        if (!bmp.isRecycled) bmp.recycle()
                    }
                },
                onSavePhoto = if (onSavePhotoDirectly != null) {
                    {
                        if (!isSavingReviewPhoto && !reviewShot.bitmap.isRecycled) {
                            isSavingReviewPhoto = true
                            coroutineScope.launch {
                                try {
                                    val result = onSavePhotoDirectly(
                                        reviewShot.bitmap,
                                        reviewShot.preset,
                                        reviewShot.intensity,
                                        reviewShot.stamp
                                    )
                                    if (result.isSuccess) {
                                        val bmp = reviewShot.bitmap
                                        pendingReviewShot = null
                                        if (!bmp.isRecycled) bmp.recycle()
                                    }
                                } finally {
                                    isSavingReviewPhoto = false
                                }
                            }
                        }
                    }
                } else {
                    null
                },
                onUsePhoto = {
                    if (!isSavingReviewPhoto && !reviewShot.bitmap.isRecycled) {
                        pendingReviewShot = null
                        onPhotoCaptured(
                            reviewShot.bitmap,
                            reviewShot.preset,
                            reviewShot.intensity,
                            reviewShot.stamp
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun CameraCloseButton(
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .testTag("close_camera_button")
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = AppStrings.cancel(lang),
            tint = Color.White
        )
    }
}

@Composable
private fun CameraFlashButton(
    flashMode: CameraFlashMode,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .testTag("toggle_flash_button")
    ) {
        val (flashIcon, flashColor) = when (flashMode) {
            CameraFlashMode.ON -> Icons.Default.FlashOn to AccentAmber
            CameraFlashMode.AUTO -> Icons.Default.FlashAuto to AccentCyan
            CameraFlashMode.TORCH -> Icons.Default.FlashlightOn to AccentAmber
            CameraFlashMode.OFF -> Icons.Default.FlashOff to Color.White
        }
        Icon(
            imageVector = flashIcon,
            contentDescription = AppStrings.cameraFlashLabel(flashMode, lang),
            tint = flashColor
        )
    }
}

@Composable
private fun CameraProToolsButton(
    showProDrawer: Boolean,
    proHighlighted: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (showProDrawer) AccentPurple.copy(alpha = 0.34f)
                else if (proHighlighted) AccentPurple.copy(alpha = 0.18f)
                else Color.Black.copy(alpha = 0.55f),
                CircleShape
            )
            .border(
                width = 1.dp,
                color = if (proHighlighted) AccentPurple else Color.Transparent,
                shape = CircleShape
            )
            .testTag("toggle_camera_pro_button")
    ) {
        Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = AppStrings.cameraProToolsLabel(lang),
            tint = if (proHighlighted) AccentPurple else Color.White
        )
    }
}

@Composable
private fun CameraFiltersToggleButton(
    showFilterStrip: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                if (showFilterStrip) AccentCyan.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.55f),
                CircleShape
            )
            .border(
                width = 1.dp,
                color = if (showFilterStrip) AccentCyan else Color.Transparent,
                shape = CircleShape
            )
            .testTag("toggle_camera_filters_button")
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = AppStrings.liveFilters(lang),
            tint = if (showFilterStrip) AccentCyan else Color.White
        )
    }
}

@Composable
private fun CameraGalleryButton(
    lang: AppLanguage,
    lastShotThumbnail: Bitmap? = null,
    onClick: () -> Unit
) {
    val thumbImage = remember(lastShotThumbnail) {
        lastShotThumbnail?.takeIf { !it.isRecycled }?.asImageBitmap()
    }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .border(
                width = if (thumbImage != null) 1.5.dp else 1.dp,
                color = if (thumbImage != null) AccentCyan.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.18f),
                shape = CircleShape
            )
            .testTag("camera_gallery_button")
    ) {
        if (thumbImage != null) {
            Image(
                bitmap = thumbImage,
                contentDescription = AppStrings.cameraGalleryShortcut(lang),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = AppStrings.cameraGalleryShortcut(lang),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun CameraLensSwitchButton(
    lensSwitchTurns: Int,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val switchRotation by animateFloatAsState(
        targetValue = lensSwitchTurns * 180f,
        animationSpec = spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow),
        label = "camera_lens_switch_rot"
    )
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = if (enabled) 0.55f else 0.30f), CircleShape)
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.18f else 0.08f), CircleShape)
            .testTag("switch_camera_lens_button")
    ) {
        Icon(
            imageVector = Icons.Default.Cameraswitch,
            contentDescription = "Switch Camera",
            tint = if (enabled) Color.White else Color.White.copy(alpha = 0.42f),
            modifier = Modifier.graphicsLayer { rotationZ = switchRotation }
        )
    }
}

@Composable
private fun CameraShutterButton(
    buttonSize: androidx.compose.ui.unit.Dp,
    countdownSeconds: Int,
    hasActiveFilter: Boolean,
    isCapturing: Boolean,
    timerMode: CameraTimerMode,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val shutterInteraction = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val ringColor = when {
        countdownSeconds > 0 -> AccentAmber
        hasActiveFilter -> AccentCyan
        else -> Color.White.copy(alpha = 0.34f)
    }
    Box(
        modifier = Modifier
            .size(buttonSize)
            .pressBounce(shutterInteraction, pressedScale = 0.90f, enabled = !isCapturing)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.24f))
            .border(2.5.dp, ringColor, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                interactionSource = shutterInteraction,
                indication = null,
                enabled = !isCapturing,
                onClick = {
                    haptic.studioPress()
                    onClick()
                }
            )
            .testTag("camera_shutter_button"),
        contentAlignment = Alignment.Center
    ) {
        when {
            isCapturing -> {
                CircularProgressIndicator(
                    color = Color.Black,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
            timerMode != CameraTimerMode.OFF -> {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = AppStrings.cameraTimerTitle(lang),
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun CameraStatusPillsRow(
    selectedPreset: FilterPreset,
    aspectRatio: CameraAspectRatio,
    timerMode: CameraTimerMode,
    captureMode: CameraCaptureMode,
    resolutionTier: CameraResolutionTier,
    whiteBalance: CameraWhiteBalance,
    exposureIndex: Int = 0,
    exposureStep: Float = 0.33f,
    focusMode: CameraFocusMode = CameraFocusMode.CONTINUOUS_AF,
    isAfSupported: Boolean = true,
    focusStatus: CameraFocusStatus? = null,
    isAfAeLocked: Boolean,
    lang: AppLanguage,
    onToggleFilterStrip: () -> Unit,
    onToggleProDrawer: () -> Unit,
    onUnlockAfAe: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (selectedPreset != FilterPresets.NONE) AccentCyan.copy(alpha = 0.92f)
                    else Color.Black.copy(alpha = 0.55f)
                )
                .border(
                    width = 1.dp,
                    color = if (selectedPreset != FilterPresets.NONE) AccentCyan else Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable(onClick = onToggleFilterStrip)
                .padding(horizontal = 11.dp, vertical = 7.dp)
                .semantics(mergeDescendants = true) {}
                .testTag("camera_live_filter_badge")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = AppStrings.liveFilters(lang),
                    tint = if (selectedPreset != FilterPresets.NONE) Color.Black else AccentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (selectedPreset == FilterPresets.NONE) AppStrings.liveFilters(lang) else selectedPreset.name,
                    color = if (selectedPreset != FilterPresets.NONE) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Capture Priority + Resolution Telemetry Pill
        val modeAccent = if (captureMode == CameraCaptureMode.HDR_STUDIO || captureMode == CameraCaptureMode.NIGHT) {
            AccentAmber
        } else {
            AccentCyan
        }
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkroomGlassStrong)
                .border(1.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .clickable(onClick = onToggleProDrawer)
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("camera_quality_telemetry_pill"),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${captureMode.shortBadge}•${resolutionTier.badge}",
                fontFamily = MonoFontFamily,
                color = modeAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
            if (whiteBalance != CameraWhiteBalance.AUTO) {
                Text(
                    text = whiteBalance.shortBadge,
                    fontFamily = MonoFontFamily,
                    color = AccentAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Autofocus Telemetry Pill (AF-C / AF-S / AE)
        val afAccent = when (focusStatus) {
            CameraFocusStatus.LOCKED -> SuccessGreen
            CameraFocusStatus.FAILED_LOW_CONTRAST, CameraFocusStatus.AE_AF_LOCKED -> AccentAmber
            else -> AccentCyan
        }
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkroomGlassStrong)
                .border(1.dp, afAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .clickable(onClick = onToggleProDrawer)
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .testTag("camera_status_af_pill"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (!isAfSupported) "AE" else focusMode.shortBadge,
                fontFamily = MonoFontFamily,
                color = afAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }

        if (exposureIndex != 0) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentAmber.copy(alpha = 0.92f))
                    .clickable(onClick = onToggleProDrawer)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("camera_status_ev_pill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CameraStudioUtils.formatExposureEv(exposureIndex, exposureStep),
                    fontFamily = MonoFontFamily,
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (isAfAeLocked) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentAmber.copy(alpha = 0.90f))
                    .clickable(onClick = onUnlockAfAe)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("camera_status_af_ae_lock_pill"),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = if (isAfSupported) AppStrings.cameraAfAeLocked(lang) else AppStrings.cameraAeOnlyLocked(lang),
                    tint = Color.Black,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = if (isAfSupported) "AE/AF" else "AE",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (timerMode != CameraTimerMode.OFF || aspectRatio != CameraAspectRatio.FULL) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(1.dp, AccentAmber.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleProDrawer)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (aspectRatio != CameraAspectRatio.FULL) {
                    Text(
                        text = aspectRatio.label,
                        color = AccentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (timerMode != CameraTimerMode.OFF) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = AppStrings.cameraTimerLabel(timerMode, lang),
                        color = AccentAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraLiveFilterStrip(
    visible: Boolean,
    compact: Boolean,
    selectedPreset: FilterPreset,
    filterIntensity: Float,
    selectedCategory: FilterCategory,
    showFavoritesOnly: Boolean = false,
    favoritePresetIds: Set<String> = emptySet(),
    categoryPresets: List<FilterPreset>,
    lang: AppLanguage,
    onIntensityChange: (Float) -> Unit,
    onToggleFavorites: () -> Unit = {},
    onSelectCategory: (FilterCategory) -> Unit,
    onSelectPreset: (FilterPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        val trayShape = if (compact) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(trayShape)
                .background(Color.Black.copy(alpha = if (compact) 0.62f else 0.56f))
                .then(
                    if (compact) {
                        Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), trayShape)
                    } else {
                        Modifier
                    }
                )
                .padding(vertical = if (compact) 6.dp else 8.dp)
                .testTag("camera_live_filter_strip"),
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        ) {
            AnimatedVisibility(visible = selectedPreset != FilterPresets.NONE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (compact) 12.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.cameraFilterStrengthLabel(lang),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = filterIntensity,
                        onValueChange = { onIntensityChange(it.coerceIn(0.1f, 1.0f)) },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentCyan,
                            activeTrackColor = AccentCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(if (compact) 24.dp else 28.dp)
                            .testTag("camera_filter_intensity_slider")
                    )
                    Text(
                        text = "${(filterIntensity * 100f).roundToInt()}%",
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = if (compact) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (showFavoritesOnly) AccentAmber else Color.White.copy(alpha = 0.10f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (showFavoritesOnly) AccentAmber else AccentAmber.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onToggleFavorites() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("camera_filter_cat_favorites"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.favoritesChipLabel(lang),
                        color = if (showFavoritesOnly) Color.Black else AccentAmber,
                        fontSize = 10.sp,
                        fontWeight = if (showFavoritesOnly) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                FilterCategory.values().forEach { cat ->
                    val isCatSelected = !showFavoritesOnly && selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isCatSelected) AccentCyan else Color.White.copy(alpha = 0.10f)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("camera_filter_cat_${cat.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.filterCategory(cat, lang),
                            color = if (isCatSelected) Color.Black else Color.White,
                            fontSize = 10.sp,
                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
            ) {
                items(categoryPresets, key = { it.id }) { preset ->
                    val isSelected = selectedPreset.id == preset.id
                    CameraLiveFilterItem(
                        preset = preset,
                        isSelected = isSelected,
                        isFavorite = preset.id in favoritePresetIds,
                        compact = compact,
                        onClick = { onSelectPreset(preset) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraLiveFilterItem(
    preset: FilterPreset,
    isSelected: Boolean,
    isFavorite: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val thumbSize = if (compact) 46.dp else 58.dp
    val itemWidth = if (compact) 56.dp else 66.dp
    val swatchColor = remember(preset.id) {
        when {
            preset == FilterPresets.NONE -> Color(0xFF1F2430)
            preset.id == "cinestill_800t" -> Color(0xFF0E4D64)
            preset.id == "velvia_50" -> Color(0xFF047857)
            preset.id == "ilford_hp5" -> Color(0xFF3F3F46)
            preset.id == "gold_200" -> Color(0xFFB45309)
            preset.isSepia -> Color(0xFF704214)
            preset.isGrayscale -> Color(0xFF424242)
            preset.id == "high_contrast" -> Color(0xFF1A1A1A)
            preset.category == FilterCategory.PORTRAIT -> Color(0xFFD49A89)
            preset.category == FilterCategory.CINEMATIC -> Color(0xFF1E3A5F)
            preset.category == FilterCategory.VINTAGE -> Color(0xFF8D6E63)
            preset.category == FilterCategory.BLACK_WHITE -> Color(0xFF424242)
            preset.category == FilterCategory.AESTHETIC -> Color(0xFF9575CD)
            preset.category == FilterCategory.LANDSCAPE -> Color(0xFF2E7D32)
            else -> Color(0xFF37474F)
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(itemWidth)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .testTag("camera_filter_${preset.id}")
    ) {
        Box(
            modifier = Modifier
                .size(thumbSize)
                .clip(RoundedCornerShape(if (compact) 10.dp else 12.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            swatchColor.copy(alpha = 0.96f),
                            swatchColor.copy(alpha = 0.65f)
                        )
                    )
                )
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) AccentCyan else StudioBorder,
                    shape = RoundedCornerShape(if (compact) 10.dp else 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (preset == FilterPresets.NONE) "RAW" else preset.name.take(3).uppercase(),
                color = Color.White,
                fontSize = if (compact) 11.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(if (compact) 14.dp else 16.dp)
                        .background(AccentCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp)
                    )
                }
            }
            if (isFavorite) {
                Text(
                    text = "★",
                    color = AccentAmber,
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(if (compact) 2.dp else 4.dp))

        Text(
            text = preset.name,
            color = if (isSelected) AccentCyan else Color.White,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CameraNightHudPill(
    isNightMode: Boolean,
    isLowLight: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = isNightMode
    val bgColor = when {
        active -> AccentAmber.copy(alpha = 0.92f)
        isLowLight -> AccentAmber.copy(alpha = 0.22f)
        else -> Color.Black.copy(alpha = 0.54f)
    }
    val borderColor = when {
        active -> AccentAmber
        isLowLight -> AccentAmber.copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.20f)
    }
    val fgColor = if (active) Color.Black else if (isLowLight) AccentAmber else Color.White
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {}
            .testTag("camera_hud_night_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.NightsStay,
            contentDescription = AppStrings.cameraNightModeSettingTitle(lang),
            tint = fgColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = AppStrings.cameraNightModePillLabel(lang),
            color = fgColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CameraBeautyHudPill(
    beautyMode: CameraBeautyMode,
    beautyIntensity: Float,
    expanded: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = beautyIntensity > 0.01f
    val bgColor = when {
        expanded -> AccentPurple.copy(alpha = 0.90f)
        active -> Color(0xCC1B1228)
        else -> Color.Black.copy(alpha = 0.54f)
    }
    val borderColor = when {
        expanded -> AccentPurple
        active -> AccentPurple.copy(alpha = 0.78f)
        else -> Color.White.copy(alpha = 0.20f)
    }
    val fgColor = when {
        expanded -> Color.Black
        active -> AccentPurple
        else -> Color.White
    }
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {}
            .testTag("camera_hud_beauty_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.FaceRetouchingNatural,
            contentDescription = AppStrings.cameraBeautyTitle(lang),
            tint = fgColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = AppStrings.cameraBeautyHudBadge(beautyMode, beautyIntensity, lang),
            color = fgColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CameraHudBeautyQuickBar(
    beautyIntensity: Float,
    lang: AppLanguage,
    onBeautyIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = beautyIntensity.coerceIn(0f, 1f)
    val activeMode = CameraBeautyMode.fromIntensity(clamped)
    Column(
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xDE12131D))
            .border(1.dp, AccentPurple.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("camera_hud_beauty_bar"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CameraBeautyMode.values().forEach { mode ->
                    val selected = mode == activeMode
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AccentPurple else Color.White.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (selected) AccentPurple else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onBeautyIntensityChange(mode.defaultIntensity) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .semantics(mergeDescendants = true) {}
                            .testTag("camera_hud_beauty_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.cameraBeautyModeLabel(mode, lang),
                            color = if (selected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Text(
                text = "${(clamped * 100f).roundToInt()}%",
                color = if (clamped > 0.01f) AccentPurple else TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = clamped,
            onValueChange = { onBeautyIntensityChange(it.coerceIn(0f, 1f)) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = AccentPurple,
                activeTrackColor = AccentPurple,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("camera_hud_beauty_slider")
        )
    }
}

@Composable
private fun CameraNightSteadyIndicator(
    captureMode: CameraCaptureMode,
    isLowLightScene: Boolean,
    isDeviceSteady: Boolean,
    isCapturingNightFrame: Boolean,
    lang: AppLanguage,
    onEnableNightMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNight = captureMode == CameraCaptureMode.NIGHT
    if (!isNight && !isLowLightScene && !isCapturingNightFrame) return

    val (label, tint, icon) = when {
        isCapturingNightFrame -> Triple(
            AppStrings.cameraNightCapturingHold(lang),
            AccentAmber,
            Icons.Default.NightsStay
        )
        isNight && isDeviceSteady -> Triple(
            AppStrings.cameraNightSteadyReady(lang),
            SuccessGreen,
            Icons.Default.NightsStay
        )
        isNight -> Triple(
            AppStrings.cameraNightLowLightHoldHint(lang),
            AccentAmber,
            Icons.Default.NightsStay
        )
        else -> Triple(
            AppStrings.cameraLowLightDetectedHint(lang),
            AccentCyan,
            Icons.Default.NightsStay
        )
    }

    Row(
        modifier = modifier
            .then(
                if (!isNight && isLowLightScene) {
                    Modifier.minimumInteractiveComponentSize().clickable(onClick = onEnableNightMode)
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xD80D111A))
            .border(1.dp, tint.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .semantics(mergeDescendants = true) {}
            .testTag("camera_night_steady_indicator"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isCapturingNightFrame) {
            CircularProgressIndicator(
                color = tint,
                strokeWidth = 2.dp,
                modifier = Modifier.size(13.dp)
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
