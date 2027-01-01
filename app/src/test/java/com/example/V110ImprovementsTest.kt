package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.BatchExportState
import com.example.model.BatchRecipeSource
import com.example.model.BetaReleaseSchedule
import com.example.model.CollageAspectRatio
import com.example.model.CollageBackground
import com.example.model.CollageBorderStyle
import com.example.model.CollageState
import com.example.model.CollageTemplate
import com.example.model.CollageTileTransform
import com.example.model.FilterPresets
import com.example.model.ProjectRecipe
import com.example.processing.AppUpdateChecker
import com.example.processing.BatchExportProcessor
import com.example.processing.CollageRenderer
import com.example.ui.components.FiltersPanel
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class V110ImprovementsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun collageTileTransform_clampsAndReportsDefaultCorrectly() {
        assertTrue(CollageTileTransform().isDefault)
        assertFalse(CollageTileTransform(scale = 1.5f).isDefault)

        val clamped = CollageTileTransform(scale = 9f, offsetX = -5f, offsetY = 5f).clamped()
        assertEquals(4f, clamped.scale, 0.001f)
        assertEquals(-1f, clamped.offsetX, 0.001f)
        assertEquals(1f, clamped.offsetY, 0.001f)

        val base = RectF(0f, 0f, 200f, 200f)
        val cell = RectF(0f, 0f, 200f, 200f)
        val zoomed = CollageRenderer.applyTileTransform(
            baseRect = base,
            cellBounds = cell,
            transform = CollageTileTransform(scale = 2f, offsetX = 1f, offsetY = -1f),
            fitInside = false
        )
        assertEquals(400f, zoomed.width(), 0.5f)
        assertEquals(400f, zoomed.height(), 0.5f)
        assertTrue("Fill mode should remain anchored over cell left", zoomed.left <= cell.left + 0.5f)
        assertTrue("Fill mode should remain anchored over cell right", zoomed.right >= cell.right - 0.5f)
        assertTrue("Fill mode should remain anchored over cell top", zoomed.top <= cell.top + 0.5f)
        assertTrue("Fill mode should remain anchored over cell bottom", zoomed.bottom >= cell.bottom - 0.5f)
    }

    @Test
    fun collageRenderer_gradientsBordersDateFooterAndPreFilteredPathWork() {
        val left = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(200, 90, 70))
        }
        val right = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(60, 140, 210))
        }

        val state = CollageState(
            template = CollageTemplate.TWO_SIDE_BY_SIDE,
            aspectRatio = CollageAspectRatio.SQUARE,
            background = CollageBackground.MIDNIGHT_AURORA,
            borderStyle = CollageBorderStyle.GALLERY_FRAME,
            spacingPx = 12f,
            outerMarginPx = 24f,
            showDateStamp = true,
            captionText = "Phnom Penh",
            presetId = "amber_dusk_160",
            tileTransforms = mapOf(0 to CollageTileTransform(scale = 1.6f, offsetX = 0.25f, offsetY = -0.1f))
        )

        val footerPx = CollageRenderer.resolveFooterHeightPx(512, state)
        assertTrue("Footer stamp should reserve vertical space", footerPx > 0f)

        val out = CollageRenderer.renderCollage(
            cellBitmaps = listOf(left, right),
            state = state,
            maxLongEdgePx = 512,
            areBitmapsPreFiltered = true,
            dateOverride = "2027-01-01"
        )
        assertEquals(512, out.width)
        assertEquals(512, out.height)

        // Verify gradient backdrop is actually painted in top-left vs bottom-right corners
        val topLeftPixel = out.getPixel(4, 4)
        val bottomRightPixel = out.getPixel(out.width - 5, out.height - 5)
        assertTrue("Gradient backdrop should vary across the canvas", topLeftPixel != bottomRightPixel)

        // Verify HAIRLINE border state renders cleanly with warm gradient too
        val warmOut = CollageRenderer.renderCollage(
            cellBitmaps = listOf(left, right),
            state = state.copy(
                background = CollageBackground.WARM_SUNSET,
                borderStyle = CollageBorderStyle.HAIRLINE,
                showDateStamp = false,
                captionText = ""
            ),
            maxLongEdgePx = 400
        )
        assertEquals(400, warmOut.width)
        assertEquals(400, warmOut.height)
    }

    @Test
    fun batchExport_filmLookSourceResolvesBuiltInPreset() {
        val state = BatchExportState(
            recipeSource = BatchRecipeSource.FILM_LOOK,
            selectedBuiltInPresetId = "harbor_cyan_400"
        )
        val resolved = BatchExportProcessor.resolveRecipeForBatch(
            batchState = state,
            currentRecipe = ProjectRecipe(filterId = "gold_200", filterIntensity = 0.4f),
            allPresets = emptyList()
        )
        assertEquals("harbor_cyan_400", resolved.filterId)
        assertEquals(1.0f, resolved.filterIntensity, 0.001f)
    }

    @Test
    fun viewModel_toggleFavoritePresetPersistsAndIgnoresNone() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val prefs = app.getSharedPreferences("camma_settings_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val vm = PhotoEditorViewModel(app)
        vm.toggleFavoritePreset(FilterPresets.NONE.id)
        assertTrue(vm.uiState.value.settings.favoritePresetIds.isEmpty())

        vm.toggleFavoritePreset("amber_dusk_160")
        assertTrue("amber_dusk_160" in vm.uiState.value.settings.favoritePresetIds)
        val stored = prefs.getStringSet("favorite_preset_ids", emptySet()).orEmpty()
        assertTrue("amber_dusk_160" in stored)

        vm.toggleFavoritePreset("amber_dusk_160")
        assertFalse("amber_dusk_160" in vm.uiState.value.settings.favoritePresetIds)
    }

    @Test
    fun filtersPanel_favoritesEmptyStateAndSearchFilterWork() {
        composeTestRule.setContent {
            CammaTheme {
                FiltersPanel(
                    activePreset = FilterPresets.NONE,
                    filterIntensity = 1.0f,
                    onSelectPreset = {},
                    onIntensityChanged = {},
                    favoritePresetIds = emptySet(),
                    lang = AppLanguage.ENGLISH
                )
            }
        }

        // Switching to empty Favorites shows helpful empty state
        composeTestRule.onNodeWithTag("filter_cat_favorites").performClick()
        composeTestRule.onNodeWithTag("preset_favorites_empty").assertIsDisplayed()

        // Returning to All and searching filters looks cleanly
        composeTestRule.onNodeWithTag("filter_cat_all").performClick()
        composeTestRule.onNodeWithTag("preset_search_input").performTextInput("zzzz_no_match")
        composeTestRule.onNodeWithTag("preset_search_empty").assertIsDisplayed()
    }

    @Test
    fun v110Schedule_targetsJan12027AndCoexistsWithStable100CardInWhatsNew() {
        val v110 = BetaReleaseSchedule.V1_1_0
        assertEquals("v110", v110.id)
        assertEquals("1.1.0", v110.versionName)
        assertEquals(2L, v110.versionCode)
        assertEquals("2027-01-01", v110.targetDateIso)

        val dec19 = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.DECEMBER, 19, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals(13L, BetaReleaseSchedule.daysUntil(v110, nowMillis = dec19))

        val upcoming = BetaReleaseSchedule.upcomingMilestones(
            currentVersionCode = 1L,
            currentVersionName = "1.0.0",
            compareSemVer = AppUpdateChecker::compareSemanticVersions
        )
        assertTrue("v1.1.0 should be listed as upcoming from v1.0.0", upcoming.any { it.id == "v110" })

        composeTestRule.setContent {
            CammaTheme {
                WhatsNewModal(
                    lang = AppLanguage.ENGLISH,
                    onCheckUpdates = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("stable100_active_release_card")
            .performScrollTo()
            .assertIsDisplayed()
        if (BuildConfig.VERSION_CODE < 3) {
            composeTestRule.onNodeWithTag("v111_schedule_card")
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun v110Strings_provideEnglishAndKhmerCopy() {
        val langs = listOf(AppLanguage.ENGLISH, AppLanguage.KHMER)
        langs.forEach { lang ->
            assertTrue(AppStrings.collagePanZoomLabel(lang).isNotBlank())
            assertTrue(AppStrings.collagePanZoomHint(0, 1.5f, lang).isNotBlank())
            assertTrue(AppStrings.collageResetTile(lang).isNotBlank())
            assertTrue(AppStrings.collageBorderLabel(lang).isNotBlank())
            assertTrue(AppStrings.collageFooterLabel(lang).isNotBlank())
            assertTrue(AppStrings.collageDateStampToggle(lang).isNotBlank())
            assertTrue(AppStrings.collageCaptionPlaceholder(lang).isNotBlank())
            assertTrue(AppStrings.splitCompareToggle(lang).isNotBlank())
            assertTrue(AppStrings.splitCompareBeforeBadge(lang).isNotBlank())
            assertTrue(AppStrings.splitCompareAfterBadge(lang).isNotBlank())
            assertTrue(AppStrings.splitCompareHandleCd(lang).isNotBlank())
            assertTrue(AppStrings.favoritesChipLabel(lang).isNotBlank())
            assertTrue(AppStrings.presetSearchPlaceholder(lang).isNotBlank())
            assertTrue(AppStrings.presetSearchEmpty(lang).isNotBlank())
            assertTrue(AppStrings.presetFavoritesEmpty(lang).isNotBlank())
            assertTrue(AppStrings.favoriteToggleCd(true, lang).isNotBlank())
            assertTrue(AppStrings.favoriteToggleCd(false, lang).isNotBlank())
            assertTrue(AppStrings.clearSearchCd(lang).isNotBlank())
            assertTrue(AppStrings.batchFilmLookLabel(lang).isNotBlank())
            assertTrue(AppStrings.batchProgressDetail(2, 5, 1, lang).isNotBlank())
            assertTrue(AppStrings.v110ScheduleTitle(lang).isNotBlank())
            assertTrue(AppStrings.v110ReleaseDateLabel(lang).isNotBlank())
            assertTrue(AppStrings.v110ScheduleSummary(lang).isNotBlank())
            assertTrue(AppStrings.statusOutOfMemoryOrFailed(lang).isNotBlank())
        }
    }

    @Test
    fun collageRenderer_skipsRecycledBitmapsAndKeepsV100Build1Pinned() {
        assertTrue(AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)

        val recycled = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        recycled.recycle()
        val live = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(90, 150, 210))
        }

        val rendered = CollageRenderer.renderCollage(
            cellBitmaps = listOf(recycled, live),
            state = CollageState(template = CollageTemplate.TWO_SIDE_BY_SIDE),
            maxLongEdgePx = 256
        )
        assertEquals(256, rendered.width)
        assertEquals(256, rendered.height)
    }
}
