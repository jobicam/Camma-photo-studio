package com.example

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.CollageAspectRatio
import com.example.model.CollageBackground
import com.example.model.CollageState
import com.example.model.CollageTemplate
import com.example.model.FilterPresets
import com.example.model.FrameStyle
import com.example.model.StampPosition
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.model.UpdateManifest
import com.example.processing.AppUpdateChecker
import com.example.processing.BitmapProcessor
import com.example.processing.CollageRenderer
import com.example.ui.components.CollageStudioModal
import com.example.ui.components.WhatsNewModal
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; matches cached offline Robolectric jar
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class V100StableAndCollageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun newV100FilmLooks_existWithUniqueIdsAndDistinctPixels() {
        val allIds = FilterPresets.ALL_PRESETS.map { it.id }
        assertEquals("Preset IDs must remain unique", allIds.size, allIds.toSet().size)

        val newIds = listOf(
            "amber_dusk_160",
            "silver_gelatin_100",
            "harbor_cyan_400",
            "matinee_fade_200",
            "botanical_mist_80",
            "porcelain_bloom_50"
        )
        val presets = newIds.map { id ->
            FilterPresets.ALL_PRESETS.firstOrNull { it.id == id }.also {
                assertNotNull("Expected preset $id to exist", it)
            }!!
        }
        assertEquals(6, presets.map { it.category }.toSet().size)

        val source = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(120, 140, 160))
        }
        val renderedColors = presets.map { preset ->
            val out = BitmapProcessor.renderAdjustments(
                source = source,
                adjustments = AdjustmentState(),
                preset = preset,
                filterIntensity = 1.0f
            )
            out.getPixel(24, 24)
        }
        assertTrue(
            "Each new film look should noticeably alter midtone pixels",
            renderedColors.all { it != Color.rgb(120, 140, 160) }
        )
        assertTrue(
            "New film looks should produce distinct midtone tones",
            renderedColors.toSet().size >= 5
        )
    }

    @Test
    fun newEditorialBorders_renderCorrectPolarityAndSupportTwoLineStamps() {
        assertTrue(FrameStyle.EDITORIAL_MATTE.isLightMatte)
        assertFalse(FrameStyle.FILMSTRIP_35MM.isLightMatte)
        assertTrue(FrameStyle.WARM_SEPIA.isLightMatte)
        assertFalse(FrameStyle.MIDNIGHT_BRASS.isLightMatte)

        val base = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(80, 120, 160))
        }
        val newFrames = listOf(
            FrameStyle.EDITORIAL_MATTE,
            FrameStyle.FILMSTRIP_35MM,
            FrameStyle.WARM_SEPIA,
            FrameStyle.MIDNIGHT_BRASS
        )
        val longStamp = StudioStampState(
            style = StudioStampStyle.EXIF_BADGE,
            label = "Camma Photo Studio • Edition One Hundred Gallery Print",
            position = StampPosition.BOTTOM_CENTER,
            placeInFrameMargin = true
        )

        newFrames.forEach { style ->
            val framed = BitmapProcessor.renderAdjustments(
                source = base,
                adjustments = AdjustmentState(),
                frameStyle = style,
                stamp = longStamp
            )
            assertTrue("${style.name} should expand width", framed.width > base.width)
            assertTrue("${style.name} should expand height", framed.height > base.height)
            assertTrue("${style.name} label EN should be non-blank", AppStrings.frameLabel(style, AppLanguage.ENGLISH).isNotBlank())
            assertTrue("${style.name} label KM should be non-blank", AppStrings.frameLabel(style, AppLanguage.KHMER).isNotBlank())
        }
    }

    @Test
    fun collageRenderer_computesValidNonOverlappingCellsAndRendersComposite() {
        val (sqW, sqH) = CollageRenderer.resolveOutputDimensions(CollageAspectRatio.SQUARE, 800)
        assertEquals(800, sqW)
        assertEquals(800, sqH)

        val (stW, stH) = CollageRenderer.resolveOutputDimensions(CollageAspectRatio.STORY_9_16, 1600)
        assertEquals(1600, stH)
        assertEquals(900, stW)

        // All 7 templates produce non-overlapping valid bounds
        CollageTemplate.entries.forEach { template ->
            val rects = CollageRenderer.computeCellRects(600, 600, template, spacingPx = 10f, outerMarginPx = 16f)
            assertEquals(template.cellCount, rects.size)
            for (i in rects.indices) {
                val r = rects[i]
                assertTrue(r.width() > 1f && r.height() > 1f)
                assertTrue(r.left >= 0f && r.top >= 0f && r.right <= 600f && r.bottom <= 600f)
                for (j in i + 1 until rects.size) {
                    assertFalse(
                        "${template.name} cells $i and $j must not overlap",
                        RectF.intersects(r, rects[j])
                    )
                }
            }
        }

        // Fit vs Fill rect geometry
        val dst = RectF(0f, 0f, 200f, 200f)
        val fitRect = CollageRenderer.computeImageDrawRect(400, 200, dst, fitInside = true)
        assertEquals(200f, fitRect.width(), 0.5f)
        assertEquals(100f, fitRect.height(), 0.5f)

        val fillRect = CollageRenderer.computeImageDrawRect(400, 200, dst, fitInside = false)
        assertEquals(400f, fillRect.width(), 0.5f)
        assertEquals(200f, fillRect.height(), 0.5f)

        // Render composite with populated + empty cells + highlight + new v1.0.0 preset
        val tileA = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val tileB = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        val state = CollageState(
            template = CollageTemplate.FOUR_GRID,
            aspectRatio = CollageAspectRatio.SQUARE,
            background = CollageBackground.PURE_WHITE,
            presetId = "amber_dusk_160",
            selectedCellIndex = 0
        )
        val composite = CollageRenderer.renderCollage(
            cellBitmaps = listOf(tileA, tileB, null, null),
            state = state,
            maxLongEdgePx = 400
        )
        assertEquals(400, composite.width)
        assertEquals(400, composite.height)
    }

    @Test
    fun v100StableTransition_updateGuardAndBilingualModals_workCleanly() {
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)

        // Installed v1.0.0 Build 1 must NOT treat archived 3.0.0-rc.4 Build 33 as an update
        val oldRc4Manifest = UpdateManifest(33L, "3.0.0-rc.4", "RC4", "https://github.com/jobicam/Camma-photo-studio/releases/tag/v3.0.0-rc.4", false)
        assertFalse(AppUpdateChecker.isUpdateAvailable(1L, "1.0.0", oldRc4Manifest))

        // Higher stable release v1.0.1 Build 2 IS an update over v1.0.0 Build 1
        val patchManifest = UpdateManifest(2L, "1.0.1", "Patch", "https://github.com/jobicam/Camma-photo-studio/releases/tag/v1.0.1", false)
        assertTrue(AppUpdateChecker.isUpdateAvailable(1L, "1.0.0", patchManifest))

        // Upgrading from an older stable v1.0.0 Build 1 to v1.0.0 Build 2 IS an update
        val rebuildManifest = UpdateManifest(2L, "1.0.0", "Rebuild", "https://github.com/jobicam/Camma-photo-studio/releases/tag/v1.0.0", false)
        assertTrue(AppUpdateChecker.isUpdateAvailable(1L, "1.0.0", rebuildManifest))

        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER
        listOf(
            AppStrings.stable100ActiveBadge(en) to AppStrings.stable100ActiveBadge(km),
            AppStrings.stable100ActiveTitle(en) to AppStrings.stable100ActiveTitle(km),
            AppStrings.stable100ReleaseDateLabel(en) to AppStrings.stable100ReleaseDateLabel(km),
            AppStrings.stable100ActiveSummary(en) to AppStrings.stable100ActiveSummary(km),
            AppStrings.collageCardTitle(en) to AppStrings.collageCardTitle(km),
            AppStrings.collageModalTitle(en) to AppStrings.collageModalTitle(km),
            AppStrings.collageSaveButton(en) to AppStrings.collageSaveButton(km),
            AppStrings.collageSavedStatus(en) to AppStrings.collageSavedStatus(km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }

        composeTestRule.setContent {
            CammaTheme {
                CollageStudioModal(
                    collageState = CollageState(),
                    lang = AppLanguage.ENGLISH,
                    onUpdateState = {},
                    onSaveCollage = {},
                    onEditInDarkroom = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("collage_studio_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("collage_save_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun whatsNewModal_rendersStable100ActiveCard() {
        composeTestRule.setContent {
            CammaTheme {
                WhatsNewModal(
                    lang = AppLanguage.KHMER,
                    upgradedFromVersion = "3.0.0-rc.4",
                    onCheckUpdates = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("whats_new_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stable100_active_release_card").performScrollTo().assertIsDisplayed()
    }
}
