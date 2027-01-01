package com.example

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.model.AdjustCategory
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.model.FilterPresets
import com.example.model.ProjectRecipe
import com.example.model.UpdateStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.processing.AppUpdateChecker
import com.example.processing.BitmapProcessor
import com.example.processing.BuiltInLuts
import com.example.ui.components.AdjustPanel
import com.example.ui.components.UpdateCheckerModal
import com.example.ui.components.WhatsNewModal
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class Beta4ReleaseChecksRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun versionPromotionAndBeta4RoadmapSemVer_areConsistent() {
        assertTrue(AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)

        assertTrue(
            AppUpdateChecker.compareSemanticVersions(
                BetaReleaseSchedule.RC_4.versionName,
                BetaReleaseSchedule.BETA_5.versionName
            ) > 0
        )
        assertTrue(
            AppUpdateChecker.compareSemanticVersions(
                "1.1.1",
                BuildConfig.VERSION_NAME
            ) >= 0
        )

        val upcoming = BetaReleaseSchedule.upcomingMilestones(
            currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
            currentVersionName = BuildConfig.VERSION_NAME,
            compareSemVer = AppUpdateChecker::compareSemanticVersions
        )
        assertTrue(
            "No upcoming beta/RC pre-release milestone should remain once v1.0.0 is installed",
            upcoming.none { it.versionName.contains("-") }
        )
        if (BuildConfig.VERSION_CODE < 3) {
            assertEquals(listOf(BetaReleaseSchedule.V1_1_1), upcoming)
        } else {
            assertTrue("No upcoming milestones should remain once v1.1.1+ is installed", upcoming.isEmpty())
        }
    }

    @Test
    fun beta4FilmPresetsAndBuiltInLuts_haveUniqueIdsAndRenderDistinctPixels() {
        val ids = FilterPresets.ALL_PRESETS.map { it.id }
        assertEquals("All preset IDs must be unique", ids.size, ids.toSet().size)

        val newPresetIds = listOf("cinestill_800t", "velvia_50", "ilford_hp5", "gold_200")
        val identityMatrix = BitmapProcessor.buildPresetColorMatrix(FilterPresets.NONE)
        val src = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(120, 145, 175))
        }
        try {
            newPresetIds.forEach { id ->
                val preset = FilterPresets.ALL_PRESETS.first { it.id == id }
                val matrix = BitmapProcessor.buildPresetColorMatrix(preset, 1.0f)
                assertFalse(
                    "Preset $id color matrix should differ from identity",
                    identityMatrix.array.contentEquals(matrix.array)
                )
                val out = BitmapProcessor.renderAdjustments(
                    source = src,
                    adjustments = AdjustmentState(),
                    preset = preset,
                    filterIntensity = 1.0f
                )
                try {
                    assertEquals(src.width, out.width)
                    assertEquals(src.height, out.height)
                } finally {
                    if (out !== src && !out.isRecycled) out.recycle()
                }
            }

            val newLutIds = listOf("lut_cinema_2383", "lut_nordic_mist", "lut_sunlit_gold")
            assertEquals("All LUT IDs must be unique", BuiltInLuts.ALL.size, BuiltInLuts.ALL.map { it.id }.toSet().size)
            newLutIds.forEach { lutId ->
                val lut = BuiltInLuts.ALL.first { it.id == lutId }
                val out = BitmapProcessor.renderAdjustments(
                    source = src,
                    adjustments = AdjustmentState(),
                    lut = lut,
                    lutIntensity = 1.0f
                )
                try {
                    assertNotEquals(
                        "3D LUT $lutId should visually transform bitmap",
                        src.getPixel(24, 24),
                        out.getPixel(24, 24)
                    )
                } finally {
                    if (out !== src && !out.isRecycled) out.recycle()
                }
            }
        } finally {
            src.recycle()
        }
    }

    @Test
    fun opticalLensHalationAndStreak_renderGlowAndStreakAndPreserveLegacyRecipes() {
        val neutral = AdjustmentState()
        assertTrue(neutral.isDefault)
        assertFalse(neutral.copy(filmHalation = 25f).isDefault)
        assertFalse(neutral.copy(lensFlareStreak = 25f).isDefault)

        // Legacy recipe JSON missing Beta 4 optical lens fields must deserialize cleanly with 0f defaults
        val legacyJson = """{"filterId":"sepia","filterIntensity":0.8,"adjustments":{"exposure":12.0}}"""
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(ProjectRecipe::class.java)
        val decoded = adapter.fromJson(legacyJson)!!
        assertEquals("sepia", decoded.filterId)
        assertEquals(12.0f, decoded.adjustments.exposure, 0.01f)
        assertEquals(0f, decoded.adjustments.filmHalation, 0.001f)
        assertEquals(0f, decoded.adjustments.lensFlareStreak, 0.001f)

        // Create dark scene with bright central hotspot so halation & horizontal flare spread clearly
        val src = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(16, 18, 22))
            for (y in 35..44) {
                for (x in 55..64) {
                    setPixel(x, y, Color.rgb(255, 250, 240))
                }
            }
        }
        try {
            val halationBmp = BitmapProcessor.renderAdjustments(
                source = src,
                adjustments = AdjustmentState(filmHalation = 85f)
            )
            try {
                // Neighbor above/below bright spot should acquire warm red-tinted bloom
                val haloPx = halationBmp.getPixel(60, 31)
                assertTrue(Color.red(haloPx) > Color.red(src.getPixel(60, 31)))
                assertTrue(Color.red(haloPx) >= Color.blue(haloPx))
            } finally {
                if (halationBmp !== src && !halationBmp.isRecycled) halationBmp.recycle()
            }

            val streakBmp = BitmapProcessor.renderAdjustments(
                source = src,
                adjustments = AdjustmentState(lensFlareStreak = 90f)
            )
            try {
                // Horizontal streak propagates well to the side of the hotspot
                val streakPx = streakBmp.getPixel(40, 40)
                val basePx = src.getPixel(40, 40)
                assertTrue(Color.blue(streakPx) > Color.blue(basePx))
                assertTrue(Color.green(streakPx) > Color.green(basePx))
            } finally {
                if (streakBmp !== src && !streakBmp.isRecycled) streakBmp.recycle()
            }
        } finally {
            src.recycle()
        }
    }

    @Test
    fun beta4BilingualStrings_arePopulatedInEnglishAndKhmer() {
        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER
        listOf(
            AppStrings.opticalLensSection(en) to AppStrings.opticalLensSection(km),
            AppStrings.lensPresetClear(en) to AppStrings.lensPresetClear(km),
            AppStrings.lensPresetHalation(en) to AppStrings.lensPresetHalation(km),
            AppStrings.lensPresetAnamorphic(en) to AppStrings.lensPresetAnamorphic(km),
            AppStrings.lensPresetDream(en) to AppStrings.lensPresetDream(km),
            AppStrings.sliderFilmHalation(en) to AppStrings.sliderFilmHalation(km),
            AppStrings.sliderLensStreak(en) to AppStrings.sliderLensStreak(km),
            AppStrings.beta4ScheduleTitle(en) to AppStrings.beta4ScheduleTitle(km),
            AppStrings.beta4ReleaseDateLabel(en) to AppStrings.beta4ReleaseDateLabel(km),
            AppStrings.beta4ScheduleSummary(en) to AppStrings.beta4ScheduleSummary(km),
            AppStrings.betaMilestoneTitle(BetaReleaseSchedule.BETA_4, en) to
                AppStrings.betaMilestoneTitle(BetaReleaseSchedule.BETA_4, km),
            AppStrings.beta4ActiveBadge(en) to AppStrings.beta4ActiveBadge(km),
            AppStrings.beta4ActiveTitle(en) to AppStrings.beta4ActiveTitle(km),
            AppStrings.beta4ActiveSummary(en) to AppStrings.beta4ActiveSummary(km),
            AppStrings.introReleaseBadge("3.0.0-beta.4", en) to
                AppStrings.introReleaseBadge("3.0.0-beta.4", km)
        ).forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
        }
        assertTrue(AppStrings.introReleaseBadge("3.0.0-beta.4", en).contains("Beta 4"))
    }

    @Test
    fun effectsPanelAndReleaseModals_renderOpticalLensControlsAndBeta4Card() {
        var latestAdjustments = AdjustmentState()
        composeTestRule.setContent {
            CammaTheme {
                var state by remember { mutableStateOf(AdjustmentState()) }
                AdjustPanel(
                    adjustments = state,
                    activeCategory = AdjustCategory.EFFECTS,
                    onAdjustmentsChanged = { mutator ->
                        val next = mutator(state)
                        state = next
                        latestAdjustments = next
                    },
                    onReset = {
                        state = AdjustmentState()
                        latestAdjustments = state
                    },
                    lang = AppLanguage.ENGLISH
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lens_mood_clear").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lens_mood_halation").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lens_mood_anamorphic").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lens_mood_dream").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_film_halation").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_lens_streak").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("lens_mood_anamorphic").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(22f, latestAdjustments.filmHalation, 0.01f)
        assertEquals(58f, latestAdjustments.lensFlareStreak, 0.01f)

        composeTestRule.onNodeWithTag("lens_mood_clear").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0f, latestAdjustments.filmHalation, 0.01f)
        assertEquals(0f, latestAdjustments.lensFlareStreak, 0.01f)
    }

    @Test
    fun updateAndWhatsNewModals_displayActiveBeta4ReleaseCard() {
        var showWhatsNew by mutableStateOf(false)
        composeTestRule.setContent {
            CammaTheme {
                if (!showWhatsNew) {
                    UpdateCheckerModal(
                        updateStatus = UpdateStatus.UpToDate(
                            currentVersionName = BuildConfig.VERSION_NAME,
                            currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                            checkedAtMillis = System.currentTimeMillis(),
                            sourceLabel = "GitHub"
                        ),
                        lastCheckedMillis = System.currentTimeMillis(),
                        lang = AppLanguage.ENGLISH,
                        onCheckAgain = {},
                        onOpenWhatsNew = { showWhatsNew = true },
                        onDismiss = {}
                    )
                } else {
                    WhatsNewModal(
                        upgradedFromVersion = "3.0.0-beta.3",
                        lang = AppLanguage.ENGLISH,
                        onCheckUpdates = {},
                        onDismiss = { showWhatsNew = false }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("stable100_active_release_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("rc4_schedule_card").assertDoesNotExist()

        showWhatsNew = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upgraded_from_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stable100_active_release_card").performScrollTo().assertIsDisplayed()
    }
}
