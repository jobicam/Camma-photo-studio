package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.model.CameraAspectRatio
import com.example.model.CameraBeautyMode
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraGridMode
import com.example.model.CameraResolutionTier
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.CameraWhiteBalance
import com.example.model.SettingsCategory
import com.example.model.UpdateStatus
import com.example.model.UserSettings
import com.example.processing.CameraBeautyProcessor
import com.example.processing.CameraPhotoQualityProcessor
import com.example.ui.SettingsScreen
import com.example.ui.components.CameraCaptureView
import com.example.ui.components.CameraProControlDrawer
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.components.WhatsNewModal
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class Rc3BeautyNightCameraRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun beautyProcessor_smoothsSkinSoftensBlemishesBrightensToneAndPreservesBackground() {
        val w = 72
        val h = 72
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (x < 44 && y < 48) {
                    // Warm natural skin patch with subtle pore micro-variation
                    val ripple = if ((x + y) % 2 == 0) 4 else -4
                    val r = (196 + ripple).coerceIn(0, 255)
                    val g = (142 + ripple).coerceIn(0, 255)
                    val b = (118 + ripple).coerceIn(0, 255)
                    src.setPixel(x, y, Color.rgb(r, g, b))
                } else {
                    // Non-skin cool checkerboard backdrop to ensure non-skin crispness stays intact
                    val checker = if ((x + y) % 2 == 0) 32 else 148
                    src.setPixel(x, y, Color.rgb(checker / 2, checker, (checker + 40).coerceAtMost(255)))
                }
            }
        }
        // Inject an obvious darker/reddish blemish spot inside the skin region around (22, 24)
        for (by in 21..27) {
            for (bx in 19..25) {
                src.setPixel(bx, by, Color.rgb(122, 62, 58))
            }
        }

        // 0f -> zero-overhead no-op returning original reference
        val offOut = CameraBeautyProcessor.applyBeauty(src, 0f)
        assertTrue("Beauty OFF (0f) should return exact source bitmap", offOut === src)

        val subtleOut = CameraBeautyProcessor.applyBeauty(src.copy(Bitmap.Config.ARGB_8888, true), CameraBeautyMode.SUBTLE.defaultIntensity)
        val proOut = CameraBeautyProcessor.applyBeauty(src.copy(Bitmap.Config.ARGB_8888, true), CameraBeautyMode.PRO.defaultIntensity)

        // Check blemish contrast softening compared to clean skin neighbor
        val srcBlemishContrast = abs(Color.red(src.getPixel(22, 24)) - Color.red(src.getPixel(10, 10)))
        val subtleBlemishContrast = abs(Color.red(subtleOut.getPixel(22, 24)) - Color.red(subtleOut.getPixel(10, 10)))
        val proBlemishContrast = abs(Color.red(proOut.getPixel(22, 24)) - Color.red(proOut.getPixel(10, 10)))
        assertTrue("Subtle Beauty should soften blemish contrast ($subtleBlemishContrast < $srcBlemishContrast)", subtleBlemishContrast < srcBlemishContrast)
        assertTrue("Pro Beauty should soften blemishes at least as well as Subtle", proBlemishContrast <= subtleBlemishContrast)

        // Check skin midtone brightening & natural glow
        val srcSkinLuma = Color.red(src.getPixel(10, 10))
        val proSkinLuma = Color.red(proOut.getPixel(10, 10))
        assertTrue("Pro Beauty should brighten skin midtones ($proSkinLuma > $srcSkinLuma)", proSkinLuma > srcSkinLuma)

        // Check non-skin crisp edge preservation in right-bottom checkerboard corner (60, 60 vs 61, 60)
        val proBgDiff = abs(Color.green(proOut.getPixel(60, 60)) - Color.green(proOut.getPixel(61, 60)))
        assertTrue("Non-skin background texture must stay sharp (diff=$proBgDiff)", proBgDiff >= 95)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun nightModeProcessing_reducesChromaNoiseNeutralizesShadowCastAndProtectsHighlights() {
        val w = 48
        val h = 48
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (x in 34..40 && y in 34..40) {
                    // Bright streetlamp / neon hotspot that should not flat-clip to 255,255,255
                    src.setPixel(x, y, Color.rgb(252, 246, 232))
                } else {
                    // Dark noisy shadow with strong green/amber tint + alternating chroma speckle
                    val chromaJitterR = if ((x + y) % 2 == 0) 12 else -8
                    val chromaJitterB = if ((x * 3 + y) % 2 == 0) -6 else 14
                    val r = (18 + chromaJitterR).coerceIn(0, 255)
                    val g = 34 // persistent greenish shadow cast
                    val b = (18 + chromaJitterB).coerceIn(0, 255)
                    src.setPixel(x, y, Color.rgb(r, g, b))
                }
            }
        }

        // Compute raw input chroma channel spread (|R-G| + |G-B|) and shadow pixel jitter
        fun measureChromaSpread(bmp: Bitmap): Double {
            var sum = 0.0
            var count = 0
            for (y in 4 until 30) {
                for (x in 4 until 30) {
                    val p = bmp.getPixel(x, y)
                    val r = Color.red(p)
                    val g = Color.green(p)
                    val b = Color.blue(p)
                    sum += abs(r - g) + abs(g - b)
                    count++
                }
            }
            return sum / count
        }

        val inputSpread = measureChromaSpread(src)
        val nightOut = CameraPhotoQualityProcessor.enhanceCapturedPhoto(
            source = src.copy(Bitmap.Config.ARGB_8888, true),
            captureMode = CameraCaptureMode.NIGHT,
            enhanceLevel = CameraEnhanceLevel.NATURAL // Night capture mode must route to NIGHT_CLEAN automatically
        )
        val outputSpread = measureChromaSpread(nightOut)

        assertTrue(
            "Night Mode should significantly reduce shadow chroma noise & green cast ($outputSpread < $inputSpread)",
            outputSpread < inputSpread * 0.72
        )

        // Bright highlight hotspot should avoid clipping all three RGB channels flat to 255
        val highlightPx = nightOut.getPixel(37, 37)
        val clippedAllWhite = Color.red(highlightPx) == 255 && Color.green(highlightPx) == 255 && Color.blue(highlightPx) == 255
        assertFalse("Highlight shoulder must prevent flat 255 white clipping", clippedAllWhite)
    }

    @Test
    fun cameraStudioUtils_lowLightDetectionExposureBiasAndSteadyHelpers_behaveDeterministically() {
        val darkY = ByteArray(100) { 26.toByte() }
        val brightY = ByteArray(100) { 150.toByte() }

        val darkLuma = CameraStudioUtils.computeLowLightSceneLuma(darkY, width = 10, height = 10, rowStride = 10)
        val brightLuma = CameraStudioUtils.computeLowLightSceneLuma(brightY, width = 10, height = 10, rowStride = 10)
        assertTrue(CameraStudioUtils.isLowLightLuma(darkLuma))
        assertFalse(CameraStudioUtils.isLowLightLuma(brightLuma))

        // Auto Night preview exposure bias gently lifts dark viewfinders
        val nightBias = CameraStudioUtils.resolveNightPreviewExposureBias(
            userExposureIndex = 0,
            exposureMin = -6,
            exposureMax = 6,
            exposureStep = 0.5f,
            isNightMode = true,
            isLowLight = true
        )
        assertTrue("Night low-light preview should apply positive EV lift ($nightBias > 0)", nightBias > 0)

        // Manual user EV override is always respected cleanly
        assertEquals(
            -3,
            CameraStudioUtils.resolveNightPreviewExposureBias(
                userExposureIndex = -3,
                exposureMin = -6,
                exposureMax = 6,
                exposureStep = 0.5f,
                isNightMode = true,
                isLowLight = true
            )
        )

        val (_, steadyDelta) = CameraStudioUtils.computeAccelerationDelta(0.1f, 9.8f, 0.2f, previousMagnitude = 9.81f)
        val (_, shakyDelta) = CameraStudioUtils.computeAccelerationDelta(3.2f, 11.4f, 2.5f, previousMagnitude = 9.81f)
        assertTrue(CameraStudioUtils.isCameraSteady(steadyDelta))
        assertFalse(CameraStudioUtils.isCameraSteady(shakyDelta))
    }

    @Test
    fun userSettingsAndViewModel_persistBeautyIntensityAndNightCaptureMode() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = app.getSharedPreferences("camma_settings_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings {
            it.copy(
                cameraCaptureMode = CameraCaptureMode.NIGHT,
                cameraBeautyIntensity = CameraBeautyMode.PRO.defaultIntensity
            )
        }

        assertEquals(CameraCaptureMode.NIGHT.name, prefs.getString("camera_capture_mode", null))
        assertEquals(0.85f, prefs.getFloat("camera_beauty_intensity", 0f), 0.001f)

        val reloadedVm = PhotoEditorViewModel(app, SavedStateHandle())
        assertEquals(CameraCaptureMode.NIGHT, reloadedVm.uiState.value.settings.cameraCaptureMode)
        assertEquals(0.85f, reloadedVm.uiState.value.settings.cameraBeautyIntensity, 0.001f)
    }

    @Test
    fun proControlDrawer_togglesNightModeAndBeautyPresetsAndSlider() {
        var latestMode = CameraCaptureMode.MAX_QUALITY
        var latestBeauty = 0f

        composeTestRule.setContent {
            CammaTheme {
                var mode by remember { mutableStateOf(CameraCaptureMode.MAX_QUALITY) }
                var beauty by remember { mutableFloatStateOf(0f) }
                CameraProControlDrawer(
                    visible = true,
                    aspectRatio = CameraAspectRatio.FULL,
                    timerMode = CameraTimerMode.OFF,
                    gridMode = CameraGridMode.OFF,
                    exposureSupported = true,
                    exposureIndex = 0,
                    exposureMin = -4,
                    exposureMax = 4,
                    exposureStep = 0.5f,
                    mirrorFrontCamera = true,
                    quickReviewEnabled = false,
                    captureMode = mode,
                    enhanceLevel = CameraEnhanceLevel.NATURAL,
                    whiteBalance = CameraWhiteBalance.AUTO,
                    resolutionTier = CameraResolutionTier.ULTRA_4K,
                    beautyIntensity = beauty,
                    lang = AppLanguage.ENGLISH,
                    onSelectAspectRatio = {},
                    onSelectTimerMode = {},
                    onSelectGridMode = {},
                    onExposureChange = {},
                    onToggleMirrorFront = {},
                    onToggleQuickReview = {},
                    onSelectCaptureMode = {
                        mode = it
                        latestMode = it
                    },
                    onToggleNightMode = {
                        mode = if (mode == CameraCaptureMode.NIGHT) CameraCaptureMode.MAX_QUALITY else CameraCaptureMode.NIGHT
                        latestMode = mode
                    },
                    onBeautyIntensityChange = {
                        beauty = it
                        latestBeauty = it
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_night_mode_toggle").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(CameraCaptureMode.NIGHT, latestMode)

        composeTestRule.onNodeWithTag("camera_pro_beauty_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_beauty_subtle").performScrollTo().performClick()
        assertEquals(CameraBeautyMode.SUBTLE.defaultIntensity, latestBeauty, 0.001f)

        composeTestRule.onNodeWithTag("camera_beauty_pro").performScrollTo().performClick()
        assertEquals(CameraBeautyMode.PRO.defaultIntensity, latestBeauty, 0.001f)

        composeTestRule.onNodeWithTag("camera_beauty_slider").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
    fun cameraHud_displaysNightAndBeautyQuickPillsQuickSliderAndSteadyIndicator() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.CAMERA)
        var capturedMode = CameraCaptureMode.MAX_QUALITY
        var capturedBeauty = 0f

        composeTestRule.setContent {
            CammaTheme {
                CameraCaptureView(
                    defaultCaptureMode = CameraCaptureMode.MAX_QUALITY,
                    defaultBeautyIntensity = 0f,
                    onCaptureModeChanged = { capturedMode = it },
                    onBeautyIntensityChanged = { capturedBeauty = it },
                    onPhotoCaptured = { _, _, _, _ -> },
                    onClose = {},
                    lang = AppLanguage.ENGLISH
                )
            }
        }

        composeTestRule.onNodeWithTag("camera_hud_night_pill").assertIsDisplayed().performClick()
        assertEquals(CameraCaptureMode.NIGHT, capturedMode)
        composeTestRule.onNodeWithTag("camera_night_steady_indicator").assertIsDisplayed()

        composeTestRule.onNodeWithTag("camera_hud_beauty_pill").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("camera_hud_beauty_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_hud_beauty_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_hud_beauty_pro").performClick()
        assertEquals(CameraBeautyMode.PRO.defaultIntensity, capturedBeauty, 0.001f)
    }

    @Test
    fun settingsAndRc3Modals_renderBeautyDefaultAndRc3ReleaseMetadata() {
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)

        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER
        listOf(
            AppStrings.cameraNightModePillLabel(en) to AppStrings.cameraNightModePillLabel(km),
            AppStrings.cameraBeautyTitle(en) to AppStrings.cameraBeautyTitle(km),
            AppStrings.cameraNightSteadyReady(en) to AppStrings.cameraNightSteadyReady(km),
            AppStrings.rc3ActiveTitle(en) to AppStrings.rc3ActiveTitle(km),
            AppStrings.rc3ActiveBadge(en) to AppStrings.rc3ActiveBadge(km),
            AppStrings.rc3ActiveSummary(en) to AppStrings.rc3ActiveSummary(km),
            AppStrings.introReleaseBadge("3.0.0-rc.3", en) to AppStrings.introReleaseBadge("3.0.0-rc.3", km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings { it.copy(appLanguage = AppLanguage.ENGLISH) }
        vm.selectSettingsCategory(SettingsCategory.CAMERA)

        composeTestRule.setContent {
            CammaTheme {
                var showModal by remember { mutableStateOf(false) }
                if (!showModal) {
                    SettingsScreen(viewModel = vm)
                } else {
                    WhatsNewModal(
                        upgradedFromVersion = "3.0.0-rc.2",
                        lang = AppLanguage.ENGLISH,
                        onCheckUpdates = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("settings_cam_beauty_subtle").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(CameraBeautyMode.SUBTLE.defaultIntensity, vm.uiState.value.settings.cameraBeautyIntensity, 0.001f)

        composeTestRule.onNodeWithTag("settings_cam_mode_night").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(CameraCaptureMode.NIGHT, vm.uiState.value.settings.cameraCaptureMode)
    }
}
