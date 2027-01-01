package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Looper
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraResolutionTier
import com.example.model.CameraStudioUtils
import com.example.model.CameraWhiteBalance
import com.example.model.SettingsCategory
import com.example.ui.HomeScreen
import com.example.ui.SettingsScreen
import com.example.ui.components.CameraCaptureView
import com.example.ui.theme.CammaTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
class HomeSettingsCameraSyncRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        runCatching {
            val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            (field.get(null) as? MutableMap<*, *>)?.clear()
        }
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("camma_version_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("last_seen_version", "${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}")
            .apply()
    }

    @Test
    fun transformCapturedBitmap_rotatesCropsAndScalesAcrossOrientationsAndRatios() {
        val landscape = Bitmap.createBitmap(4000, 2000, Bitmap.Config.ARGB_8888)

        val portrait16x9 = CameraStudioUtils.transformCapturedBitmap(
            source = landscape,
            rotationDegrees = 90,
            mirrorHorizontal = true,
            aspectRatio = CameraAspectRatio.RATIO_16_9,
            maxDimension = 1600
        )
        assertFalse(portrait16x9.isRecycled)
        assertEquals(1600, portrait16x9.height)
        assertEquals(900, portrait16x9.width)

        val square = CameraStudioUtils.transformCapturedBitmap(
            source = landscape,
            rotationDegrees = 0,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.RATIO_1_1,
            maxDimension = 1024
        )
        assertEquals(1024, square.width)
        assertEquals(1024, square.height)

        val rotatedFull4k = CameraStudioUtils.transformCapturedBitmap(
            source = landscape,
            rotationDegrees = 270,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 3840
        )
        assertEquals(1920, rotatedFull4k.width)
        assertEquals(3840, rotatedFull4k.height)

        val passthrough = CameraStudioUtils.transformCapturedBitmap(
            source = landscape,
            rotationDegrees = 0,
            mirrorHorizontal = false,
            aspectRatio = CameraAspectRatio.FULL,
            maxDimension = 4096
        )
        assertTrue(passthrough === landscape)
    }

    @Test
    fun homeScreen_portrait_showsHeroTelemetryUniqueSaveProjectAndNavigatesToCameraSettings() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings {
            it.copy(
                appLanguage = AppLanguage.ENGLISH,
                cameraCaptureMode = CameraCaptureMode.HDR_STUDIO,
                cameraResolutionTier = CameraResolutionTier.ULTRA_4K
            )
        }
        val sample = Bitmap.createBitmap(120, 90, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(45, 95, 145))
        }
        vm.loadCapturedBitmap(sample)
        val deadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20L)
        }
        vm.navigateTo(AppScreen.HOME)

        composeTestRule.setContent {
            CammaTheme {
                HomeScreen(viewModel = vm)
            }
        }

        composeTestRule.onNodeWithTag("home_screen_content").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("home_active_session_save_project").assertCountEquals(1)
        composeTestRule.onNodeWithTag("home_camera_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_camera_telemetry_badge", useUnmergedTree = true)
            .assertTextContains("HDR+ · 4K", substring = true)
        composeTestRule.onNodeWithTag("home_bottom_navigation").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_camera_settings_shortcut").performClick()
        assertEquals(AppScreen.SETTINGS, vm.uiState.value.currentScreen)
        assertEquals(SettingsCategory.CAMERA, vm.uiState.value.settingsCategory)
    }

    @Test
    @Config(qualifiers = "w800dp-h420dp-land")
    fun homeScreen_landscape_usesNavigationRailInsteadOfBottomBar() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings { it.copy(appLanguage = AppLanguage.ENGLISH) }

        composeTestRule.setContent {
            CammaTheme {
                HomeScreen(viewModel = vm)
            }
        }

        composeTestRule.onNodeWithTag("home_navigation_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_rail_camera_button").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("home_bottom_navigation").assertCountEquals(0)
        composeTestRule.onNodeWithTag("home_camera_card").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_cameraCategoryAndControlsSyncAndResetDefaults() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        vm.updateSettings { it.copy(appLanguage = AppLanguage.ENGLISH) }
        vm.openSettings(SettingsCategory.CAMERA)

        composeTestRule.setContent {
            CammaTheme {
                SettingsScreen(viewModel = vm)
            }
        }

        composeTestRule.onNodeWithTag("settings_category_camera").assertIsDisplayed().performClick()
        assertEquals(SettingsCategory.CAMERA, vm.uiState.value.settingsCategory)

        composeTestRule.onNodeWithTag("settings_cam_mode_hdr_studio").performScrollTo().performClick()
        assertEquals(CameraCaptureMode.HDR_STUDIO, vm.uiState.value.settings.cameraCaptureMode)

        composeTestRule.onNodeWithTag("settings_cam_enhance_crisp_pro").performScrollTo().performClick()
        assertEquals(CameraEnhanceLevel.CRISP_PRO, vm.uiState.value.settings.cameraEnhanceLevel)

        composeTestRule.onNodeWithTag("settings_cam_res_studio_2k").performScrollTo().performClick()
        assertEquals(CameraResolutionTier.STUDIO_2K, vm.uiState.value.settings.cameraResolutionTier)

        composeTestRule.onNodeWithTag("settings_cam_wb_daylight").performScrollTo().performClick()
        assertEquals(CameraWhiteBalance.DAYLIGHT, vm.uiState.value.settings.cameraWhiteBalance)

        composeTestRule.onNodeWithTag("settings_cam_quick_review_switch").performScrollTo().performClick()
        assertTrue(vm.uiState.value.settings.cameraQuickReview)

        composeTestRule.runOnIdle {
            vm.resetAllSettingsToDefaults()
        }
        composeTestRule.waitForIdle()

        val restored = vm.uiState.value.settings
        assertEquals(CameraCaptureMode.MAX_QUALITY, restored.cameraCaptureMode)
        assertEquals(CameraEnhanceLevel.NATURAL, restored.cameraEnhanceLevel)
        assertEquals(CameraWhiteBalance.AUTO, restored.cameraWhiteBalance)
        assertEquals(CameraResolutionTier.ULTRA_4K, restored.cameraResolutionTier)
        assertFalse(restored.cameraQuickReview)
    }

    @Test
    fun cameraCaptureView_permissionDenied_showsGrantAndAppSettingsRecoveryActions() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.CAMERA)

        composeTestRule.setContent {
            CammaTheme {
                CameraCaptureView(
                    lang = AppLanguage.ENGLISH,
                    onPhotoCaptured = { _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("grant_camera_permission_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_camera_app_settings_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cancel_camera_button").assertIsDisplayed()
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
    }
}
