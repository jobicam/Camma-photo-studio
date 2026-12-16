package com.example

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.FrameStyle
import com.example.model.SettingsCategory
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.model.WatermarkState
import com.example.processing.AppUpdateChecker
import com.example.processing.BitmapProcessor
import com.example.processing.ImageExporter
import com.example.processing.StampRenderer
import com.example.security.AppLockManager
import com.example.security.PinVerifyResult
import com.example.ui.SettingsScreen
import com.example.ui.components.CameraShotOnStampDrawer
import com.example.ui.components.SaveOptionsModal
import com.example.ui.components.StampPanel
import com.example.ui.components.StudioLockScreen
import com.example.ui.theme.CammaTheme
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-port")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Rc2SecurityFrameUxRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun resetSecurityPrefs() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppLockManager.clearStudioPin(app)
        app.getSharedPreferences("camma_settings_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        app.getSharedPreferences("camma_version_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("last_seen_version", "${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}")
            .apply()
    }

    @Test
    fun stampInFrame_wrapsAndAutoScalesLongLabelsAcrossAllFramesWithoutOverflow() {
        val longStamp = StudioStampState(
            style = StudioStampStyle.EXIF_BADGE,
            label = "SHOT ON CAMMA PRO ULTRA STUDIO EDITION 48 CHAR",
            includeDate = true,
            placeInFrameMargin = true
        )
        assertEquals(48, StudioStampState.MAX_CUSTOM_STAMP_LABEL_CHARS)
        val resolved = longStamp.resolvedStampLabel(dateOverride = "2027.02.15")

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 18f }
        val wrapped = StampRenderer.wrapStampLines(resolved, paint, maxWidth = 140f, maxLines = 2)
        assertEquals(2, wrapped.size)
        assertEquals("SHOT ON CAMMA PRO ULTRA STUDIO EDITION 48 CHAR", wrapped[0])
        assertEquals("· 2027.02.15", wrapped[1])

        // Single unbroken 48-char token also wraps cleanly to 2 lines
        val unbroken = StampRenderer.wrapStampLines("ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890ABCDEFGHIJKL", paint, maxWidth = 100f, maxLines = 2)
        assertEquals(2, unbroken.size)

        listOf(
            FrameStyle.CLASSIC_WHITE,
            FrameStyle.OBSIDIAN,
            FrameStyle.POLAROID,
            FrameStyle.CINEMA
        ).forEach { frame ->
            val layout = StampRenderer.resolveFrameMarginLayout(
                framedWidth = 320,
                framedHeight = 240,
                frameStyle = frame,
                stamp = longStamp,
                dateOverride = "2027.02.15"
            )
            assertTrue("Expected <= 2 lines for $frame", layout.lines.size in 1..2)
            val availableW = 320f - layout.sideInset * 2f
            assertTrue(
                "Total content width (${layout.totalContentW}) exceeded available width ($availableW) on $frame",
                layout.totalContentW <= availableW + 0.5f
            )
        }

        val polaroidTwoLineLayout = StampRenderer.resolveFrameMarginLayout(
            framedWidth = 1000,
            framedHeight = 1400,
            frameStyle = FrameStyle.POLAROID,
            stamp = longStamp,
            dateOverride = "2027.02.15"
        )
        assertEquals(2, polaroidTwoLineLayout.lines.size)

        // Classic White & Obsidian expand bottom margin dynamically when a 48-char stamp wraps to 2 lines
        val wideMarginStamp = longStamp.copy(
            label = "WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW WWWWWWWWWWWWWWW",
            sizeScale = 1.4f
        )
        val src = Bitmap.createBitmap(1000, 1400, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(40, 70, 110))
        }
        try {
            val basePad = (1000 * 0.048f).toInt().coerceAtLeast(8)
            val expandedPad = BitmapProcessor.computeExpandedFrameBottomPad(
                sourceW = src.width,
                sourceH = src.height,
                frameStyle = FrameStyle.CLASSIC_WHITE,
                stamp = wideMarginStamp
            )
            assertNotNull("Expected expanded bottom pad for 2-line stamp in CLASSIC_WHITE", expandedPad)
            assertTrue(expandedPad!! > basePad)

            val framed = BitmapProcessor.applyStudioFrame(src, FrameStyle.CLASSIC_WHITE, expandedPad)
            val stamped = StampRenderer.applyFrameMarginStamp(
                framedSource = framed,
                frameStyle = FrameStyle.CLASSIC_WHITE,
                stamp = wideMarginStamp,
                dateOverride = "2027.02.15",
                actualBottomMarginPx = expandedPad
            )
            try {
                assertEquals(src.height + basePad + expandedPad, stamped.height)
            } finally {
                if (stamped !== framed && !stamped.isRecycled) stamped.recycle()
                if (framed !== src && !framed.isRecycled) framed.recycle()
            }
        } finally {
            src.recycle()
        }
    }

    @Test
    fun appUpdateChecker_enforcesPublicHttpsOnlyAndRejectsLocalAndCleartextUrls() {
        assertTrue(AppUpdateChecker.isSafePublicHttpsUrl("https://github.com/jobicam/Camma-photo-studio"))
        assertTrue(AppUpdateChecker.isSafePublicHttpsUrl("https://api.github.com/repos/jobicam/Camma-photo-studio/releases/latest"))

        // Reject cleartext HTTP, localhost, private IPv4/IPv6, embedded credentials, and placeholders
        listOf(
            "http://github.com/jobicam/Camma-photo-studio",
            "https://localhost/version.json",
            "https://api.localhost/version.json",
            "https://127.0.0.1/version.json",
            "https://10.0.0.5/version.json",
            "https://192.168.1.10/version.json",
            "https://172.16.4.2/version.json",
            "https://[::1]/version.json",
            "https://user:pass@example.com/version.json",
            "https://api.github.com/repos/<owner>/<repo>/releases/latest",
            ""
        ).forEach { badUrl ->
            assertFalse("Expected unsafe URL to be rejected: $badUrl", AppUpdateChecker.isSafePublicHttpsUrl(badUrl))
            assertEquals(
                AppUpdateChecker.DEFAULT_UPDATE_FEED_URL,
                AppUpdateChecker.resolveEffectiveFeedUrl(badUrl, "3.0.0-rc.2")
            )
        }

        // resolveExternalReleaseUrl rejects cleartext & local URLs
        assertEquals(
            "${AppUpdateChecker.DEFAULT_UPDATE_FEED_URL}/releases",
            AppUpdateChecker.resolveExternalReleaseUrl("http://github.com/jobicam/Camma-photo-studio/releases")
        )
        assertEquals(
            "${AppUpdateChecker.DEFAULT_UPDATE_FEED_URL}/releases",
            AppUpdateChecker.resolveExternalReleaseUrl("https://192.168.1.50/Camma.apk")
        )
        assertEquals(
            "https://github.com/jobicam/Camma-photo-studio/releases/tag/v3.0.0-rc.2",
            AppUpdateChecker.resolveExternalReleaseUrl("https://github.com/jobicam/Camma-photo-studio/releases/tag/v3.0.0-rc.2")
        )
    }

    @Test
    fun imageExporter_stripsJpegApp1ExifAndCommentSegmentsWhileKeepingValidJpeg() {
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(90, 130, 170))
        }
        try {
            val rawOut = ByteArrayOutputStream()
            assertTrue(bmp.compress(Bitmap.CompressFormat.JPEG, 90, rawOut))
            val rawJpeg = rawOut.toByteArray()
            assertTrue(rawJpeg.size > 4)
            assertEquals(0xFF.toByte(), rawJpeg[0])
            assertEquals(0xD8.toByte(), rawJpeg[1])

            // Inject synthetic APP1 (EXIF/GPS) and COM segments right after SOI (FF D8)
            val app1Payload = byteArrayOf(0x45, 0x78, 0x69, 0x66, 0x00, 0x00, 0x47, 0x50, 0x53) // "Exif\0\0GPS"
            val app1Len = app1Payload.size + 2
            val comPayload = "SECRET_CAMERA_SERIAL".toByteArray()
            val comLen = comPayload.size + 2

            val polluted = ByteArrayOutputStream()
            polluted.write(0xFF)
            polluted.write(0xD8)
            polluted.write(0xFF)
            polluted.write(0xE1) // APP1
            polluted.write((app1Len ushr 8) and 0xFF)
            polluted.write(app1Len and 0xFF)
            polluted.write(app1Payload)
            polluted.write(0xFF)
            polluted.write(0xFE) // COM
            polluted.write((comLen ushr 8) and 0xFF)
            polluted.write(comLen and 0xFF)
            polluted.write(comPayload)
            polluted.write(rawJpeg, 2, rawJpeg.size - 2)

            val cleaned = ImageExporter.stripJpegApp1AndCommentMarkers(polluted.toByteArray())
            // Verify SOI & EOI intact and injected EXIF/COM stripped
            assertEquals(0xFF.toByte(), cleaned[0])
            assertEquals(0xD8.toByte(), cleaned[1])
            assertEquals(0xFF.toByte(), cleaned[cleaned.size - 2])
            assertEquals(0xD9.toByte(), cleaned[cleaned.size - 1])
            val cleanedStr = String(cleaned, Charsets.ISO_8859_1)
            assertFalse(cleanedStr.contains("SECRET_CAMERA_SERIAL"))
            assertFalse(cleanedStr.contains("Exif\u0000\u0000GPS"))
        } finally {
            bmp.recycle()
        }
    }

    @Test
    fun appLockManager_hashesPinWithSaltAndEnforcesBruteForceLockout() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(AppLockManager.hasStudioPin(app))
        assertFalse(AppLockManager.isPinFormatValid("123"))
        assertFalse(AppLockManager.isPinFormatValid("1234567"))
        assertFalse(AppLockManager.isPinFormatValid("12a4"))
        assertTrue(AppLockManager.isPinFormatValid("2468"))

        assertTrue(AppLockManager.setStudioPin(app, "2468"))
        assertTrue(AppLockManager.hasStudioPin(app))
        assertEquals(PinVerifyResult.Success, AppLockManager.verifyStudioPin(app, "2468", nowMs = 1_000L))

        // 5 consecutive invalid attempts trigger 30s lockout
        for (attempt in 1..4) {
            val res = AppLockManager.verifyStudioPin(app, "9999", nowMs = 2_000L + attempt)
            assertEquals(PinVerifyResult.Invalid(5 - attempt), res)
        }
        val locked = AppLockManager.verifyStudioPin(app, "9999", nowMs = 5_000L)
        assertTrue(locked is PinVerifyResult.LockedOut)
        assertEquals(30L, (locked as PinVerifyResult.LockedOut).remainingSeconds)

        // Even the correct PIN is blocked until cooldown finishes
        val stillLocked = AppLockManager.verifyStudioPin(app, "2468", nowMs = 10_000L)
        assertTrue(stillLocked is PinVerifyResult.LockedOut)

        // After 30s passes, correct PIN succeeds
        assertEquals(PinVerifyResult.Success, AppLockManager.verifyStudioPin(app, "2468", nowMs = 36_000L))

        AppLockManager.clearStudioPin(app)
        assertFalse(AppLockManager.hasStudioPin(app))
    }

    @Test
    fun settingsSecurityCard_configuresPinAndStudioLockScreenUnlocks() {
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
        composeTestRule.onNodeWithTag("settings_security_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_strip_exif_switch").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_update_security_note").performScrollTo().assertIsDisplayed()

        // Tapping PIN row opens setup dialog and configures a 4-digit PIN (automatically enabling App Lock)
        composeTestRule.onNodeWithTag("settings_set_pin_row").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pin_setup_dialog").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pin_setup_input").performTextInput("1357")
        composeTestRule.onNodeWithTag("pin_setup_confirm_input").performTextInput("1357")
        composeTestRule.onNodeWithTag("pin_setup_save_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(AppLockManager.hasStudioPin(app))
        assertTrue(vm.uiState.value.settings.appLockEnabled)
        assertTrue(vm.uiState.value.hasStudioPin)
    }

    @Test
    fun studioLockScreen_keypadValidatesWrongAndRightPin() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertTrue(AppLockManager.setStudioPin(app, "4242"))
        var unlocked = false

        composeTestRule.setContent {
            CammaTheme {
                StudioLockScreen(
                    hasCustomPin = true,
                    biometricAvailable = false,
                    biometricEnabled = false,
                    hapticFeedback = false,
                    lang = AppLanguage.ENGLISH,
                    onRequestBiometricUnlock = {},
                    onUnlocked = { unlocked = true }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_lock_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_lock_pin_dots").performScrollTo().assertIsDisplayed()

        // Enter wrong PIN 1111
        repeat(4) { composeTestRule.onNodeWithTag("app_lock_key_1").performScrollTo().performClick() }
        composeTestRule.onNodeWithTag("app_lock_submit_pin").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(unlocked)
        composeTestRule.onNodeWithTag("app_lock_error_banner").performScrollTo().assertIsDisplayed()

        // Enter valid PIN 4242
        composeTestRule.onNodeWithTag("app_lock_key_4").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("app_lock_key_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("app_lock_key_4").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("app_lock_key_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("app_lock_submit_pin").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(unlocked)
    }

    @Test
    fun stampPanelCameraDrawerAndSaveModal_displayLongTextCountMarginHintAndPrivacyBadge() {
        val previewBmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.DKGRAY)
        }
        try {
            var activeUi by mutableStateOf(0) // 0 = StampPanel, 1 = CameraShotOnStampDrawer, 2 = SaveOptionsModal
            composeTestRule.setContent {
                CammaTheme {
                    var stamp by remember {
                        mutableStateOf(
                            StudioStampState(
                                style = StudioStampStyle.EXIF_BADGE,
                                label = "SHOT ON PIXEL",
                                includeDate = true,
                                placeInFrameMargin = true
                            )
                        )
                    }
                    when (activeUi) {
                        0 -> StampPanel(
                            stamp = stamp,
                            watermark = WatermarkState(),
                            activeFrame = FrameStyle.CLASSIC_WHITE,
                            lang = AppLanguage.ENGLISH,
                            hapticFeedback = false,
                            onSelectStyle = { stamp = stamp.copy(style = it) },
                            onLabelChanged = { stamp = stamp.copy(label = it) },
                            onSelectPosition = { stamp = stamp.copy(position = it) },
                            onSelectColor = { stamp = stamp.copy(color = it) },
                            onOpacityChanged = {},
                            onSizeChanged = {},
                            onRotationChanged = {},
                            onToggleDate = {},
                            onToggleFrameMargin = {},
                            onApplyPreset = {},
                            onToggleWatermark = {},
                            onUpdateWatermark = { _, _ -> },
                            onReset = {},
                            onEditFinished = {}
                        )
                        1 -> CameraShotOnStampDrawer(
                            visible = true,
                            stamp = stamp,
                            lang = AppLanguage.ENGLISH,
                            onStampChange = { stamp = it }
                        )
                        else -> SaveOptionsModal(
                            displayBitmap = previewBmp,
                            hasStamp = true,
                            activeFrame = FrameStyle.CLASSIC_WHITE,
                            stripSensitiveExif = true,
                            lang = AppLanguage.ENGLISH,
                            onSave = { _, _, _, _ -> },
                            onDismiss = {}
                        )
                    }
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("stamp_label_input").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("stamp_char_count", useUnmergedTree = true).assertIsDisplayed().assertTextContains("/48", substring = true)
            composeTestRule.onNodeWithTag("stamp_frame_margin_hint").performScrollTo().assertIsDisplayed()

            activeUi = 1
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("camera_stamp_char_count").performScrollTo().assertIsDisplayed().assertTextContains("/48", substring = true)

            val longText48 = "SHOT ON HASSELBLAD X2D 100C STUDIO MASTER EDITION"
            assertTrue(longText48.length > 48)
            composeTestRule.onNodeWithTag("camera_stamp_label_input").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("camera_stamp_label_input").performTextReplacement(longText48)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("camera_stamp_char_count").assertTextContains("48/48")

            activeUi = 2
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("save_modal_privacy_badge").assertIsDisplayed()
            composeTestRule.onNodeWithTag("save_modal_stamp_badge").assertIsDisplayed()
            composeTestRule.onNodeWithTag("save_modal_frame_badge").assertIsDisplayed()
        } finally {
            previewBmp.recycle()
        }
    }
}
