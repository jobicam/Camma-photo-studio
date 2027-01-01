package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.processing.AppUpdateChecker
import com.example.viewmodel.EditorTab
import com.example.processing.ImageExporter
import com.example.ui.components.WhatsNewModal
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertArrayEquals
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
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class Rc4StabilityAndPolishTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun streamingJpegExifStripper_matchesReferenceAndHandlesOddChunkBoundaries() {
        fun seg(markerLow: Int, payload: ByteArray): ByteArray {
            val len = payload.size + 2
            return ByteArrayOutputStream().apply {
                write(0xFF)
                write(markerLow)
                write((len shr 8) and 0xFF)
                write(len and 0xFF)
                write(payload)
            }.toByteArray()
        }

        val app0 = seg(0xE0, byteArrayOf(0x4A, 0x46, 0x49, 0x46, 0x00, 0x01, 0x01))
        val app1Exif = seg(0xE1, "Exif\u0000\u0000GPS_LAT_11_55_LON_104_91".toByteArray())
        val comSeg = seg(0xFE, "Private camera comment".toByteArray())
        val dqt = seg(0xDB, byteArrayOf(0x00, 0x10, 0x11, 0x12))
        val sof0 = seg(0xC0, byteArrayOf(0x08, 0x00, 0x10, 0x00, 0x10, 0x01))
        val dht = seg(0xC4, byteArrayOf(0x00, 0x01, 0x02))
        // Include 0xFF 0xE1 inside SOS entropy stream to ensure scanner stops stripping at SOS (0xDA)
        val sos = seg(0xDA, byteArrayOf(0x01, 0x01, 0x00)) +
            byteArrayOf(0x12, 0x34, 0xFF.toByte(), 0xE1.toByte(), 0x56, 0x78)

        val rawJpeg = ByteArrayOutputStream().apply {
            write(0xFF)
            write(0xD8) // SOI
            write(app0)
            write(app1Exif)
            write(comSeg)
            write(dqt)
            write(sof0)
            write(dht)
            write(sos)
            write(0xFF)
            write(0xD9) // EOI
        }.toByteArray()

        val expectedClean = ByteArrayOutputStream().apply {
            write(0xFF)
            write(0xD8)
            write(app0)
            write(dqt)
            write(sof0)
            write(dht)
            write(sos)
            write(0xFF)
            write(0xD9)
        }.toByteArray()

        // 1. Reference helper
        val refStripped = ImageExporter.stripJpegApp1AndCommentMarkers(rawJpeg)
        assertArrayEquals(expectedClean, refStripped)

        // 2. Streaming write(Int) byte-by-byte
        val singleByteOut = ByteArrayOutputStream()
        ImageExporter.JpegApp1AndComStrippingOutputStream(singleByteOut).use { stream ->
            for (b in rawJpeg) {
                stream.write(b.toInt() and 0xFF)
            }
        }
        assertArrayEquals(expectedClean, singleByteOut.toByteArray())

        // 3. Streaming odd 3-byte chunk writes across marker/length/payload boundaries
        val chunkedOut = ByteArrayOutputStream()
        ImageExporter.JpegApp1AndComStrippingOutputStream(chunkedOut).use { stream ->
            var idx = 0
            while (idx < rawJpeg.size) {
                val count = minOf(3, rawJpeg.size - idx)
                stream.write(rawJpeg, idx, count)
                idx += count
            }
        }
        assertArrayEquals(expectedClean, chunkedOut.toByteArray())
    }

    @Test
    fun appLockSuppression_andClearSuppression_behaveCleanlyAcrossPickerTransitions() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        assertTrue(vm.setStudioPin("2580"))
        vm.updateSettings { it.copy(lockOnBackground = true) }
        vm.unlockStudio()
        assertFalse(vm.uiState.value.isAppLocked)

        // One-shot suppression prevents immediate lock when system picker launches
        vm.suppressNextBackgroundLock()
        vm.lockStudioIfEnabled()
        assertFalse(vm.uiState.value.isAppLocked)

        // Subsequent background transition locks normally
        vm.lockStudioIfEnabled()
        assertTrue(vm.uiState.value.isAppLocked)

        // Clear suppression when returning in onResume() if launcher never fired onStop
        vm.unlockStudio()
        vm.suppressNextBackgroundLock()
        vm.clearBackgroundLockSuppression()
        vm.lockStudioIfEnabled()
        assertTrue(vm.uiState.value.isAppLocked)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun compareToggle_tabSwitching_andBoundedUndoRedoHistory_behaveCorrectly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app, SavedStateHandle())
        val sample = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(80, 120, 160))
        }
        vm.loadCapturedBitmap(sample)
        val deadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertFalse(vm.uiState.value.workingBitmap == null)

        assertFalse(vm.uiState.value.isComparing)
        vm.toggleComparing()
        assertTrue(vm.uiState.value.isComparing)
        vm.toggleComparing()
        assertFalse(vm.uiState.value.isComparing)

        // Entering Crop or Retouch clears active compare overlay
        vm.toggleComparing()
        assertTrue(vm.uiState.value.isComparing)
        vm.selectTab(EditorTab.CROP)
        assertFalse(vm.uiState.value.isComparing)

        vm.selectTab(EditorTab.ADJUST)
        vm.toggleComparing()
        assertTrue(vm.uiState.value.isComparing)
        vm.selectTab(EditorTab.RETOUCH)
        assertFalse(vm.uiState.value.isComparing)

        // Repeated geometry ops stay bounded cleanly through undo & redo
        repeat(7) {
            vm.rotateClockwise()
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue(vm.uiState.value.canUndo)
        var undoSteps = 0
        while (vm.uiState.value.canUndo && undoSteps < 15) {
            vm.undo()
            undoSteps++
        }
        assertFalse(vm.uiState.value.canUndo)
        assertTrue(vm.uiState.value.canRedo)
        assertTrue(undoSteps <= 10)

        var redoSteps = 0
        while (vm.uiState.value.canRedo && redoSteps < 15) {
            vm.redo()
            redoSteps++
        }
        assertEquals(undoSteps, redoSteps)
        assertFalse(vm.uiState.value.canRedo)
        assertTrue(vm.uiState.value.canUndo)
    }

    @Test
    fun rc4Metadata_bilingualStrings_andWhatsNewModal_renderCleanly() {
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
        assertEquals("3.0.0-rc.4", BetaReleaseSchedule.RC_4.versionName)
        assertEquals(33L, BetaReleaseSchedule.RC_4.versionCode)
        assertTrue(
            AppUpdateChecker.compareSemanticVersions(
                BetaReleaseSchedule.RC_4.versionName,
                BetaReleaseSchedule.RC_3.versionName
            ) > 0
        )

        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER
        listOf(
            AppStrings.comparingOriginalLabel(en) to AppStrings.comparingOriginalLabel(km),
            AppStrings.originalPhotoBadge(en) to AppStrings.originalPhotoBadge(km),
            AppStrings.rc4ScheduleTitle(en) to AppStrings.rc4ScheduleTitle(km),
            AppStrings.rc4ReleaseDateLabel(en) to AppStrings.rc4ReleaseDateLabel(km),
            AppStrings.rc4ScheduleSummary(en) to AppStrings.rc4ScheduleSummary(km),
            AppStrings.rc4ActiveBadge(en) to AppStrings.rc4ActiveBadge(km),
            AppStrings.rc4ActiveTitle(en) to AppStrings.rc4ActiveTitle(km),
            AppStrings.rc4ActiveSummary(en) to AppStrings.rc4ActiveSummary(km),
            AppStrings.stable100ActiveBadge(en) to AppStrings.stable100ActiveBadge(km),
            AppStrings.stable100ActiveTitle(en) to AppStrings.stable100ActiveTitle(km),
            AppStrings.stable100ActiveSummary(en) to AppStrings.stable100ActiveSummary(km),
            AppStrings.introReleaseBadge("1.0.0", en) to AppStrings.introReleaseBadge("1.0.0", km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }

        composeTestRule.setContent {
            CammaTheme {
                WhatsNewModal(
                    lang = AppLanguage.ENGLISH,
                    upgradedFromVersion = "3.0.0-rc.4",
                    onCheckUpdates = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("whats_new_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("upgraded_from_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stable100_active_release_card").performScrollTo().assertIsDisplayed()
    }
}
