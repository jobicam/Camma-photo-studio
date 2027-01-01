package com.example

import android.Manifest
import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Looper
import android.view.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraFocusPoint
import com.example.model.CameraGridMode
import com.example.model.CameraResolutionTier
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.CameraWhiteBalance
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.processing.AppUpdateChecker
import com.example.processing.CameraPhotoQualityProcessor
import com.example.processing.ImageExporter
import com.example.processing.StampRenderer
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.CameraGridOverlay
import com.example.ui.components.CameraProControlDrawer
import com.example.ui.components.CameraQuickReviewOverlay
import com.example.ui.components.FocusReticleOverlay
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
class CameraQualityBeta4RobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun photoQualityProcessor_hdrStudioLiftsShadowsAndRecoversHighlights() {
        val src = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        for (y in 0 until 32) {
            for (x in 0 until 32) {
                val color = if (x < 16) {
                    Color.rgb(24, 24, 24)
                } else {
                    Color.rgb(246, 246, 246)
                }
                src.setPixel(x, y, color)
            }
        }

        val offOut = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = src,
            captureMode = CameraCaptureMode.MAX_QUALITY,
            enhanceLevel = CameraEnhanceLevel.OFF
        )
        assertTrue(offOut === src)

        val hdrOut = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = src,
            captureMode = CameraCaptureMode.HDR_STUDIO,
            enhanceLevel = CameraEnhanceLevel.NATURAL
        )
        assertFalse(hdrOut.isRecycled)
        val shadowSample = Color.red(hdrOut.getPixel(4, 16))
        val highlightSample = Color.red(hdrOut.getPixel(26, 16))
        assertTrue("Shadow pixel should lift above 24, got $shadowSample", shadowSample > 24)
        assertTrue("Highlight pixel should recover below 246, got $highlightSample", highlightSample < 246)
    }

    @Test
    fun photoQualityProcessor_nightCleanSmoothsShadowNoiseWithoutCrashingOnTinyBitmaps() {
        val tiny = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(120, 140, 160))
        }
        val tinyOut = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = tiny,
            captureMode = CameraCaptureMode.MAX_QUALITY,
            enhanceLevel = CameraEnhanceLevel.NIGHT_CLEAN
        )
        assertEquals(1, tinyOut.width)

        val noisy = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        for (y in 0 until 24) {
            for (x in 0 until 24) {
                val c = if ((x + y) % 2 == 0) Color.rgb(20, 32, 24) else Color.rgb(34, 20, 38)
                noisy.setPixel(x, y, c)
            }
        }
        val cleaned = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = noisy,
            captureMode = CameraCaptureMode.MAX_QUALITY,
            enhanceLevel = CameraEnhanceLevel.NIGHT_CLEAN
        )
        val p1 = cleaned.getPixel(12, 12)
        val p2 = cleaned.getPixel(13, 12)
        val chromaGapBefore = abs(20 - 34) + abs(32 - 20)
        val chromaGapAfter = abs(Color.red(p1) - Color.red(p2)) + abs(Color.green(p1) - Color.green(p2))
        assertTrue("Night Clean should reduce alternating shadow noise", chromaGapAfter < chromaGapBefore)
    }

    @Test
    fun horizonLevelMath_computesUprightTiltedAndFlatStatesAccurately() {
        val upright = CameraStudioUtils.computeHorizonRollDegrees(
            ax = 0f,
            ay = 9.81f,
            az = 0f,
            displayRotation = Surface.ROTATION_0
        )
        assertNotNull(upright)
        assertTrue(CameraStudioUtils.isHorizonLevel(upright))

        val tilted = CameraStudioUtils.computeHorizonRollDegrees(
            ax = 3.0f,
            ay = 9.3f,
            az = 0f,
            displayRotation = Surface.ROTATION_0
        )
        assertNotNull(tilted)
        assertFalse(CameraStudioUtils.isHorizonLevel(tilted))
        assertTrue(abs(tilted!!) > 10f)

        val landscapeUpright = CameraStudioUtils.computeHorizonRollDegrees(
            ax = 9.81f,
            ay = 0f,
            az = 0f,
            displayRotation = Surface.ROTATION_90
        )
        assertNotNull(landscapeUpright)
        assertTrue(CameraStudioUtils.isHorizonLevel(landscapeUpright))

        val flatOnTable = CameraStudioUtils.computeHorizonRollDegrees(
            ax = 0.1f,
            ay = 0.1f,
            az = 9.80f,
            displayRotation = Surface.ROTATION_0
        )
        assertNull(flatOnTable)
    }

    @Test
    fun viewModel_persistsCameraQualityPreferencesAndPreserves4KCapture() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings {
            it.copy(
                cameraCaptureMode = CameraCaptureMode.HDR_STUDIO,
                cameraEnhanceLevel = CameraEnhanceLevel.CRISP_PRO,
                cameraWhiteBalance = CameraWhiteBalance.DAYLIGHT,
                cameraResolutionTier = CameraResolutionTier.ULTRA_4K,
                cameraQuickReview = true,
                maxResolution = 2048
            )
        }

        val reloadedVm = PhotoEditorViewModel(app, SavedStateHandle())
        val loadedSettings = reloadedVm.uiState.value.settings
        assertEquals(CameraCaptureMode.HDR_STUDIO, loadedSettings.cameraCaptureMode)
        assertEquals(CameraEnhanceLevel.CRISP_PRO, loadedSettings.cameraEnhanceLevel)
        assertEquals(CameraWhiteBalance.DAYLIGHT, loadedSettings.cameraWhiteBalance)
        assertEquals(CameraResolutionTier.ULTRA_4K, loadedSettings.cameraResolutionTier)
        assertTrue(loadedSettings.cameraQuickReview)

        val largeCapture = Bitmap.createBitmap(3200, 2400, Bitmap.Config.ARGB_8888)
        reloadedVm.loadCapturedBitmap(largeCapture)
        val deadline = System.currentTimeMillis() + 5_000L
        while (reloadedVm.uiState.value.workingBitmap?.width != 3200 && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(25L)
        }
        assertEquals(3200, reloadedVm.uiState.value.workingBitmap?.width)
        assertEquals(2400, reloadedVm.uiState.value.workingBitmap?.height)
    }

    @Test
    fun proDrawerAndOverlays_selectQualityControlsAndTriggerQuickReviewDirectSave() {
        var selectedMode = CameraCaptureMode.MAX_QUALITY
        var selectedEnhance = CameraEnhanceLevel.NATURAL
        var selectedWb = CameraWhiteBalance.AUTO
        var selectedRes = CameraResolutionTier.ULTRA_4K
        var lockToggled = false
        var directSaveClicked = false

        val previewBmp = Bitmap.createBitmap(200, 150, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(60, 110, 160))
        }

        composeTestRule.setContent {
            CammaTheme {
                var showReview by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxSize()) {
                    CameraProControlDrawer(
                        visible = !showReview,
                        aspectRatio = CameraAspectRatio.FULL,
                        timerMode = CameraTimerMode.OFF,
                        gridMode = CameraGridMode.CROSSHAIR,
                        exposureSupported = true,
                        exposureIndex = 0,
                        exposureMin = -4,
                        exposureMax = 4,
                        exposureStep = 0.5f,
                        mirrorFrontCamera = true,
                        quickReviewEnabled = true,
                        captureMode = selectedMode,
                        enhanceLevel = selectedEnhance,
                        whiteBalance = selectedWb,
                        resolutionTier = selectedRes,
                        lang = AppLanguage.ENGLISH,
                        onSelectAspectRatio = {},
                        onSelectTimerMode = {},
                        onSelectGridMode = {},
                        onExposureChange = {},
                        onToggleMirrorFront = {},
                        onToggleQuickReview = { showReview = true },
                        onSelectCaptureMode = { selectedMode = it },
                        onSelectEnhanceLevel = { selectedEnhance = it },
                        onSelectWhiteBalance = { selectedWb = it },
                        onSelectResolutionTier = { selectedRes = it }
                    )
                    CameraGridOverlay(
                        gridMode = CameraGridMode.CROSSHAIR,
                        aspectRatio = CameraAspectRatio.FULL,
                        horizonRollDegrees = 0.4f
                    )
                    FocusReticleOverlay(
                        focusPoint = CameraFocusPoint(
                            x = 120f,
                            y = 620f,
                            locked = true,
                            isAeAfLocked = true,
                            timestampMs = 10L
                        ),
                        lang = AppLanguage.ENGLISH,
                        onToggleAeAfLock = { lockToggled = true }
                    )
                    if (showReview) {
                        CameraQuickReviewOverlay(
                            bitmap = previewBmp,
                            colorFilter = null,
                            aspectRatio = CameraAspectRatio.RATIO_4_3,
                            stamp = StudioStampState(),
                            lang = AppLanguage.ENGLISH,
                            onRetake = {},
                            onSavePhoto = { directSaveClicked = true },
                            onUsePhoto = {}
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("camera_horizon_tilt_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_af_ae_lock_pill").assertIsDisplayed().performClick()
        assertTrue(lockToggled)

        composeTestRule.onNodeWithTag("camera_capture_mode_hdr_studio").performScrollTo().performClick()
        assertEquals(CameraCaptureMode.HDR_STUDIO, selectedMode)

        composeTestRule.onNodeWithTag("camera_enhance_crisp_pro").performScrollTo().performClick()
        assertEquals(CameraEnhanceLevel.CRISP_PRO, selectedEnhance)

        composeTestRule.onNodeWithTag("camera_wb_daylight").performScrollTo().performClick()
        assertEquals(CameraWhiteBalance.DAYLIGHT, selectedWb)

        composeTestRule.onNodeWithTag("camera_res_studio_2k").performScrollTo().performClick()
        assertEquals(CameraResolutionTier.STUDIO_2K, selectedRes)

        composeTestRule.onNodeWithTag("camera_review_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("camera_quick_review").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_save_photo_button").assertIsDisplayed().performClick()
        assertTrue(directSaveClicked)
    }

    @Test
    fun cameraCaptureView_displaysQualityTelemetryPillInPortrait() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)

        composeTestRule.setContent {
            CammaTheme {
                CameraCaptureView(
                    defaultCaptureMode = CameraCaptureMode.HDR_STUDIO,
                    defaultResolutionTier = CameraResolutionTier.ULTRA_4K,
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_quality_telemetry_pill").assertIsDisplayed()
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun transformCapturedBitmap_rotationsAndMirroringProduceUprightPixels() {
        // Quadrant bitmap (80x40): TL=Red, TR=Green, BL=Blue, BR=Yellow
        val src = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888)
        for (y in 0 until 40) {
            for (x in 0 until 80) {
                val color = when {
                    x < 40 && y < 20 -> Color.RED
                    x >= 40 && y < 20 -> Color.GREEN
                    x < 40 && y >= 20 -> Color.BLUE
                    else -> Color.YELLOW
                }
                src.setPixel(x, y, color)
            }
        }

        // Rotation 0, no mirror -> preserved quadrants
        val r0 = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 0,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(80, r0.width)
        assertEquals(40, r0.height)
        assertEquals(Color.RED, r0.getPixel(10, 5))
        assertEquals(Color.GREEN, r0.getPixel(70, 5))
        assertEquals(Color.BLUE, r0.getPixel(10, 35))
        assertEquals(Color.YELLOW, r0.getPixel(70, 35))

        // Rotation 0, mirrored front camera -> left/right swapped
        val r0Mirrored = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 0,
            mirrorHorizontal = true,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(Color.GREEN, r0Mirrored.getPixel(10, 5))
        assertEquals(Color.RED, r0Mirrored.getPixel(70, 5))
        assertEquals(Color.YELLOW, r0Mirrored.getPixel(10, 35))
        assertEquals(Color.BLUE, r0Mirrored.getPixel(70, 35))

        // Rotation 90 CW -> axes swap to 40x80: old BL(Blue)->TL, old TL(Red)->TR, old BR(Yellow)->BL, old TR(Green)->BR
        val r90 = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 90,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(40, r90.width)
        assertEquals(80, r90.height)
        assertEquals(Color.BLUE, r90.getPixel(5, 10))
        assertEquals(Color.RED, r90.getPixel(35, 10))
        assertEquals(Color.YELLOW, r90.getPixel(5, 70))
        assertEquals(Color.GREEN, r90.getPixel(35, 70))

        // Rotation 90 CW + mirrorHorizontal -> swaps left/right of r90
        val r90Mirrored = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 90,
            mirrorHorizontal = true,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(Color.RED, r90Mirrored.getPixel(5, 10))
        assertEquals(Color.BLUE, r90Mirrored.getPixel(35, 10))

        // Rotation 180 -> TL becomes Yellow, TR becomes Blue
        val r180 = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 180,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(80, r180.width)
        assertEquals(40, r180.height)
        assertEquals(Color.YELLOW, r180.getPixel(10, 5))
        assertEquals(Color.BLUE, r180.getPixel(70, 5))

        // Rotation 270 CW -> axes swap to 40x80: old TR(Green)->TL, old BR(Yellow)->TR
        val r270 = CameraStudioUtils.transformCapturedBitmap(
            source = src,
            rotationDegrees = 270,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048
        )
        assertEquals(40, r270.width)
        assertEquals(80, r270.height)
        assertEquals(Color.GREEN, r270.getPixel(5, 10))
        assertEquals(Color.YELLOW, r270.getPixel(35, 10))
    }

    @Test
    fun decodeJpegBytesBounded_subsamplesOversizedCaptures() {
        val raw = Bitmap.createBitmap(1600, 1200, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(44, 118, 182))
        }
        val bytes = ByteArrayOutputStream().use { out ->
            raw.compress(Bitmap.CompressFormat.JPEG, 90, out)
            out.toByteArray()
        }
        val decoded = CameraStudioUtils.decodeJpegBytesBounded(bytes, maxDimension = 400)
        assertNotNull(decoded)
        assertEquals(Bitmap.Config.ARGB_8888, decoded!!.config)
        assertTrue("Expected subsampled width <= 800, got ${decoded.width}", decoded.width <= 800)
        assertTrue("Expected non-zero height, got ${decoded.height}", decoded.height > 0)
        assertNull(CameraStudioUtils.decodeJpegBytesBounded(ByteArray(0), maxDimension = 400))
    }

    @Test
    fun cameraCaptureView_usesInstantViewfinderWithoutLiveFilterFrameOverlayAndSwitchesLensCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)

        composeTestRule.setContent {
            CammaTheme {
                CameraCaptureView(
                    defaultCaptureMode = CameraCaptureMode.FAST_ZSL,
                    defaultResolutionTier = CameraResolutionTier.STUDIO_2K,
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_live_filter_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_filter_grayscale").performClick()
        composeTestRule.onNodeWithTag("camera_filter_intensity_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_filtered_viewfinder").assertDoesNotExist()
        composeTestRule.onNodeWithTag("switch_camera_lens_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("camera_quality_telemetry_pill").assertIsDisplayed()
    }

    @Test
    fun cammaBranding_completelyReplacesLuminaAndLumiaAcrossCoreOutputs() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertEquals("Camma", app.getString(R.string.app_name))
        assertEquals("Pictures/Camma", ImageExporter.ALBUM_DIRECTORY)
        assertTrue(AppUpdateChecker.DEFAULT_UPDATE_FEED_URL.contains("Camma-photo-studio"))
        assertFalse(AppUpdateChecker.DEFAULT_UPDATE_FEED_URL.contains("Lumina", ignoreCase = true))
        assertFalse(AppUpdateChecker.DEFAULT_UPDATE_FEED_URL.contains("Lumia", ignoreCase = true))

        val base = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(25, 30, 40))
        }
        val stamped = StampRenderer.applyStudioStamp(
            source = base,
            stamp = StudioStampState(
                style = StudioStampStyle.CIRCULAR_SEAL,
                label = "CAMMA STUDIO"
            ),
            dateOverride = "2026.12.13"
        )
        assertEquals(400, stamped.width)
        assertEquals(300, stamped.height)
        assertFalse(stamped === base)
    }

    @Test
    fun orientationMappingAndAspectStrategy_remainDeterministicAcrossAngles() {
        assertNull(CameraStudioUtils.surfaceRotationForOrientationDegrees(-1))
        assertEquals(Surface.ROTATION_0, CameraStudioUtils.surfaceRotationForOrientationDegrees(0))
        assertEquals(Surface.ROTATION_270, CameraStudioUtils.surfaceRotationForOrientationDegrees(90))
        assertEquals(Surface.ROTATION_180, CameraStudioUtils.surfaceRotationForOrientationDegrees(180))
        assertEquals(Surface.ROTATION_90, CameraStudioUtils.surfaceRotationForOrientationDegrees(270))

        assertEquals(CameraAspectRatio.RATIO_16_9, CameraStudioUtils.effectiveSensorAspectRatio(CameraAspectRatio.RATIO_16_9))
        assertEquals(CameraAspectRatio.RATIO_4_3, CameraStudioUtils.effectiveSensorAspectRatio(CameraAspectRatio.RATIO_4_3))
        assertEquals(CameraAspectRatio.RATIO_4_3, CameraStudioUtils.effectiveSensorAspectRatio(CameraAspectRatio.RATIO_1_1))
        assertEquals(CameraAspectRatio.RATIO_4_3, CameraStudioUtils.effectiveSensorAspectRatio(CameraAspectRatio.FULL))
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun decodeJpegWithOomFallback_andProcessor_handleCorruptBytesAndImmutableInputsSafely() {
        assertNull(CameraStudioUtils.decodeJpegBytesWithOomFallback(ByteArray(0), maxDimension = 3840))
        assertNull(CameraStudioUtils.decodeJpegBytesWithOomFallback(byteArrayOf(1, 2, 3, 4), maxDimension = 3840))

        val mutableSrc = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(30, 40, 50))
        }
        val reused = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = mutableSrc,
            captureMode = CameraCaptureMode.MAX_QUALITY,
            enhanceLevel = CameraEnhanceLevel.NATURAL
        )
        assertTrue("Mutable ARGB_8888 input should be processed in-place to save peak heap", reused === mutableSrc)

        val immutableSrc = mutableSrc.copy(Bitmap.Config.ARGB_8888, false)
        val processedCopy = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = immutableSrc,
            captureMode = CameraCaptureMode.MAX_QUALITY,
            enhanceLevel = CameraEnhanceLevel.CRISP_PRO
        )
        assertFalse("Immutable input must yield a distinct processed bitmap", processedCopy === immutableSrc)
        assertFalse(processedCopy.isRecycled)
    }

    @Test
    fun viewModel_loadCapturedBitmap_ignoresRecycledInputSafely() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        val deadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20L)
        }
        val initialBitmap = vm.uiState.value.workingBitmap
        assertNotNull(initialBitmap)

        val recycled = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        recycled.recycle()
        vm.loadCapturedBitmap(recycled)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        assertFalse(vm.uiState.value.isProcessing)
        assertTrue(vm.uiState.value.workingBitmap === initialBitmap)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun fullModeViewfinderCrop_matchesVisibleScreenAspectInPortraitAndLandscape() {
        val portraitSensor = Bitmap.createBitmap(300, 400, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(20, 90, 150))
        }
        // Portrait screen (1080x2160 -> 1:2 ratio), portrait capture -> crops width to 200x400
        val fullPortrait = CameraStudioUtils.transformCapturedBitmap(
            source = portraitSensor,
            rotationDegrees = 0,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048,
            viewfinderWidth = 1080,
            viewfinderHeight = 2160
        )
        assertEquals(200, fullPortrait.width)
        assertEquals(400, fullPortrait.height)

        // Same portrait-locked viewfinder (1080x2160) rotated physically 90deg to landscape capture -> 400x200
        val fullRotatedLandscape = CameraStudioUtils.transformCapturedBitmap(
            source = portraitSensor,
            rotationDegrees = 90,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 2048,
            viewfinderWidth = 1080,
            viewfinderHeight = 2160
        )
        assertEquals(400, fullRotatedLandscape.width)
        assertEquals(200, fullRotatedLandscape.height)
    }

    @Test
    fun focusReticleInlineEv_andQuickReviewBadge_updateExposureAndRenderModeTag() {
        var evIndex = 0
        val sampleBmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(55, 85, 115))
        }
        composeTestRule.setContent {
            CammaTheme {
                var currentEv by remember { mutableStateOf(0) }
                var showReview by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxSize()) {
                    FocusReticleOverlay(
                        focusPoint = CameraFocusPoint(
                            x = 180f,
                            y = 320f,
                            locked = true,
                            isAeAfLocked = false,
                            timestampMs = 5L
                        ),
                        lang = AppLanguage.ENGLISH,
                        exposureSupported = true,
                        exposureIndex = currentEv,
                        exposureMin = -6,
                        exposureMax = 6,
                        exposureStep = 0.5f,
                        onAdjustExposure = { next ->
                            currentEv = next
                            evIndex = next
                        },
                        onToggleAeAfLock = { showReview = true }
                    )
                    if (showReview) {
                        CameraQuickReviewOverlay(
                            bitmap = sampleBmp,
                            colorFilter = null,
                            aspectRatio = CameraAspectRatio.RATIO_4_3,
                            captureMode = CameraCaptureMode.HDR_STUDIO,
                            lang = AppLanguage.ENGLISH,
                            onRetake = {},
                            onUsePhoto = {}
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("camera_reticle_ev_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_reticle_ev_plus").performClick()
        assertEquals(2, evIndex)
        composeTestRule.onNodeWithTag("camera_reticle_ev_minus").performClick()
        assertEquals(0, evIndex)
        composeTestRule.onNodeWithTag("camera_af_ae_lock_pill").performClick()
        composeTestRule.onNodeWithTag("camera_quick_review").assertIsDisplayed()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun stripParallelProcessor_crossesMegaStripsWithZeroBoundarySeamsAndFastZslStreamlines() {
        // 320x1100 gradient crosses MEGA_STRIP_HEIGHT boundaries (512 and 1024) and runs parallel row bands
        val w = 320
        val h = 1100
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val shade = ((y * 180) / h) + 18
            val rowColor = Color.rgb(shade, (shade + 8).coerceAtMost(255), (shade + 16).coerceAtMost(255))
            for (x in 0 until w) {
                src.setPixel(x, y, rowColor)
            }
        }

        val nightEnhanced = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = src.copy(Bitmap.Config.ARGB_8888, true),
            captureMode = CameraCaptureMode.HDR_STUDIO,
            enhanceLevel = CameraEnhanceLevel.NIGHT_CLEAN
        )
        // Verify smooth continuity across strip boundary y = 511 -> 512 -> 513 and 1023 -> 1024
        val px511 = Color.red(nightEnhanced.getPixel(160, 511))
        val px512 = Color.red(nightEnhanced.getPixel(160, 512))
        val px513 = Color.red(nightEnhanced.getPixel(160, 513))
        assertTrue("Expected zero seam at strip boundary 511..512 (diff=${abs(px512 - px511)})", abs(px512 - px511) <= 2)
        assertTrue("Expected zero seam at strip boundary 512..513 (diff=${abs(px513 - px512)})", abs(px513 - px512) <= 2)
        val px1023 = Color.red(nightEnhanced.getPixel(160, 1023))
        val px1024 = Color.red(nightEnhanced.getPixel(160, 1024))
        assertTrue("Expected zero seam at strip boundary 1023..1024 (diff=${abs(px1024 - px1023)})", abs(px1024 - px1023) <= 2)

        // Fast ZSL + Natural skips 3x3 sharpen/denoise halos while still applying tone curve recovery
        val zslBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(24, 24, 24))
        }
        val zslOut = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = zslBmp,
            captureMode = CameraCaptureMode.FAST_ZSL,
            enhanceLevel = CameraEnhanceLevel.NATURAL
        )
        assertTrue("Fast ZSL Natural should still gently lift shadows", Color.red(zslOut.getPixel(32, 32)) > 24)
        assertTrue("Fast ZSL Off should be a zero-overhead no-op", CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = zslBmp,
            captureMode = CameraCaptureMode.FAST_ZSL,
            enhanceLevel = CameraEnhanceLevel.OFF
        ) === zslBmp)

        // Bounded JPEG decode returns a mutable ARGB_8888 bitmap for zero-copy in-place enhancement
        val sampleJpeg = ByteArrayOutputStream().use { out ->
            zslBmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            out.toByteArray()
        }
        val decodedMutable = CameraStudioUtils.decodeJpegBytesBounded(sampleJpeg, maxDimension = 2048)
        assertNotNull(decodedMutable)
        assertTrue("decodeJpegBytesBounded should return mutable bitmap", decodedMutable!!.isMutable)
        assertTrue(AppStrings.stable100ActiveTitle(AppLanguage.ENGLISH).contains("Build ${BuildConfig.VERSION_CODE}"))
    }
}
