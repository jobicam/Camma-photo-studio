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
import com.example.processing.CameraPhotoQualityProcessor
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.CameraGridOverlay
import com.example.ui.components.CameraProControlDrawer
import com.example.ui.components.CameraQuickReviewOverlay
import com.example.ui.components.FocusReticleOverlay
import com.example.ui.theme.LuminaTheme
import com.example.viewmodel.PhotoEditorViewModel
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
            LuminaTheme {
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
            LuminaTheme {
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
        assertEquals("3.0.0-beta.3", BuildConfig.VERSION_NAME)
        assertEquals(26, BuildConfig.VERSION_CODE)
    }
}
