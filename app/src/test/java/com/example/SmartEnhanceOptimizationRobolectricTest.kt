package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import com.example.data.StudioDatabase
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.SmartEnhanceMode
import com.example.model.SmartEnhanceState
import com.example.model.SmartSceneType
import com.example.processing.BitmapProcessor
import com.example.processing.SmartSceneAnalyzer
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartEnhanceOptimizationRobolectricTest {

    @Test
    fun newSceneTypes_detectGoldenHourBacklitAndFoodMacroOffline() {
        // 1. Golden Hour / Sunset warm glow (amber sky + warm golden midtones)
        val sunsetBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 80) {
                val px = if (y < 48) {
                    Color.rgb(240, 150, 58)
                } else {
                    Color.rgb(185, 112, 42)
                }
                sunsetBmp.setPixel(x, y, px)
            }
        }
        val sunsetRes = SmartSceneAnalyzer.analyzeScene(sunsetBmp)
        assertEquals(SmartSceneType.SUNSET_WARM, sunsetRes.detectedScene)
        assertEquals(SmartEnhanceMode.GOLDEN_SUNSET, sunsetRes.recommendedMode)
        assertTrue(sunsetRes.recommendedAdjustments.temperature > 0f)
        assertTrue(sunsetRes.sceneConfidence >= 0.70f)

        // 2. Backlit scene (very bright outer sky/border, shadowed foreground center)
        val backlitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 80) {
                val inCenter = x in 24..56 && y in 22..58
                val px = if (inCenter) {
                    Color.rgb(42, 46, 52)
                } else {
                    Color.rgb(232, 238, 245)
                }
                backlitBmp.setPixel(x, y, px)
            }
        }
        val backlitRes = SmartSceneAnalyzer.analyzeScene(backlitBmp)
        assertEquals(SmartSceneType.BACKLIT, backlitRes.detectedScene)
        assertEquals(SmartEnhanceMode.BACKLIT_HDR, backlitRes.recommendedMode)
        assertTrue(backlitRes.recommendedAdjustments.shadows >= 40f)
        assertTrue(backlitRes.recommendedAdjustments.highlights <= -25f)

        // 3. Food / Macro scene (rich warm red/orange central subject on neutral plate, no blue sky)
        val foodBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 80) {
                val inCenter = x in 20..60 && y in 18..62
                val px = if (inCenter) {
                    Color.rgb(218, 86, 46)
                } else {
                    Color.rgb(142, 138, 134)
                }
                foodBmp.setPixel(x, y, px)
            }
        }
        val foodRes = SmartSceneAnalyzer.analyzeScene(foodBmp)
        assertEquals(SmartSceneType.FOOD_MACRO, foodRes.detectedScene)
        assertEquals(SmartEnhanceMode.FOOD_POP, foodRes.recommendedMode)
        assertTrue(foodRes.recommendedAdjustments.clarity >= 18f)
    }

    @Test
    fun modeSwitchingAndIntensityScaling_neverLeakStaleAdjustments() {
        val dummyBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(120, 128, 132))
        }
        val analysis = SmartSceneAnalyzer.analyzeScene(dummyBmp)
        val baseWithManualVignette = AdjustmentState(vignette = 28f, grain = 12f)

        // Step 1: Apply Portrait Glow (adds temperature = +6 and softGlow = +14)
        val portraitAdj = SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = analysis,
            mode = SmartEnhanceMode.PORTRAIT_GLOW,
            baseAdjustments = baseWithManualVignette,
            intensity = 1.0f
        )
        assertEquals(6f, portraitAdj.temperature, 0.01f)
        assertEquals(14f, portraitAdj.softGlow, 0.01f)
        assertEquals(28f, portraitAdj.vignette, 0.01f)

        // Step 2: Switch directly to AUTO_SCENE -> temperature and softGlow must reset cleanly to 0
        val autoAdj = SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = analysis,
            mode = SmartEnhanceMode.AUTO_SCENE,
            baseAdjustments = portraitAdj,
            intensity = 1.0f
        )
        assertEquals(0f, autoAdj.temperature, 0.01f)
        assertEquals(0f, autoAdj.softGlow, 0.01f)
        assertEquals(28f, autoAdj.vignette, 0.01f)
        assertEquals(12f, autoAdj.grain, 0.01f)

        // Step 3: Scale Golden Sunset to 50% intensity
        val fullSunset = SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = analysis,
            mode = SmartEnhanceMode.GOLDEN_SUNSET,
            baseAdjustments = baseWithManualVignette,
            intensity = 1.0f
        )
        val halfSunset = SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = analysis,
            mode = SmartEnhanceMode.GOLDEN_SUNSET,
            baseAdjustments = baseWithManualVignette,
            intensity = 0.5f
        )
        assertEquals(fullSunset.temperature * 0.5f, halfSunset.temperature, 0.01f)
        assertEquals(fullSunset.vibrance * 0.5f, halfSunset.vibrance, 0.01f)
        assertEquals(28f, halfSunset.vignette, 0.01f)

        // Step 4: Intensity 0f clears smart fields cleanly while keeping manual vignette
        val zeroSunset = SmartSceneAnalyzer.buildAdjustmentsForMode(
            analysis = analysis,
            mode = SmartEnhanceMode.GOLDEN_SUNSET,
            baseAdjustments = fullSunset,
            intensity = 0.0f
        )
        assertEquals(0f, zeroSunset.temperature, 0.01f)
        assertEquals(0f, zeroSunset.contrast, 0.01f)
        assertEquals(28f, zeroSunset.vignette, 0.01f)
    }

    @Test
    fun renderPipeline_cachedMasksAndInPlaceSharpnessProduceExpectedPixels() {
        val portrait = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val px = if (x in 16..48 && y in 14..50) {
                    val tex = if ((x + y) % 2 == 0) 8 else -8
                    Color.rgb(218 + tex, 168 + tex, 142 + tex)
                } else {
                    Color.rgb(40, 75, 130)
                }
                portrait.setPixel(x, y, px)
            }
        }

        // Exercises cached mask path + half-res skin polish + 3-row rolling sharpness buffer
        val rendered1 = BitmapProcessor.renderAdjustments(
            source = portrait,
            adjustments = AdjustmentState(sharpness = 45f, contrast = 10f),
            smartEnhance = SmartEnhanceState(
                mode = SmartEnhanceMode.PORTRAIT_GLOW,
                detectedScene = SmartSceneType.PORTRAIT,
                intensity = 0.85f,
                subjectPop = 0.55f,
                subjectSmooth = 0.65f
            )
        )
        val rendered2 = BitmapProcessor.renderAdjustments(
            source = portrait,
            adjustments = AdjustmentState(sharpness = 45f, contrast = 10f),
            smartEnhance = SmartEnhanceState(
                mode = SmartEnhanceMode.PORTRAIT_GLOW,
                detectedScene = SmartSceneType.PORTRAIT,
                intensity = 0.85f,
                subjectPop = 0.55f,
                subjectSmooth = 0.65f
            )
        )
        assertEquals(64, rendered1.width)
        assertEquals(64, rendered1.height)
        assertEquals(rendered1.getPixel(32, 32), rendered2.getPixel(32, 32))
        assertNotEquals(portrait.getPixel(32, 32), rendered1.getPixel(32, 32))
        SmartSceneAnalyzer.invalidateCache()
    }

    @Test
    fun viewModel_intensitySliderUndoAndProxyPromotionWorkCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app)
        val loadDeadline = System.currentTimeMillis() + 15_000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < loadDeadline) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        ShadowLooper.idleMainLooper()

        // Inject >1080px image so proxy scrubbing runs during intensity drag
        val hiRes = Bitmap.createBitmap(1400, 1000, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(180, 120, 70))
        }
        vm.loadCapturedBitmap(hiRes)
        val capDeadline = System.currentTimeMillis() + 10_000L
        while ((vm.uiState.value.workingBitmap?.width != 1400 || vm.uiState.value.isProcessing) &&
            System.currentTimeMillis() < capDeadline
        ) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        ShadowLooper.idleMainLooper()

        vm.applySmartEnhanceMode(SmartEnhanceMode.GOLDEN_SUNSET)
        val modeDeadline = System.currentTimeMillis() + 10_000L
        while (vm.uiState.value.smartEnhance.mode != SmartEnhanceMode.GOLDEN_SUNSET &&
            System.currentTimeMillis() < modeDeadline
        ) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertEquals(1.0f, vm.uiState.value.smartEnhance.intensity, 0.01f)
        val fullTemp = vm.uiState.value.adjustments.temperature
        assertTrue(fullTemp > 10f)

        // Drag intensity slider to 40%
        vm.setSmartEnhanceIntensity(0.4f)
        assertEquals(0.4f, vm.uiState.value.smartEnhance.intensity, 0.01f)
        assertEquals(fullTemp * 0.4f, vm.uiState.value.adjustments.temperature, 0.1f)

        val proxyDeadline = System.currentTimeMillis() + 5_000L
        while (!vm.uiState.value.isDisplayProxy && System.currentTimeMillis() < proxyDeadline) {
            ShadowLooper.idleMainLooper(25, TimeUnit.MILLISECONDS)
            Thread.sleep(10)
        }
        assertTrue(vm.uiState.value.isDisplayProxy)

        // Sheet dismiss promotes proxy cleanly to full resolution
        vm.finishContinuousEditIfProxy()
        val fullDeadline = System.currentTimeMillis() + 5_000L
        while (vm.uiState.value.isDisplayProxy && System.currentTimeMillis() < fullDeadline) {
            ShadowLooper.idleMainLooper(25, TimeUnit.MILLISECONDS)
            Thread.sleep(10)
        }
        assertFalse(vm.uiState.value.isDisplayProxy)

        // Undo restores 1.0f intensity cleanly
        vm.undo()
        assertEquals(1.0f, vm.uiState.value.smartEnhance.intensity, 0.01f)
        assertEquals(fullTemp, vm.uiState.value.adjustments.temperature, 0.1f)
    }

    @Test
    fun legacyProjectRecipeJson_withoutIntensityFieldDeserializesSafely() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(app, StudioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val legacyJson = """
                {
                  "recipeVersion": 1,
                  "smartEnhance": {
                    "mode": "PORTRAIT_GLOW",
                    "detectedScene": "PORTRAIT",
                    "subjectPop": 0.45,
                    "subjectSmooth": 0.40,
                    "skinCoverageRatio": 0.25
                  }
                }
            """.trimIndent()
            runBlocking {
                db.projectDao().upsertProject(
                    ProjectEntity(
                        id = "legacy_test_id",
                        title = "Legacy Draft",
                        createdAtMillis = 100L,
                        updatedAtMillis = 200L,
                        sourceName = "GALLERY",
                        width = 100,
                        height = 100,
                        originalPath = "/tmp/o.jpg",
                        workingPath = "/tmp/w.png",
                        thumbnailPath = "/tmp/t.jpg",
                        activeLookLabel = "Portrait Glow",
                        isAutoDraft = false,
                        recipeJson = legacyJson
                    )
                )
            }
            val repo = ProjectRepository(app, db.projectDao())
            val loaded = runBlocking { repo.projectsFlow.first() }.first { it.id == "legacy_test_id" }
            assertEquals(SmartEnhanceMode.PORTRAIT_GLOW, loaded.recipe.smartEnhance.mode)
            assertEquals(1.0f, loaded.recipe.smartEnhance.intensity, 0.001f)
            assertEquals(0.45f, loaded.recipe.smartEnhance.subjectPop, 0.001f)

            // Verify bilingual labels exist for all newly added strings
            assertTrue(AppStrings.smartIntensityLabel(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(AppStrings.smartIntensityLabel(AppLanguage.KHMER).isNotBlank())
            assertTrue(AppStrings.smartResetAction(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(AppStrings.smartResetAction(AppLanguage.KHMER).isNotBlank())
        } finally {
            db.close()
        }
    }
}
