package com.example.util

import com.example.model.AppLanguage
import java.util.Locale

object AppStrings {

    fun isKhmer(language: AppLanguage): Boolean {
        return when (language) {
            AppLanguage.KHMER -> true
            AppLanguage.ENGLISH -> false
            AppLanguage.SYSTEM -> Locale.getDefault().language.equals("km", ignoreCase = true)
        }
    }

    // --- Header & Navigation ---
    fun appSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោកែរូប & តម្រងពណ៌កម្រិតខ្ពស់" else "Pro Retouching & Filter Studio"
    fun tabStudio(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ" else "Studio"
    fun tabEditor(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួល" else "Editor"
    fun tabSettings(lang: AppLanguage) = if (isKhmer(lang)) "ការកំណត់" else "Settings"
    fun preferences(lang: AppLanguage) = if (isKhmer(lang)) "ចំណូលចិត្ត ការរក្សាទុក & ស្ទូឌីយោ" else "Preferences, Export & Studio"

    // --- Home Screen ---
    fun activeSession(lang: AppLanguage) = if (isKhmer(lang)) "បន្តការកែសម្រួល" else "RESUME SESSION"
    fun studioWorkspace(lang: AppLanguage) = if (isKhmer(lang)) "កន្លែងការងារស្ទូឌីយោ" else "STUDIO WORKSPACE"
    fun continueEditing(lang: AppLanguage) = if (isKhmer(lang)) "បន្តការកែសម្រួល" else "Continue Editing"
    fun startEditing(lang: AppLanguage) = if (isKhmer(lang)) "ចាប់ផ្ដើមកែសម្រួល" else "Start Editing"
    fun continueCta(lang: AppLanguage) = if (isKhmer(lang)) "បន្តកែ" else "Continue"
    fun openStudioCta(lang: AppLanguage) = if (isKhmer(lang)) "បើកស្ទូឌីយោ" else "Open Studio"
    fun sessionReadySubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ចុចដើម្បីកែតម្រង មុខ និងត្រា" else "Ready for filters, retouch & stamps"
    fun resetEditsShort(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតការកែ" else "Reset"
    fun originalPreviewBadge(lang: AppLanguage) = if (isKhmer(lang)) "រូបដើម" else "ORIGINAL"
    fun editedPreviewBadge(lang: AppLanguage) = if (isKhmer(lang)) "បានកែ" else "EDITED"
    fun sessionSourceLabel(source: com.example.viewmodel.PhotoSessionSource, lang: AppLanguage): String = when (source) {
        com.example.viewmodel.PhotoSessionSource.CAMERA -> if (isKhmer(lang)) "កាមេរ៉ា" else "Camera"
        com.example.viewmodel.PhotoSessionSource.GALLERY -> if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
        com.example.viewmodel.PhotoSessionSource.SAMPLE_PORTRAIT -> if (isKhmer(lang)) "រូបបញ្ឈរ" else "Portrait"
        com.example.viewmodel.PhotoSessionSource.SAMPLE_LANDSCAPE -> if (isKhmer(lang)) "ថ្ងៃលិច" else "Sunset"
    }
    fun lastEditedInTab(tab: com.example.viewmodel.EditorTab, lang: AppLanguage): String {
        val tabName = when (tab) {
            com.example.viewmodel.EditorTab.FILTERS -> tabFiltersLabel(lang)
            com.example.viewmodel.EditorTab.RETOUCH -> tabRetouchLabel(lang)
            com.example.viewmodel.EditorTab.ADJUST -> tabAdjustLabel(lang)
            com.example.viewmodel.EditorTab.COLOR_GRADE -> if (isKhmer(lang)) "ពណ៌ Grade" else "Grade"
            com.example.viewmodel.EditorTab.CURVES -> tabCurvesLabel(lang)
            com.example.viewmodel.EditorTab.HSL -> tabHslLabel(lang)
            com.example.viewmodel.EditorTab.CROP -> tabCropLabel(lang)
            com.example.viewmodel.EditorTab.STAMPS -> tabStampsLabel(lang)
        }
        return if (isKhmer(lang)) "ចុងក្រោយ៖ $tabName" else "Last in $tabName"
    }
    fun formatRelativeSessionTime(editedAtMillis: Long, nowMillis: Long, lang: AppLanguage): String {
        if (editedAtMillis <= 0L) return ""
        val diffMs = (nowMillis - editedAtMillis).coerceAtLeast(0L)
        val mins = (diffMs / 60_000L).toInt()
        val hours = mins / 60
        return when {
            mins < 1 -> if (isKhmer(lang)) "ឥឡូវនេះ" else "Just now"
            hours < 1 -> if (isKhmer(lang)) "$mins នាទីមុន" else "${mins}m ago"
            hours < 24 -> if (isKhmer(lang)) "$hours ម៉ោងមុន" else "${hours}h ago"
            else -> if (isKhmer(lang)) "ថ្ងៃនេះ" else "Earlier"
        }
    }
    fun createAndEdit(lang: AppLanguage) = if (isKhmer(lang)) "បង្កើត & កែសម្រួល" else "CREATE & EDIT"
    fun cameraCapture(lang: AppLanguage) = if (isKhmer(lang)) "ថតរូបថ្មី" else "Camera Capture"
    fun cameraStudioHeroTitle(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ា Camma Pro" else "Camma Pro Camera"
    fun cameraStudioHeroSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ច្បាស់បំផុត 4K • HDR+ • តម្រងផ្ទាល់" else "4K Capture • HDR+ Polish • Live Filters"
    fun openCameraAction(lang: AppLanguage) = if (isKhmer(lang)) "បើកកាមេរ៉ា" else "Open Camera"
    fun cameraSettingsAction(lang: AppLanguage) = if (isKhmer(lang)) "ការកំណត់កាមេរ៉ា" else "Camera Settings"
    fun importPhoto(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ចូលរូបភាព" else "Import Photo"
    fun importSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ពីវិចិត្រសាល" else "From Gallery"
    fun faceRetouch(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួលផ្ទៃមុខ" else "Face Retouch"
    fun faceRetouchSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្បែក កែទម្រង់ & ធ្មេញស" else "Skin, Sculpt & Teeth"
    fun curvesAndFilters(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង & តម្រង" else "Curves & Filters"
    fun curvesSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "HSL & ម៉ូដពណ៌ ១៥+" else "HSL & 15+ Looks"
    fun trySamplePhotos(lang: AppLanguage) = if (isKhmer(lang)) "សាកល្បងរូបភាពគំរូ" else "TRY SAMPLE PHOTOS"
    fun naturalPortrait(lang: AppLanguage) = if (isKhmer(lang)) "រូបថតបញ្ឈរធម្មជាតិ" else "Natural Portrait"
    fun portraitBadge(lang: AppLanguage) = if (isKhmer(lang)) "មុខ & ស្បែក" else "Face & Skin"
    fun mountainSunset(lang: AppLanguage) = if (isKhmer(lang)) "ថ្ងៃលិចលើភ្នំ" else "Mountain Sunset"
    fun sunsetBadge(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ & តម្រង" else "Color & Filter"
    fun studioCapabilities(lang: AppLanguage) = if (isKhmer(lang)) "សមត្ថភាពស្ទូឌីយោ v${com.example.BuildConfig.VERSION_NAME}" else "STUDIO CAPABILITIES v${com.example.BuildConfig.VERSION_NAME}"

    // Feature Banners
    fun skinSmoothBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែក Gaussian & រក្សាភាពលម្អិត" else "Gaussian Mask Skin Smoothing"
    fun skinSmoothBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "របាំង Gaussian ផ្តោតលើពណ៌ស្បែក ដោយរក្សារន្ធញើស និងគែមមុខឱ្យច្បាស់ធម្មជាតិ។" else "Localized Gaussian blur masks soften skin tones while preserving micro-texture and sharp edges."
    fun updateBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មី" else "Smart Update Checker"
    fun updateBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យកំណែថ្មី ប្រវត្តិអាប់ដេត និងការផ្ទៀងផ្ទាត់កំណែពី GitHub ដោយផ្ទាល់។" else "Instant version verification, release highlights & built-in GitHub release checks."
    fun cropBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កាត់តម្រឹមរូបភាព & សមាមាត្រ" else "Interactive Crop & Aspect Presets"
    fun cropBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "អូសជ្រុងកាត់តម្រឹមដោយផ្ទាល់ជាមួយសមាមាត្រ 1:1 4:5 16:9 និងក្រឡា 1/3។" else "Drag corners and pan freely on canvas with locked 1:1, 4:5, 16:9 & rule-of-thirds guides."
    fun cameraFilterBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ាស្ទូឌីយោ Pro & តម្រងផ្ទាល់" else "Pro Camera Studio & Live Filters"
    fun cameraFilterBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ចុចផ្ដោតលើអេក្រង់ ពង្រីក លៃតម្រូវ EV កម្មវិធីកំណត់ម៉ោង សមាមាត្រ ក្រឡា និងតម្រងផ្ទាល់ ២០+។" else "Tap-to-focus, pinch zoom, EV slider, 3s/10s timer, aspect ratios, grid guides & 20+ live filters."
    fun autoEnhanceBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កែពន្លឺស្វ័យប្រវត្តិ (Auto Enhance)" else "1-Tap Smart Auto Enhance"
    fun autoEnhanceBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "វិភាគក្រាហ្វពន្លឺដើម្បីលៃតម្រូវ Exposure Contrast Shadows និងពណ៌ភ្លាមៗ។" else "Analyzes histogram percentiles to balance exposure, shadows, and vibrance in one tap."
    fun studioFramesBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស៊ុមរូបថតស្ទូឌីយោ & Instant" else "Studio & Cinema Frames"
    fun studioFramesBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមស៊ុមស វិចិត្រសាល Instant ភាពយន្ត 21:9 និងស៊ុមមាស Obsidian។" else "Museum white, Instant, 21:9 Cinema bars, and Obsidian gold frames ready for export."
    fun retouchStudioTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ Retouch & Restore Brush" else "Retouch Studio & Restore Brush"
    fun retouchStudioDesc(lang: AppLanguage) = if (isKhmer(lang)) "ធ្វើឱ្យស្បែករលោង ធ្មេញស ភ្នែកភ្លឺ កែទម្រង់មុខ និងជក់ស្ដារផ្ទៃរូបភាពដើម។" else "Skin smoothing, teeth whiten, eye pop, directional sculpt warp, and original restore brush."
    fun curvesTitle(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង & ពណ៌ HSL" else "Tone Curves & HSL"
    fun curvesDesc(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង RGB កម្រិតវិជ្ជាជីវៈ និងការលៃតម្រូវបណ្តាញពណ៌ចំនួន ៨។" else "Professional RGB curve nodes and 8 selective color channels."
    fun filtersTitle(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងហ្វីល & ពណ៌ចម្រុះ" else "Pro Tonal & Film Looks"
    fun filtersDesc(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺខ្ពស់ ស្រមោល Clarity Soft Glow និងម៉ូដពណ៌ភាពយន្ត ២០+។" else "Highlights, Shadows, Soft Glow, Sharpness & 20+ cinematic presets."

    // --- Editor Top Bar ---
    fun backToHome(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ទៅទំព័រដើម" else "Back to Home"
    fun undo(lang: AppLanguage) = if (isKhmer(lang)) "មិនធ្វើវិញ" else "Undo"
    fun redo(lang: AppLanguage) = if (isKhmer(lang)) "ធ្វើឡើងវិញ" else "Redo"
    fun splitView(lang: AppLanguage) = if (isKhmer(lang)) "ទិដ្ឋភាពប្រៀបធៀប" else "Split View"
    fun holdOriginal(lang: AppLanguage) = if (isKhmer(lang)) "ប្រៀបធៀបដើម" else "Compare"
    fun comparingOriginalLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងមើលដើម" else "Original"
    fun originalPhotoBadge(lang: AppLanguage) = if (isKhmer(lang)) "រូបដើម • ចុចដើម្បីបិទ" else "ORIGINAL • TAP TO EXIT"
    fun share(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែក" else "Share"
    fun save(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក" else "Save"
    fun moreOptions(lang: AppLanguage) = if (isKhmer(lang)) "ជម្រើសបន្ថែម" else "More options"
    fun zoomIn(lang: AppLanguage) = if (isKhmer(lang)) "ពង្រីករូប" else "Zoom In"
    fun zoomOut(lang: AppLanguage) = if (isKhmer(lang)) "បង្រួមរូប" else "Zoom Out"
    fun resetZoom(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ទំហំដើម 1.0x" else "Reset Zoom (1.0x)"
    fun activeEditsCount(count: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) "កែសម្រួល $count" else if (count == 1) "1 edit" else "$count edits"

    // --- Editor Tabs ---
    fun tabFiltersLabel(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងពណ៌" else "Filters"
    fun tabRetouchLabel(lang: AppLanguage) = if (isKhmer(lang)) "កែសម្រួល" else "Retouch"
    fun tabAdjustLabel(lang: AppLanguage) = if (isKhmer(lang)) "លៃតម្រូវ" else "Adjust"
    fun tabCurvesLabel(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែកោង" else "Curves"
    fun tabHslLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ HSL" else "HSL"
    fun tabCropLabel(lang: AppLanguage) = if (isKhmer(lang)) "កាត់តម្រឹម" else "Crop"
    fun tabStampsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Stamps"
    fun autoSmoothSkin(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែកស្វ័យប្រវត្តិ" else "Auto Smooth"
    fun restoreBrushLabel(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារដើម" else "Restore"
    fun restoreBrushSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "អូសដើម្បីបង្ហាញផ្ទៃរូបភាពដើមឡើងវិញ" else "Brush to restore original unretouched pixels"
    fun retouchRestoreModeBadge(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់ស្ដារដើម • អូសដើម្បីស្ដាររូបដើម" else "RESTORE BRUSH • PAINT TO REVEAL ORIGINAL"
    fun sculptDragHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសស្រាលៗតាមគែមមុខដើម្បីរុញកែទម្រង់" else "Drag gently along contours to nudge & shape"
    fun sculptModeLabel(mode: com.example.model.SculptMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SculptMode.PUSH -> if (isKhmer(lang)) "រុញ" else "Nudge"
        com.example.model.SculptMode.SLIM -> if (isKhmer(lang)) "បង្រួម" else "Slim"
        com.example.model.SculptMode.PLUMP -> if (isKhmer(lang)) "ពង្រីក" else "Plump"
    }
    fun sculptModeHint(mode: com.example.model.SculptMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SculptMode.PUSH -> if (isKhmer(lang)) "អូសដើម្បីរុញទម្រង់" else "Drag to push contours"
        com.example.model.SculptMode.SLIM -> if (isKhmer(lang)) "ចុច ឬអូសដើម្បីបង្រួម" else "Tap or drag to slim"
        com.example.model.SculptMode.PLUMP -> if (isKhmer(lang)) "ចុច ឬអូសដើម្បីបន្ថែមទំហំ" else "Tap or drag to plump"
    }
    fun hardnessLabel(lang: AppLanguage) = if (isKhmer(lang)) "គែមជក់" else "Edge"
    fun resetRetouchLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត Retouch" else "Reset"
    fun statusRetouchReset(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតការកែ Retouch ទាំងអស់" else "All retouch strokes cleared"
    fun retouchProTip(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "រក្សាភាពលម្អិត" else "Detail"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "ការពារពណ៌បបូរមាត់ • សម្អាតពណ៌លឿង" else "Lip-safe enamel neutralizer active"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "ការពារប្រស្រីខ្មៅ • បង្កើនពន្លឺភ្នែក" else "Pupil-safe iris clarity & catchlight"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់ពន្លឺគ្មានគ្រាប់រំខាន" else "Luminance edge-safe micro crispness"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "ពន្លឺគុជខ្យងរលោងទន់ភ្លន់" else "Soft pearlescent highlight bloom"
        com.example.model.RetouchType.SCULPT -> sculptDragHint(lang)
    }

    // --- Tool Panels ---
    fun strength(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិត" else "Strength"
    fun sizeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Size"
    fun intensityLabel(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិត" else "Intensity"
    fun texturePreserveLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាភាពលម្អិត" else "Detail"
    fun catLight(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ" else "Light"
    fun catColor(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌" else "Color"
    fun catDetail(lang: AppLanguage) = if (isKhmer(lang)) "ភាពច្បាស់" else "Detail"
    fun catEffects(lang: AppLanguage) = if (isKhmer(lang)) "បែបផែន" else "Effects"
    fun curvesHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសចំណុច • ចុចបន្ទាត់ដើម្បីបន្ថែម • ចុចចំណុចដើម្បីលុប" else "Drag node to bend • Tap line to add • Tap node to remove"
    fun curvesResetAllLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតទាំងអស់" else "Reset All"
    fun curvePresetLabel(preset: com.example.model.CurvePreset, lang: AppLanguage): String = when (preset) {
        com.example.model.CurvePreset.LINEAR -> if (isKhmer(lang)) "ដើម" else "Linear"
        com.example.model.CurvePreset.SOFT_S -> if (isKhmer(lang)) "S ស្រទន់" else "Soft S"
        com.example.model.CurvePreset.CRISP_S -> if (isKhmer(lang)) "S ច្បាស់" else "Crisp S"
        com.example.model.CurvePreset.MATTE_FADE -> if (isKhmer(lang)) "ម៉ាត់" else "Fade"
        com.example.model.CurvePreset.HIGH_KEY -> if (isKhmer(lang)) "ភ្លឺ" else "Bright"
        com.example.model.CurvePreset.MOODY_DARK -> if (isKhmer(lang)) "ងងឹតស្ងប់" else "Moody"
    }
    fun statusCurvePresetApplied(preset: com.example.model.CurvePreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្តខ្សែកោង៖ ${curvePresetLabel(preset, lang)}"
        else "Curve preset: ${curvePresetLabel(preset, lang)}"
    fun statusAllCurvesReset(lang: AppLanguage) =
        if (isKhmer(lang)) "បានសម្អាតខ្សែកោងគ្រប់បណ្តាញ" else "All curve channels reset"
    fun autoEnhance(lang: AppLanguage) = if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto"
    fun magicEnhance(lang: AppLanguage) = if (isKhmer(lang)) "Magic Enhance" else "Magic Enhance"
    fun magicEnhanceShort(lang: AppLanguage) = if (isKhmer(lang)) "កែវេទមន្ត" else "Magic"
    fun rotateLeft90(lang: AppLanguage) = if (isKhmer(lang)) "បង្វិល -90°" else "-90°"
    fun rotateRight90(lang: AppLanguage) = if (isKhmer(lang)) "បង្វិល +90°" else "+90°"
    fun flipH(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ដេក" else "Flip H"
    fun flipV(lang: AppLanguage) = if (isKhmer(lang)) "ត្រឡប់ឈរ" else "Flip V"
    fun straightenLabel(lang: AppLanguage) = if (isKhmer(lang)) "តម្រង់មុំ" else "Straighten"
    fun swapOrientationLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្ដូរបញ្ឈរ/ផ្ដេក" else "Swap"
    fun cropGridLabel(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡា" else "Grid"
    fun cropGridStyleLabel(style: com.example.model.CropGridStyle, lang: AppLanguage): String = when (style) {
        com.example.model.CropGridStyle.RULE_OF_THIRDS -> if (isKhmer(lang)) "ក្រឡា 1/3" else "3×3"
        com.example.model.CropGridStyle.GOLDEN_RATIO -> if (isKhmer(lang)) "សមាមាត្រមាស" else "Golden"
        com.example.model.CropGridStyle.SQUARE_GRID -> if (isKhmer(lang)) "ក្រឡា 4×4" else "4×4"
        com.example.model.CropGridStyle.SAFE_4_5 -> if (isKhmer(lang)) "សុវត្ថិភាព 4:5" else "4:5 Safe"
        com.example.model.CropGridStyle.SAFE_9_16 -> if (isKhmer(lang)) "សុវត្ថិភាព 9:16" else "9:16 Safe"
        com.example.model.CropGridStyle.DIAGONAL_CROSS -> if (isKhmer(lang)) "អង្កត់ទ្រូង" else "Cross"
        com.example.model.CropGridStyle.NONE -> if (isKhmer(lang)) "បិទ" else "Off"
    }
    fun aspectRatio(lang: AppLanguage) = if (isKhmer(lang)) "សមាមាត្រ" else "Aspect Ratio"
    fun applyCrop(lang: AppLanguage) = if (isKhmer(lang)) "អនុវត្តការកាត់" else "Apply"
    fun resetCrop(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ឡើងវិញ" else "Reset"
    fun studioFrames(lang: AppLanguage) = if (isKhmer(lang)) "ស៊ុមស្ទូឌីយោ" else "Studio Frames"

    // --- Photo Picker Modal ---
    fun choosePhotoToEdit(lang: AppLanguage) = if (isKhmer(lang)) "ជ្រើសរើសរូបភាពដើម្បីកែសម្រួល" else "Choose Photo to Edit"
    fun takePhotoWithCamera(lang: AppLanguage) = if (isKhmer(lang)) "ថតរូបដោយប្រើកាមេរ៉ា" else "Take Photo with Camera"
    fun openPhotoFromGallery(lang: AppLanguage) = if (isKhmer(lang)) "បើករូបភាពពីវិចិត្រសាល" else "Open Photo from Gallery"
    fun orTrySamplePhotos(lang: AppLanguage) = if (isKhmer(lang)) "ឬសាកល្បងរូបភាពគំរូកម្រិតច្បាស់" else "OR TRY HIGH-RES SAMPLE PHOTOS"

    // --- Camera Capture View ---
    fun cameraPermTitle(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិប្រើកាមេរ៉ា" else "Camera Permission Required"
    fun cameraPermDesc(lang: AppLanguage) = if (isKhmer(lang)) "សូមអនុញ្ញាតឱ្យប្រើកាមេរ៉ា ដើម្បីថតរូប និងកែសម្រួលផ្ទាល់ក្នុង Camma។" else "Please allow camera access to snap photos and edit them directly in Camma."
    fun grantPermission(lang: AppLanguage) = if (isKhmer(lang)) "ផ្តល់សិទ្ធិ" else "Grant Permission"
    fun openAppSettings(lang: AppLanguage) = if (isKhmer(lang)) "បើកការកំណត់កម្មវិធី" else "Open App Settings"
    fun cameraUnavailableToast(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ាមិនអាចដំណើរការនៅពេលនេះទេ" else "Camera hardware is temporarily unavailable"
    fun liveFilters(lang: AppLanguage) = if (isKhmer(lang)) "តម្រងផ្ទាល់" else "Live Filters"
    fun cameraProToolsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ឧបករណ៍ Pro" else "Pro"
    fun cameraTimerTitle(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ម៉ោង" else "Timer"
    fun cameraTimerLabel(mode: com.example.model.CameraTimerMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraTimerMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraTimerMode.SEC_3 -> if (isKhmer(lang)) "3 វិ" else "3s"
        com.example.model.CameraTimerMode.SEC_10 -> if (isKhmer(lang)) "10 វិ" else "10s"
    }
    fun cameraRatioTitle(lang: AppLanguage) = if (isKhmer(lang)) "សមាមាត្រ" else "Ratio"
    fun cameraRatioLabel(ratio: com.example.model.CameraAspectRatio, lang: AppLanguage): String = when (ratio) {
        com.example.model.CameraAspectRatio.FULL -> if (isKhmer(lang)) "ពេញ" else "Full"
        else -> ratio.label
    }
    fun cameraGridTitle(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡាជំនួយ" else "Grid"
    fun cameraGridLabel(mode: com.example.model.CameraGridMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraGridMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraGridMode.RULE_OF_THIRDS -> "3×3"
        com.example.model.CameraGridMode.GOLDEN_RATIO -> if (isKhmer(lang)) "មាស" else "Golden"
        com.example.model.CameraGridMode.CROSSHAIR -> if (isKhmer(lang)) "កណ្តាល" else "Level"
    }
    fun cameraFlashLabel(mode: com.example.model.CameraFlashMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraFlashMode.OFF -> if (isKhmer(lang)) "បិទភ្លើង" else "Off"
        com.example.model.CameraFlashMode.AUTO -> if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto"
        com.example.model.CameraFlashMode.ON -> if (isKhmer(lang)) "បើកភ្លើង" else "On"
        com.example.model.CameraFlashMode.TORCH -> if (isKhmer(lang)) "ភ្លើងជាប់" else "Torch"
    }
    fun cameraExposureLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ EV" else "Exposure"
    fun cameraFilterStrengthLabel(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតតម្រង" else "Strength"
    fun cameraTimerCancelHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចដើម្បីបោះបង់" else "Tap to cancel"
    fun cameraMirrorSelfieLabel(lang: AppLanguage) = if (isKhmer(lang)) "ឆ្លុះកាមេរ៉ាមុខ" else "Mirror Selfie"
    fun cameraQuickReviewLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យមុនកែ" else "Review"
    fun cameraReviewRetake(lang: AppLanguage) = if (isKhmer(lang)) "ថតម្ដងទៀត" else "Retake"
    fun cameraReviewUsePhoto(lang: AppLanguage) = if (isKhmer(lang)) "កែរូបថតនេះ" else "Edit Photo"
    fun cameraGalleryShortcut(lang: AppLanguage) = if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
    fun cameraShotOnTitle(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On កាមេរ៉ា" else "Shot On Stamp"
    fun cameraShotOnBadge(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On" else "Shot On"
    fun cameraShotOnHint(lang: AppLanguage) = if (isKhmer(lang)) "វាយអក្សរ Shot On (ឧ. SHOT ON CAMMA)" else "Custom Shot On text (e.g. SHOT ON CAMMA)"
    fun cameraShotOnPositionTitle(lang: AppLanguage) = if (isKhmer(lang)) "ទីតាំង & ពណ៌ទឹកថ្នាំ" else "Position & Ink"
    fun cameraShotOnStateLabel(enabled: Boolean, lang: AppLanguage) =
        if (enabled) (if (isKhmer(lang)) "បើក" else "On") else (if (isKhmer(lang)) "បិទ" else "Off")
    fun cameraCaptureModeTitle(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់ថត" else "Capture"
    fun cameraCaptureModeLabel(mode: com.example.model.CameraCaptureMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraCaptureMode.MAX_QUALITY -> if (isKhmer(lang)) "ច្បាស់បំផុត" else "Max Quality"
        com.example.model.CameraCaptureMode.HDR_STUDIO -> "HDR+"
        com.example.model.CameraCaptureMode.NIGHT -> if (isKhmer(lang)) "ពេលយប់" else "Night"
        com.example.model.CameraCaptureMode.FAST_ZSL -> if (isKhmer(lang)) "រហ័ស ZSL" else "Fast ZSL"
    }
    fun cameraNightModePillLabel(lang: AppLanguage) = if (isKhmer(lang)) "ថតពេលយប់" else "Night"
    fun cameraNightModeSettingTitle(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់កាមេរ៉ាពេលយប់" else "Night Mode Camera"
    fun cameraBeautyTitle(lang: AppLanguage) = if (isKhmer(lang)) "សម្រស់ផ្ទៃមុខ" else "Beauty"
    fun cameraBeautyHudBadge(mode: com.example.model.CameraBeautyMode, intensity: Float, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraBeautyMode.OFF -> if (isKhmer(lang)) "សម្រស់" else "Beauty"
        com.example.model.CameraBeautyMode.SUBTLE -> if (isKhmer(lang)) "សម្រស់ ${(intensity * 100f).toInt()}%" else "Beauty ${(intensity * 100f).toInt()}%"
        com.example.model.CameraBeautyMode.PRO -> if (isKhmer(lang)) "Pro ${(intensity * 100f).toInt()}%" else "Pro ${(intensity * 100f).toInt()}%"
    }
    fun cameraBeautyModeLabel(mode: com.example.model.CameraBeautyMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraBeautyMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraBeautyMode.SUBTLE -> if (isKhmer(lang)) "ស្រាលស្អាត" else "Subtle"
        com.example.model.CameraBeautyMode.PRO -> "Pro"
    }
    fun cameraBeautyDefaultTitle(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតសម្រស់កាមេរ៉ា" else "Default Camera Beauty"
    fun cameraBeautyDefaultSub(lang: AppLanguage) = if (isKhmer(lang)) "ធ្វើឱ្យស្បែករលោង ភ្លឺថ្លា និងបន្ថយស្នាមស្វ័យប្រវត្តិ" else "Smooth skin, blemish soften, auto tone brighten & natural glow"
    fun cameraNightLowLightHoldHint(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺតិច · កាន់ទូរសព្ទឱ្យនឹង" else "Low Light · Hold Steady"
    fun cameraNightSteadyReady(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់យប់រួចរាល់ · នឹងល្អ" else "Night Ready · Steady"
    fun cameraNightCapturingHold(lang: AppLanguage) = if (isKhmer(lang)) "កាន់ឱ្យនឹង · កំពុងថតពេលយប់..." else "Hold Steady · Capturing Night..."
    fun cameraLowLightDetectedHint(lang: AppLanguage) = if (isKhmer(lang)) "រកឃើញពន្លឺតិច" else "Low Light"
    fun cameraEnhanceTitle(lang: AppLanguage) = if (isKhmer(lang)) "គុណភាពរូប" else "Quality"
    fun cameraEnhanceLabel(level: com.example.model.CameraEnhanceLevel, lang: AppLanguage): String = when (level) {
        com.example.model.CameraEnhanceLevel.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.CameraEnhanceLevel.NATURAL -> if (isKhmer(lang)) "ធម្មជាតិ" else "Natural"
        com.example.model.CameraEnhanceLevel.CRISP_PRO -> if (isKhmer(lang)) "ច្បាស់ Pro" else "Crisp Pro"
        com.example.model.CameraEnhanceLevel.NIGHT_CLEAN -> if (isKhmer(lang)) "ពន្លឺតិច" else "Night Clean"
    }
    fun cameraWhiteBalanceTitle(lang: AppLanguage) = if (isKhmer(lang)) "តុល្យភាពពណ៌ស" else "WB"
    fun cameraWhiteBalanceLabel(wb: com.example.model.CameraWhiteBalance, lang: AppLanguage): String = when (wb) {
        com.example.model.CameraWhiteBalance.AUTO -> if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto"
        com.example.model.CameraWhiteBalance.DAYLIGHT -> if (isKhmer(lang)) "ថ្ងៃ" else "Day"
        com.example.model.CameraWhiteBalance.CLOUDY -> if (isKhmer(lang)) "ពពក" else "Cloudy"
        com.example.model.CameraWhiteBalance.TUNGSTEN -> if (isKhmer(lang)) "អំពូលក្តៅ" else "Warm"
        com.example.model.CameraWhiteBalance.SHADE -> if (isKhmer(lang)) "ម្លប់" else "Shade"
    }
    fun cameraResolutionTitle(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតភាពច្បាស់" else "Sensor"
    fun cameraResolutionLabel(tier: com.example.model.CameraResolutionTier, lang: AppLanguage): String = when (tier) {
        com.example.model.CameraResolutionTier.STUDIO_2K -> "2K"
        com.example.model.CameraResolutionTier.ULTRA_4K -> if (isKhmer(lang)) "4K ច្បាស់ខ្ពស់" else "4K Ultra"
    }
    fun cameraAfAeLocked(lang: AppLanguage) = if (isKhmer(lang)) "ចាក់សោ AF/AE" else "AF/AE LOCK"
    fun cameraAfAeLockHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចជាប់ដើម្បីចាក់សោ" else "Hold to lock"
    fun cameraAeOnlyLocked(lang: AppLanguage) = if (isKhmer(lang)) "ចាក់សោ AE" else "AE LOCK"
    fun cameraFocusModeTitle(lang: AppLanguage) = if (isKhmer(lang)) "ផ្ដោត" else "Focus"
    fun cameraFocusModeLabel(mode: com.example.model.CameraFocusMode, lang: AppLanguage): String = when (mode) {
        com.example.model.CameraFocusMode.CONTINUOUS_AF -> if (isKhmer(lang)) "AF-C ស្វ័យប្រវត្តិ" else "AF-C Auto"
        com.example.model.CameraFocusMode.SINGLE_TAP_AF -> if (isKhmer(lang)) "AF-S ចំណុច" else "AF-S Spot"
    }
    fun cameraReCenterAf(lang: AppLanguage) = if (isKhmer(lang)) "ផ្ដោតកណ្ដាល" else "Center AF"
    fun cameraFocusingLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងផ្ដោត..." else "Focusing..."
    fun cameraFocusLockedLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចាប់ផ្ដោតច្បាស់" else "AF Locked"
    fun cameraFocusLowContrastRetry(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺទាប · សាកម្ដងទៀត" else "Low Contrast · Retry"
    fun cameraAeSpotOnlyLabel(lang: AppLanguage) = if (isKhmer(lang)) "វាស់ពន្លឺ AE" else "AE Spot"
    fun cameraExposureDecrease(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថយពន្លឺ EV" else "Decrease exposure"
    fun cameraExposureIncrease(lang: AppLanguage) = if (isKhmer(lang)) "បង្កើនពន្លឺ EV" else "Increase exposure"
    fun cameraEnhancingPhoto(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងបង្កើនភាពច្បាស់រូបភាព..." else "Enhancing photo quality..."
    fun cameraReviewSavePhoto(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក" else "Save"
    fun cameraReviewZoomHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចពីរដង ឬពង្រីកដើម្បីពិនិត្យ" else "Pinch or double-tap to inspect"
    fun cameraSavedDirectToast(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុករូបភាពក្នុង Pictures/Camma!" else "Saved high-res photo to Pictures/Camma!"

    // --- Save Modal ---
    fun saveToDeviceGallery(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកក្នុងវិចិត្រសាលទូរសព្ទ" else "Save to Device Gallery"
    fun galleryAlbumHeader(lang: AppLanguage) = if (isKhmer(lang)) "អាល់ប៊ុម Pictures/Camma" else "Pictures/Camma Album"
    fun galleryAlbumLocation(lang: AppLanguage) = if (isKhmer(lang)) "អាល់ប៊ុមវិចិត្រសាល៖ Pictures/Camma" else "Gallery Album: Pictures/Camma"
    fun visibleInGallery(lang: AppLanguage) = if (isKhmer(lang)) "បង្ហាញក្នុង Google Photos & វិចិត្រសាលទូរសព្ទ" else "Visible in Google Photos & Device Gallery"
    fun fileNameHeader(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះឯកសារ" else "FILE NAME"
    fun enterPhotoName(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ចូលឈ្មោះរូបថត" else "Enter photo name"
    fun formatHeader(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់" else "FORMAT"
    fun compactWeb(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំតូច / Web" else "Compact / Web"
    fun losslessPrint(lang: AppLanguage) = if (isKhmer(lang)) "ច្បាស់ល្អ / Print" else "Lossless / Print"
    fun qualityHeader(lang: AppLanguage) = if (isKhmer(lang)) "គុណភាព JPEG" else "JPEG QUALITY"
    fun resolutionHeader(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំរូបភាព" else "RESOLUTION"
    fun cancel(lang: AppLanguage) = if (isKhmer(lang)) "បោះបង់" else "Cancel"
    fun saveToGalleryBtn(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកក្នុងវិចិត្រសាល" else "Save to Gallery"

    // --- Save Success ---
    fun savedSuccessTitle(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុកក្នុងវិចិត្រសាល!" else "Saved to Device Gallery!"
    fun savedSuccessSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "បានបន្ថែមទៅអាល់ប៊ុម Pictures/Camma" else "Added to Pictures/Camma album"
    fun openInGallery(lang: AppLanguage) = if (isKhmer(lang)) "បើកមើលក្នុងកម្មវិធីវិចិត្រសាល" else "Open in Gallery App"
    fun done(lang: AppLanguage) = if (isKhmer(lang)) "រួចរាល់" else "Done"

    // --- Settings Screen ---
    fun languageSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាសា / LANGUAGE" else "LANGUAGE / ភាសា"
    fun appDisplayLanguage(lang: AppLanguage) = if (isKhmer(lang)) "ភាសាបង្ហាញកម្មវិធី" else "App Display Language"
    fun exportAndFormat(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុក & ទម្រង់" else "EXPORT & FORMAT"
    fun saveFormat(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់រក្សាទុក" else "Save Format"
    fun maxResolution(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំកែសម្រួលអតិបរមា" else "Max Processing Resolution"
    fun cameraAndWorkspace(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ា & កន្លែងធ្វើការ" else "CAMERA & WORKSPACE"
    fun defaultFrontCam(lang: AppLanguage) = if (isKhmer(lang)) "បើកកាមេរ៉ាមុខជាមុន" else "Default to Front Camera"
    fun defaultFrontCamSub(lang: AppLanguage) = if (isKhmer(lang)) "បើកកាមេរ៉ាក្នុងទម្រង់សែលហ្វី" else "Open camera in selfie mode"
    fun mirrorFrontCam(lang: AppLanguage) = if (isKhmer(lang)) "ឆ្លុះរូបកាមេរ៉ាមុខ" else "Mirror Front Camera"
    fun mirrorFrontCamSub(lang: AppLanguage) = if (isKhmer(lang)) "រក្សារូបភាពសែលហ្វីដូចកញ្ចក់" else "Save selfies as mirrored preview"
    fun cameraShotOnSetting(lang: AppLanguage) = if (isKhmer(lang)) "ត្រា Shot On ពេលថតរូប" else "Camera Shot-On Stamp"
    fun cameraShotOnSettingSub(stamp: com.example.model.StudioStampState, lang: AppLanguage): String =
        if (stamp.hasVisibleEffect) {
            if (isKhmer(lang)) "កំពុងបើក៖ ${stamp.resolvedStampLabel()}"
            else "Active: ${stamp.resolvedStampLabel()}"
        } else {
            if (isKhmer(lang)) "បោះត្រា Shot On ឈ្មោះឧបករណ៍ និងកាលបរិច្ឆេទពេលថត"
            else "Add Shot On device name & date stamp during capture"
        }
    fun gridLines(lang: AppLanguage) = if (isKhmer(lang)) "បន្ទាត់ក្រឡាច្បាប់ 1/3" else "Composition Grid Lines"
    fun gridLinesSub(lang: AppLanguage) = if (isKhmer(lang)) "បន្ទាត់ណែនាំលើផ្ទាំងរូបភាព" else "Rule-of-thirds guide on photo canvas"
    fun hapticFeedback(lang: AppLanguage) = if (isKhmer(lang)) "រំញ័រពេលអូសរបារ" else "Slider Haptic Feedback"
    fun hapticFeedbackSub(lang: AppLanguage) = if (isKhmer(lang)) "រំញ័រស្រាលៗពេលកែសម្រួល" else "Vibration ticks when adjusting sliders"
    fun defaultCropGridSetting(lang: AppLanguage) = if (isKhmer(lang)) "ក្រឡាកាត់តម្រឹមលំនាំដើម" else "Default Crop Guide"
    fun defaultCropGridSettingSub(lang: AppLanguage) = if (isKhmer(lang)) "រចនាបថបន្ទាត់ពេលកាត់តម្រឹមរូបភាព" else "Guide overlay used inside Crop Studio"
    fun autoSaveDraftsLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែដោយស្វ័យប្រវត្តិ" else "Preserve Active Session"
    fun autoSaveDraftsSub(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកស្ថានភាពកែសម្រួលពេលប្ដូរអេក្រង់" else "Keep workspace edits intact across navigation"
    fun editorToolbarSection(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់ផ្ទាំងឧបករណ៍កែសម្រួល" else "EDITOR TAB ORDER"
    fun reorderTabsTitle(lang: AppLanguage) = if (isKhmer(lang)) "រៀបចំលំដាប់ផ្ទាំងឧបករណ៍" else "Reorder Editor Tabs"
    fun reorderTabsSub(lang: AppLanguage) = if (isKhmer(lang)) "ផ្លាស់ប្តូរទីតាំងផ្ទាំងនៅរបារខាងក្រោមតាមចំណូលចិត្ត" else "Arrange bottom editor tabs to match your workflow"
    fun resetOrderLabel(lang: AppLanguage) = if (isKhmer(lang)) "លំនាំដើម" else "Reset Order"
    fun resetSettingsLabel(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារការកំណត់ដើម" else "Reset All Preferences"
    fun resetSettingsSub(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ភាសា គុណភាព រចនាបថក្រឡា និងលំដាប់ផ្ទាំងឡើងវិញ" else "Restore language, export quality, crop guides & tab order"
    fun resetConfirmTitle(lang: AppLanguage) = if (isKhmer(lang)) "ស្ដារការកំណត់ទាំងអស់?" else "Reset All Preferences?"
    fun resetConfirmBody(lang: AppLanguage) = if (isKhmer(lang)) "សកម្មភាពនេះនឹងកំណត់ភាសា គុណភាពរក្សាទុក ក្រឡាកាត់ និងលំដាប់ផ្ទាំងឧបករណ៍ត្រឡប់ទៅលំនាំដើមវិញ។" else "This will restore display language, export format & quality, crop grid style, and editor tab order back to their defaults."
    fun settingsCategoryAll(lang: AppLanguage) = if (isKhmer(lang)) "ទាំងអស់" else "All"
    fun settingsCategoryCamera(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ា" else "Camera"
    fun settingsCategoryExport(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុក" else "Export"
    fun settingsCategoryStudio(lang: AppLanguage) = if (isKhmer(lang)) "ស្ទូឌីយោ" else "Studio"
    fun settingsCategorySystem(lang: AppLanguage) = if (isKhmer(lang)) "ប្រព័ន្ធ" else "System"
    fun cameraCaptureSection(lang: AppLanguage) = if (isKhmer(lang)) "កាមេរ៉ា & គុណភាពថតរូប" else "CAMERA CAPTURE & QUALITY"
    fun cameraCapturePriorityTitle(lang: AppLanguage) = if (isKhmer(lang)) "អាទិភាពការថតរូប" else "Capture Priority"
    fun cameraCapturePrioritySub(lang: AppLanguage) = if (isKhmer(lang)) "ជ្រើសរើសភាពច្បាស់ HDR+ ឬល្បឿនថតរហ័ស ZSL" else "Choose Max Quality, HDR+ range, or fast ZSL shutter"
    fun cameraPolishSettingTitle(lang: AppLanguage) = if (isKhmer(lang)) "ការកែលម្អគុណភាពរូប" else "Photo Quality Polish"
    fun cameraPolishSettingSub(lang: AppLanguage) = if (isKhmer(lang)) "បំភ្លឺស្រមោល កាត់បន្ថយគ្រាប់រំខាន និងបង្កើនភាពច្បាស់" else "Dynamic tone lift, shadow denoise & crisp detail"
    fun cameraSensorResTitle(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតភាពច្បាស់សេនស័រ" else "Capture Sensor Tier"
    fun cameraSensorResSub(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកកម្រិត 2K រហ័ស ឬ 4K Ultra ច្បាស់ល្អិត" else "Preserve 2K fast pipeline or full 4K Ultra detail"
    fun cameraWhiteBalanceSettingTitle(lang: AppLanguage) = if (isKhmer(lang)) "តុល្យភាពពណ៌សលំនាំដើម" else "Default White Balance"
    fun cameraWhiteBalanceSettingSub(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ពណ៌សមស្របតាមពន្លឺបរិយាកាស" else "Match ISP color temperature to your lighting"
    fun cameraQuickReviewSettingTitle(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរូបមុនពេលកែ" else "Quick Review After Snap"
    fun cameraQuickReviewSettingSub(lang: AppLanguage) = if (isKhmer(lang)) "ពង្រីកមើល រក្សាទុកផ្ទាល់ ឬថតម្ដងទៀតភ្លាមៗ" else "Inspect sharpness, save directly, or retake before editing"
    fun studioProfileTitle(lang: AppLanguage) = if (isKhmer(lang)) "ព័ត៌មានស្ទូឌីយោសកម្ម" else "Active Studio Profile"
    fun onDevicePrivacyBadge(lang: AppLanguage) = if (isKhmer(lang)) "លើទូរសព្ទ ១០០%" else "100% On-Device"
    fun customTabOrderBadge(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់ផ្ទាល់ខ្លួន" else "Custom Tabs"
    fun defaultTabOrderBadge(lang: AppLanguage) = if (isKhmer(lang)) "លំដាប់លំនាំដើម" else "Default Tabs"
    fun qualityTierLabel(quality: Int, lang: AppLanguage): String = when {
        quality >= 95 -> if (isKhmer(lang)) "គុណភាពខ្ពស់បំផុត" else "Archival Max"
        quality >= 85 -> if (isKhmer(lang)) "គុណភាពខ្ពស់" else "High Quality"
        else -> if (isKhmer(lang)) "សន្សំទំហំ" else "Balanced"
    }
    fun resSubFast(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែករហ័ស" else "Fast Share"
    fun resSubBalanced(lang: AppLanguage) = if (isKhmer(lang)) "ច្បាស់ល្អ" else "Balanced HD"
    fun resSubUltra(lang: AppLanguage) = if (isKhmer(lang)) "បោះពុម្ព 4K" else "Print 4K"
    fun tapToExpandOrder(lang: AppLanguage, expanded: Boolean) =
        if (expanded) (if (isKhmer(lang)) "បង្រួម" else "Collapse")
        else (if (isKhmer(lang)) "កែលំដាប់" else "Customize")
    fun statusTabOrderReset(lang: AppLanguage) = if (isKhmer(lang)) "បានកំណត់លំដាប់ផ្ទាំងឧបករណ៍ឡើងវិញ" else "Editor tab order reset"
    fun statusSettingsReset(lang: AppLanguage) = if (isKhmer(lang)) "បានស្ដារការកំណត់ទាំងអស់ទៅលំនាំដើម" else "Preferences restored to defaults"
    fun resetAllEditsLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតការកែទាំងអស់" else "Reset All Edits"
    fun statusAllEditsReset(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតការកែទាំងអស់ហើយ" else "All photo edits reset"
    fun stampsSectionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ត្រារូបភាព" else "Photo Stamp"
    fun stampsSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមត្រា Shot On ម៉ូដែល និងកាលបរិច្ឆេទ" else "Clean Shot On tags, dates & studio stamps"
    fun stampActiveBadge(lang: AppLanguage) = if (isKhmer(lang)) "មានត្រា" else "Stamp"
    fun stampTextHint(lang: AppLanguage) = if (isKhmer(lang)) "អក្សរលើត្រា (ឧ. SHOT ON CAMMA)..." else "Stamp text (e.g. SHOT ON CAMMA)..."
    fun stampDateLabel(lang: AppLanguage) = if (isKhmer(lang)) "+ កាលបរិច្ឆេទ" else "+ Date"
    fun stampDeviceChip(lang: AppLanguage) = if (isKhmer(lang)) "ទូរសព្ទ" else "Device"
    fun stampFineTuneLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ & ភាពថ្លា" else "Size & Opacity"
    fun stampOpacityLabel(lang: AppLanguage) = if (isKhmer(lang)) "ភាពថ្លា" else "Opacity"
    fun stampSizeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Size"
    fun stampTiltLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទ្រេត" else "Tilt"
    fun stampPositionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទីតាំង" else "Placement"
    fun stampInkLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ទឹក" else "Ink"
    fun stampStyleLabel(style: com.example.model.StudioStampStyle, lang: AppLanguage): String = when (style) {
        com.example.model.StudioStampStyle.NONE -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.StudioStampStyle.CIRCULAR_SEAL -> if (isKhmer(lang)) "ត្រាមូល" else "Studio Seal"
        com.example.model.StudioStampStyle.EXIF_BADGE -> if (isKhmer(lang)) "ផ្លាកកាមេរ៉ា" else "Camera Tag"
        com.example.model.StudioStampStyle.FILM_BORDER_MARK -> if (isKhmer(lang)) "កូដ 35mm" else "35mm Code"
        com.example.model.StudioStampStyle.EDITION_BLOCK -> if (isKhmer(lang)) "ប្រអប់ Edition" else "Edition Box"
        com.example.model.StudioStampStyle.VERIFIED_TICK -> if (isKhmer(lang)) "ត្រាបញ្ជាក់" else "Verified"
    }
    fun stampPresetsTitle(lang: AppLanguage) = if (isKhmer(lang)) "ម៉ូដរហ័ស" else "Quick Looks"
    fun stampPresetLabel(preset: com.example.model.StampPreset, lang: AppLanguage): String = when (preset) {
        com.example.model.StampPreset.GALLERY_EDITION -> if (isKhmer(lang)) "វិចិត្រសាល" else "Gallery"
        com.example.model.StampPreset.ANALOG_35MM -> if (isKhmer(lang)) "ហ្វីល 35mm" else "35mm Film"
        com.example.model.StampPreset.STUDIO_SEAL -> if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Proof Seal"
        com.example.model.StampPreset.CAMERA_TAG -> if (isKhmer(lang)) "កាមេរ៉ា EXIF" else "Camera Tag"
    }
    fun frameMarginCaptionLabel(lang: AppLanguage) = if (isKhmer(lang)) "ក្នុងស៊ុម" else "In Frame"
    fun addFrameStampHint(lang: AppLanguage) = if (isKhmer(lang)) "បន្ថែមត្រា →" else "Add Stamp →"
    fun statusStampReset(lang: AppLanguage) = if (isKhmer(lang)) "បានលុបត្រាស្ទូឌីយោ" else "Studio stamp removed"
    fun statusStampPresetApplied(preset: com.example.model.StampPreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្តម៉ូដត្រា៖ ${stampPresetLabel(preset, lang)}" else "${stampPresetLabel(preset, lang)} stamp applied"
    fun storageAndMemory(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំផ្ទុក & ឃ្លាំងសម្ងាត់" else "STORAGE & MEMORY"
    fun tempCache(lang: AppLanguage) = if (isKhmer(lang)) "ឃ្លាំងសម្ងាត់រូបភាពបណ្តោះអាសន្ន" else "Temporary Image Cache"
    fun cacheSizePrefix(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំឃ្លាំងសម្ងាត់៖" else "Cache Size:"
    fun clear(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត" else "Clear"
    fun aboutAndPrivacy(lang: AppLanguage) = if (isKhmer(lang)) "អំពីកម្មវិធី អាជ្ញាប័ណ្ណ & ភាពឯកជន" else "ABOUT, LICENSING & PRIVACY"
    fun whatsNew(lang: AppLanguage) = if (isKhmer(lang)) "អ្វីដែលថ្មី" else "What's New"
    fun latestRelease(lang: AppLanguage) = if (isKhmer(lang)) "កំណែចុងក្រោយបំផុត" else "Latest Release"
    fun gotItLetsEdit(lang: AppLanguage) = if (isKhmer(lang)) "យល់ព្រម តោះកែរូបថត!" else "Got It, Let's Edit!"
    fun previousUpdates(lang: AppLanguage) = if (isKhmer(lang)) "កំណែមុនៗ" else "Previous Updates"
    fun checkForUpdates(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មី" else "Check for Updates"
    fun checkingForUpdates(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងពិនិត្យរកកំណែថ្មី..." else "Checking for updates..."
    fun upToDateTitle(lang: AppLanguage) = if (isKhmer(lang)) "អ្នកកំពុងប្រើកំណែចុងក្រោយបំផុត" else "You're Up to Date"
    fun updateAvailableTitle(lang: AppLanguage) = if (isKhmer(lang)) "មានកំណែថ្មីរួចរាល់!" else "New Update Available!"
    fun updateCheckFailedTitle(lang: AppLanguage) = if (isKhmer(lang)) "ការពិនិត្យរកកំណែថ្មីបរាជ័យ" else "Update Check Failed"
    fun installedVersionLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំណែបច្ចុប្បន្ន" else "Installed Version"
    fun latestVersionLabel(lang: AppLanguage) = if (isKhmer(lang)) "កំណែថ្មី" else "Latest Version"
    fun lastCheckedLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យចុងក្រោយ" else "Last checked"
    fun neverChecked(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់បានពិនិត្យ" else "Not checked yet"
    fun checkAgain(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យម្តងទៀត" else "Check Again"
    fun downloadUpdate(lang: AppLanguage) = if (isKhmer(lang)) "បើកទំព័រកំណែថ្មី" else "Open Release Page"
    fun playCompliantUpdateHint(lang: AppLanguage) = if (isKhmer(lang)) {
        "ដើម្បីសុវត្ថិភាព និងអនុលោមតាម Google Play ការអាប់ដេតនឹងបើកទំព័រ HTTPS ផ្លូវការក្នុងកម្មវិធីរុករក — មិនដំឡើង APK ក្នុងកម្មវិធីឡើយ។"
    } else {
        "For Google Play compliance and security, updates open the verified HTTPS release page in your browser—zero in-app APK sideloading."
    }
    fun linkCopiedToast(lang: AppLanguage) = if (isKhmer(lang)) "បានចម្លងតំណកំណែថ្មីហើយ" else "Release link copied"
    fun copyUpdateLinkLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចម្លងតំណ" else "Copy Link"
    fun autoCheckUpdates(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យកំណែថ្មីស្វ័យប្រវត្តិ" else "Auto-Check on Launch"
    fun autoCheckUpdatesSub(lang: AppLanguage) = if (isKhmer(lang)) "ពិនិត្យរកកំណែថ្មីពី GitHub ដោយស្វ័យប្រវត្តិពេលបើកកម្មវិធី" else "Check GitHub releases automatically when app starts"
    fun updateSourceLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្រភពអាប់ដេតផ្លូវការ" else "Update Source"
    fun customLinkDisabledNote(lang: AppLanguage) = if (isKhmer(lang)) "ប្រភពអាប់ដេត GitHub ផ្លូវការត្រូវបានចាក់សោ — តំណផ្ទាល់ខ្លួនត្រូវបានបិទ។" else "Official GitHub release channel active."
    fun externalLinksDisabledInBeta1Note(lang: AppLanguage) = if (isKhmer(lang)) "តំណខាងក្រៅត្រូវបានបិទក្នុង Beta 1។" else "External links disabled in Beta 1."
    fun updatedFromLabel(fromVer: String, toVer: String, lang: AppLanguage) =
        if (isKhmer(lang)) "បានអាប់ដេតពី v$fromVer ទៅ v$toVer" else "Updated from v$fromVer → v$toVer"
    fun privacyNote(lang: AppLanguage) = if (isKhmer(lang)) "ដំណើរការលើទូរសព្ទ ១០០%។ គ្មានរូបភាព ទិន្នន័យផ្ទៃមុខ ឬជីវមាត្រណាមួយត្រូវបានរក្សាទុកជាអចិន្ត្រៃយ៍ ឬបញ្ជូនទៅម៉ាស៊ីនមេខាងក្រៅឡើយ។" else "100% On-Device Processing. No images, persistent facial templates, or biometric identifiers are stored or uploaded to external servers."

    // --- Redesigned About, Open-Source Licensing & Legal Compliance (Beta 5) ---
    fun proprietaryRightsBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "រក្សាសិទ្ធិគ្រប់យ៉ាង" else "All Rights Reserved"

    fun proprietaryAppSub(lang: AppLanguage) = if (isKhmer(lang)) {
        "កម្មវិធីមានកម្មសិទ្ធិ © 2026 Camma • បណ្ណាល័យស្តង់ដារគ្មានកម្រៃអាជ្ញាប័ណ្ណ"
    } else {
        "Proprietary Software © 2026 Camma · Zero Fee-Bearing SDKs"
    }

    fun openSourceLicensesTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "អាជ្ញាប័ណ្ណកូដបើកចំហ & ច្បាប់"
    } else {
        "Open-Source Licenses & Legal Notices"
    }

    fun openSourceLicensesSummary(runtimeCount: Int, legalCount: Int, lang: AppLanguage) = if (isKhmer(lang)) {
        "បណ្ណាល័យ & ពុម្ពអក្សរ $runtimeCount • សេចក្តីជូនដំណឹងច្បាប់ $legalCount"
    } else {
        "$runtimeCount Libraries & Font · $legalCount Legal Disclosures"
    }

    fun privacyBiometricsTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ភាពឯកជនលើឧបករណ៍ & ច្បាប់ជីវមាត្រ"
    } else {
        "On-Device Privacy & Biometric Guard"
    }

    fun licensesSheetTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "អាជ្ញាប័ណ្ណ & ច្បាប់អនុលោមភាព"
    } else {
        "Open-Source & Legal Notices"
    }

    fun licensesSheetSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ការទទួលស្គាល់ប្រភពបើកចំហ កម្មសិទ្ធិបញ្ញា & ច្បាប់ពាក់ព័ន្ធ"
    } else {
        "Third-party attributions, copyright & legal compliance"
    }

    fun licensesTabOss(lang: AppLanguage) =
        if (isKhmer(lang)) "កូដបើកចំហ" else "Open-Source"

    fun licensesTabLegal(lang: AppLanguage) =
        if (isKhmer(lang)) "ច្បាប់ & ភាពឯកជន" else "Legal & Laws"

    fun searchLicensesPlaceholder(lang: AppLanguage) = if (isKhmer(lang)) {
        "ស្វែងរកបណ្ណាល័យ អ្នកនិពន្ធ ឬ SPDX..."
    } else {
        "Search library, author, or SPDX..."
    }

    fun licenseFilterLabel(option: com.example.model.LicenseFilterOption, lang: AppLanguage): String = when (option) {
        com.example.model.LicenseFilterOption.ALL -> if (isKhmer(lang)) "ទាំងអស់" else "All"
        com.example.model.LicenseFilterOption.APACHE_2 -> "Apache 2.0"
        com.example.model.LicenseFilterOption.MIT -> "MIT"
        com.example.model.LicenseFilterOption.FONT_OFL -> if (isKhmer(lang)) "ពុម្ពអក្សរ OFL" else "Font / OFL"
        com.example.model.LicenseFilterOption.TESTING -> if (isKhmer(lang)) "សាកល្បង" else "Testing"
    }

    fun licenseScopeLabel(scope: com.example.model.OpenSourceDependencyScope, lang: AppLanguage): String = when (scope) {
        com.example.model.OpenSourceDependencyScope.RUNTIME -> if (isKhmer(lang)) "ដំណើរការក្នុងកម្មវិធី" else "App Runtime"
        com.example.model.OpenSourceDependencyScope.FONT_ASSET -> if (isKhmer(lang)) "ពុម្ពអក្សរក្នុងកម្មវិធី" else "Bundled Font"
        com.example.model.OpenSourceDependencyScope.TESTING -> if (isKhmer(lang)) "សាកល្បងតែប៉ុណ្ណោះ" else "Test Harness Only"
    }

    fun noLicensesMatch(lang: AppLanguage) = if (isKhmer(lang)) {
        "រកមិនឃើញអាជ្ញាប័ណ្ណដែលត្រូវគ្នាទេ។"
    } else {
        "No matching open-source notices found."
    }

    fun viewFullLicense(lang: AppLanguage) =
        if (isKhmer(lang)) "មើលអត្ថបទអាជ្ញាប័ណ្ណពេញ" else "View License Text"

    fun hideFullLicense(lang: AppLanguage) =
        if (isKhmer(lang)) "លាក់អត្ថបទអាជ្ញាប័ណ្ណ" else "Hide License Text"

    fun copyLicenseNotice(lang: AppLanguage) =
        if (isKhmer(lang)) "ចម្លង" else "Copy Notice"

    fun copiedLicenseNotice(lang: AppLanguage) =
        if (isKhmer(lang)) "បានចម្លង!" else "Copied!"

    fun legalComplianceIntro(lang: AppLanguage) = if (isKhmer(lang)) {
        "សេចក្តីសង្ខេបផ្លូវច្បាប់សម្រាប់អ្នកប្រើប្រាស់អំពីកម្មសិទ្ធិបញ្ញា ភាពឯកជនលើទូរសព្ទ ការថតរូប និងទំនួលខុសត្រូវលើរូបភាពនាំចេញ។"
    } else {
        "Key legal disclosures covering software ownership, biometric privacy laws, photography consent, trademarks, and beta warranty terms."
    }

    fun legalNoticeTitle(category: com.example.model.LegalNoticeCategory, lang: AppLanguage): String = when (category) {
        com.example.model.LegalNoticeCategory.PROPRIETARY_APP ->
            if (isKhmer(lang)) "អាជ្ញាប័ណ្ណកម្មវិធី & កម្មសិទ្ធិបញ្ញា" else "Camma Proprietary License & Copyright"
        com.example.model.LegalNoticeCategory.PRIVACY_BIOMETRICS ->
            if (isKhmer(lang)) "ច្បាប់ភាពឯកជន & ទិន្នន័យជីវមាត្រ" else "On-Device Privacy & Biometric Data Law"
        com.example.model.LegalNoticeCategory.CAMERA_EXPORT_CONSENT ->
            if (isKhmer(lang)) "ការយល់ព្រមថតរូប & ការទទួលខុសត្រូវនាំចេញ" else "Camera Consent & Export Responsibility"
        com.example.model.LegalNoticeCategory.TRADEMARK_WARRANTY ->
            if (isKhmer(lang)) "ម៉ាកយីហោ & ការកំណត់ការធានាកម្មវិធី" else "Trademark Disclaimer & Beta Warranty"
    }

    fun legalNoticeBadge(category: com.example.model.LegalNoticeCategory, lang: AppLanguage): String = when (category) {
        com.example.model.LegalNoticeCategory.PROPRIETARY_APP ->
            if (isKhmer(lang)) "© 2026 រក្សាសិទ្ធិ" else "All Rights Reserved"
        com.example.model.LegalNoticeCategory.PRIVACY_BIOMETRICS ->
            if (isKhmer(lang)) "គ្មានការផ្ទុកទិន្នន័យមុខ" else "Zero Biometric Retention"
        com.example.model.LegalNoticeCategory.CAMERA_EXPORT_CONSENT ->
            if (isKhmer(lang)) "ច្បាប់ថត & រក្សាសិទ្ធិ" else "User Compliance"
        com.example.model.LegalNoticeCategory.TRADEMARK_WARRANTY ->
            if (isKhmer(lang)) "ផ្តល់ជូនតាមស្ថានភាពជាក់ស្តែង" else "AS-IS Beta Terms"
    }

    fun legalNoticeBody(category: com.example.model.LegalNoticeCategory, lang: AppLanguage): String = when (category) {
        com.example.model.LegalNoticeCategory.PROPRIETARY_APP -> if (isKhmer(lang)) {
            "កម្មវិធី Camma Photo Studio ការរចនា Darkroom UI កូដដំណើរការរូបភាព 3D LUTs និងធនធានដើមជាកម្មសិទ្ធិ © 2026 Camma (All Rights Reserved)។ អ្នកអាចប្រើកម្មវិធីដោយឥតគិតថ្លៃសម្រាប់ការថត និងកែរូបថតផ្ទាល់ខ្លួន ឬការងារច្នៃប្រឌិត ប៉ុន្តែហាមឃាត់ការចែកចាយឡើងវិញ ប្តូរឈ្មោះម៉ាក ឬឌីកូដកូដកម្មវិធីដោយគ្មានការអនុញ្ញាត។"
        } else {
            "Camma Photo Studio, its Darkroom UI, custom DSP shaders/kernels, built-in 3D LUTs, and original studio assets are © 2026 Camma Photo Studio, All Rights Reserved. You are granted a free personal and creative license to capture and edit photos; unauthorized redistribution, rebranding, or reverse-engineering is prohibited."
        }
        com.example.model.LegalNoticeCategory.PRIVACY_BIOMETRICS -> if (isKhmer(lang)) {
            "មុខងារធ្វើឱ្យស្បែករលោង ធ្មេញស ភ្នែកភ្លឺ និងការវិភាគឈុតឆាក ដំណើរការលើភិចសែលក្នុង RAM ទូរសព្ទ ១០០% ជាបណ្តោះអាសន្ន។ Camma មិនបង្កើតលេខសម្គាល់ផ្ទៃមុខ មិនប្រមូលទិន្នន័យជីវមាត្រ មិនតាមដានអ្នកប្រើ និងមិនបញ្ជូនរូបភាពទៅ Cloud ឡើយ (អនុលោមតាមគោលការណ៍ GDPR / CCPA / BIPA)។"
        } else {
            "Portrait skin smoothing, teeth whitening, eye pop, and scene analysis compute strictly on transient pixel buffers inside volatile device RAM. Camma never extracts facial-recognition templates, stores biometric identifiers, runs ad trackers, or uploads photos to servers—aligned with GDPR, CCPA, and biometric privacy laws."
        }
        com.example.model.LegalNoticeCategory.CAMERA_EXPORT_CONSENT -> if (isKhmer(lang)) {
            "មុនពេលថតរូបបុគ្គល ទីកន្លែងឯកជន ឬកន្លែងហាមឃាត់ សូមគោរពច្បាប់ភាពឯកជន និងសុំការអនុញ្ញាតជាមុនតាមច្បាប់តំបន់របស់អ្នក។ អ្នកប្រើប្រាស់ទទួលខុសត្រូវទាំងស្រុងចំពោះសិទ្ធិអ្នកនិពន្ធ សិទ្ធិរូបភាពបុគ្គល និងអក្សរ Watermark ឬ Shot-On Stamp ដែលបានបន្ថែមពេលនាំចេញរូបភាព។"
        } else {
            "Always obtain consent where required by local privacy, workplace, or public-photography laws before photographing people or private property. You are solely responsible for copyright ownership, portrait/likeness clearances, and any custom watermark or Shot-On stamp text applied to exported media."
        }
        com.example.model.LegalNoticeCategory.TRADEMARK_WARRANTY -> if (isKhmer(lang)) {
            "តម្រងពណ៌ហ្វីល និងស៊ុមរូបភាពទាំងអស់គឺជាការច្នៃប្រឌិតសិល្បៈឯករាជ្យ មិនមានការជាប់ពាក់ព័ន្ធ ឬទទួលស្គាល់ពីក្រុមហ៊ុនផលិតកាមេរ៉ា ឬហ្វីលភាគីទី៣ ណាមួយឡើយ។ កំណែសាកល្បង Beta ត្រូវបានផ្តល់ជូន «តាមស្ថានភាពជាក់ស្តែង (AS IS)» ដោយគ្មានការធានាក្នុងដែនកំណត់អតិបរមានៃច្បាប់ជាធរមាន។"
        } else {
            "All film looks, 3D LUTs, and studio frames are original artistic simulations unaffiliated with and unendorsed by any third-party camera or film manufacturer. Pre-release Beta builds are provided \"AS IS\" without express or implied warranties to the maximum extent permitted by applicable law."
        }
    }

    fun legalNoticeLawNote(category: com.example.model.LegalNoticeCategory, lang: AppLanguage): String = when (category) {
        com.example.model.LegalNoticeCategory.PROPRIETARY_APP ->
            if (isKhmer(lang)) "សិទ្ធិកម្មសិទ្ធិ៖ កម្មវិធី Camma គ្រប់គ្រងដោយរក្សាសិទ្ធិ • កូដភាគីទី៣ គោរពតាមអាជ្ញាប័ណ្ណកូដបើកចំហ។" else "App code: Proprietary All Rights Reserved · Open-source notices remain governed by their respective licenses."
        com.example.model.LegalNoticeCategory.PRIVACY_BIOMETRICS ->
            if (isKhmer(lang)) "កាតព្វកិច្ច៖ គ្មានការបញ្ជូនទិន្នន័យខាងក្រៅ • កំណត់ត្រាគម្រោងរក្សាទុកតែក្នុង Room SQLite លើទូរសព្ទ។" else "Zero network telemetry · Project drafts stay strictly inside local Android Room storage."
        com.example.model.LegalNoticeCategory.CAMERA_EXPORT_CONSENT ->
            if (isKhmer(lang)) "កាតព្វកិច្ច៖ គោរពច្បាប់ភាពឯកជនក្នុងតំបន់ & កុំប្រើម៉ាកយីហោអ្នកដទៃដោយគ្មានសិទ្ធិ។" else "Respect local recording/likeness laws and avoid unauthorized third-party brand marks in stamps."
        com.example.model.LegalNoticeCategory.TRADEMARK_WARRANTY ->
            if (isKhmer(lang)) "ការណែនាំ៖ សូមរក្សាទុករូបថតដើមជានិច្ចមុនពេលកែសម្រួលលើកំណែ Beta។" else "Tip: Keep backups of irreplaceable original photos while testing pre-release Beta features."
    }

    // --- Status Messages ---
    fun statusPhotoReady(lang: AppLanguage) = if (isKhmer(lang)) "រូបភាពរួចរាល់សម្រាប់កែសម្រួល" else "Photo ready to edit"
    fun statusSaving(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងរក្សាទុកទៅ Pictures/Camma..." else "Saving to Pictures/Camma..."
    fun statusSaved(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុករូបភាពទៅ Pictures/Camma!" else "Photo saved to Pictures/Camma!"
    fun statusAutoSmoothApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានធ្វើឱ្យស្បែករលោងស្វ័យប្រវត្តិ" else "Auto Skin Smoothing applied"
    fun statusTransformApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានអនុវត្តការកាត់តម្រឹម" else "Transform applied"
    fun statusCropApplied(lang: AppLanguage) = if (isKhmer(lang)) "បានកាត់តម្រឹមរូបភាពរួចរាល់" else "Crop applied"
    fun statusCacheCleared(lang: AppLanguage) = if (isKhmer(lang)) "បានសម្អាតឃ្លាំងសម្ងាត់រួចរាល់" else "App cache cleared"
    fun statusCacheClearFailed(lang: AppLanguage) = if (isKhmer(lang)) "មិនអាចសម្អាតឃ្លាំងសម្ងាត់បានទេ" else "Failed to clear cache"
    fun statusNoPhotoToSave(lang: AppLanguage) = if (isKhmer(lang)) "មិនមានរូបភាពសម្រាប់រក្សាទុកទេ" else "No photo loaded to save"
    fun statusPreparingShare(lang: AppLanguage) = if (isKhmer(lang)) "កំពុងរៀបចំរូបភាពសម្រាប់ចែករំលែក..." else "Preparing image..."
    fun statusSaveFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ការរក្សាទុកបរាជ័យ៖ ${reason.orEmpty()}" else "Save failed: ${reason.orEmpty()}"
    fun statusOutOfMemoryOrFailed(lang: AppLanguage) = if (isKhmer(lang)) "អង្គចងចាំមិនគ្រប់គ្រាន់ ឬការនាំចេញបរាជ័យ។ សូមព្យាយាមម្តងទៀត។" else "Not enough memory or export failed. Please try again."
    fun statusShareFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ការចែករំលែកបរាជ័យ៖ ${reason.orEmpty()}" else "Share failed: ${reason.orEmpty()}"
    fun statusLoadFailed(lang: AppLanguage) = if (isKhmer(lang)) "មិនអាចផ្ទុករូបភាពបានទេ" else "Could not load image"
    fun statusRetouchApplied(tool: com.example.model.RetouchType, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានអនុវត្ត ${retouchTitle(tool, lang)}" else "${tool.title} applied"
    fun statusRetouchRestored(lang: AppLanguage) =
        if (isKhmer(lang)) "បានស្ដារផ្ទៃរូបភាពដើម" else "Restored original pixels"
    fun cameraPermToast(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិប្រើកាមេរ៉ា ដើម្បីថតរូប" else "Camera permission is required to capture photos"
    fun cameraCaptureFailed(lang: AppLanguage, reason: String?) = if (isKhmer(lang)) "ថតរូបបរាជ័យ៖ ${reason.orEmpty()}" else "Capture failed: ${reason.orEmpty()}"
    fun storagePermDeniedToast(lang: AppLanguage) = if (isKhmer(lang)) "ត្រូវការសិទ្ធិរក្សាទុកឯកសារ ដើម្បីរក្សាទុកក្នុងវិចិត្រសាល" else "Storage permission is required to save to gallery"
    fun statusMagicEnhanceApplied(lang: AppLanguage) = if (isKhmer(lang)) "Magic Enhance៖ បានលៃតម្រូវពន្លឺ កម្រិតពណ៌ និងភាពច្បាស់" else "Magic Enhance applied (brightness, contrast & saturation)"
    fun statusMagicEnhanceRemoved(lang: AppLanguage) = if (isKhmer(lang)) "បានដក Magic Enhance" else "Magic Enhance removed"
    fun statusFrameApplied(frame: com.example.model.FrameStyle, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានជ្រើសរើសស៊ុម៖ ${frameLabel(frame, lang)}" else "Frame: ${frameLabel(frame, lang)}"

    // --- Filter Categories ---
    fun filterCategory(cat: com.example.model.FilterCategory, lang: AppLanguage): String = when (cat) {
        com.example.model.FilterCategory.ALL -> if (isKhmer(lang)) "ទាំងអស់" else "All"
        com.example.model.FilterCategory.PORTRAIT -> if (isKhmer(lang)) "រូបមនុស្ស" else "Portrait"
        com.example.model.FilterCategory.CINEMATIC -> if (isKhmer(lang)) "ភាពយន្ត" else "Cinematic"
        com.example.model.FilterCategory.VINTAGE -> if (isKhmer(lang)) "បុរាណ" else "Vintage"
        com.example.model.FilterCategory.BLACK_WHITE -> if (isKhmer(lang)) "ស-ខ្មៅ" else "B&W"
        com.example.model.FilterCategory.AESTHETIC -> if (isKhmer(lang)) "សោភ័ណ" else "Aesthetic"
        com.example.model.FilterCategory.LANDSCAPE -> if (isKhmer(lang)) "ធម្មជាតិ" else "Nature"
    }

    // --- Retouch Tools ---
    fun retouchTitle(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "ស្បែករលោង" else "Skin Smooth"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "ធ្មេញស" else "Teeth Whiten"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "ភ្នែកភ្លឺថ្លា" else "Eye Pop"
        com.example.model.RetouchType.SCULPT -> if (isKhmer(lang)) "កែទម្រង់មុខ" else "Sculpt & Warp"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់" else "Detail Brush"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "ពន្លឺភ្លឺរលោង" else "Highlighter"
    }

    fun retouchSubtitle(tool: com.example.model.RetouchType, lang: AppLanguage): String = when (tool) {
        com.example.model.RetouchType.SKIN_SMOOTH -> if (isKhmer(lang)) "ធ្វើឱ្យស្បែករលោង និងបន្ថយរន្ធញើស" else "Softens skin texture & evens pores"
        com.example.model.RetouchType.TEETH_WHITEN -> if (isKhmer(lang)) "កាត់បន្ថយពណ៌លឿង និងធ្វើឱ្យធ្មេញស" else "Removes yellow tint & brightens teeth"
        com.example.model.RetouchType.EYE_POP -> if (isKhmer(lang)) "បង្កើនពន្លឺប្រស្រីភ្នែកឱ្យភ្លឺថ្លា" else "Enhances iris sparkle & eye clarity"
        com.example.model.RetouchType.SCULPT -> if (isKhmer(lang)) "រុញ និងកែសម្រួលទម្រង់មុខយ៉ាងរលូន" else "Nudge & refine contours smoothly"
        com.example.model.RetouchType.DETAIL_SHARPEN -> if (isKhmer(lang)) "បង្កើនភាពច្បាស់ភ្នែក ចិញ្ចើម និងបបូរមាត់" else "Sharpen eyes, brows, lips & hair"
        com.example.model.RetouchType.GLOW -> if (isKhmer(lang)) "បន្ថែមពន្លឺភ្លឺរលោងលើផ្ទៃមុខ" else "Adds a subtle radiant beauty glow"
    }

    // --- Adjust Sliders ---
    fun sliderExposure(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតពន្លឺ" else "Exposure"
    fun sliderContrast(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតខុសគ្នា" else "Contrast"
    fun sliderHighlights(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺខ្ពស់" else "Highlights"
    fun sliderShadows(lang: AppLanguage) = if (isKhmer(lang)) "ស្រមោល" else "Shadows"
    fun sliderWhites(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស" else "Whites"
    fun sliderBlacks(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ខ្មៅ" else "Blacks"
    fun sliderWarmth(lang: AppLanguage) = if (isKhmer(lang)) "ភាពកក់ក្តៅ" else "Warmth"
    fun sliderTint(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌បៃតង/ស្វាយ" else "Tint"
    fun sliderSaturation(lang: AppLanguage) = if (isKhmer(lang)) "ដង់ស៊ីតេពណ៌" else "Saturation"
    fun sliderVibrance(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស្រស់ថ្លា" else "Vibrance"
    fun sliderClarity(lang: AppLanguage) = if (isKhmer(lang)) "ភាពច្បាស់ល្អិត" else "Clarity"
    fun sliderSharpness(lang: AppLanguage) = if (isKhmer(lang)) "ភាពមុតស្រួច" else "Sharpness"
    fun sliderBackgroundBlur(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាលផ្ទៃក្រោយ (Depth)" else "Depth Blur"
    fun sliderBokehBloom(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ Bokeh" else "Bokeh Bloom"
    fun sliderFocusSize(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំផ្ដោត" else "Focus Size"
    fun protectSubjectLabel(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាប្រធានបទច្បាស់" else "Protect Subject"
    fun blurFocusHint(lang: AppLanguage) = if (isKhmer(lang)) "ចុចលើរូបដើម្បីប្ដូរចំណុចផ្ដោត" else "Tap photo to move focus"
    fun quickBlurBg(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាលផ្ទៃក្រោយ" else "Blur BG"
    fun statusBackgroundBlurEnabled(lang: AppLanguage) = if (isKhmer(lang)) "បានបើកភាពព្រាលផ្ទៃខាងក្រោយ — ចុចលើរូបដើម្បីកំណត់ចំណុចផ្ដោត" else "Depth lens blur active — tap photo to set focus point"
    fun depthLensBlurSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាពព្រាលកែវលែន (Depth Bokeh)" else "Depth Lens Blur"
    fun motionBlurSection(lang: AppLanguage) = if (isKhmer(lang)) "ភាពព្រាលចលនា (Motion Blur)" else "Motion Blur"
    fun motionTargetLabel(target: com.example.model.MotionBlurTarget, lang: AppLanguage): String = when (target) {
        com.example.model.MotionBlurTarget.SCENE -> if (isKhmer(lang)) "ទាំងមូល" else "Scene"
        com.example.model.MotionBlurTarget.BACKGROUND -> if (isKhmer(lang)) "ផ្ទៃក្រោយ" else "Background"
        com.example.model.MotionBlurTarget.SUBJECT -> if (isKhmer(lang)) "ប្រធានបទ" else "Subject"
    }
    fun sliderMotionTrail(lang: AppLanguage) = if (isKhmer(lang)) "កម្លាំងចលនា" else "Motion Trail"
    fun sliderMotionAngle(lang: AppLanguage) = if (isKhmer(lang)) "ទិសដៅចលនា" else "Direction"
    fun sliderSoftGlow(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺភ្លឺស្រទន់" else "Soft Glow"
    fun sliderFilmHalation(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺគែមហ្វីល" else "Halation"
    fun sliderLensStreak(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែពន្លឺកែវ" else "Lens Streak"
    fun opticalLensSection(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺកែវលែន & ហ្វីល (Lens Optics)" else "Optical Lens Effects"
    fun lensPresetClear(lang: AppLanguage) = if (isKhmer(lang)) "ធម្មតា" else "Clear"
    fun lensPresetHalation(lang: AppLanguage) = if (isKhmer(lang)) "ហ្វីលក្រហម" else "Cine Halation"
    fun lensPresetAnamorphic(lang: AppLanguage) = if (isKhmer(lang)) "ខ្សែពន្លឺ" else "Anamorphic"
    fun lensPresetDream(lang: AppLanguage) = if (isKhmer(lang)) "សុបិនស្រទន់" else "Dream Optics"
    fun sliderVignette(lang: AppLanguage) = if (isKhmer(lang)) "ស្រមោលគែម" else "Vignette"
    fun sliderGrain(lang: AppLanguage) = if (isKhmer(lang)) "គ្រាប់ហ្វីល" else "Film Grain"
    fun sliderFade(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ស្លេកហ្វីល" else "Film Fade"
    fun sliderHue(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ Hue" else "Hue"
    fun sliderLuminance(lang: AppLanguage) = if (isKhmer(lang)) "ពន្លឺ" else "Luminance"

    // --- Colour Grade (3-Way Tonal Wheels) ---
    fun tabColorGradeLabel(lang: AppLanguage) = if (isKhmer(lang)) "ពណ៌ភាពយន្ត" else "Grade"
    fun colorGradeToneLabel(tone: com.example.model.ColorGradeTone, lang: AppLanguage): String = when (tone) {
        com.example.model.ColorGradeTone.SHADOWS -> if (isKhmer(lang)) "ស្រមោល" else "Shadows"
        com.example.model.ColorGradeTone.MIDTONES -> if (isKhmer(lang)) "ពាក់កណ្ដាល" else "Midtones"
        com.example.model.ColorGradeTone.HIGHLIGHTS -> if (isKhmer(lang)) "ពន្លឺខ្ពស់" else "Highlights"
    }
    fun colorGradeBalance(lang: AppLanguage) = if (isKhmer(lang)) "តុល្យភាព" else "Balance"
    fun colorGradeIntensity(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតលាយ" else "Mix"
    fun colorGradeWheelHint(lang: AppLanguage) = if (isKhmer(lang)) "អូសកង់ពណ៌ • ចុចពីរដងដើម្បីកំណត់កណ្ដាល" else "Drag wheel • Double-tap to center • Tap value to reset"
    fun resetWheelLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាត" else "Reset"
    fun resetAllGradeLabel(lang: AppLanguage) = if (isKhmer(lang)) "សម្អាតទាំងអស់" else "Reset All"
    fun colorGradePresetLabel(preset: com.example.model.ColorGradePreset, lang: AppLanguage): String = when (preset) {
        com.example.model.ColorGradePreset.NEUTRAL -> if (isKhmer(lang)) "ដើម" else "Neutral"
        com.example.model.ColorGradePreset.TEAL_ORANGE -> if (isKhmer(lang)) "Teal & ទឹកក្រូច" else "Teal & Amber"
        com.example.model.ColorGradePreset.GOLDEN_HOUR -> if (isKhmer(lang)) "ពន្លឺថ្ងៃមាស" else "Golden Hour"
        com.example.model.ColorGradePreset.NORDIC_COOL -> if (isKhmer(lang)) "ត្រជាក់ Nordic" else "Nordic Cool"
        com.example.model.ColorGradePreset.FUJI_WARM -> if (isKhmer(lang)) "បុរាណកក់ក្តៅ" else "Warm Film"
        com.example.model.ColorGradePreset.NOIR_SPLIT -> if (isKhmer(lang)) "ងងឹតភាពយន្ត" else "Noir Split"
    }
    fun statusColorGradePresetApplied(preset: com.example.model.ColorGradePreset, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានប្រើម៉ូដពណ៌៖ ${colorGradePresetLabel(preset, lang)}" else "Grade look: ${colorGradePresetLabel(preset, lang)}"
    fun statusColorGradeResetAll(lang: AppLanguage): String =
        if (isKhmer(lang)) "បានសម្អាតពណ៌ភាពយន្តទាំងអស់" else "All color grading reset"

    // --- Presets & 3D LUTs ---
    fun filterBrowserLabel(mode: com.example.model.FilterBrowserMode, lang: AppLanguage): String = when (mode) {
        com.example.model.FilterBrowserMode.FILTERS -> if (isKhmer(lang)) "តម្រង" else "Filters"
        com.example.model.FilterBrowserMode.PRESETS -> if (isKhmer(lang)) "Presets របស់ខ្ញុំ" else "My Presets"
        com.example.model.FilterBrowserMode.LUTS -> if (isKhmer(lang)) "3D LUTs" else "3D LUTs"
    }
    fun savePresetBtn(lang: AppLanguage) = if (isKhmer(lang)) "+ រក្សាទុក" else "+ Save"
    fun importPresetLutBtn(lang: AppLanguage) = if (isKhmer(lang)) "នាំចូល .cube/.json" else "Import"
    fun savePresetDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកជា Preset ផ្ទាល់ខ្លួន" else "Save Custom Preset"
    fun presetNamePlaceholder(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះ Preset (ឧ. Golden Film)" else "Preset name (e.g. Golden Film)"
    fun noneLutLabel(lang: AppLanguage) = if (isKhmer(lang)) "គ្មាន LUT" else "None"
    fun emptyPresetsHint(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែសម្រួលបច្ចុប្បន្ន ឬនាំចូល .json" else "Save your current look or import a shared .json preset"
    fun shareItemLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចែករំលែក" else "Share"
    fun deleteItemLabel(lang: AppLanguage) = if (isKhmer(lang)) "លុប" else "Delete"
    fun statusPresetSaved(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុក Preset៖ $name" else "Saved preset: $name"
    fun statusPresetApplied(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានអនុវត្ត Preset៖ $name" else "Applied preset: $name"
    fun statusPresetDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុប Preset" else "Preset deleted"
    fun statusLutApplied(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បានប្រើ 3D LUT៖ $name" else "3D LUT active: $name"
    fun statusLutImported(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បាននាំចូល 3D LUT៖ $name" else "Imported 3D LUT: $name"
    fun statusPresetImported(name: String, lang: AppLanguage) = if (isKhmer(lang)) "បាននាំចូល Preset៖ $name" else "Imported preset: $name"
    fun statusLutDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុប 3D LUT" else "3D LUT deleted"
    fun statusImportFailed(reason: String, lang: AppLanguage) = if (isKhmer(lang)) "នាំចូលបរាជ័យ៖ $reason" else "Import failed: $reason"

    // --- HSL Channels ---
    fun hslChannel(ch: com.example.model.HslColorChannel, lang: AppLanguage): String = when (ch) {
        com.example.model.HslColorChannel.RED -> if (isKhmer(lang)) "ក្រហម" else "Red"
        com.example.model.HslColorChannel.ORANGE -> if (isKhmer(lang)) "ទឹកក្រូច" else "Orange"
        com.example.model.HslColorChannel.YELLOW -> if (isKhmer(lang)) "លឿង" else "Yellow"
        com.example.model.HslColorChannel.GREEN -> if (isKhmer(lang)) "បៃតង" else "Green"
        com.example.model.HslColorChannel.CYAN -> if (isKhmer(lang)) "ខៀវស្រាល" else "Cyan"
        com.example.model.HslColorChannel.BLUE -> if (isKhmer(lang)) "ខៀវ" else "Blue"
        com.example.model.HslColorChannel.PURPLE -> if (isKhmer(lang)) "ស្វាយ" else "Purple"
        com.example.model.HslColorChannel.MAGENTA -> if (isKhmer(lang)) "ផ្កាឈូក" else "Magenta"
    }

    // --- Crop Ratios & Studio Frames ---
    fun cropRatioLabel(r: com.example.model.CropAspectRatio, lang: AppLanguage): String = when (r) {
        com.example.model.CropAspectRatio.FREE -> if (isKhmer(lang)) "សេរី" else "Free"
        com.example.model.CropAspectRatio.ORIGINAL -> if (isKhmer(lang)) "ដើម" else "Original"
        else -> r.label
    }

    fun frameLabel(frame: com.example.model.FrameStyle, lang: AppLanguage): String = when (frame) {
        com.example.model.FrameStyle.NONE -> if (isKhmer(lang)) "គ្មាន" else "None"
        com.example.model.FrameStyle.CLASSIC_WHITE -> if (isKhmer(lang)) "ស៊ុមស" else "White"
        com.example.model.FrameStyle.POLAROID -> if (isKhmer(lang)) "ស៊ុម Instant" else "Instant"
        com.example.model.FrameStyle.CINEMA -> if (isKhmer(lang)) "ភាពយន្ត" else "Cinema"
        com.example.model.FrameStyle.OBSIDIAN -> if (isKhmer(lang)) "ខ្មៅមាស" else "Obsidian"
        com.example.model.FrameStyle.EDITORIAL_MATTE -> if (isKhmer(lang)) "ស៊ុមពិព័រណ៍" else "Editorial"
        com.example.model.FrameStyle.FILMSTRIP_35MM -> if (isKhmer(lang)) "ហ្វីល 35mm" else "Filmstrip"
        com.example.model.FrameStyle.WARM_SEPIA -> if (isKhmer(lang)) "ក្រណាត់កក់ក្ដៅ" else "Warm Linen"
        com.example.model.FrameStyle.MIDNIGHT_BRASS -> if (isKhmer(lang)) "ខៀវលង្ហិន" else "Midnight Brass"
    }

    // --- Offline Smart Enhance & Subject Retouching (v3.0) ---
    fun smartEnhanceTitle(lang: AppLanguage) = if (isKhmer(lang)) "Smart Enhance (លើទូរសព្ទ)" else "Smart Enhance Studio"
    fun smartEnhanceSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "វិភាគឈុតឆាកលើឧបករណ៍ ១០០% • គ្មានអ៊ីនធឺណិត" else "100% On-Device Scene & Subject Engine"
    fun smartSceneLabel(scene: com.example.model.SmartSceneType, lang: AppLanguage): String = when (scene) {
        com.example.model.SmartSceneType.BALANCED -> if (isKhmer(lang)) "សមតុល្យ" else "Balanced"
        com.example.model.SmartSceneType.PORTRAIT -> if (isKhmer(lang)) "រូបបញ្ឈរ" else "Portrait"
        com.example.model.SmartSceneType.LANDSCAPE -> if (isKhmer(lang)) "ទេសភាព" else "Landscape"
        com.example.model.SmartSceneType.LOW_LIGHT -> if (isKhmer(lang)) "ពន្លឺតិច" else "Low Light"
        com.example.model.SmartSceneType.SUNSET_WARM -> if (isKhmer(lang)) "ម៉ោងមាស" else "Golden Hour"
        com.example.model.SmartSceneType.BACKLIT -> if (isKhmer(lang)) "ពន្លឺពីក្រោយ" else "Backlit"
        com.example.model.SmartSceneType.FOOD_MACRO -> if (isKhmer(lang)) "អាហារ & ម៉ាក្រូ" else "Food & Macro"
    }
    fun detectedSceneBadge(scene: com.example.model.SmartSceneType, lang: AppLanguage): String =
        if (isKhmer(lang)) "ឈុតឆាក៖ ${smartSceneLabel(scene, lang)}" else "Scene: ${smartSceneLabel(scene, lang)}"
    fun smartModeLabel(mode: com.example.model.SmartEnhanceMode, lang: AppLanguage): String = when (mode) {
        com.example.model.SmartEnhanceMode.OFF -> if (isKhmer(lang)) "បិទ" else "Off"
        com.example.model.SmartEnhanceMode.AUTO_SCENE -> if (isKhmer(lang)) "ស្វ័យប្រវត្តិ" else "Auto Scene"
        com.example.model.SmartEnhanceMode.PORTRAIT_GLOW -> if (isKhmer(lang)) "ពន្លឺបញ្ឈរ" else "Portrait Glow"
        com.example.model.SmartEnhanceMode.VIVID_LANDSCAPE -> if (isKhmer(lang)) "ទេសភាពស្រស់" else "Vivid Nature"
        com.example.model.SmartEnhanceMode.LOW_LIGHT_RECOVERY -> if (isKhmer(lang)) "ស្ដារពន្លឺតិច" else "Night Lift"
        com.example.model.SmartEnhanceMode.GOLDEN_SUNSET -> if (isKhmer(lang)) "ថ្ងៃលិចពណ៌មាស" else "Golden Sunset"
        com.example.model.SmartEnhanceMode.BACKLIT_HDR -> if (isKhmer(lang)) "HDR ពន្លឺក្រោយ" else "Backlit HDR"
        com.example.model.SmartEnhanceMode.FOOD_POP -> if (isKhmer(lang)) "អាហារស្រស់ស្អាត" else "Food Pop"
    }
    fun smartIntensityLabel(lang: AppLanguage) = if (isKhmer(lang)) "កម្រិតឥទ្ធិពល Smart Look" else "Look Intensity"
    fun smartResetAction(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ឡើងវិញ" else "Reset"
    fun subjectPopLabel(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ជាក់ប្រធានបទ (Subject Pop)" else "Subject Pop"
    fun subjectSmoothLabel(lang: AppLanguage) = if (isKhmer(lang)) "រលោងស្បែកប្រធានបទ" else "Subject Skin Polish"
    fun statusSmartSceneApplied(scene: com.example.model.SmartSceneType, lang: AppLanguage): String =
        if (isKhmer(lang)) "Smart Enhance៖ ${smartSceneLabel(scene, lang)}" else "Smart Enhance: ${smartSceneLabel(scene, lang)} scene tuned"
    fun statusSmartEnhanceModeApplied(mode: com.example.model.SmartEnhanceMode, lang: AppLanguage): String =
        if (isKhmer(lang)) "បានប្រើ Smart Look៖ ${smartModeLabel(mode, lang)}" else "Smart Look: ${smartModeLabel(mode, lang)}"

    // --- Custom Watermarks ---
    fun stampTabStamps(lang: AppLanguage) = if (isKhmer(lang)) "ត្រាស្ទូឌីយោ" else "Studio Stamps"
    fun stampTabWatermark(lang: AppLanguage) = if (isKhmer(lang)) "Watermark ផ្ទាល់ខ្លួន" else "Watermark"
    fun watermarkTitle(lang: AppLanguage) = if (isKhmer(lang)) "Watermark ការពាររូបភាព" else "Custom Watermark"
    fun watermarkTextHint(lang: AppLanguage) = if (isKhmer(lang)) "អក្សរ Watermark (ឧ. Camma Studio)..." else "Watermark text (e.g. Camma Studio)..."
    fun watermarkStyleLabel(style: com.example.model.WatermarkStyle, lang: AppLanguage): String = when (style) {
        com.example.model.WatermarkStyle.CORNER_TAG -> if (isKhmer(lang)) "ជ្រុង" else "Corner Tag"
        com.example.model.WatermarkStyle.CENTER_BADGE -> if (isKhmer(lang)) "កណ្ដាល" else "Center Badge"
        com.example.model.WatermarkStyle.DIAGONAL_TILE -> if (isKhmer(lang)) "លំនាំទ្រេត" else "Diagonal Tile"
        com.example.model.WatermarkStyle.SIGNATURE -> if (isKhmer(lang)) "ហត្ថលេខា" else "Signature"
    }
    fun watermarkScaleLabel(lang: AppLanguage) = if (isKhmer(lang)) "ទំហំ" else "Scale"
    fun watermarkIncludeYear(lang: AppLanguage) = if (isKhmer(lang)) "© ឆ្នាំ" else "© Year"

    // --- Studio UI 3.0 Darkroom & Gestures ---
    fun zenFocusEnter(lang: AppLanguage) = if (isKhmer(lang)) "ទម្រង់ផ្តោត Zen" else "Focus Mode"
    fun zenFocusExit(lang: AppLanguage) = if (isKhmer(lang)) "បង្ហាញឧបករណ៍" else "Show Studio"
    fun zenGestureHint(lang: AppLanguage) = if (isKhmer(lang)) "ម្រាម ២៖ មិនធ្វើវិញ • ម្រាម ៣៖ ធ្វើវិញ • សង្កត់៖ ប្រៀបធៀប" else "2-tap Undo • 3-tap Redo • Hold Compare"
    fun dockToggleHint(collapsed: Boolean, lang: AppLanguage) =
        if (collapsed) (if (isKhmer(lang)) "បើកឧបករណ៍" else "Expand tools")
        else (if (isKhmer(lang)) "បង្រួមឧបករណ៍" else "Collapse tools")

    // --- Projects & Drafts Library (Room) ---
    fun projectsLibraryTitle(lang: AppLanguage) = if (isKhmer(lang)) "គម្រោង & សេចក្តីព្រាង" else "PROJECTS & DRAFTS"
    fun projectsLibrarySubtitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកការកែសម្រួលលើឧបករណ៍ដោយស្វ័យប្រវត្តិ" else "Editable local drafts saved on device"
    fun projectsEmptyTitle(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់មានគម្រោងដែលបានរក្សាទុកទេ" else "No saved drafts yet"
    fun projectsEmptyDesc(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោងពីរបារខាងលើ ដើម្បីបន្តកែសម្រួលពេលក្រោយដោយមិនបាត់បង់ការកែ។" else "Tap Save Project in the Darkroom bar to archive an editable draft anytime."
    fun saveProjectBtn(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោង" else "Save Project"
    fun saveProjectDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុកគម្រោងកែសម្រួល" else "Save Editable Project"
    fun saveProjectPlaceholder(lang: AppLanguage) = if (isKhmer(lang)) "ឈ្មោះគម្រោង (ឧ. Sunset Grade)" else "Project title (e.g. Sunset Grade)"
    fun renameProjectDialogTitle(lang: AppLanguage) = if (isKhmer(lang)) "ប្តូរឈ្មោះគម្រោង" else "Rename Project"
    fun autoDraftBadge(lang: AppLanguage) = if (isKhmer(lang)) "ព្រាងស្វ័យប្រវត្តិ" else "AUTO DRAFT"
    fun savedProjectBadge(lang: AppLanguage) = if (isKhmer(lang)) "គម្រោង" else "PROJECT"
    fun projectRenameLabel(lang: AppLanguage) = if (isKhmer(lang)) "ប្តូរឈ្មោះ" else "Rename"
    fun projectDuplicateLabel(lang: AppLanguage) = if (isKhmer(lang)) "ចម្លង" else "Duplicate"
    fun statusProjectSaved(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុកគម្រោង៖ $title" else "Saved project: $title"
    fun statusProjectSaveFailed(lang: AppLanguage) = if (isKhmer(lang)) "ការរក្សាទុកគម្រោងបរាជ័យ" else "Could not save project"
    fun statusProjectLoaded(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានបើកគម្រោង៖ $title" else "Opened project: $title"
    fun statusProjectDuplicated(title: String, lang: AppLanguage) = if (isKhmer(lang)) "បានចម្លងគម្រោង៖ $title" else "Duplicated: $title"
    fun statusProjectDeleted(lang: AppLanguage) = if (isKhmer(lang)) "បានលុបគម្រោង" else "Project deleted"

    // --- Batch Filter Export ---
    fun batchExportCardTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញរូបជាក្រុម" else "Batch Export"
    fun batchExportCardSubtitle(lang: AppLanguage) = if (isKhmer(lang)) "តម្រង ពណ៌ & Watermark ព្រមគ្នា" else "Filters, LUTs & Watermark"
    fun batchExportModalTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញរូបភាពជាក្រុម (Batch)" else "Batch Filter & Watermark Export"
    fun batchSelectPhotosBtn(lang: AppLanguage) = if (isKhmer(lang)) "ជ្រើសរើសរូបភាព (១–២០)" else "Pick Photos (1–20)"
    fun batchSelectedCount(count: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "បានជ្រើស $count រូបភាព" else if (count == 1) "1 photo selected" else "$count photos selected"
    fun batchRecipeHeader(lang: AppLanguage) = if (isKhmer(lang)) "រូបមន្តកែពណ៌" else "COLOR RECIPE"
    fun batchRecipeLabel(source: com.example.model.BatchRecipeSource, lang: AppLanguage): String = when (source) {
        com.example.model.BatchRecipeSource.CURRENT_EDITS -> if (isKhmer(lang)) "ការកែបច្ចុប្បន្ន" else "Current Edits"
        com.example.model.BatchRecipeSource.FILM_LOOK -> batchFilmLookLabel(lang)
        com.example.model.BatchRecipeSource.CUSTOM_PRESET -> if (isKhmer(lang)) "Preset របស់ខ្ញុំ" else "Custom Preset"
        com.example.model.BatchRecipeSource.LUT_3D -> "3D LUT"
        com.example.model.BatchRecipeSource.WATERMARK_ONLY -> if (isKhmer(lang)) "Watermark តែប៉ុណ្ណោះ" else "Watermark Only"
    }
    fun batchWatermarkHeader(lang: AppLanguage) = if (isKhmer(lang)) "WATERMARK លើរូបភាពទាំងអស់" else "BATCH WATERMARK"
    fun batchStartExportBtn(count: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "នាំចេញ $count រូបភាព" else "Export $count Photos"
    fun batchNoPhotosHint(lang: AppLanguage) = if (isKhmer(lang)) "សូមជ្រើសរូបភាពយ៉ាងតិច ១ ពី Photo Picker ដើម្បីចាប់ផ្ដើម។" else "Select one or more photos from the Android Photo Picker to start."
    fun batchEmptyListHint(lang: AppLanguage) = if (isKhmer(lang)) "មិនទាន់មានធាតុរក្សាទុកទេ — នឹងប្រើការកែស្រាល" else "None saved yet — neutral fallback will be used"
    fun batchExportSummary(succeeded: Int, failed: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) {
            if (failed == 0) "បាននាំចេញ $succeeded រូបភាពទៅ Pictures/Camma!" else "ជោគជ័យ $succeeded • បរាជ័យ $failed"
        } else {
            if (failed == 0) "Batch exported $succeeded photos to Pictures/Camma!" else "Exported $succeeded • $failed failed"
        }
    fun batchExportCancelled(lang: AppLanguage) = if (isKhmer(lang)) "បានបោះបង់ការនាំចេញជាក្រុម" else "Batch export cancelled"

    // --- v3.0 Feature Banners ---
    fun smartEnhanceBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "Smart Enhance & Subject Pop លើឧបករណ៍" else "Offline Smart Enhance & Subject Pop"
    fun smartEnhanceBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "ស្វែងរកឈុតឆាក រូបបញ្ឈរ និងពន្លឺតិច ១០០% លើទូរសព្ទ ដោយមិនប្រើ Cloud AI ឡើយ។" else "On-device scene analysis, Portrait Glow, Night Lift & Subject Pop — 100% offline."
    fun projectsBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "បណ្ណាល័យគម្រោង & សេចក្តីព្រាង Room" else "Room Projects & Auto-Drafts Library"
    fun projectsBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក ប្តូរឈ្មោះ ចម្លង និងបន្តកែគម្រោងដែលមានទម្រង់កែពណ៌ពេញលេញ។" else "Save, rename, duplicate, and resume full non-destructive edit recipes locally."
    fun batchWatermarkBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "នាំចេញជាក្រុម & Watermark ផ្ទាល់ខ្លួន" else "Batch Export Queue & Watermarks"
    fun batchWatermarkBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "អនុវត្ត Preset/LUT និងត្រា Watermark ព្រមគ្នារហូតដល់ ២០ រូបភាពតាម Photo Picker។" else "Apply presets, 3D LUTs & corner or tiled watermarks across up to 20 photos at once."
    fun darkroomBannerTitle(lang: AppLanguage) = if (isKhmer(lang)) "Studio UI 3.0 Darkroom & កាយវិការ" else "Studio UI 3.0 Darkroom & Gestures"
    fun darkroomBannerDesc(lang: AppLanguage) = if (isKhmer(lang)) "របារអណ្តែតថ្លា ទម្រង់ផ្តោត Zen បង្រួមផ្ទាំងឧបករណ៍ និងចុចម្រាម ២/៣ ដើម្បី Undo/Redo។" else "Floating glass command bar, Zen focus canvas, collapsible dock & 2/3-finger Undo/Redo."

    // --- Scheduled Beta 2 (11/12/2026) & Beta 3 (26/12/2026) Releases ---
    fun beta2ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបន្ទាប់៖ v3.0.0-beta.2" else "Scheduled: v3.0.0-beta.2"

    fun beta2ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី ១១ ធ្នូ ២០២៦ (11/12/2026)" else "Dec 11, 2026 (11/12/2026)"

    fun beta3ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែគ្រោងទុក៖ v3.0.0-beta.3" else "Scheduled: v3.0.0-beta.3"

    fun beta3ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី ២៦ ធ្នូ ២០២៦ (26/12/2026)" else "Dec 26, 2026 (26/12/2026)"

    fun beta2CountdownBadge(daysLeft: Long, lang: AppLanguage): String = when {
        daysLeft > 1L -> if (isKhmer(lang)) "ក្នុង $daysLeft ថ្ងៃ" else "In $daysLeft days"
        daysLeft == 1L -> if (isKhmer(lang)) "ថ្ងៃស្អែក" else "Tomorrow"
        daysLeft == 0L -> if (isKhmer(lang)) "ថ្ងៃអាប់ដេត" else "Release Day"
        else -> if (isKhmer(lang)) "ពិនិត្យឥឡូវ" else "Check Now"
    }

    fun beta2ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 2 គ្រោងអាប់ដេតនៅ 11/12/2026៖ គាំទ្រការពិនិត្យកំណែ Pre-release ស្វ័យប្រវត្តិ និងកែលម្អ Darkroom, Smart Enhance និង Batch Export។"
    } else {
        "Beta 2 rollout scheduled for 11/12/2026 — automated pre-release OTA detection, Darkroom & Batch Export polish, and Smart Enhance refinements."
    }

    fun beta3ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 3 (26/12/2026)៖ បន្ថែមអេក្រង់ Intro First Loading ពេលបើកកម្មវិធីដំបូង គាំទ្រ Android 17 កាមេរ៉ា Landscape និងប្រព័ន្ធចេញផ្សាយស្វ័យប្រវត្តិ។"
    } else {
        "Beta 3 milestone (Dec 26, 2026) — Intro First Loading Screen on launch, Android 17 adaptive upgrade, Landscape Camera Studio & automated release pipeline."
    }

    fun beta4ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបន្ទាប់៖ v3.0.0-beta.4" else "Upcoming Preview: v3.0.0-beta.4"

    fun beta4ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី ១០ មករា ២០២៧ (Beta 4)" else "Jan 10, 2027 • Film & Lens Polish"

    fun beta4ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 4 ត្រៀមនាំមកនូវតម្រងហ្វីលថ្មី (Tungsten 800T, Vivid Chrome 50, Archival 400, Golden 200), 3D LUTs, ពន្លឺ Halation & Anamorphic Streak និងការត្រួតពិនិត្យគុណភាព UI។"
    } else {
        "Beta 4 preview track — curated analog film stocks (Tungsten 800T, Vivid Chrome 50, Archival 400, Golden 200), 3 new 3D LUTs, Film Halation & Anamorphic Streak optics, and release polish."
    }

    fun beta5ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបន្ទាប់៖ v3.0.0-beta.5" else "Upcoming Preview: v3.0.0-beta.5"

    fun beta5ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "អាប់ដេត Beta 5 • អាជ្ញាប័ណ្ណ & ច្បាប់" else "Beta 5 • About, Licensing & Legal Polish"

    fun beta5ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 5 រចនាឡើងវិញនូវផ្នែកអំពីកម្មវិធី ដោយបន្ថែមផ្ទាំងអាជ្ញាប័ណ្ណកូដបើកចំហ កម្មសិទ្ធិបញ្ញា ច្បាប់ជីវមាត្រ ការយល់ព្រមថតរូប និងការជម្រះម៉ាកយីហោភាគីទី៣។"
    } else {
        "Beta 5 release — redesigned Settings About hub, interactive Open-Source Licenses & Legal Notices sheet, biometric/consent disclosures, and trademark-free film looks."
    }

    fun betaMilestoneTitle(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String = when (milestone.id) {
        "v111" -> v111ScheduleTitle(lang)
        "rc4" -> rc4ScheduleTitle(lang)
        "v110" -> v110ScheduleTitle(lang)
        "rc3" -> rc3ScheduleTitle(lang)
        "rc2" -> rc2ScheduleTitle(lang)
        "rc1" -> rc1ScheduleTitle(lang)
        "beta5" -> beta5ScheduleTitle(lang)
        "beta4" -> beta4ScheduleTitle(lang)
        "beta3" -> beta3ScheduleTitle(lang)
        else -> beta2ScheduleTitle(lang)
    }

    fun betaMilestoneDateLabel(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String = when (milestone.id) {
        "v111" -> v111ReleaseDateLabel(lang)
        "rc4" -> rc4ReleaseDateLabel(lang)
        "v110" -> v110ReleaseDateLabel(lang)
        "rc3" -> rc3ReleaseDateLabel(lang)
        "rc2" -> rc2ReleaseDateLabel(lang)
        "rc1" -> rc1ReleaseDateLabel(lang)
        "beta5" -> beta5ReleaseDateLabel(lang)
        "beta4" -> beta4ReleaseDateLabel(lang)
        "beta3" -> beta3ReleaseDateLabel(lang)
        else -> beta2ReleaseDateLabel(lang)
    }

    fun betaMilestoneSummary(milestone: com.example.model.BetaMilestone, lang: AppLanguage): String = when (milestone.id) {
        "v111" -> v111ScheduleSummary(lang)
        "rc4" -> rc4ScheduleSummary(lang)
        "v110" -> v110ScheduleSummary(lang)
        "rc3" -> rc3ScheduleSummary(lang)
        "rc2" -> rc2ScheduleSummary(lang)
        "rc1" -> rc1ScheduleSummary(lang)
        "beta5" -> beta5ScheduleSummary(lang)
        "beta4" -> beta4ScheduleSummary(lang)
        "beta3" -> beta3ScheduleSummary(lang)
        else -> beta2ScheduleSummary(lang)
    }

    fun rc1ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែត្រៀមចេញផ្សាយ៖ v3.0.0-rc.1" else "Release Candidate: v3.0.0-rc.1"

    fun rc1ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "RC1 • អនុលោមតាម Google Play & AF" else "RC1 · Play Compliance & Autofocus"

    fun rc1ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC1 — ដកការដំឡើង APK ក្នុងកម្មវិធីដើម្បីអនុលោមតាម Google Play បន្ថែមតារាងពិនិត្យភាពរួចរាល់ និងកែលម្អម៉ាស៊ីនផ្ដោតកាមេរ៉ា។"
    } else {
        "Release Candidate 1 — removes in-app APK sideloading for Google Play compliance, adds Play Readiness checks, and upgrades Camera Studio autofocus."
    }

    fun rc2ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែត្រៀមចេញផ្សាយ៖ v3.0.0-rc.2" else "Release Candidate: v3.0.0-rc.2"

    fun rc2ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "RC2 • ស៊ុមអក្សរវែង UI & សុវត្ថិភាព" else "RC2 · Frame Wrapping, UI/UX & Security"

    fun rc2ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC2 — កែសម្រួលអក្សរ Shot-On វែងក្នុងស៊ុមដល់ ២ បន្ទាត់, UI កាមេរ៉ា និងកម្មវិធីកែរូបភាព, HTTPS-only, លុប EXIF ឯកជន និងចាក់សោ Biometric/PIN។"
    } else {
        "Release Candidate 2 — 2-line auto-scaling Shot-On frame stamps, Camera & Editor UX polish, strict HTTPS feeds, EXIF privacy stripping, and Biometric/PIN App Lock."
    }

    fun rc3ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែត្រៀមចេញផ្សាយ៖ v3.0.0-rc.3" else "Release Candidate: v3.0.0-rc.3"

    fun rc3ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "RC3 • កែសម្រួល Night & Beauty Mode" else "RC3 · Beauty & Night Mode Camera Fixes"

    fun rc3ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC3 — បន្ថែមទម្រង់ Beauty Mode (Off/Subtle/Pro & របារកម្រិត) កែបញ្ហាកាមេរ៉ាពេលយប់ សំឡេងរំខានពណ៌ ស្រមោលងងឹត និងការចាប់ពន្លឺតិច។"
    } else {
        "Release Candidate 3 — dedicated Camera Beauty Mode (Off/Subtle/Pro + intensity slider), Night Mode toggle, low-light chroma denoising, shadow color-cast fixes, and steady-hold HUD."
    }

    fun rc4ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែត្រៀមចេញផ្សាយ៖ v3.0.0-rc.4" else "Release Candidate: v3.0.0-rc.4"

    fun rc4ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "RC4 • ជួសជុលកំហុស និងកែលម្អ UX/ល្បឿន" else "RC4 · Bug Fixes, Memory & UX Polish"

    fun rc4ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC4 — កែលម្អ CameraX & Quick Review ការប្រៀបធៀបរូបដើម Dual Tap/Hold កាត់បន្ថយអង្គចងចាំនាំចេញ App Lock និងប៊ូតុង 48dp។"
    } else {
        "Release Candidate 4 — CameraX & Quick Review polish, dual tap/hold Original compare, bounded undo/redo, streaming EXIF scrubbing, App Lock intent guards, and 48dp touch targets."
    }

    // --- Beta 3 Intro First Loading Screen ---
    fun introBrandSubtitle(lang: AppLanguage) =
        if (isKhmer(lang)) "ស្ទូឌីយោកែរូបភាព និងកាមេរ៉ា Darkroom 3.0" else "Darkroom Photo & Camera Studio 3.0"

    fun introLoadingPresets(lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងផ្ទុក 3D LUTs និងតម្រងពណ៌..." else "Loading 3D LUTs & film presets..."

    fun introWarmingEngine(lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងរៀបចំម៉ាស៊ីន Darkroom..." else "Warming Darkroom GPU & bitmap engine..."

    fun introWorkspaceReady(lang: AppLanguage) =
        if (isKhmer(lang)) "រួចរាល់សម្រាប់ការបង្កើតស្នាដៃ" else "Studio workspace ready"

    fun introSkipButton(lang: AppLanguage) =
        if (isKhmer(lang)) "រំលង" else "Skip"

    fun introMilestoneLuts(lang: AppLanguage) =
        if (isKhmer(lang)) "3D LUTs & តម្រងហ្វីល" else "3D LUTs & film presets"

    fun introMilestoneRoom(lang: AppLanguage) =
        if (isKhmer(lang)) "បណ្ណាល័យគម្រោង Room" else "Room projects library"

    fun introMilestoneEngine(lang: AppLanguage) =
        if (isKhmer(lang)) "ម៉ាស៊ីន Darkroom Bitmap" else "Darkroom bitmap engine"

    fun introLoadingRoom(lang: AppLanguage) =
        if (isKhmer(lang)) "កំពុងភ្ជាប់បណ្ណាល័យគម្រោង..." else "Syncing Room projects library..."

    fun introQuickCamera(lang: AppLanguage) =
        if (isKhmer(lang)) "កាមេរ៉ា" else "Camera"

    fun introQuickEditor(lang: AppLanguage) =
        if (isKhmer(lang)) "Darkroom" else "Darkroom"

    fun introQuickCollage(lang: AppLanguage) =
        if (isKhmer(lang)) "Collage" else "Collage"

    fun introApertureState(isReady: Boolean, lang: AppLanguage) = if (isReady) {
        if (isKhmer(lang)) "f/1.4 • រួចរាល់" else "f/1.4 • OPEN"
    } else {
        if (isKhmer(lang)) "f/8.0 • កំពុងរៀបចំ" else "f/8.0 • WARMING"
    }

    fun beta4ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ Beta 4 ផ្លូវការ" else "Beta 4 Active"

    fun beta4ActiveTitle(lang: AppLanguage) =
        if (isKhmer(lang)) {
            "កំណែផ្លូវការ៖ v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})"
        } else {
            "Active Release: v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})"
        }

    fun beta4ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 4 ផ្លូវការ៖ កាមេរ៉ា Viewfinder រលូនភ្លាមៗ ប្តូរកញ្ចក់មុខ/ក្រោយត្រឹមត្រូវ តម្រងហ្វីល & 3D LUTs ថ្មី ពន្លឺ Halation/Streak និងម៉ាក Camma ពេញលេញ។"
    } else {
        "Official Beta 4 studio build — instant hardware camera viewfinder, front/rear lens fixes, curated film stocks & 3D LUTs, optical halation/streak, and unified Camma polish."
    }

    fun beta5ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ Beta 5 ផ្លូវការ" else "Beta 5 Active"

    fun beta5ActiveTitle(lang: AppLanguage) = beta4ActiveTitle(lang)

    fun beta5ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ Beta 5 ផ្លូវការ៖ រចនាឡើងវិញនូវផ្នែកអំពីកម្មវិធី អាជ្ញាប័ណ្ណកូដបើកចំហ សេចក្តីជូនដំណឹងច្បាប់ជីវមាត្រ ការយល់ព្រមថតរូប និងឈ្មោះតម្រងគ្មានប៉ះពាល់ម៉ាកយីហោ។"
    } else {
        "Official Beta 5 studio build — redesigned Settings About & Licensing hub, interactive Open-Source & Legal Notices sheet, biometric/consent compliance, and trademark-clean presets."
    }

    fun rc1ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ RC1 ផ្លូវការ" else "RC1 Active"

    fun rc1ActiveTitle(lang: AppLanguage) = beta4ActiveTitle(lang)

    fun rc1ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC1 — អនុលោមតាម Google Play ដោយគ្មានការដំឡើង APK ក្នុងកម្មវិធី ផ្ទាំងផ្ទៀងផ្ទាត់ភាពរួចរាល់ Play និងម៉ាស៊ីនផ្ដោតកាមេរ៉ា AF-C/AF-S ថ្មី។"
    } else {
        "Official Release Candidate 1 — Google Play compliant update flow without in-app APK sideloading, Play Readiness checks, and upgraded dual-region AF-C/AF-S Camera Studio autofocus."
    }

    fun rc2ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ RC2 ផ្លូវការ" else "RC2 Active"

    fun rc2ActiveTitle(lang: AppLanguage) = beta4ActiveTitle(lang)

    fun rc2ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC2 — កែអក្សរ Shot-On វែងក្នុងស៊ុមរូបដល់ ២ បន្ទាត់ដោយស្វ័យប្រវត្តិ, UI/UX កាមេរ៉ា និង Darkroom កាន់តែរលូន, HTTPS-only, លុបទិន្នន័យ EXIF និងចាក់សោ Biometric/PIN។"
    } else {
        "Official Release Candidate 2 — auto-scaling 2-line Shot-On frame stamps, polished Camera & Editor ergonomics, strict HTTPS update security, EXIF privacy stripping, and Biometric/PIN App Lock."
    }

    fun rc3ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ RC3 ផ្លូវការ" else "RC3 Active"

    fun rc3ActiveTitle(lang: AppLanguage) = beta4ActiveTitle(lang)

    fun rc3ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC3 — បន្ថែមទម្រង់ Beauty Mode កែបញ្ហាកាមេរ៉ាពេលយប់ កាត់បន្ថយសំឡេងរំខានពណ៌ តុល្យភាពស្រមោល និងការពារពន្លឺខ្លាំងពេក។"
    } else {
        "Official Release Candidate 3 — Beauty Mode (Off/Subtle/Pro + intensity slider), dedicated Night Mode toggle, low-light chroma/luma denoising, shadow color-cast fixes, and steady-hold HUD."
    }

    fun rc4ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ RC4 ផ្លូវការ" else "RC4 Active"

    fun rc4ActiveTitle(lang: AppLanguage) = beta4ActiveTitle(lang)

    fun rc4ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែត្រៀមចេញផ្សាយ RC4 — កែលម្អ CameraX & Quick Review, ប្រៀបធៀបដើម Tap/Hold, រំលឹក Undo/Redo, លុប EXIF ដោយស្ទ្រីម, App Lock និងទំហំប៉ះ 48dp។"
    } else {
        "Official Release Candidate 4 — CameraX & Quick Review polish, dual tap/hold Original compare, bounded undo/redo, streaming EXIF export, App Lock intent guards, and 48dp touch ergonomics."
    }

    // --- Security, Privacy & Frame Wrapping (RC2) ---
    fun securityAndPrivacyHeader(lang: AppLanguage) = if (isKhmer(lang)) {
        "សុវត្ថិភាព និងឯកជនភាព"
    } else {
        "SECURITY & PRIVACY"
    }

    fun securityShieldBadge(lang: AppLanguage) = if (isKhmer(lang)) {
        "ចាក់សោស្ទូឌីយោ"
    } else {
        "Studio Lock"
    }

    fun appLockTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ចាក់សោស្ទូឌីយោ (Biometric / PIN)"
    } else {
        "App Lock (Biometric / Studio PIN)"
    }

    fun appLockSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ទាមទារការផ្ទៀងផ្ទាត់ពេលបើកកម្មវិធីដើម្បីការពាររូបភាព និងគម្រោង"
    } else {
        "Require authentication to unlock your Darkroom workspace and projects"
    }

    fun biometricUnlockTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ដោះសោដោយស្នាមម្រាមដៃ / ផ្ទៃមុខ"
    } else {
        "Biometric & Device Unlock"
    }

    fun biometricUnlockSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ប្រើប្រព័ន្ធ Biometric ឬសោទូរសព្ទ ដោយរក្សាទុកទិន្នន័យក្នុងម៉ាស៊ីន"
    } else {
        "Use OS BiometricPrompt or device credential (on-device verification only)"
    }

    fun lockOnBackgroundTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ចាក់សោស្វ័យប្រវត្តិពេលចាកចេញ"
    } else {
        "Auto-Lock When Backgrounded"
    }

    fun lockOnBackgroundSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ចាក់សោស្ទូឌីយោភ្លាមៗពេលប្ដូរទៅកម្មវិធីផ្សេង ឬបិទអេក្រង់"
    } else {
        "Re-lock studio workspace immediately when switching apps or locking screen"
    }

    fun stripSensitiveExifTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "លុបទិន្នន័យ EXIF & GPS ពេលនាំចេញ"
    } else {
        "Strip Sensitive EXIF & GPS on Export"
    }

    fun stripSensitiveExifSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "សម្អាតទីតាំង GPS និងម៉ាកឧបករណ៍ពីឯកសារ JPEG/Gallery មុនពេលចែករំលែក"
    } else {
        "Scrub APP1 EXIF/XMP & comment markers so exports share zero GPS or device metadata"
    }

    fun studioPinActionTitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "លេខកូដ Studio PIN (៤–៦ ខ្ទង់)"
    } else {
        "Studio PIN Passcode (4–6 digits)"
    }

    fun studioPinConfiguredSub(lang: AppLanguage) = if (isKhmer(lang)) {
        "បានកំណត់ Studio PIN (អ៊ិនគ្រីប PBKDF2-HMAC-SHA256)"
    } else {
        "Studio PIN active · Protected with salted PBKDF2-HMAC-SHA256"
    }

    fun studioPinNotSetSub(lang: AppLanguage) = if (isKhmer(lang)) {
        "មិនទាន់មាន PIN ទេ — ចុចដើម្បីបង្កើត PIN ផ្ទាល់ខ្លួន"
    } else {
        "Not configured — tap to set a custom 4–6 digit Darkroom PIN"
    }

    fun studioPinButtonSet(lang: AppLanguage) = if (isKhmer(lang)) "កំណត់ PIN" else "Set PIN"
    fun studioPinButtonChange(lang: AppLanguage) = if (isKhmer(lang)) "ប្ដូរ PIN" else "Change PIN"

    fun pinSetupTitle(isChange: Boolean, lang: AppLanguage) = if (isKhmer(lang)) {
        if (isChange) "ប្ដូរ Studio PIN" else "កំណត់ Studio PIN"
    } else {
        if (isChange) "Change Studio PIN" else "Set Studio PIN"
    }

    fun pinSetupSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "បញ្ចូលលេខ ៤ ទៅ ៦ ខ្ទង់សម្រាប់ដោះសោ Camma Studio នៅលើឧបករណ៍របស់អ្នក។"
    } else {
        "Choose a 4 to 6 digit numeric PIN stored securely via salted PBKDF2 hash."
    }

    fun pinEntryLabel(lang: AppLanguage) = if (isKhmer(lang)) "លេខកូដ PIN ថ្មី (៤–៦ ខ្ទង់)" else "New PIN (4–6 digits)"
    fun pinConfirmLabel(lang: AppLanguage) = if (isKhmer(lang)) "បញ្ជាក់លេខកូដ PIN" else "Confirm PIN"
    fun pinSaveBtn(lang: AppLanguage) = if (isKhmer(lang)) "រក្សាទុក PIN" else "Save PIN"
    fun pinClearBtn(lang: AppLanguage) = if (isKhmer(lang)) "លុប PIN" else "Clear PIN"
    fun pinLengthError(lang: AppLanguage) = if (isKhmer(lang)) "សូមបញ្ចូលលេខពី ៤ ដល់ ៦ ខ្ទង់" else "Enter 4 to 6 numeric digits"
    fun pinMismatchError(lang: AppLanguage) = if (isKhmer(lang)) "លេខកូដ PIN ទាំងពីរមិនត្រូវគ្នាទេ" else "PIN entries do not match"
    fun pinSavedToast(lang: AppLanguage) = if (isKhmer(lang)) "បានរក្សាទុក Studio PIN និងបើកការចាក់សោ" else "Studio PIN saved & App Lock enabled"
    fun pinClearedToast(lang: AppLanguage) = if (isKhmer(lang)) "បានលុប Studio PIN" else "Studio PIN cleared"
    fun appLockNeedsMethodToast(lang: AppLanguage) = if (isKhmer(lang)) {
        "សូមកំណត់ Studio PIN ឬបើក Biometric ជាមុនសិន"
    } else {
        "Set a Studio PIN or enable device biometrics first"
    }

    fun lockScreenTitle(lang: AppLanguage) = if (isKhmer(lang)) "Camma Studio ត្រូវបានចាក់សោ" else "Camma Studio Locked"
    fun lockScreenSubtitle(lang: AppLanguage) = if (isKhmer(lang)) {
        "ផ្ទៀងផ្ទាត់អត្តសញ្ញាណដើម្បីបន្តកែរូបភាព និងគម្រោង Darkroom"
    } else {
        "Verify to unlock your Darkroom workspace and private edits"
    }
    fun lockScreenUnlockWithBio(lang: AppLanguage) = if (isKhmer(lang)) "ដោះសោដោយ Biometric" else "Unlock with Biometrics"
    fun lockScreenUsePin(lang: AppLanguage) = if (isKhmer(lang)) "ប្រើ Studio PIN" else "Use Studio PIN"
    fun lockScreenWrongPin(remaining: Int, lang: AppLanguage) = if (isKhmer(lang)) {
        "PIN មិនត្រឹមត្រូវ (នៅសល់ $remaining ដង)"
    } else {
        "Incorrect PIN · $remaining attempts left"
    }
    fun lockScreenLockedOut(seconds: Long, lang: AppLanguage) = if (isKhmer(lang)) {
        "សាកល្បងខុសច្រើនដង — សូមរង់ចាំ ${seconds} វិនាទី"
    } else {
        "Too many attempts — try again in ${seconds}s"
    }
    fun lockScreenBioPromptTitle(lang: AppLanguage) = if (isKhmer(lang)) "ដោះសោ Camma Studio" else "Unlock Camma Studio"
    fun lockScreenBioPromptSub(lang: AppLanguage) = if (isKhmer(lang)) {
        "ផ្ទៀងផ្ទាត់ស្នាមម្រាមដៃ ឬផ្ទៃមុខរបស់អ្នក"
    } else {
        "Confirm biometrics or device credential to continue"
    }

    fun updateHttpsVerifiedNote(lang: AppLanguage) = if (isKhmer(lang)) {
        "ផ្ទៀងផ្ទាត់ HTTPS តឹងរ៉ឹង • បិទតំណ HTTP មិនមានសុវត្ថិភាព និង Backup រសើប"
    } else {
        "HTTPS-Only Feed Verified · Cleartext & Private IP Feeds Blocked · Backup Hardened"
    }

    fun exifPrivacyCleanBadge(lang: AppLanguage) = if (isKhmer(lang)) {
        "EXIF សម្អាត GPS"
    } else {
        "EXIF Privacy Clean"
    }

    fun stampFrameMarginHint(lang: AppLanguage) = if (isKhmer(lang)) {
        "អក្សរវែងបត់ដល់ ២ បន្ទាត់ និងប្តូរទំហំស្វ័យប្រវត្តិក្នុងស៊ុម"
    } else {
        "Long labels auto-scale & wrap cleanly up to 2 lines in frame"
    }

    fun playReadinessTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "ភាពរួចរាល់សម្រាប់ Google Play" else "Play & Release Readiness"

    fun playReadinessSub(lang: AppLanguage) = if (isKhmer(lang)) {
        "គ្មានសិទ្ធិដំឡើង APK • Photo Picker • ដំណើរការលើទូរសព្ទ ១០០%"
    } else {
        "No APK install perm · Photo Picker · Zero trackers"
    }

    fun playReadinessSectionHeader(lang: AppLanguage) = if (isKhmer(lang)) {
        "ការផ្ទៀងផ្ទាត់ភាពរួចរាល់ GOOGLE PLAY"
    } else {
        "GOOGLE PLAY & RELEASE READINESS"
    }

    fun playReadinessPassBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "រួចរាល់" else "Verified"

    // --- v1.0.0 Stable Release Strings ---
    fun stable100ActiveBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែ 1.0.0 ផ្លូវការ" else "v1.0.0 Stable"

    fun stable100ActiveTitle(lang: AppLanguage) =
        if (isKhmer(lang)) {
            "កំណែផ្លូវការ៖ v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})"
        } else {
            "Stable Release: v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})"
        }

    fun stable100ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "v1.0.0 • ស្ថិរភាព • រួចរាល់សម្រាប់ Google Play" else "v1.0.0 · Stable · Google Play Ready"

    fun stable100ActiveSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "កំណែ 1.0.0 ផ្លូវការ — តម្រងហ្វីលថ្មី 6 ប្រភេទ, ស៊ុម Editorial ថ្មី 4 ប្រភេទ, ស្ទូឌីយោផ្គុំរូប Collage 7 គំរូ ជាមួយសុវត្ថិភាព EXIF & App Lock ពេញលេញ។"
    } else {
        "Official v1.0.0 Stable release — 6 new signature film looks, 4 editorial studio borders, on-device Collage & Grid Studio with 7 layouts, streaming EXIF privacy, and Play-compliant polish."
    }

    // --- Collage & Grid Studio (v1.0.0) ---
    fun collageCardTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "Collage & ក្រឡា" else "Collage Studio"

    fun collageCardSubtitle(lang: AppLanguage) =
        if (isKhmer(lang)) "ផ្គុំ 2–6 រូប • 7 គំរូ" else "2–6 photos · 7 layouts"

    fun collageModalTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "ស្ទូឌីយោផ្គុំរូប Collage" else "Collage & Grid Studio"

    fun collageModalSubtitle(lang: AppLanguage) =
        if (isKhmer(lang)) "រចនា និងផ្គុំរូបលើឧបករណ៍ ១០០%" else "100% On-Device Multi-Photo Grid"

    fun collagePickPhotos(lang: AppLanguage) =
        if (isKhmer(lang)) "ជ្រើសរើស 2–6 រូប" else "Add Photos (2–6)"

    fun collageEmptyHint(lang: AppLanguage) =
        if (isKhmer(lang)) "ជ្រើសរើសរូបភាព 2 ដល់ 6 ដើម្បីបង្កើត Collage ឬចុចលើក្រឡានីមួយៗដើម្បីបន្ថែម។" else "Pick 2 to 6 photos via Photo Picker, or tap any grid cell to fill it."

    fun collageLayoutLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "គំរូក្រឡា" else "LAYOUT"

    fun collageStyleLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "គម្លាត ស៊ុម និងជ្រុង" else "SPACING, MARGIN & CORNERS"

    fun collageSpacingLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "គម្លាត" else "Spacing"

    fun collageMarginLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "គែមក្រៅ" else "Margin"

    fun collageRadiusLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "កោងជ្រុង" else "Radius"

    fun collageBackgroundLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ពណ៌ផ្ទៃខាងក្រោយ" else "BACKGROUND"

    fun collageLookLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "តម្រងហ្វីលរួម" else "UNIFIED FILM LOOK"

    fun collageSwapHint(lang: AppLanguage) =
        if (isKhmer(lang)) "ចុចរូបទី ១ ហើយចុចរូបទី ២ ដើម្បីប្តូរទីតាំង" else "Tap any photo, then tap another to swap"

    fun collageSelectedHint(index: Int, lang: AppLanguage) =
        if (isKhmer(lang)) "បានជ្រើសរូប #${index + 1} • ចុចរូបផ្សេងដើម្បីប្តូរ" else "Tile #${index + 1} selected · tap another tile to swap"

    fun collageReplaceCell(lang: AppLanguage) =
        if (isKhmer(lang)) "ជំនួស" else "Replace"

    fun collageClearCell(lang: AppLanguage) =
        if (isKhmer(lang)) "ដកចេញ" else "Remove"

    fun collageFitToggle(fitInside: Boolean, lang: AppLanguage) = if (fitInside) {
        if (isKhmer(lang)) "សម (Fit)" else "Fit"
    } else {
        if (isKhmer(lang)) "ពេញ (Fill)" else "Fill"
    }

    fun collageSaveButton(lang: AppLanguage) =
        if (isKhmer(lang)) "រក្សាទុក Collage" else "Save Collage"

    fun collageOpenInEditor(lang: AppLanguage) =
        if (isKhmer(lang)) "កែបន្តក្នុង Editor" else "Edit in Darkroom"

    fun collageSavedStatus(lang: AppLanguage) =
        if (isKhmer(lang)) "បានរក្សាទុក Collage ទៅ Pictures/Camma" else "Collage saved to Pictures/Camma"

    fun collagePanZoomLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ពង្រីក & រំកិល" else "Pan / Zoom"

    fun collagePanZoomHint(index: Int, scale: Float, lang: AppLanguage) =
        if (isKhmer(lang)) {
            "រូប #${index + 1} (${String.format(java.util.Locale.US, "%.1f", scale)}×) • ក្តិច ឬអូសដើម្បីតម្រឹម"
        } else {
            "Tile #${index + 1} (${String.format(java.util.Locale.US, "%.1f", scale)}×) · pinch or drag to frame"
        }

    fun collageResetTile(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណត់ឡើងវិញ" else "Reset"

    fun collageBorderLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ស៊ុមក្រៅ" else "BORDER"

    fun collageBorderStyleName(style: com.example.model.CollageBorderStyle, lang: AppLanguage) = when (style) {
        com.example.model.CollageBorderStyle.NONE -> if (isKhmer(lang)) "គ្មាន" else "None"
        com.example.model.CollageBorderStyle.HAIRLINE -> if (isKhmer(lang)) "បន្ទាត់ស្តើង" else "Hairline"
        com.example.model.CollageBorderStyle.GALLERY_FRAME -> if (isKhmer(lang)) "ស៊ុមវិចិត្រសាល" else "Gallery"
    }

    fun collageFooterLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "កាលបរិច្ឆេទ & ចំណងជើង" else "DATE & CAPTION STAMP"

    fun collageDateStampToggle(lang: AppLanguage) =
        if (isKhmer(lang)) "បង្ហាញកាលបរិច្ឆេទ" else "Date Stamp"

    fun collageCaptionPlaceholder(lang: AppLanguage) =
        if (isKhmer(lang)) "ចំណងជើងខ្លី (ជាជម្រើស)..." else "Optional caption (e.g. Weekend in Phnom Penh)"

    // --- Split-Line Before / After Compare (v1.1.0) ---
    fun splitCompareToggle(lang: AppLanguage) =
        if (isKhmer(lang)) "បំបែកមើល" else "Split"

    fun splitCompareBeforeBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "ដើម" else "BEFORE"

    fun splitCompareAfterBadge(lang: AppLanguage) =
        if (isKhmer(lang)) "កែរួច" else "AFTER"

    fun splitCompareHandleCd(lang: AppLanguage) =
        if (isKhmer(lang)) "អូសដើម្បីប្រៀបធៀបរូបដើម និងរូបកែរួច" else "Drag to compare before and after"

    // --- Preset Favorites & Quick Search (v1.1.0) ---
    fun favoritesChipLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "★ ចូលចិត្ត" else "★ Favorites"

    fun presetSearchPlaceholder(lang: AppLanguage) =
        if (isKhmer(lang)) "ស្វែងរកតម្រងហ្វីល..." else "Search film looks..."

    fun presetSearchEmpty(lang: AppLanguage) =
        if (isKhmer(lang)) "រកមិនឃើញតម្រងដែលត្រូវគ្នាទេ" else "No matching film looks"

    fun presetFavoritesEmpty(lang: AppLanguage) =
        if (isKhmer(lang)) "មិនទាន់មានតម្រងចូលចិត្តទេ • ចុច ★ លើតម្រងណាមួយ" else "No favorites yet · tap ★ on any look"

    fun favoriteToggleCd(isFavorite: Boolean, lang: AppLanguage) = if (isFavorite) {
        if (isKhmer(lang)) "ដកចេញពីចំណូលចិត្ត" else "Remove from favorites"
    } else {
        if (isKhmer(lang)) "បន្ថែមទៅចំណូលចិត្ត" else "Add to favorites"
    }

    fun clearSearchCd(lang: AppLanguage) =
        if (isKhmer(lang)) "សម្អាតការស្វែងរក" else "Clear search"

    // --- Batch Export Film Look Sync & Progress (v1.1.0) ---
    fun batchFilmLookLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "តម្រងហ្វីល" else "Film Look"

    fun batchProgressDetail(completed: Int, total: Int, failed: Int, lang: AppLanguage) =
        if (isKhmer(lang)) {
            if (failed > 0) "កំពុងនាំចេញ $completed/$total • បរាជ័យ $failed" else "កំពុងនាំចេញ $completed/$total"
        } else {
            if (failed > 0) "Exporting $completed of $total · $failed failed" else "Exporting $completed of $total"
        }

    // --- v1.1.0 Active Release & Scheduled v1.1.1 (Jan 1, 2027) Roadmap ---
    fun v110ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបច្ចុប្បន្ន៖ v1.1.0 (Build 2)" else "Active Release: v1.1.0 (Build 2)"

    fun v110ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "v1.1.0 • ស្ថិរភាព • បានដាក់ឱ្យប្រើ" else "v1.1.0 · Stable Feature Update · Live"

    fun v110ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "អេក្រង់ Cinema Darkroom ថ្មី, ពង្រីក & រំកិលរូបក្នុង Collage, ស៊ុម & Gradient, Before/After slider, ★ Favorites & ស្វែងរក, Batch Film Look, សម្អាតកូដចាស់ និងល្បឿនរលូនជាងមុន។"
    } else {
        "Cinema Darkroom aperture launch screen, Collage tile zoom/pan & borders/date stamps, split-line Before/After slider, synced ★ Favorites & search, Batch Film Look export, and safe cleanup with faster frame rendering."
    }

    fun v111ScheduleTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណែបន្ទាប់៖ v1.1.1 (Build 3)" else "Scheduled Release: v1.1.1 (Build 3)"

    fun v111ReleaseDateLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ថ្ងៃទី 01 មករា 2027 • កែលម្អ & ស្ថិរភាព" else "Target: Jan 1, 2027 · Polish & Pro Tools"

    fun v111ScheduleSummary(lang: AppLanguage) = if (isKhmer(lang)) {
        "ចែករំលែក & នាំចូលកញ្ចប់ Preset Pack, ចម្លង/បិទភ្ជាប់ការកែរូបឆ្លងគម្រោង, Blur Mask រាងរង្វង់ & បន្ទាត់ Tilt-Shift, សមាមាត្រផ្ទាល់ខ្លួន & Safe Guides, ជួសជុលផ្ទាំងសារ pop-up/ការបកប្រែ, លុបកូដស្ទួន និងកែលម្អ Blur (អូសចំណុចផ្ដោត, bokeh រលូន, គម្រូ Blur រហ័ស)។"
    } else {
        "Preset Pack import/export sharing, selective Copy/Paste edits across projects, Radial & Linear tilt-shift blur masks, custom aspect ratios with safe-area guides, pop-up text & Khmer localization fixes, duplicate cleanup, and upgraded optical blur with drag-to-focus & quick presets."
    }

    // --- v1.1.1 Preset Packs ---
    fun presetPackExportLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "នាំចេញកញ្ចប់" else "Export Pack"

    fun presetPackImportedStatus(count: Int, skipped: Int, lang: AppLanguage): String = if (isKhmer(lang)) {
        if (skipped > 0) "បាននាំចូល $count តម្រង (រំលង $skipped ស្ទួន)" else "បាននាំចូល $count តម្រងពីកញ្ចប់ Preset Pack!"
    } else {
        if (skipped > 0) "Imported $count presets ($skipped duplicates skipped)" else "Imported $count presets from pack!"
    }

    fun presetPackEmptyError(lang: AppLanguage) =
        if (isKhmer(lang)) "មិនមានតម្រងផ្ទាល់ខ្លួនសម្រាប់នាំចេញទេ" else "No custom presets saved to export yet"

    fun presetPackImportDialogTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "នាំចូលកញ្ចប់ Preset Pack" else "Import Preset Pack"

    fun presetPackImportCountLine(packName: String, count: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) "$packName • $count តម្រង" else "$packName • $count presets"

    fun presetPackImportDuplicatesLine(dupCount: Int, dupSummary: String, lang: AppLanguage): String =
        if (isKhmer(lang)) {
            "រកឃើញឈ្មោះស្ទួន $dupCount៖ $dupSummary"
        } else {
            "$dupCount matching names found: $dupSummary"
        }

    fun presetPackImportKeepBoth(lang: AppLanguage) =
        if (isKhmer(lang)) "រក្សាទុកទាំងពីរ" else "Keep Both"

    fun presetPackImportSkipDupes(lang: AppLanguage) =
        if (isKhmer(lang)) "រំលងឈ្មោះស្ទួន" else "Skip Duplicates"

    fun presetsCountBadge(count: Int, lang: AppLanguage): String =
        if (isKhmer(lang)) "$count តម្រង" else if (count == 1) "1 preset" else "$count presets"

    fun updateLinkOpenErrorToast(lang: AppLanguage): String =
        if (isKhmer(lang)) "មិនអាចបើកតំណអាប់ដេតបានទេ" else "Unable to open update link"

    fun openReleasesPageLabel(lang: AppLanguage): String =
        if (isKhmer(lang)) "បើកទំព័រ Releases" else "Open Releases Page"

    fun galleryOpenErrorToast(lang: AppLanguage): String =
        if (isKhmer(lang)) "មិនអាចបើកកម្មវិធីវិចិត្រសាលបានទេ" else "Could not open gallery app"

    // --- v1.1.1 Recipe Copy & Paste ---
    fun recipeCopyLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ចម្លងរូបមន្ត" else "Copy Edits"

    fun recipePasteLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "បិទភ្ជាប់" else "Paste Edits"

    fun recipeCopiedStatus(source: String, lang: AppLanguage) =
        if (isKhmer(lang)) "បានចម្លងការកែពី «$source»" else "Copied edits from \"$source\""

    fun recipePastedStatus(lang: AppLanguage) =
        if (isKhmer(lang)) "បានបិទភ្ជាប់ការកែរូបភាពរួចរាល់" else "Edits pasted (Undo available)"

    fun recipePasteDialogTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "បិទភ្ជាប់ការកែរូបភាព" else "Paste Copied Edits"

    fun recipePasteAdjustments(lang: AppLanguage) =
        if (isKhmer(lang)) "ការលៃតម្រូវ (Light, Color, Effects)" else "Adjustments (Light, Color, Effects)"

    fun recipePasteFilterLut(lang: AppLanguage) =
        if (isKhmer(lang)) "តម្រងហ្វីល & 3D LUT" else "Film Filter & 3D LUT"

    fun recipePasteColorGrade(lang: AppLanguage) =
        if (isKhmer(lang)) "Color Grade, Curves & HSL" else "Color Grade, Curves & HSL"

    fun recipePasteFramesStamps(lang: AppLanguage) =
        if (isKhmer(lang)) "ស៊ុម ត្រា & Watermark" else "Frame, Stamp & Watermark"

    fun recipePasteApply(lang: AppLanguage) =
        if (isKhmer(lang)) "បិទភ្ជាប់ឥឡូវ" else "Apply Paste"

    // --- v1.1.1 Selective Blur Masks & Quick Presets ---
    fun blurMaskShapeLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "រាង MASK" else "MASK SHAPE"

    fun blurMaskRadial(lang: AppLanguage) =
        if (isKhmer(lang)) "រង្វង់" else "Radial"

    fun blurMaskLinear(lang: AppLanguage) =
        if (isKhmer(lang)) "បន្ទាត់ (Tilt)" else "Linear"

    fun blurMaskAngle(lang: AppLanguage) =
        if (isKhmer(lang)) "មុំបន្ទាត់" else "Band Angle"

    fun blurMaskFeather(lang: AppLanguage) =
        if (isKhmer(lang)) "ភាពស្រទន់គែម" else "Feather"

    fun blurResetFocusLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "កំណត់ផ្ដោតឡើងវិញ" else "Reset Focus"

    fun blurDragFocusHint(lang: AppLanguage) =
        if (isKhmer(lang)) "ចុច ឬ អូសដើម្បីប្ដូរចំណុចផ្ដោត" else "Tap or drag to move focus"

    fun blurPresetsLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "គម្រូរហ័ស" else "QUICK"

    fun blurPresetOff(lang: AppLanguage) =
        if (isKhmer(lang)) "បិទ" else "Off"

    fun blurPresetPortrait(lang: AppLanguage) =
        if (isKhmer(lang)) "រូបបុគ្គល" else "Portrait"

    fun blurPresetTiltShift(lang: AppLanguage) =
        if (isKhmer(lang)) "Tilt-Shift" else "Tilt-Shift"

    fun blurPresetSoftBokeh(lang: AppLanguage) =
        if (isKhmer(lang)) "Bokeh ស្រទន់" else "Soft Bokeh"

    // --- v1.1.1 Custom Aspect Ratio ---
    fun customRatioChip(lang: AppLanguage) =
        if (isKhmer(lang)) "+ ផ្ទាល់ខ្លួន" else "+ Custom"

    fun customRatioDialogTitle(lang: AppLanguage) =
        if (isKhmer(lang)) "សមាមាត្រផ្ទាល់ខ្លួន (W:H)" else "Custom Aspect Ratio (W:H)"

    fun customRatioWidthLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "ទទឹង" else "Width"

    fun customRatioHeightLabel(lang: AppLanguage) =
        if (isKhmer(lang)) "កម្ពស់" else "Height"

    fun customRatioErrorRange(lang: AppLanguage) =
        if (isKhmer(lang)) "សូមបញ្ចូលតម្លៃរវាង 1:5 ដល់ 5:1" else "Enter valid positive numbers (1:5 to 5:1)"

    fun customRatioPreviewLabel(ratioLabel: String, lang: AppLanguage): String =
        if (isKhmer(lang)) "មើលជាមុន៖ $ratioLabel" else "Preview: $ratioLabel"

    fun customRatioSaveApply(lang: AppLanguage) =
        if (isKhmer(lang)) "រក្សាទុក & ប្រើ" else "Save & Apply"

    fun introReleaseBadge(
        versionName: String = com.example.BuildConfig.VERSION_NAME,
        lang: AppLanguage
    ): String = when {
        versionName.equals("1.0.0", ignoreCase = true) || !versionName.contains("-") ->
            if (isKhmer(lang)) "v$versionName • ផ្លូវការ" else "v$versionName • Stable Release"
        versionName.contains("rc.4", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែ RC4 • Camma Studio" else "RC4 • Camma Studio"
        versionName.contains("rc.3", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែ RC3 • Camma Studio" else "RC3 • Camma Studio"
        versionName.contains("rc.2", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែ RC2 • Camma Studio" else "RC2 • Camma Studio"
        versionName.contains("rc.", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែ RC1 • Camma Studio" else "RC1 • Camma Studio"
        versionName.contains("beta.5", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែថ្មី Beta 5 • Camma" else "Beta 5 • Camma Studio"
        versionName.contains("beta.4", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែថ្មី Beta 4 • Camma" else "Beta 4 • Camma Studio"
        versionName.contains("beta.3", ignoreCase = true) ->
            if (isKhmer(lang)) "កំណែថ្មី Beta 3 • Intro" else "Beta 3 • Studio Intro"
        else -> "Camma • v$versionName"
    }

    fun introBeta3Badge(lang: AppLanguage) =
        introReleaseBadge(versionName = com.example.BuildConfig.VERSION_NAME, lang = lang)
}
