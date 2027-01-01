package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.model.BlurMaskShape
import com.example.model.ColorGradeState
import com.example.model.ColorWheelValue
import com.example.model.CropAspectRatio
import com.example.model.CropGridStyle
import com.example.model.CropRect
import com.example.model.CustomCropRatio
import com.example.model.CustomPreset
import com.example.model.FilterPresets
import com.example.model.FrameStyle
import com.example.model.ProjectRecipe
import com.example.model.RecipePasteOptions
import com.example.processing.EffectsProcessor
import com.example.processing.PresetLutImportResult
import com.example.processing.PresetLutRepository
import com.example.util.AppStrings
import com.example.viewmodel.PhotoEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; matches cached offline Robolectric jar
class V111FeaturesTest {

    @Test
    fun versionPinAndV111RoadmapScheduleAreIntact() {
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)

        val milestones = BetaReleaseSchedule.MILESTONES
        val v110Idx = milestones.indexOfFirst { it.id == "v110" }
        val v111Idx = milestones.indexOfFirst { it.id == "v111" }
        assertTrue("v1.1.0 must exist on roadmap", v110Idx >= 0)
        assertTrue("v1.1.1 must exist on roadmap after v1.1.0", v111Idx > v110Idx)

        val v111 = milestones[v111Idx]
        assertEquals("1.1.1", v111.versionName)
        assertEquals(3L, v111.versionCode)
        assertEquals("2027-01-01", v111.targetDateIso)

        // Bilingual EN/KM strings present and distinct
        assertTrue(AppStrings.v111ScheduleTitle(AppLanguage.ENGLISH).contains("1.1.1"))
        assertTrue(AppStrings.v111ScheduleTitle(AppLanguage.KHMER).contains("1.1.1"))
        assertNotEquals(
            AppStrings.v111ScheduleSummary(AppLanguage.ENGLISH),
            AppStrings.v111ScheduleSummary(AppLanguage.KHMER)
        )
        assertTrue(AppStrings.cropGridStyleLabel(CropGridStyle.SAFE_4_5, AppLanguage.ENGLISH).contains("4:5"))
        assertTrue(AppStrings.cropGridStyleLabel(CropGridStyle.SAFE_9_16, AppLanguage.ENGLISH).contains("9:16"))

        // v1.1.1 polish: dialog/toast/blur strings exist in both EN and KM and remain distinct where expected
        assertNotEquals(
            AppStrings.presetPackImportCountLine("Film", 3, AppLanguage.ENGLISH),
            AppStrings.presetPackImportCountLine("Film", 3, AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.presetPackImportDuplicatesLine(2, "A, B", AppLanguage.ENGLISH),
            AppStrings.presetPackImportDuplicatesLine(2, "A, B", AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.presetsCountBadge(4, AppLanguage.ENGLISH),
            AppStrings.presetsCountBadge(4, AppLanguage.KHMER)
        )
        assertEquals("1 preset", AppStrings.presetsCountBadge(1, AppLanguage.ENGLISH))
        assertNotEquals(
            AppStrings.updateLinkOpenErrorToast(AppLanguage.ENGLISH),
            AppStrings.updateLinkOpenErrorToast(AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.galleryOpenErrorToast(AppLanguage.ENGLISH),
            AppStrings.galleryOpenErrorToast(AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.customRatioPreviewLabel("4:3", AppLanguage.ENGLISH),
            AppStrings.customRatioPreviewLabel("4:3", AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.blurResetFocusLabel(AppLanguage.ENGLISH),
            AppStrings.blurResetFocusLabel(AppLanguage.KHMER)
        )
        assertTrue(
            "Reset Focus button text must stay concise",
            AppStrings.blurResetFocusLabel(AppLanguage.ENGLISH).length <= 16
        )
        assertNotEquals(
            AppStrings.blurDragFocusHint(AppLanguage.ENGLISH),
            AppStrings.blurDragFocusHint(AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.blurPresetPortrait(AppLanguage.ENGLISH),
            AppStrings.blurPresetPortrait(AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.blurPresetSoftBokeh(AppLanguage.ENGLISH),
            AppStrings.blurPresetSoftBokeh(AppLanguage.KHMER)
        )
        assertNotEquals(
            AppStrings.blurPresetOff(AppLanguage.ENGLISH),
            AppStrings.blurPresetOff(AppLanguage.KHMER)
        )
    }

    @Test
    fun presetPackRoundTripAndDuplicateHandling() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val now = System.currentTimeMillis()
        val presets = listOf(
            CustomPreset(
                id = "p_alpha",
                name = "Sunset Film",
                createdAtMillis = now,
                filterId = FilterPresets.SEPIA.id,
                filterIntensity = 0.85f,
                adjustments = AdjustmentState(exposure = 12f, contrast = 15f),
                colorGrade = ColorGradeState(
                    shadows = ColorWheelValue(hueDegrees = 210f, saturation = 0.25f)
                )
            ),
            CustomPreset(
                id = "p_beta",
                name = "Night Teal",
                createdAtMillis = now,
                filterId = FilterPresets.HIGH_CONTRAST.id,
                filterIntensity = 0.70f
            )
        )

        val json = PresetLutRepository.exportPresetPackToJson("Roadtrip Pack", presets, emptyList())
        assertTrue(json.contains("Roadtrip Pack"))

        // Malformed & empty inputs rejected cleanly
        assertNull(PresetLutRepository.parsePresetPackFromText(""))
        assertNull(PresetLutRepository.parsePresetPackFromText("{bad json"))
        assertNull(PresetLutRepository.parsePresetPackFromText("""{"formatVersion":1,"presets":[]}"""))

        // Preview before import shows zero duplicates
        val initialPreview = PresetLutRepository.previewPresetPack(ctx, json)
        assertNotNull(initialPreview)
        assertEquals(2, initialPreview!!.totalCount)
        assertTrue(initialPreview.duplicateNames.isEmpty())

        // First import succeeds cleanly
        val firstResult = PresetLutRepository.importPresetPack(ctx, initialPreview.pack, skipDuplicates = false)
        assertTrue(firstResult is PresetLutImportResult.ImportedPresetPack)
        firstResult as PresetLutImportResult.ImportedPresetPack
        assertEquals(2, firstResult.importedPresets.size)
        assertEquals(0, firstResult.skippedDuplicates)

        // Second preview detects duplicates
        val dupPreview = PresetLutRepository.previewPresetPack(ctx, json)
        assertNotNull(dupPreview)
        assertEquals(2, dupPreview!!.duplicateNames.size)

        // Skip duplicates skips both
        val skippedResult = PresetLutRepository.importPresetPack(ctx, dupPreview.pack, skipDuplicates = true)
            as PresetLutImportResult.ImportedPresetPack
        assertEquals(0, skippedResult.importedPresets.size)
        assertEquals(2, skippedResult.skippedDuplicates)

        // Keep both renames with " (2)"
        val keepBothResult = PresetLutRepository.importPresetPack(ctx, dupPreview.pack, skipDuplicates = false)
            as PresetLutImportResult.ImportedPresetPack
        assertEquals(2, keepBothResult.importedPresets.size)
        assertTrue(keepBothResult.importedPresets.any { it.name == "Sunset Film (2)" })
        assertTrue(keepBothResult.importedPresets.any { it.name == "Night Teal (2)" })
    }

    @Test
    fun recipeSelectivePasteAndUndo() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app)
        val seedBmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.DKGRAY) }
        vm.loadCapturedBitmap(seedBmp)
        val deadline = System.currentTimeMillis() + 3000L
        while (vm.uiState.value.workingBitmap == null && System.currentTimeMillis() < deadline) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(15L)
        }
        assertNotNull("Test bitmap should finish loading before paste/undo", vm.uiState.value.workingBitmap)

        val copiedRecipe = ProjectRecipe(
            adjustments = AdjustmentState(exposure = 25f, contrast = 20f),
            filterId = FilterPresets.SEPIA.id,
            filterIntensity = 0.8f,
            colorGrade = ColorGradeState(
                highlights = ColorWheelValue(hueDegrees = 45f, saturation = 0.30f)
            ),
            activeFrame = FrameStyle.CINEMA
        )
        val now = System.currentTimeMillis()
        val project = com.example.model.SavedProject(
            id = "proj_src",
            title = "Angkor Dawn",
            createdAtMillis = now,
            updatedAtMillis = now,
            sourceName = "TEST",
            width = 1080,
            height = 1350,
            originalPath = "",
            workingPath = "",
            thumbnailPath = "",
            activeLookLabel = "Sepia",
            isAutoDraft = false,
            recipe = copiedRecipe
        )

        vm.copyProjectRecipe(project)
        assertEquals("Angkor Dawn", vm.uiState.value.copiedRecipeSourceLabel)
        assertNotNull(vm.uiState.value.copiedRecipe)
        val firstStatusId = vm.uiState.value.statusMessageId
        vm.clearStatusMessage()
        // Repeating the identical message must bump statusMessageId so banner timer restarts reliably
        vm.copyProjectRecipe(project)
        assertTrue(
            "statusMessageId should increment on repeated status messages",
            vm.uiState.value.statusMessageId > firstStatusId
        )

        val originalFrame = vm.uiState.value.activeFrame
        val originalExposure = vm.uiState.value.adjustments.exposure

        // Paste only Adjustments + Color Grade (skip Filter/LUT and Frames)
        vm.pasteCopiedRecipe(
            RecipePasteOptions(
                includeAdjustments = true,
                includeFilterAndLut = false,
                includeColorGradeCurvesHsl = true,
                includeFrameStampWatermark = false
            )
        )
        assertEquals(25f, vm.uiState.value.adjustments.exposure, 0.001f)
        assertEquals(0.30f, vm.uiState.value.colorGrade.highlights.saturation, 0.001f)
        assertEquals(originalFrame, vm.uiState.value.activeFrame)
        assertEquals(FilterPresets.NONE.id, vm.uiState.value.activePreset.id)

        // Undo restores prior state
        assertTrue(vm.uiState.value.canUndo)
        vm.undo()
        assertEquals(originalExposure, vm.uiState.value.adjustments.exposure, 0.001f)
    }

    @Test
    fun linearAndRadialBlurMasksPreserveFocusAndHandlePanorama() {
        fun makeCheckerBitmap(w: Int, h: Int): Bitmap {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val isWhite = ((x / 4) + (y / 4)) % 2 == 0
                    bmp.setPixel(x, y, if (isWhite) Color.WHITE else Color.BLACK)
                }
            }
            return bmp
        }

        // Test horizontal linear tilt-shift band keeps middle sharp and blurs top/bottom edges
        val linearBmp = makeCheckerBitmap(120, 120)
        val originalCopy = linearBmp.copy(Bitmap.Config.ARGB_8888, false)
        EffectsProcessor.applyDepthLensBlurInPlace(
            bitmap = linearBmp,
            blurStrength = 90f,
            bokehBloom = 0f,
            focusX = 0.50f,
            focusY = 0.50f,
            focusRadius = 0.25f,
            protectSubject = false,
            maskShape = BlurMaskShape.LINEAR,
            maskAngle = 0f,
            maskFeather = 0.25f
        )

        var centerDiff = 0L
        var edgeDiff = 0L
        for (x in 20 until 100) {
            centerDiff += abs(Color.red(linearBmp.getPixel(x, 60)) - Color.red(originalCopy.getPixel(x, 60)))
            edgeDiff += abs(Color.red(linearBmp.getPixel(x, 4)) - Color.red(originalCopy.getPixel(x, 4)))
        }
        assertTrue("Center band must stay sharp (centerDiff=$centerDiff)", centerDiff < 100L)
        assertTrue("Outer edge must be noticeably blurred (edgeDiff=$edgeDiff)", edgeDiff > centerDiff + 500L)

        // Panorama aspect ratio stress check (no crash)
        val pano = makeCheckerBitmap(240, 60)
        EffectsProcessor.applyDepthLensBlurInPlace(
            bitmap = pano,
            blurStrength = 70f,
            maskShape = BlurMaskShape.LINEAR,
            maskAngle = 35f,
            maskFeather = 0.6f,
            protectSubject = false
        )
        EffectsProcessor.applyDepthLensBlurInPlace(
            bitmap = pano,
            blurStrength = 70f,
            maskShape = BlurMaskShape.RADIAL,
            protectSubject = false
        )

        linearBmp.recycle()
        originalCopy.recycle()
        pano.recycle()
    }

    @Test
    fun customCropRatioValidationSerializationAndFitting() {
        assertTrue(CustomCropRatio(16f, 10f).isValid)
        assertTrue(CustomCropRatio(2.39f, 1f).isValid)
        assertFalse(CustomCropRatio(0f, 1f).isValid)
        assertFalse(CustomCropRatio(10f, 1f).isValid)
        assertFalse(CustomCropRatio(1f, 8f).isValid)

        val rawList = (1..8).map { CustomCropRatio(it.toFloat(), 2f) }
        val serialized = CustomCropRatio.serializeList(rawList)
        val parsed = CustomCropRatio.parseList(serialized)
        assertTrue("Parsed list must be capped at 6", parsed.size <= 6)
        assertTrue(parsed.all { it.isValid })

        // New built-in ratios exist
        assertNotNull(CropAspectRatio.ULTRAWIDE_21_9.ratio)
        assertNotNull(CropAspectRatio.CINEMA_239_1.ratio)

        // fittedForNumericRatio produces centered 1:1 square inside 1000x500 image
        val rect = CropRect.fittedForNumericRatio(
            bitmapWidth = 1000,
            bitmapHeight = 500,
            targetRatio = 1f,
            invertOrientation = false
        )
        assertEquals(0.25f, rect.left, 0.01f)
        assertEquals(0.75f, rect.right, 0.01f)
        assertEquals(0.0f, rect.top, 0.01f)
        assertEquals(1.0f, rect.bottom, 0.01f)
    }
}
