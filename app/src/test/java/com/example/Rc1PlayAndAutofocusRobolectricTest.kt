package com.example

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.hardware.camera2.CaptureRequest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.CameraAspectRatio
import com.example.model.CameraFocusMode
import com.example.model.CameraFocusPoint
import com.example.model.CameraFocusStatus
import com.example.model.CameraGridMode
import com.example.model.CameraStudioUtils
import com.example.model.CameraTimerMode
import com.example.model.ReleaseReadinessCatalog
import com.example.model.ReleaseReadinessStatus
import com.example.model.SettingsCategory
import com.example.model.UpdateStatus
import com.example.ui.SettingsScreen
import com.example.ui.components.CameraProControlDrawer
import com.example.ui.components.FocusReticleOverlay
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class Rc1PlayAndAutofocusRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mergedManifest_compliesWithPlayPermissionsAndTitleGuidelines() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val pkgInfo = app.packageManager.getPackageInfo(
            app.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet().orEmpty()

        // Prohibited sideloading and broad media storage permissions must be absent
        assertFalse(requested.contains(Manifest.permission.REQUEST_INSTALL_PACKAGES))
        assertFalse(requested.contains(Manifest.permission.READ_MEDIA_IMAGES))
        assertFalse(requested.contains(Manifest.permission.READ_MEDIA_VIDEO))
        assertFalse(requested.contains(Manifest.permission.READ_EXTERNAL_STORAGE))

        // Camera & Internet must remain present for viewfinder and optional user-initiated release checks
        assertTrue(requested.contains(Manifest.permission.CAMERA))
        assertTrue(requested.contains(Manifest.permission.INTERNET))

        // Play metadata check: app title <= 30 chars, clean naming
        val appTitle = app.getString(R.string.app_name)
        assertEquals("Camma", appTitle)
        assertTrue(appTitle.length <= 30)
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
    }

    @Test
    fun releaseReadinessCatalogAndSettingsRow_openLegalReadinessSectionAndAllFiveChecks() {
        val checks = ReleaseReadinessCatalog.CHECKS
        assertEquals(5, checks.size)
        assertEquals(5, checks.map { it.id }.toSet().size)
        checks.forEach { check ->
            assertEquals(ReleaseReadinessStatus.VERIFIED, check.status)
            assertTrue(check.titleEn.isNotBlank())
            assertTrue(check.titleKm.isNotBlank())
            assertTrue(check.detailEn.isNotBlank())
            assertTrue(check.detailKm.isNotBlank())
            assertTrue(check.policyRef.isNotBlank())
        }

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app)
        vm.updateSettings { it.copy(appLanguage = AppLanguage.ENGLISH) }
        vm.selectSettingsCategory(SettingsCategory.SYSTEM)

        composeTestRule.setContent {
            CammaTheme {
                SettingsScreen(viewModel = vm)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_play_readiness_row").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("licenses_sheet_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("licenses_legal_list")
            .performScrollToNode(hasTestTag("play_readiness_section"))
        composeTestRule.onNodeWithTag("play_readiness_section").assertIsDisplayed()

        checks.forEach { check ->
            val tag = "play_readiness_${check.id}"
            composeTestRule.onNodeWithTag("licenses_legal_list")
                .performScrollToNode(hasTestTag(tag))
            composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
        }
    }

    @Test
    fun cameraStudioUtils_autofocusModesStatusResolutionAndReticleDelaysAreDeterministic() {
        assertEquals(0.12f, CameraStudioUtils.AF_POINT_SIZE, 0.0001f)
        assertEquals(0.22f, CameraStudioUtils.AE_AWB_POINT_SIZE, 0.0001f)

        assertEquals(
            CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE,
            CameraStudioUtils.autoFocusControlMode(CameraFocusMode.CONTINUOUS_AF, isAfSupported = true)
        )
        assertEquals(
            CaptureRequest.CONTROL_AF_MODE_AUTO,
            CameraStudioUtils.autoFocusControlMode(CameraFocusMode.SINGLE_TAP_AF, isAfSupported = true)
        )
        assertEquals(
            CaptureRequest.CONTROL_AF_MODE_OFF,
            CameraStudioUtils.autoFocusControlMode(CameraFocusMode.CONTINUOUS_AF, isAfSupported = false)
        )

        assertEquals(
            CameraFocusStatus.LOCKED,
            CameraStudioUtils.resolveFocusStatusAfterMetering(
                isAfSupported = true,
                isFocusSuccessful = true,
                isAeAfLocked = false
            )
        )
        assertEquals(
            CameraFocusStatus.FAILED_LOW_CONTRAST,
            CameraStudioUtils.resolveFocusStatusAfterMetering(
                isAfSupported = true,
                isFocusSuccessful = false,
                isAeAfLocked = false
            )
        )
        assertEquals(
            CameraFocusStatus.AE_METERING_ONLY,
            CameraStudioUtils.resolveFocusStatusAfterMetering(
                isAfSupported = false,
                isFocusSuccessful = false,
                isAeAfLocked = false
            )
        )
        assertEquals(
            CameraFocusStatus.AE_AF_LOCKED,
            CameraStudioUtils.resolveFocusStatusAfterMetering(
                isAfSupported = true,
                isFocusSuccessful = true,
                isAeAfLocked = true
            )
        )

        assertNull(CameraStudioUtils.focusClearDelayMs(CameraFocusStatus.AE_AF_LOCKED))
        assertEquals(2800L, CameraStudioUtils.focusClearDelayMs(CameraFocusStatus.LOCKED))
        assertEquals(2800L, CameraStudioUtils.focusClearDelayMs(CameraFocusStatus.AE_METERING_ONLY))
        assertEquals(2200L, CameraStudioUtils.focusClearDelayMs(CameraFocusStatus.FAILED_LOW_CONTRAST))
        assertEquals(4500L, CameraStudioUtils.focusClearDelayMs(CameraFocusStatus.HUNTING))
    }

    @Test
    fun focusReticleAndProDrawer_renderAfStatesSwitchModesAndRecenterFocus() {
        var selectedFocusMode by mutableStateOf(CameraFocusMode.CONTINUOUS_AF)
        var afSupported by mutableStateOf(true)
        var recentered = false
        var activePoint by mutableStateOf(
            CameraFocusPoint(
                x = 160f,
                y = 60f,
                locked = false,
                isAeAfLocked = false,
                status = CameraFocusStatus.HUNTING,
                isAfSupported = true
            )
        )

        composeTestRule.setContent {
            CammaTheme {
                androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        FocusReticleOverlay(
                            focusPoint = activePoint,
                            lang = AppLanguage.ENGLISH
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        CameraProControlDrawer(
                            visible = true,
                            aspectRatio = CameraAspectRatio.FULL,
                            timerMode = CameraTimerMode.OFF,
                            gridMode = CameraGridMode.OFF,
                            exposureSupported = false,
                            exposureIndex = 0,
                            exposureMin = 0,
                            exposureMax = 0,
                            exposureStep = 0.5f,
                            mirrorFrontCamera = true,
                            quickReviewEnabled = false,
                            lang = AppLanguage.ENGLISH,
                            onSelectAspectRatio = {},
                            onSelectTimerMode = {},
                            onSelectGridMode = {},
                            onExposureChange = {},
                            onToggleMirrorFront = {},
                            onToggleQuickReview = {},
                            focusMode = selectedFocusMode,
                            afSupported = afSupported,
                            onSelectFocusMode = { selectedFocusMode = it },
                            onResetFocusCenter = { recentered = true }
                        )
                    }
                }
            }
        }

        // 1. Reticle status progression: HUNTING -> LOCKED -> FAILED_LOW_CONTRAST -> AE_METERING_ONLY
        composeTestRule.onNodeWithTag("camera_focus_reticle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_focus_status_badge")
            .assertIsDisplayed()
            .assertTextContains(AppStrings.cameraFocusingLabel(AppLanguage.ENGLISH), substring = true)

        activePoint = activePoint.copy(locked = true, status = CameraFocusStatus.LOCKED)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("camera_focus_status_badge")
            .assertTextContains(AppStrings.cameraFocusLockedLabel(AppLanguage.ENGLISH), substring = true)

        activePoint = activePoint.copy(locked = false, status = CameraFocusStatus.FAILED_LOW_CONTRAST)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("camera_focus_status_badge")
            .assertTextContains(AppStrings.cameraFocusLowContrastRetry(AppLanguage.ENGLISH), substring = true)

        activePoint = activePoint.copy(
            locked = true,
            status = CameraFocusStatus.AE_METERING_ONLY,
            isAfSupported = false
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("camera_focus_status_badge")
            .assertTextContains(AppStrings.cameraAeSpotOnlyLabel(AppLanguage.ENGLISH), substring = true)

        // 2. Pro drawer AF-C / AF-S selection & Center AF recenter
        composeTestRule.onNodeWithTag("camera_focus_mode_continuous_af").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_focus_mode_single_tap_af").performScrollTo().performClick()
        assertEquals(CameraFocusMode.SINGLE_TAP_AF, selectedFocusMode)

        composeTestRule.onNodeWithTag("camera_focus_recenter_button").performScrollTo().performClick()
        assertTrue(recentered)

        // 3. Fixed-focus lens fallback displays AE Spot badge in Pro drawer
        afSupported = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("camera_focus_mode_ae_only").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun updateCheckerModal_usesPlayCompliantExternalReleaseActionsOnly() {
        composeTestRule.setContent {
            CammaTheme {
                UpdateCheckerModal(
                    updateStatus = UpdateStatus.UpdateAvailable(
                        currentVersionName = BuildConfig.VERSION_NAME,
                        currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                        latestVersionName = "3.0.0",
                        latestVersionCode = 32L,
                        releaseNotes = "Final 3.0.0 release available on GitHub.",
                        downloadUrl = "https://github.com/jobicam/Camma-photo-studio/releases/tag/v3.0.0",
                        isMandatory = false,
                        checkedAtMillis = System.currentTimeMillis()
                    ),
                    lastCheckedMillis = System.currentTimeMillis(),
                    lang = AppLanguage.ENGLISH,
                    onCheckAgain = {},
                    onOpenWhatsNew = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_update_url_button")
            .assertIsDisplayed()
            .assertTextContains(AppStrings.downloadUpdate(AppLanguage.ENGLISH), substring = true)
        composeTestRule.onNodeWithTag("copy_update_url_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("apk_download_progress_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("install_apk_now_button").assertDoesNotExist()
    }
}
