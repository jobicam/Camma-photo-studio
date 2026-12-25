package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.R
import com.example.data.ProjectRepository
import com.example.data.SettingsStorageHelper
import com.example.model.AdjustCategory
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.BatchExportState
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraResolutionTier
import com.example.model.CameraWhiteBalance
import com.example.model.CollageState
import com.example.model.ColorGradePreset
import com.example.model.ColorGradeState
import com.example.model.ColorGradeTone
import com.example.model.ColorWheelValue
import com.example.model.CropAspectRatio
import com.example.model.CropGridStyle
import com.example.model.CropRect
import com.example.model.CustomCropRatio
import com.example.model.CurveChannel
import com.example.model.CurvePreset
import com.example.model.CurvesState
import com.example.model.CustomPreset
import com.example.model.ExportFormat
import com.example.model.FilterBrowserMode
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import com.example.model.FrameStyle
import com.example.model.HistogramData
import com.example.model.HslChannelAdjustment
import com.example.model.HslColorChannel
import com.example.model.HslState
import com.example.model.Lut3D
import com.example.model.MotionBlurTarget
import com.example.model.ProjectRecipe
import com.example.model.RecipePasteOptions
import com.example.model.RetouchStroke
import com.example.model.RetouchToolSettings
import com.example.model.RetouchType
import com.example.model.SavedImageInfo
import com.example.model.SavedProject
import com.example.model.SculptMode
import com.example.model.SettingsCategory
import com.example.model.SingleCurve
import com.example.model.SmartEnhanceMode
import com.example.model.SmartEnhanceState
import com.example.model.SmartSceneAnalysisResult
import com.example.model.StampInkColor
import com.example.model.StampPosition
import com.example.model.StampPreset
import com.example.model.StrokePoint
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.model.TransformState
import com.example.model.UpdateStatus
import com.example.model.UserSettings
import com.example.model.WatermarkState
import com.example.processing.AppUpdateChecker
import com.example.processing.BatchExportProcessor
import com.example.processing.BitmapProcessor
import com.example.processing.BuiltInLuts
import com.example.processing.ImageExporter
import com.example.processing.PresetLutImportResult
import com.example.processing.PresetLutRepository
import com.example.processing.PresetPackPreview
import com.example.processing.SmartSceneAnalyzer
import com.example.security.AppLockManager
import com.example.util.AppStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

enum class AppScreen(val label: String) {
    HOME("Home"),
    EDITOR("Editor"),
    SETTINGS("Settings")
}

enum class EditorTab(val label: String) {
    FILTERS("Filters"),
    RETOUCH("Retouch"),
    ADJUST("Adjust"),
    COLOR_GRADE("Grade"),
    CURVES("Curves"),
    HSL("HSL"),
    CROP("Crop"),
    STAMPS("Stamps")
}

enum class PhotoSessionSource {
    SAMPLE_PORTRAIT,
    SAMPLE_LANDSCAPE,
    GALLERY,
    CAMERA
}

data class EditorHistorySnapshot(
    val originalBitmap: Bitmap,
    val workingBitmap: Bitmap,
    val adjustments: AdjustmentState,
    val activePreset: FilterPreset,
    val filterIntensity: Float,
    val colorGrade: ColorGradeState,
    val activeLut: Lut3D?,
    val lutIntensity: Float,
    val curves: CurvesState,
    val hsl: HslState,
    val transform: TransformState,
    val activeFrame: FrameStyle = FrameStyle.NONE,
    val stamp: StudioStampState = StudioStampState(),
    val watermark: WatermarkState = WatermarkState(),
    val smartEnhance: SmartEnhanceState = SmartEnhanceState(),
    val hasRetouchEdits: Boolean = false,
    val hasGeometryEdits: Boolean = false,
    val isMagicEnhanced: Boolean = false
)

data class EditorUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val settings: UserSettings = UserSettings(),
    val cacheSizeDisplay: String = "0 KB",
    val originalBitmap: Bitmap? = null,
    val workingBitmap: Bitmap? = null,
    val displayBitmap: Bitmap? = null,
    val activeTab: EditorTab = EditorTab.FILTERS,
    val activeAdjustCategory: AdjustCategory = AdjustCategory.LIGHT,
    val filterBrowserMode: FilterBrowserMode = FilterBrowserMode.FILTERS,
    val activePreset: FilterPreset = FilterPresets.NONE,
    val filterIntensity: Float = 1.0f,
    val adjustments: AdjustmentState = AdjustmentState(),
    val colorGrade: ColorGradeState = ColorGradeState(),
    val curves: CurvesState = CurvesState(),
    val curvesHistogram: HistogramData? = null,
    val hsl: HslState = HslState(),
    val customPresets: List<CustomPreset> = emptyList(),
    val availableLuts: List<Lut3D> = emptyList(),
    val activeLut: Lut3D? = null,
    val lutIntensity: Float = 1.0f,
    val transform: TransformState = TransformState(),
    val selectedCropRatio: CropAspectRatio = CropAspectRatio.FREE,
    val activeCustomCropRatio: CustomCropRatio? = null,
    val isCropRatioInverted: Boolean = false,
    val pendingCropRect: CropRect = CropRect(),
    val pendingStraightenDegrees: Float = 0f,
    val cropGridStyle: CropGridStyle = CropGridStyle.RULE_OF_THIRDS,
    val activeFrame: FrameStyle = FrameStyle.NONE,
    val stamp: StudioStampState = StudioStampState(),
    // Retouch state
    val activeRetouchTool: RetouchType = RetouchType.SKIN_SMOOTH,
    val brushRadius: Float = RetouchType.SKIN_SMOOTH.defaultRadius,
    val brushIntensity: Float = RetouchType.SKIN_SMOOTH.defaultIntensity,
    val brushHardness: Float = RetouchType.SKIN_SMOOTH.defaultHardness,
    val texturePreserve: Float = 0.30f,
    val sculptMode: SculptMode = SculptMode.PUSH,
    val isEraser: Boolean = false,
    val hasRetouchEdits: Boolean = false,
    val hasGeometryEdits: Boolean = false,
    val isMagicEnhanced: Boolean = false,
    val sessionSource: PhotoSessionSource = PhotoSessionSource.SAMPLE_PORTRAIT,
    val hasEnteredEditor: Boolean = false,
    val lastEditedAtMillis: Long = 0L,
    val recentRetouchPoint: StrokePoint? = null,
    // Compare state
    val isComparing: Boolean = false,
    val isSplitView: Boolean = false,
    val splitRatio: Float = 0.5f,
    // Save & Gallery state
    val showSaveModal: Boolean = false,
    val savedImageInfo: SavedImageInfo? = null,
    val showSaveSuccessModal: Boolean = false,
    // UI state
    val isProcessing: Boolean = false,
    val isDisplayProxy: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val statusMessage: String? = null,
    val statusMessageId: Long = 0L,
    // App Update Checker & Upgrade Migration state (v2.4 - v2.5)
    val updateStatus: UpdateStatus = UpdateStatus.Idle,
    val lastUpdateCheckMillis: Long = 0L,
    val showUpdateDialog: Boolean = false,
    val upgradedFromVersion: String? = null,
    // Major Update v3.0.0-beta.1: Projects Library, Offline Smart Enhance, Watermark, Batch Export & Darkroom Focus
    val currentProjectId: String? = null,
    val currentProjectTitle: String = "",
    val savedProjects: List<SavedProject> = emptyList(),
    val smartEnhance: SmartEnhanceState = SmartEnhanceState(),
    val lastSceneAnalysis: SmartSceneAnalysisResult? = null,
    val watermark: WatermarkState = WatermarkState(),
    val batchExport: BatchExportState = BatchExportState(),
    val showBatchExportModal: Boolean = false,
    val showCollageModal: Boolean = false,
    val collageState: CollageState = CollageState(),
    val isZenFocusMode: Boolean = false,
    val isToolDockCollapsed: Boolean = false,
    val hasCompletedIntro: Boolean = false,
    val areLutsLoaded: Boolean = false,
    val areProjectsLoaded: Boolean = false,
    val isSampleEngineReady: Boolean = false,
    val isCameraOpen: Boolean = false,
    val showEditorPhotoPicker: Boolean = false,
    val settingsCategory: SettingsCategory = SettingsCategory.ALL,
    val isAppLocked: Boolean = false,
    val hasStudioPin: Boolean = false,
    // v1.1.1: Preset Packs & Cross-Project Recipe Clipboard
    val pendingPresetPackPreview: PresetPackPreview? = null,
    val copiedRecipe: ProjectRecipe? = null,
    val copiedRecipeSourceLabel: String? = null,
    val showPasteRecipeDialog: Boolean = false
) {
    val isWorkspaceWarmedUp: Boolean
        get() = areLutsLoaded && areProjectsLoaded && isSampleEngineReady
}

class PhotoEditorViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : AndroidViewModel(application) {

    private companion object {
        const val KEY_CURRENT_SCREEN = "nav_current_screen"
        const val KEY_HAS_COMPLETED_INTRO = "nav_has_completed_intro"
        const val KEY_IS_CAMERA_OPEN = "nav_is_camera_open"
        const val KEY_SHOW_EDITOR_PICKER = "nav_show_editor_picker"
        const val KEY_HAS_ENTERED_EDITOR = "nav_has_entered_editor"
    }

    private val prefs = application.getSharedPreferences("camma_settings_prefs", Context.MODE_PRIVATE)
    private val versionPrefs = application.getSharedPreferences("camma_version_prefs", Context.MODE_PRIVATE)
    private val initialSettings = loadSettings()
    private val initialHasStudioPin = AppLockManager.hasStudioPin(application)
    private val initialShouldLock = initialSettings.appLockEnabled && (
        initialHasStudioPin ||
            (initialSettings.biometricUnlockEnabled && AppLockManager.canUseSystemUnlock(application))
        )
    private val initialStampLabel = prefs.getString("stamp_saved_label", StudioStampState.DEFAULT_STAMP_LABEL)
        ?.takeIf { it.isNotBlank() } ?: StudioStampState.DEFAULT_STAMP_LABEL
    private val restoredScreen = savedStateHandle.get<String>(KEY_CURRENT_SCREEN)
        ?.let { name -> AppScreen.values().firstOrNull { it.name == name } }
        ?: AppScreen.HOME
    private val restoredIntroCompleted = savedStateHandle.get<Boolean>(KEY_HAS_COMPLETED_INTRO) ?: false
    private val restoredCameraOpen = savedStateHandle.get<Boolean>(KEY_IS_CAMERA_OPEN) ?: false
    private val restoredEditorPicker = savedStateHandle.get<Boolean>(KEY_SHOW_EDITOR_PICKER) ?: false
    private val restoredEnteredEditor = savedStateHandle.get<Boolean>(KEY_HAS_ENTERED_EDITOR) ?: false
    private val _uiState = MutableStateFlow(
        EditorUiState(
            currentScreen = restoredScreen,
            settings = initialSettings,
            cropGridStyle = initialSettings.defaultCropGridStyle,
            stamp = StudioStampState(label = initialStampLabel),
            hasEnteredEditor = restoredEnteredEditor,
            hasCompletedIntro = restoredIntroCompleted,
            isCameraOpen = restoredCameraOpen,
            showEditorPhotoPicker = restoredEditorPicker,
            lastUpdateCheckMillis = prefs.getLong("last_update_check_ms", 0L),
            upgradedFromVersion = migrateFromOlderVersionIfNeeded(application),
            isAppLocked = initialShouldLock,
            hasStudioPin = initialHasStudioPin
        )
    )
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private fun syncSavedNavigationState(state: EditorUiState) {
        savedStateHandle[KEY_CURRENT_SCREEN] = state.currentScreen.name
        savedStateHandle[KEY_HAS_COMPLETED_INTRO] = state.hasCompletedIntro
        savedStateHandle[KEY_IS_CAMERA_OPEN] = state.isCameraOpen
        savedStateHandle[KEY_SHOW_EDITOR_PICKER] = state.showEditorPhotoPicker
        savedStateHandle[KEY_HAS_ENTERED_EDITOR] = state.hasEnteredEditor
    }

    private val undoStack = mutableListOf<EditorHistorySnapshot>()
    private val redoStack = mutableListOf<EditorHistorySnapshot>()

    private var renderJob: Job? = null
    private var enhanceJob: Job? = null
    private var histogramJob: Job? = null
    private var photoLoadJob: Job? = null
    private var lastHistogramBitmap: Bitmap? = null
    private var previewWorkingBitmap: Bitmap? = null
    private var previewWorkingSource: Bitmap? = null
    private var updateCheckJob: Job? = null
    private var batchJob: Job? = null
    private var autoDraftJob: Job? = null
    private var sceneAnalyzeJob: Job? = null
    private val projectRepository = ProjectRepository(application)
    private val bitmapMutex = Mutex()
    private var continuousEditSnapshotted = false
    private var suppressNextBackgroundLockFlag = false
    private val retouchToolSettings = mutableMapOf<RetouchType, RetouchToolSettings>()

    init {
        // Pre-load default sample photo and saved custom presets/LUTs immediately
        loadSamplePhoto(isPortrait = true, autoNavigate = false)
        loadPresetsAndLuts()
        viewModelScope.launch {
            try {
                projectRepository.projectsFlow.collect { projects ->
                    _uiState.update {
                        it.copy(
                            savedProjects = projects,
                            areProjectsLoaded = true
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update { it.copy(areProjectsLoaded = true) }
            }
        }
        // Stagger non-critical startup work so initial UI frame and sample decode stay responsive
        viewModelScope.launch {
            delay(450L)
            calculateCacheSize()
            if (_uiState.value.settings.autoCheckUpdates) {
                delay(650L)
                checkForUpdates(openDialog = false)
            }
        }
    }

    private fun loadPresetsAndLuts() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx = getApplication<Application>()
                val presets = PresetLutRepository.loadCustomPresets(ctx)
                val luts = PresetLutRepository.loadAllLuts(ctx)
                _uiState.update {
                    it.copy(
                        customPresets = presets,
                        availableLuts = luts,
                        areLutsLoaded = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update { it.copy(areLutsLoaded = true) }
            }
        }
    }

    private fun migrateFromOlderVersionIfNeeded(application: Application): String? {
        val currentCode = com.example.BuildConfig.VERSION_CODE
        val currentName = com.example.BuildConfig.VERSION_NAME
        val lastMigratedCode = prefs.getInt("last_migrated_version_code", 0)
        val lastSeenRaw = versionPrefs.getString("last_seen_version", "").orEmpty()
        var recordedFrom = versionPrefs.getString("upgraded_from_version", null)

        val previousVersionFromSeen = lastSeenRaw
            .substringBefore('+')
            .trim()
            .takeIf { it.isNotEmpty() && lastSeenRaw != "$currentName+$currentCode" && it != currentName }

        if (previousVersionFromSeen != null) {
            recordedFrom = previousVersionFromSeen
            versionPrefs.edit().putString("upgraded_from_version", previousVersionFromSeen).apply()
        }

        if (lastMigratedCode in 1 until currentCode || (lastMigratedCode > 0 && previousVersionFromSeen != null)) {
            // Preserve user settings while safely sanitizing legacy ranges & stale temp cache
            val clampedQuality = prefs.getInt("jpeg_quality", 95).coerceIn(70, 100)
            val safeMaxRes = prefs.getInt("max_resolution", 2048).coerceIn(1200, 4096)
            prefs.edit()
                .putInt("jpeg_quality", clampedQuality)
                .putInt("max_resolution", safeMaxRes)
                .putInt("last_migrated_version_code", currentCode)
                .apply()

            runCatching {
                val imgCache = File(application.cacheDir, "images")
                if (imgCache.exists()) {
                    imgCache.deleteRecursively()
                }
            }
        } else if (lastMigratedCode == 0) {
            prefs.edit().putInt("last_migrated_version_code", currentCode).apply()
        }

        return recordedFrom?.takeIf { it != currentName }
    }

    private fun loadSettings(): UserSettings = SettingsStorageHelper.load(prefs, getApplication())

    private fun persistSettings(s: UserSettings) = SettingsStorageHelper.persist(prefs, s)

    fun selectSettingsCategory(category: SettingsCategory) {
        _uiState.update { it.copy(settingsCategory = category) }
    }

    fun openSettings(category: SettingsCategory = SettingsCategory.ALL) {
        _uiState.update { it.copy(settingsCategory = category) }
        navigateTo(AppScreen.SETTINGS)
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { state ->
            val enteringEditor = screen == AppScreen.EDITOR
            val updated = state.copy(
                currentScreen = screen,
                hasEnteredEditor = state.hasEnteredEditor || enteringEditor,
                lastEditedAtMillis = if (enteringEditor && state.lastEditedAtMillis == 0L) {
                    System.currentTimeMillis()
                } else {
                    state.lastEditedAtMillis
                }
            )
            syncSavedNavigationState(updated)
            updated
        }
        if (screen == AppScreen.SETTINGS) {
            calculateCacheSize()
        } else if (screen == AppScreen.EDITOR && _uiState.value.activeTab == EditorTab.CURVES) {
            refreshCurvesHistogramIfNeeded()
        }
    }

    fun completeIntro() {
        _uiState.update { state ->
            if (state.hasCompletedIntro) {
                state
            } else {
                val updated = state.copy(hasCompletedIntro = true)
                syncSavedNavigationState(updated)
                updated
            }
        }
    }

    fun openCamera() {
        _uiState.update { state ->
            val updated = state.copy(isCameraOpen = true, showEditorPhotoPicker = false)
            syncSavedNavigationState(updated)
            updated
        }
    }

    fun closeCamera() {
        _uiState.update { state ->
            val updated = state.copy(isCameraOpen = false)
            syncSavedNavigationState(updated)
            updated
        }
    }

    fun openEditorPhotoPicker() {
        _uiState.update { state ->
            val updated = state.copy(showEditorPhotoPicker = true)
            syncSavedNavigationState(updated)
            updated
        }
    }

    fun closeEditorPhotoPicker() {
        _uiState.update { state ->
            val updated = state.copy(showEditorPhotoPicker = false)
            syncSavedNavigationState(updated)
            updated
        }
    }

    fun updateSettings(update: (UserSettings) -> UserSettings) {
        val updated = update(_uiState.value.settings)
        val normalized = updated.copy(
            editorTabOrder = UserSettings.normalizeTabOrder(updated.editorTabOrder),
            updateFeedUrl = AppUpdateChecker.resolveEffectiveFeedUrl(updated.updateFeedUrl)
        )
        persistSettings(normalized)
        _uiState.update {
            it.copy(
                settings = normalized,
                cropGridStyle = if (updated.defaultCropGridStyle != _uiState.value.settings.defaultCropGridStyle) {
                    normalized.defaultCropGridStyle
                } else {
                    it.cropGridStyle
                }
            )
        }
    }

    fun toggleFavoritePreset(presetId: String) {
        if (presetId.isBlank() || presetId == FilterPresets.NONE.id) return
        updateSettings { cur ->
            val updated = cur.favoritePresetIds.toMutableSet()
            if (!updated.add(presetId)) {
                updated.remove(presetId)
            }
            cur.copy(favoritePresetIds = updated)
        }
    }

    fun moveEditorTab(tab: EditorTab, delta: Int) {
        if (delta == 0) return
        val currentOrder = UserSettings.normalizeTabOrder(_uiState.value.settings.editorTabOrder).toMutableList()
        val index = currentOrder.indexOf(tab)
        if (index == -1) return
        val targetIndex = (index + delta).coerceIn(0, currentOrder.lastIndex)
        if (targetIndex == index) return
        currentOrder.removeAt(index)
        currentOrder.add(targetIndex, tab)
        updateSettings { it.copy(editorTabOrder = currentOrder) }
    }

    fun resetEditorTabOrder() {
        val lang = _uiState.value.settings.appLanguage
        updateSettings { it.copy(editorTabOrder = UserSettings.DEFAULT_EDITOR_TAB_ORDER) }
        _uiState.update { it.copy(statusMessage = AppStrings.statusTabOrderReset(lang)) }
    }

    fun resetAllSettingsToDefaults() {
        val defaults = UserSettings(
            cameraStamp = StudioStampState.defaultCameraShotOnStamp(
                enabled = false,
                context = getApplication()
            )
        )
        AppLockManager.clearStudioPin(getApplication())
        persistSettings(defaults)
        _uiState.update {
            it.copy(
                settings = defaults,
                cropGridStyle = defaults.defaultCropGridStyle,
                isAppLocked = false,
                hasStudioPin = false,
                statusMessage = AppStrings.statusSettingsReset(defaults.appLanguage)
            )
        }
    }

    fun suppressNextBackgroundLock() {
        suppressNextBackgroundLockFlag = true
    }

    fun clearBackgroundLockSuppression() {
        suppressNextBackgroundLockFlag = false
    }

    fun unlockStudio() {
        _uiState.update { it.copy(isAppLocked = false) }
    }

    fun lockStudioIfEnabled() {
        if (suppressNextBackgroundLockFlag) {
            suppressNextBackgroundLockFlag = false
            return
        }
        val state = _uiState.value
        val s = state.settings
        if (!s.appLockEnabled || !s.lockOnBackground) return
        val app = getApplication<Application>()
        val hasMethod = AppLockManager.hasStudioPin(app) ||
            (s.biometricUnlockEnabled && AppLockManager.canUseSystemUnlock(app))
        if (hasMethod) {
            _uiState.update { it.copy(isAppLocked = true) }
        }
    }

    fun setStudioPin(pin: String): Boolean {
        val app = getApplication<Application>()
        val lang = _uiState.value.settings.appLanguage
        if (!AppLockManager.setStudioPin(app, pin)) return false
        updateSettings { it.copy(appLockEnabled = true) }
        _uiState.update {
            it.copy(
                hasStudioPin = true,
                isAppLocked = false,
                statusMessage = AppStrings.pinSavedToast(lang)
            )
        }
        return true
    }

    fun clearStudioPin() {
        val app = getApplication<Application>()
        val lang = _uiState.value.settings.appLanguage
        AppLockManager.clearStudioPin(app)
        val canBio = _uiState.value.settings.biometricUnlockEnabled && AppLockManager.canUseSystemUnlock(app)
        if (!canBio && _uiState.value.settings.appLockEnabled) {
            updateSettings { it.copy(appLockEnabled = false) }
        }
        _uiState.update {
            it.copy(
                hasStudioPin = false,
                isAppLocked = false,
                statusMessage = AppStrings.pinClearedToast(lang)
            )
        }
    }

    fun setAppLockEnabled(enabled: Boolean): Boolean {
        val app = getApplication<Application>()
        val s = _uiState.value.settings
        val lang = s.appLanguage
        if (!enabled) {
            updateSettings { it.copy(appLockEnabled = false) }
            _uiState.update { it.copy(isAppLocked = false) }
            return true
        }
        val hasPin = AppLockManager.hasStudioPin(app)
        val canBio = s.biometricUnlockEnabled && AppLockManager.canUseSystemUnlock(app)
        if (!hasPin && !canBio) {
            _uiState.update { it.copy(statusMessage = AppStrings.appLockNeedsMethodToast(lang)) }
            return false
        }
        updateSettings { it.copy(appLockEnabled = true) }
        return true
    }

    fun checkForUpdates(openDialog: Boolean = true) {
        updateCheckJob?.cancel()
        _uiState.update {
            it.copy(
                updateStatus = UpdateStatus.Checking,
                showUpdateDialog = if (openDialog) true else it.showUpdateDialog
            )
        }
        val feedUrl = AppUpdateChecker.resolveEffectiveFeedUrl(_uiState.value.settings.updateFeedUrl)
        updateCheckJob = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                AppUpdateChecker.checkForUpdate(getApplication(), feedUrl)
            }
            val checkedAt = System.currentTimeMillis()
            prefs.edit().putLong("last_update_check_ms", checkedAt).apply()
            _uiState.update { state ->
                val shouldSurface = openDialog || result is UpdateStatus.UpdateAvailable
                state.copy(
                    updateStatus = result,
                    lastUpdateCheckMillis = checkedAt,
                    showUpdateDialog = shouldSurface || state.showUpdateDialog
                )
            }
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun clearCache() {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cacheDir = getApplication<Application>().cacheDir
                cacheDir.deleteRecursively()
                cacheDir.mkdirs()
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            cacheSizeDisplay = "0 KB",
                            statusMessage = AppStrings.statusCacheCleared(lang)
                        )
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(statusMessage = AppStrings.statusCacheClearFailed(lang)) }
                }
            }
        }
    }

    fun calculateCacheSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val cacheDir = getApplication<Application>().cacheDir
            val size = getFolderSize(cacheDir)
            val display = formatFileSize(size)
            withContext(Dispatchers.Main) {
                _uiState.update { it.copy(cacheSizeDisplay = display) }
            }
        }
    }

    private fun getFolderSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        var length = 0L
        file.listFiles()?.forEach { child ->
            length += getFolderSize(child)
        }
        return length
    }

    private fun formatFileSize(size: Long): String {
        return when {
            size <= 0 -> "0 KB"
            size < 1024 * 1024 -> "${(size / 1024).coerceAtLeast(1)} KB"
            else -> String.format(java.util.Locale.US, "%.1f MB", size / (1024.0 * 1024.0))
        }
    }

    fun loadSamplePhoto(
        isPortrait: Boolean,
        autoNavigate: Boolean = true,
        initialTab: EditorTab = EditorTab.FILTERS
    ) {
        photoLoadJob?.cancel()
        photoLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                val result = withContext(Dispatchers.IO) {
                    val res = getApplication<Application>().resources
                    val resId = if (isPortrait) R.drawable.sample_portrait else R.drawable.sample_landscape
                    val maxDim = _uiState.value.settings.maxResolution
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeResource(res, resId, boundsOpts)
                    val sampleSize = BitmapProcessor.computeSampleSize(
                        boundsOpts.outWidth,
                        boundsOpts.outHeight,
                        maxDim
                    )
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    val rawBmp = BitmapFactory.decodeResource(res, resId, decodeOpts)
                    if (rawBmp != null) {
                        val scaled = BitmapProcessor.downscaleIfNeeded(rawBmp, maxDim)
                        if (scaled !== rawBmp && !rawBmp.isRecycled) {
                            rawBmp.recycle()
                        }
                        scaled
                    } else {
                        null
                    }
                }
                ensureActive()
                if (result != null) {
                    setNewInitialBitmap(
                        bitmap = result,
                        autoNavigate = autoNavigate,
                        initialTab = initialTab,
                        sessionSource = if (isPortrait) PhotoSessionSource.SAMPLE_PORTRAIT else PhotoSessionSource.SAMPLE_LANDSCAPE
                    )
                }
                _uiState.update { it.copy(isSampleEngineReady = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _uiState.update { it.copy(isSampleEngineReady = true) }
            } finally {
                _uiState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun loadFromUri(uri: Uri) {
        photoLoadJob?.cancel()
        photoLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                val loaded = withContext(Dispatchers.IO) {
                    val context = getApplication<Application>()
                    val maxDim = _uiState.value.settings.maxResolution
                    val exifOrientation = runCatching {
                        context.contentResolver.openInputStream(uri)?.use { exifStream ->
                            ExifInterface(exifStream).getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                        }
                    }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { boundsStream ->
                        BitmapFactory.decodeStream(boundsStream, null, boundsOpts)
                    }
                    val sampleSize = BitmapProcessor.computeSampleSize(
                        boundsOpts.outWidth,
                        boundsOpts.outHeight,
                        maxDim
                    )
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    val rawBmp = context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    }

                    if (rawBmp != null) {
                        val orientedBmp = applyExifOrientation(rawBmp, exifOrientation)
                        val scaled = BitmapProcessor.downscaleIfNeeded(orientedBmp, maxDim)
                        if (scaled !== orientedBmp && !orientedBmp.isRecycled) {
                            orientedBmp.recycle()
                        }
                        scaled
                    } else {
                        null
                    }
                }
                if (loaded != null) {
                    setNewInitialBitmap(
                        bitmap = loaded,
                        autoNavigate = true,
                        sessionSource = PhotoSessionSource.GALLERY
                    )
                } else {
                    val lang = _uiState.value.settings.appLanguage
                    _uiState.update { it.copy(statusMessage = AppStrings.statusLoadFailed(lang)) }
                }
            } catch (e: Exception) {
                val lang = _uiState.value.settings.appLanguage
                _uiState.update { it.copy(statusMessage = "${AppStrings.statusLoadFailed(lang)}: ${e.localizedMessage}") }
            } finally {
                _uiState.update { it.copy(isProcessing = false) }
            }
        }
    }

    private fun applyExifOrientation(source: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return source
        }
        return try {
            val rotated = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
            if (rotated !== source && !source.isRecycled) {
                source.recycle()
            }
            rotated
        } catch (_: Exception) {
            source
        }
    }

    fun loadCapturedBitmap(
        bitmap: Bitmap,
        initialPreset: FilterPreset = FilterPresets.NONE,
        initialFilterIntensity: Float = 1.0f,
        initialStamp: StudioStampState = StudioStampState()
    ) {
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return
        photoLoadJob?.cancel()
        photoLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                var loaded = withContext(Dispatchers.Default) {
                    val settings = _uiState.value.settings
                    val maxDim = maxOf(settings.maxResolution, settings.cameraResolutionTier.maxDimension)
                    try {
                        BitmapProcessor.downscaleIfNeeded(bitmap, maxDim)
                    } catch (_: OutOfMemoryError) {
                        System.gc()
                        BitmapProcessor.downscaleIfNeeded(bitmap, minOf(maxDim, 1600))
                    }
                }
                ensureActive()
                if (loaded.isRecycled) return@launch
                if (loaded !== bitmap && !bitmap.isRecycled) {
                    bitmap.recycle()
                }
                if (initialStamp.hasVisibleEffect && initialStamp.label.isNotBlank()) {
                    prefs.edit().putString(
                        "stamp_saved_label",
                        initialStamp.label.trim().take(StudioStampState.MAX_CUSTOM_STAMP_LABEL_CHARS)
                    ).apply()
                }
                try {
                    setNewInitialBitmap(
                        bitmap = loaded,
                        autoNavigate = true,
                        initialPreset = initialPreset,
                        initialFilterIntensity = initialFilterIntensity,
                        initialStamp = initialStamp,
                        sessionSource = PhotoSessionSource.CAMERA
                    )
                } catch (_: OutOfMemoryError) {
                    System.gc()
                    val fallback = withContext(Dispatchers.Default) {
                        BitmapProcessor.downscaleIfNeeded(loaded, 1600)
                    }
                    if (fallback !== loaded && !loaded.isRecycled) {
                        loaded.recycle()
                    }
                    loaded = fallback
                    setNewInitialBitmap(
                        bitmap = loaded,
                        autoNavigate = true,
                        initialPreset = initialPreset,
                        initialFilterIntensity = initialFilterIntensity,
                        initialStamp = initialStamp,
                        sessionSource = PhotoSessionSource.CAMERA
                    )
                }
                if (initialPreset != FilterPresets.NONE || initialStamp.hasVisibleEffect) {
                    triggerRender()
                }
            } catch (_: OutOfMemoryError) {
                val lang = _uiState.value.settings.appLanguage
                _uiState.update { it.copy(statusMessage = AppStrings.cameraCaptureFailed(lang, "Low memory")) }
            } finally {
                _uiState.update { it.copy(isProcessing = false) }
            }
        }
    }

    suspend fun saveCameraCaptureDirectly(
        bitmap: Bitmap,
        preset: FilterPreset,
        intensity: Float,
        stamp: StudioStampState
    ): Result<SavedImageInfo> {
        val currentSettings = _uiState.value.settings
        val lang = currentSettings.appLanguage
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) {
            val err = IllegalStateException("Captured bitmap unavailable")
            _uiState.update { it.copy(statusMessage = AppStrings.statusSaveFailed(lang, err.localizedMessage)) }
            return Result.failure(err)
        }
        val rendered = withContext(Dispatchers.Default) {
            val hasFilter = preset != FilterPresets.NONE && intensity > 0.01f
            if (!hasFilter && !stamp.hasVisibleEffect) {
                bitmap
            } else {
                BitmapProcessor.renderAdjustments(
                    source = bitmap,
                    adjustments = AdjustmentState(),
                    preset = preset,
                    filterIntensity = intensity,
                    stamp = stamp
                )
            }
        }
        return try {
            val format = if (currentSettings.exportFormat == ExportFormat.PNG) {
                Bitmap.CompressFormat.PNG
            } else {
                Bitmap.CompressFormat.JPEG
            }
            val result = ImageExporter.saveToGallery(
                context = getApplication(),
                bitmap = rendered,
                customFilename = null,
                format = format,
                quality = currentSettings.jpegQuality.coerceAtLeast(96),
                targetMaxDimension = currentSettings.cameraResolutionTier.maxDimension,
                stripSensitiveExif = currentSettings.stripSensitiveExif
            )
            result.onSuccess {
                _uiState.update { it.copy(statusMessage = AppStrings.cameraSavedDirectToast(lang)) }
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = AppStrings.statusSaveFailed(lang, err.localizedMessage)) }
            }
            result
        } finally {
            if (rendered !== bitmap && !rendered.isRecycled) {
                rendered.recycle()
            }
        }
    }

    private fun setNewInitialBitmap(
        bitmap: Bitmap,
        autoNavigate: Boolean = true,
        initialPreset: FilterPreset = FilterPresets.NONE,
        initialFilterIntensity: Float = 1.0f,
        initialTab: EditorTab = EditorTab.FILTERS,
        initialStamp: StudioStampState = StudioStampState(),
        sessionSource: PhotoSessionSource = PhotoSessionSource.SAMPLE_PORTRAIT
    ) {
        if (bitmap.isRecycled) return
        renderJob?.cancel()
        enhanceJob?.cancel()
        sceneAnalyzeJob?.cancel()
        histogramJob?.cancel()
        SmartSceneAnalyzer.invalidateCache()
        lastHistogramBitmap = null
        previewWorkingBitmap = null
        previewWorkingSource = null
        undoStack.clear()
        redoStack.clear()
        continuousEditSnapshotted = false
        val copyBmp = bitmap.copy(Bitmap.Config.ARGB_8888, true) ?: bitmap
        val lang = _uiState.value.settings.appLanguage
        val now = System.currentTimeMillis()
        _uiState.update {
            val updated = it.copy(
                originalBitmap = bitmap,
                workingBitmap = copyBmp,
                displayBitmap = copyBmp,
                isDisplayProxy = false,
                activeTab = initialTab,
                activeAdjustCategory = AdjustCategory.LIGHT,
                activePreset = initialPreset,
                filterIntensity = initialFilterIntensity.coerceIn(0f, 1f),
                adjustments = AdjustmentState(),
                colorGrade = ColorGradeState(),
                activeLut = null,
                lutIntensity = 1.0f,
                curves = CurvesState(),
                curvesHistogram = null,
                hsl = HslState(),
                transform = TransformState(),
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = null,
                isCropRatioInverted = false,
                pendingCropRect = CropRect(),
                pendingStraightenDegrees = 0f,
                activeFrame = FrameStyle.NONE,
                stamp = if (initialStamp.hasVisibleEffect) {
                    initialStamp
                } else {
                    StudioStampState(
                        style = StudioStampStyle.NONE,
                        label = prefs.getString("stamp_saved_label", StudioStampState.DEFAULT_STAMP_LABEL)
                            ?.takeIf { t -> t.isNotBlank() }
                            ?: StudioStampState.DEFAULT_STAMP_LABEL
                    )
                },
                watermark = WatermarkState(),
                smartEnhance = SmartEnhanceState(),
                lastSceneAnalysis = null,
                currentProjectId = null,
                currentProjectTitle = "",
                isZenFocusMode = false,
                isToolDockCollapsed = false,
                hasRetouchEdits = false,
                hasGeometryEdits = false,
                isMagicEnhanced = false,
                sessionSource = sessionSource,
                hasEnteredEditor = if (autoNavigate) true else it.hasEnteredEditor,
                lastEditedAtMillis = if (autoNavigate) now else it.lastEditedAtMillis,
                isEraser = false,
                isSplitView = false,
                isComparing = false,
                canUndo = false,
                canRedo = false,
                isCameraOpen = if (autoNavigate) false else it.isCameraOpen,
                showEditorPhotoPicker = if (autoNavigate) false else it.showEditorPhotoPicker,
                currentScreen = if (autoNavigate) AppScreen.EDITOR else it.currentScreen,
                statusMessage = if (autoNavigate) AppStrings.statusPhotoReady(lang) else null
            )
            syncSavedNavigationState(updated)
            updated
        }
        if (initialTab == EditorTab.CURVES) {
            refreshCurvesHistogramIfNeeded()
        }
        analyzeCurrentSceneAsync(bitmap)
    }

    fun beginContinuousEdit() {
        if (!continuousEditSnapshotted) {
            pushHistory(isBitmapMutated = false)
            continuousEditSnapshotted = true
        }
    }

    fun finishContinuousEdit() {
        continuousEditSnapshotted = false
        triggerRender(coalesce = false, forceFullRes = true)
    }

    fun finishContinuousEditIfProxy() {
        if (continuousEditSnapshotted || _uiState.value.isDisplayProxy) {
            finishContinuousEdit()
        }
    }

    private fun pushHistory(isBitmapMutated: Boolean = false) {
        val state = _uiState.value
        val original = state.originalBitmap ?: return
        val working = state.workingBitmap ?: return
        val snapshot = EditorHistorySnapshot(
            originalBitmap = original,
            workingBitmap = if (isBitmapMutated) working.copy(Bitmap.Config.ARGB_8888, true) else working,
            adjustments = state.adjustments,
            activePreset = state.activePreset,
            filterIntensity = state.filterIntensity,
            colorGrade = state.colorGrade,
            activeLut = state.activeLut,
            lutIntensity = state.lutIntensity,
            curves = state.curves,
            hsl = state.hsl,
            transform = state.transform,
            activeFrame = state.activeFrame,
            stamp = state.stamp,
            watermark = state.watermark,
            smartEnhance = state.smartEnhance,
            hasRetouchEdits = state.hasRetouchEdits,
            hasGeometryEdits = state.hasGeometryEdits,
            isMagicEnhanced = state.isMagicEnhanced
        )
        undoStack.add(snapshot)
        if (undoStack.size > 10) {
            undoStack.removeAt(0)
        }
        // Cap distinct working bitmaps retained in undo stack to avoid OOM on long retouch streaks
        while (undoStack.size > 1) {
            val distinctWorkingCount = undoStack.asSequence()
                .map { System.identityHashCode(it.workingBitmap) }
                .distinct()
                .count()
            if (distinctWorkingCount > 5) {
                undoStack.removeAt(0)
            } else {
                break
            }
        }
        redoStack.clear()
        _uiState.update {
            it.copy(
                canUndo = true,
                canRedo = false,
                lastEditedAtMillis = System.currentTimeMillis()
            )
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        continuousEditSnapshotted = false
        enhanceJob?.cancel()
        sceneAnalyzeJob?.cancel()
        histogramJob?.cancel()
        val currentState = _uiState.value
        val currentOriginal = currentState.originalBitmap ?: return
        val currentWorking = currentState.workingBitmap ?: return

        val redoSnapshot = EditorHistorySnapshot(
            originalBitmap = currentOriginal,
            workingBitmap = currentWorking,
            adjustments = currentState.adjustments,
            activePreset = currentState.activePreset,
            filterIntensity = currentState.filterIntensity,
            colorGrade = currentState.colorGrade,
            activeLut = currentState.activeLut,
            lutIntensity = currentState.lutIntensity,
            curves = currentState.curves,
            hsl = currentState.hsl,
            transform = currentState.transform,
            activeFrame = currentState.activeFrame,
            stamp = currentState.stamp,
            watermark = currentState.watermark,
            smartEnhance = currentState.smartEnhance,
            hasRetouchEdits = currentState.hasRetouchEdits,
            hasGeometryEdits = currentState.hasGeometryEdits,
            isMagicEnhanced = currentState.isMagicEnhanced
        )
        redoStack.add(redoSnapshot)
        if (redoStack.size > 10) {
            redoStack.removeAt(0)
        }
        while (redoStack.size > 1) {
            val distinctRedoWorkingCount = redoStack.asSequence()
                .map { System.identityHashCode(it.workingBitmap) }
                .distinct()
                .count()
            if (distinctRedoWorkingCount > 5) {
                redoStack.removeAt(0)
            } else {
                break
            }
        }

        val previous = undoStack.removeAt(undoStack.lastIndex)
        previewWorkingBitmap = null
        previewWorkingSource = null
        _uiState.update {
            it.copy(
                originalBitmap = previous.originalBitmap,
                workingBitmap = previous.workingBitmap,
                adjustments = previous.adjustments,
                activePreset = previous.activePreset,
                filterIntensity = previous.filterIntensity,
                colorGrade = previous.colorGrade,
                activeLut = previous.activeLut,
                lutIntensity = previous.lutIntensity,
                curves = previous.curves,
                hsl = previous.hsl,
                transform = previous.transform,
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = null,
                isCropRatioInverted = false,
                pendingCropRect = CropRect(),
                pendingStraightenDegrees = 0f,
                activeFrame = previous.activeFrame,
                stamp = previous.stamp,
                watermark = previous.watermark,
                smartEnhance = previous.smartEnhance,
                hasRetouchEdits = previous.hasRetouchEdits,
                hasGeometryEdits = previous.hasGeometryEdits,
                isMagicEnhanced = previous.isMagicEnhanced,
                lastEditedAtMillis = System.currentTimeMillis(),
                canUndo = undoStack.isNotEmpty(),
                canRedo = true
            )
        }
        triggerRender()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        continuousEditSnapshotted = false
        enhanceJob?.cancel()
        sceneAnalyzeJob?.cancel()
        histogramJob?.cancel()
        val currentState = _uiState.value
        val currentOriginal = currentState.originalBitmap ?: return
        val currentWorking = currentState.workingBitmap ?: return

        val undoSnapshot = EditorHistorySnapshot(
            originalBitmap = currentOriginal,
            workingBitmap = currentWorking,
            adjustments = currentState.adjustments,
            activePreset = currentState.activePreset,
            filterIntensity = currentState.filterIntensity,
            colorGrade = currentState.colorGrade,
            activeLut = currentState.activeLut,
            lutIntensity = currentState.lutIntensity,
            curves = currentState.curves,
            hsl = currentState.hsl,
            transform = currentState.transform,
            activeFrame = currentState.activeFrame,
            stamp = currentState.stamp,
            watermark = currentState.watermark,
            smartEnhance = currentState.smartEnhance,
            hasRetouchEdits = currentState.hasRetouchEdits,
            hasGeometryEdits = currentState.hasGeometryEdits,
            isMagicEnhanced = currentState.isMagicEnhanced
        )
        undoStack.add(undoSnapshot)
        if (undoStack.size > 10) {
            undoStack.removeAt(0)
        }
        while (undoStack.size > 1) {
            val distinctUndoWorkingCount = undoStack.asSequence()
                .map { System.identityHashCode(it.workingBitmap) }
                .distinct()
                .count()
            if (distinctUndoWorkingCount > 5) {
                undoStack.removeAt(0)
            } else {
                break
            }
        }

        val next = redoStack.removeAt(redoStack.lastIndex)
        previewWorkingBitmap = null
        previewWorkingSource = null
        _uiState.update {
            it.copy(
                originalBitmap = next.originalBitmap,
                workingBitmap = next.workingBitmap,
                adjustments = next.adjustments,
                activePreset = next.activePreset,
                filterIntensity = next.filterIntensity,
                colorGrade = next.colorGrade,
                activeLut = next.activeLut,
                lutIntensity = next.lutIntensity,
                curves = next.curves,
                hsl = next.hsl,
                transform = next.transform,
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = null,
                isCropRatioInverted = false,
                pendingCropRect = CropRect(),
                pendingStraightenDegrees = 0f,
                activeFrame = next.activeFrame,
                stamp = next.stamp,
                watermark = next.watermark,
                smartEnhance = next.smartEnhance,
                hasRetouchEdits = next.hasRetouchEdits,
                hasGeometryEdits = next.hasGeometryEdits,
                isMagicEnhanced = next.isMagicEnhanced,
                lastEditedAtMillis = System.currentTimeMillis(),
                canUndo = true,
                canRedo = redoStack.isNotEmpty()
            )
        }
        triggerRender()
    }

    fun selectTab(tab: EditorTab) {
        val currentState = _uiState.value
        val needsProxyFlush = continuousEditSnapshotted || currentState.isDisplayProxy
        continuousEditSnapshotted = false
        _uiState.update {
            it.copy(
                activeTab = tab,
                isSplitView = if (tab == EditorTab.RETOUCH || tab == EditorTab.CROP) false else it.isSplitView,
                isComparing = if (tab == EditorTab.RETOUCH || tab == EditorTab.CROP) false else it.isComparing
            )
        }
        if (needsProxyFlush) {
            triggerRender(coalesce = false, forceFullRes = true)
        }
        if (tab == EditorTab.CURVES) {
            refreshCurvesHistogramIfNeeded()
        }
    }

    // --- FILTERS, CUSTOM PRESETS & 3D LUTS ---
    fun setFilterBrowserMode(mode: FilterBrowserMode) {
        continuousEditSnapshotted = false
        _uiState.update { it.copy(filterBrowserMode = mode) }
    }

    fun selectFilter(preset: FilterPreset) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update { it.copy(activePreset = preset) }
        triggerRender()
    }

    fun setFilterIntensity(intensity: Float) {
        beginContinuousEdit()
        _uiState.update { it.copy(filterIntensity = intensity) }
        triggerRender(coalesce = true)
    }

    fun selectLut(lut: Lut3D?) {
        continuousEditSnapshotted = false
        val lang = _uiState.value.settings.appLanguage
        pushHistory()
        _uiState.update {
            it.copy(
                activeLut = lut,
                statusMessage = lut?.let { l -> AppStrings.statusLutApplied(l.name, lang) }
            )
        }
        triggerRender()
    }

    fun setLutIntensity(intensity: Float) {
        beginContinuousEdit()
        _uiState.update { it.copy(lutIntensity = intensity.coerceIn(0f, 1f)) }
        triggerRender(coalesce = true)
    }

    fun saveCurrentAsCustomPreset(name: String) {
        val state = _uiState.value
        val lang = state.settings.appLanguage
        val newPreset = PresetLutRepository.buildPresetFromState(
            name = name,
            adjustments = state.adjustments,
            filterId = state.activePreset.id,
            filterIntensity = state.filterIntensity,
            colorGrade = state.colorGrade,
            curves = state.curves,
            hsl = state.hsl,
            lutId = state.activeLut?.id,
            lutIntensity = state.lutIntensity
        )
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                PresetLutRepository.saveCustomPreset(getApplication(), newPreset)
            }
            _uiState.update {
                it.copy(
                    customPresets = updated,
                    filterBrowserMode = FilterBrowserMode.PRESETS,
                    statusMessage = AppStrings.statusPresetSaved(newPreset.name, lang)
                )
            }
        }
    }

    fun applyCustomPreset(preset: CustomPreset) {
        continuousEditSnapshotted = false
        enhanceJob?.cancel()
        pushHistory()
        val lang = _uiState.value.settings.appLanguage
        val matchedFilter = FilterPresets.ALL_PRESETS.firstOrNull { it.id == preset.filterId } ?: FilterPresets.NONE
        val matchedLut = preset.lutId?.let { id ->
            (_uiState.value.availableLuts + BuiltInLuts.ALL).firstOrNull { it.id == id }
        }
        _uiState.update {
            it.copy(
                adjustments = preset.adjustments,
                activePreset = matchedFilter,
                filterIntensity = preset.filterIntensity,
                colorGrade = preset.colorGrade,
                curves = preset.curves,
                hsl = preset.hsl,
                activeLut = matchedLut,
                lutIntensity = preset.lutIntensity,
                isMagicEnhanced = false,
                statusMessage = AppStrings.statusPresetApplied(preset.name, lang)
            )
        }
        triggerRender()
    }

    fun deleteCustomPreset(presetId: String) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                PresetLutRepository.deleteCustomPreset(getApplication(), presetId)
            }
            _uiState.update {
                it.copy(
                    customPresets = updated,
                    statusMessage = AppStrings.statusPresetDeleted(lang)
                )
            }
        }
    }

    fun deleteCustomLut(lutId: String) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                PresetLutRepository.deleteCustomLut(getApplication(), lutId)
            }
            val clearedActive = _uiState.value.activeLut?.id == lutId
            _uiState.update {
                it.copy(
                    availableLuts = updated,
                    activeLut = if (clearedActive) null else it.activeLut,
                    statusMessage = AppStrings.statusLutDeleted(lang)
                )
            }
            if (clearedActive) triggerRender()
        }
    }

    fun importPresetOrLut(uri: Uri) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            val ctx = getApplication<Application>()
            val readResult = withContext(Dispatchers.IO) {
                runCatching { PresetLutRepository.readTextFromUriSafely(ctx, uri) }.getOrNull()
            }
            if (readResult == null) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusImportFailed("Unable to read file or exceeds 5 MB", lang)
                    )
                }
                return@launch
            }
            val (displayName, content) = readResult
            // Check for preset pack with duplicates first so user can choose Keep Both / Skip Duplicates
            if (content.contains("\"presets\"")) {
                val preview = withContext(Dispatchers.IO) {
                    PresetLutRepository.previewPresetPack(ctx, content)
                }
                if (preview != null && preview.duplicateNames.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            pendingPresetPackPreview = preview
                        )
                    }
                    return@launch
                }
            }
            val result = withContext(Dispatchers.IO) {
                PresetLutRepository.importFromText(ctx, displayName, content)
            }
            handlePresetLutImportResult(result, lang)
        }
    }

    fun confirmImportPresetPack(skipDuplicates: Boolean) {
        val preview = _uiState.value.pendingPresetPackPreview ?: return
        val lang = _uiState.value.settings.appLanguage
        _uiState.update { it.copy(pendingPresetPackPreview = null, isProcessing = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                PresetLutRepository.importPresetPack(
                    context = getApplication(),
                    pack = preview.pack,
                    skipDuplicates = skipDuplicates
                )
            }
            handlePresetLutImportResult(result, lang)
        }
    }

    fun dismissPresetPackPreview() {
        _uiState.update { it.copy(pendingPresetPackPreview = null) }
    }

    private suspend fun handlePresetLutImportResult(result: PresetLutImportResult, lang: AppLanguage) {
        val ctx = getApplication<Application>()
        when (result) {
            is PresetLutImportResult.ImportedLut -> {
                val luts = withContext(Dispatchers.IO) { PresetLutRepository.loadAllLuts(ctx) }
                pushHistory()
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        availableLuts = luts,
                        activeLut = result.lut,
                        lutIntensity = 1.0f,
                        filterBrowserMode = FilterBrowserMode.LUTS,
                        statusMessage = AppStrings.statusLutImported(result.lut.name, lang)
                    )
                }
                triggerRender()
            }
            is PresetLutImportResult.ImportedPreset -> {
                val presets = withContext(Dispatchers.IO) { PresetLutRepository.loadCustomPresets(ctx) }
                val luts = withContext(Dispatchers.IO) { PresetLutRepository.loadAllLuts(ctx) }
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        customPresets = presets,
                        availableLuts = luts,
                        filterBrowserMode = FilterBrowserMode.PRESETS,
                        statusMessage = AppStrings.statusPresetImported(result.preset.name, lang)
                    )
                }
                applyCustomPreset(result.preset)
            }
            is PresetLutImportResult.ImportedPresetPack -> {
                val presets = withContext(Dispatchers.IO) { PresetLutRepository.loadCustomPresets(ctx) }
                val luts = withContext(Dispatchers.IO) { PresetLutRepository.loadAllLuts(ctx) }
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        customPresets = presets,
                        availableLuts = luts,
                        filterBrowserMode = FilterBrowserMode.PRESETS,
                        statusMessage = AppStrings.presetPackImportedStatus(
                            count = result.importedPresets.size,
                            skipped = result.skippedDuplicates,
                            lang = lang
                        )
                    )
                }
            }
            is PresetLutImportResult.Error -> {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusImportFailed(result.message, lang)
                    )
                }
            }
        }
    }

    fun sharePresetPack(packName: String, onIntentReady: (android.content.Intent) -> Unit) {
        val state = _uiState.value
        val lang = state.settings.appLanguage
        if (state.customPresets.isEmpty()) {
            _uiState.update { it.copy(statusMessage = AppStrings.presetPackEmptyError(lang)) }
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    PresetLutRepository.createSharePresetPackIntent(
                        context = getApplication(),
                        packName = packName,
                        presets = state.customPresets,
                        allLuts = state.availableLuts
                    )
                }
            }.onSuccess { intent ->
                onIntentReady(intent)
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = AppStrings.statusShareFailed(lang, err.localizedMessage)) }
            }
        }
    }

    fun shareCustomPreset(preset: CustomPreset, onIntentReady: (android.content.Intent) -> Unit) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    PresetLutRepository.createSharePresetIntent(
                        context = getApplication(),
                        preset = preset,
                        allLuts = _uiState.value.availableLuts
                    )
                }
            }.onSuccess { intent ->
                onIntentReady(intent)
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = AppStrings.statusShareFailed(lang, err.localizedMessage)) }
            }
        }
    }

    fun shareLut(lut: Lut3D, onIntentReady: (android.content.Intent) -> Unit) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    PresetLutRepository.createShareLutIntent(getApplication(), lut)
                }
            }.onSuccess { intent ->
                onIntentReady(intent)
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = AppStrings.statusShareFailed(lang, err.localizedMessage)) }
            }
        }
    }

    // --- ADJUSTMENTS ---
    fun selectAdjustCategory(category: AdjustCategory) {
        continuousEditSnapshotted = false
        _uiState.update { it.copy(activeAdjustCategory = category) }
    }

    fun updateAdjustments(update: (AdjustmentState) -> AdjustmentState) {
        beginContinuousEdit()
        _uiState.update {
            it.copy(
                adjustments = update(it.adjustments),
                isMagicEnhanced = false
            )
        }
        triggerRender(coalesce = true)
    }

    fun setBlurFocusPoint(normX: Float, normY: Float) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update { state ->
            state.copy(
                adjustments = state.adjustments.copy(
                    blurFocusX = normX.coerceIn(0f, 1f),
                    blurFocusY = normY.coerceIn(0f, 1f)
                )
            )
        }
        triggerRender()
    }

    fun openBackgroundBlurTool() {
        continuousEditSnapshotted = false
        val lang = _uiState.value.settings.appLanguage
        val needsInitialBlur = _uiState.value.adjustments.backgroundBlur <= 0f
        if (needsInitialBlur) {
            pushHistory()
        }
        _uiState.update { state ->
            state.copy(
                activeTab = EditorTab.ADJUST,
                activeAdjustCategory = AdjustCategory.EFFECTS,
                isSplitView = false,
                adjustments = if (needsInitialBlur) {
                    state.adjustments.copy(backgroundBlur = 50f)
                } else {
                    state.adjustments
                },
                statusMessage = AppStrings.statusBackgroundBlurEnabled(lang),
                statusMessageId = state.statusMessageId + 1L
            )
        }
        if (needsInitialBlur) {
            triggerRender()
        }
    }

    fun resetAdjustments() {
        continuousEditSnapshotted = false
        if (_uiState.value.adjustments.isDefault && !_uiState.value.isMagicEnhanced) return
        pushHistory()
        _uiState.update {
            it.copy(
                adjustments = AdjustmentState(),
                isMagicEnhanced = false
            )
        }
        triggerRender()
    }

    /**
     * One-tap Magic Enhance: analyzes image luminance & color saturation and automatically
     * balances brightness (exposure), contrast, and saturation. Tapping again toggles it off.
     */
    fun magicEnhance() {
        val state = _uiState.value
        val working = state.workingBitmap ?: return
        val lang = state.settings.appLanguage
        continuousEditSnapshotted = false
        enhanceJob?.cancel()

        if (state.isMagicEnhanced) {
            pushHistory()
            val clearedAdjustments = AdjustmentState(
                backgroundBlur = state.adjustments.backgroundBlur,
                lensBokehBloom = state.adjustments.lensBokehBloom,
                blurFocusRadius = state.adjustments.blurFocusRadius,
                blurFocusX = state.adjustments.blurFocusX,
                blurFocusY = state.adjustments.blurFocusY,
                blurProtectSubject = state.adjustments.blurProtectSubject,
                motionBlurTarget = state.adjustments.motionBlurTarget,
                motionBlurIntensity = state.adjustments.motionBlurIntensity,
                motionBlurAngle = state.adjustments.motionBlurAngle,
                vignette = state.adjustments.vignette,
                grain = state.adjustments.grain,
                fade = state.adjustments.fade
            )
            _uiState.update {
                it.copy(
                    adjustments = clearedAdjustments,
                    smartEnhance = it.smartEnhance.copy(
                        mode = SmartEnhanceMode.OFF,
                        intensity = 1.0f,
                        subjectPop = 0f,
                        subjectSmooth = 0f
                    ),
                    isMagicEnhanced = false,
                    isProcessing = false,
                    statusMessage = AppStrings.statusMagicEnhanceRemoved(lang)
                )
            }
            triggerRender()
            return
        }

        enhanceJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                val analysis = withContext(Dispatchers.Default) {
                    SmartSceneAnalyzer.analyzeScene(working)
                }
                ensureActive()
                pushHistory()
                _uiState.update { current ->
                    val nextAdj = SmartSceneAnalyzer.buildAdjustmentsForMode(
                        analysis = analysis,
                        mode = analysis.recommendedMode,
                        baseAdjustments = current.adjustments,
                        intensity = 1.0f
                    )
                    current.copy(
                        lastSceneAnalysis = analysis,
                        adjustments = nextAdj,
                        smartEnhance = current.smartEnhance.copy(
                            mode = analysis.recommendedMode,
                            detectedScene = analysis.detectedScene,
                            intensity = 1.0f,
                            subjectPop = analysis.recommendedSubjectPop,
                            skinCoverageRatio = analysis.skinCoverageRatio,
                            sceneConfidence = analysis.sceneConfidence
                        ),
                        isMagicEnhanced = true,
                        isProcessing = false,
                        statusMessage = AppStrings.statusSmartSceneApplied(analysis.detectedScene, lang)
                    )
                }
                triggerRender()
            } catch (t: Throwable) {
                _uiState.update { it.copy(isProcessing = false) }
                if (t is CancellationException) throw t
            }
        }
    }

    fun autoEnhance() = magicEnhance()

    // --- OFFLINE SMART ENHANCE & SUBJECT TOOLS (v3.0) ---
    private fun analyzeCurrentSceneAsync(bitmap: Bitmap) {
        sceneAnalyzeJob?.cancel()
        sceneAnalyzeJob = viewModelScope.launch {
            val analysis = withContext(Dispatchers.Default) {
                if (bitmap.isRecycled) null else SmartSceneAnalyzer.analyzeScene(bitmap)
            } ?: return@launch
            ensureActive()
            _uiState.update {
                it.copy(
                    lastSceneAnalysis = analysis,
                    smartEnhance = it.smartEnhance.copy(
                        detectedScene = analysis.detectedScene,
                        skinCoverageRatio = analysis.skinCoverageRatio,
                        sceneConfidence = analysis.sceneConfidence
                    )
                )
            }
        }
    }

    fun applySmartEnhanceMode(mode: SmartEnhanceMode) {
        val state = _uiState.value
        val working = state.workingBitmap ?: return
        val lang = state.settings.appLanguage
        continuousEditSnapshotted = false
        enhanceJob?.cancel()
        enhanceJob = viewModelScope.launch {
            val analysis = state.lastSceneAnalysis ?: withContext(Dispatchers.Default) {
                SmartSceneAnalyzer.analyzeScene(working)
            }
            ensureActive()
            pushHistory()
            val nextIntensity = 1.0f
            val latestState = _uiState.value
            val nextAdjust = SmartSceneAnalyzer.buildAdjustmentsForMode(
                analysis = analysis,
                mode = mode,
                baseAdjustments = latestState.adjustments,
                intensity = nextIntensity
            )
            val defaultPop = SmartSceneAnalyzer.defaultSubjectPopForMode(mode)
            val defaultSmooth = SmartSceneAnalyzer.defaultSubjectSmoothForMode(mode)
            _uiState.update {
                it.copy(
                    lastSceneAnalysis = analysis,
                    adjustments = nextAdjust,
                    smartEnhance = it.smartEnhance.copy(
                        mode = mode,
                        detectedScene = analysis.detectedScene,
                        intensity = nextIntensity,
                        subjectPop = defaultPop,
                        subjectSmooth = defaultSmooth,
                        skinCoverageRatio = analysis.skinCoverageRatio,
                        sceneConfidence = analysis.sceneConfidence
                    ),
                    isMagicEnhanced = mode != SmartEnhanceMode.OFF,
                    statusMessage = if (mode == SmartEnhanceMode.OFF) {
                        AppStrings.statusMagicEnhanceRemoved(lang)
                    } else {
                        AppStrings.statusSmartEnhanceModeApplied(mode, lang)
                    }
                )
            }
            triggerRender()
        }
    }

    fun setSmartEnhanceIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0f, 1f)
        beginContinuousEdit()
        val state = _uiState.value
        val working = state.workingBitmap
        val activeMode = state.smartEnhance.mode
        val analysis = state.lastSceneAnalysis
        if (analysis != null || activeMode == SmartEnhanceMode.OFF) {
            _uiState.update { current ->
                val nextAdjust = if (analysis != null && current.smartEnhance.mode != SmartEnhanceMode.OFF) {
                    SmartSceneAnalyzer.buildAdjustmentsForMode(
                        analysis = analysis,
                        mode = current.smartEnhance.mode,
                        baseAdjustments = current.adjustments,
                        intensity = clamped
                    )
                } else {
                    current.adjustments
                }
                current.copy(
                    adjustments = nextAdjust,
                    smartEnhance = current.smartEnhance.copy(intensity = clamped),
                    isMagicEnhanced = current.smartEnhance.mode != SmartEnhanceMode.OFF && clamped > 0.01f
                )
            }
            triggerRender(coalesce = true)
        } else if (working != null) {
            enhanceJob?.cancel()
            enhanceJob = viewModelScope.launch {
                val computed = withContext(Dispatchers.Default) {
                    SmartSceneAnalyzer.analyzeScene(working)
                }
                ensureActive()
                _uiState.update { current ->
                    val nextAdjust = SmartSceneAnalyzer.buildAdjustmentsForMode(
                        analysis = computed,
                        mode = current.smartEnhance.mode,
                        baseAdjustments = current.adjustments,
                        intensity = clamped
                    )
                    current.copy(
                        lastSceneAnalysis = computed,
                        adjustments = nextAdjust,
                        smartEnhance = current.smartEnhance.copy(
                            intensity = clamped,
                            detectedScene = computed.detectedScene,
                            skinCoverageRatio = computed.skinCoverageRatio,
                            sceneConfidence = computed.sceneConfidence
                        ),
                        isMagicEnhanced = clamped > 0.01f
                    )
                }
                triggerRender(coalesce = true)
            }
        }
    }

    fun setSubjectPop(pop: Float) {
        beginContinuousEdit()
        _uiState.update {
            it.copy(smartEnhance = it.smartEnhance.copy(subjectPop = pop.coerceIn(0f, 1f)))
        }
        triggerRender(coalesce = true)
    }

    fun setSubjectSmooth(smooth: Float) {
        beginContinuousEdit()
        _uiState.update {
            it.copy(smartEnhance = it.smartEnhance.copy(subjectSmooth = smooth.coerceIn(0f, 1f)))
        }
        triggerRender(coalesce = true)
    }

    // --- CUSTOM WATERMARK & STUDIO UI 3.0 DARKROOM CONTROLS ---
    fun toggleWatermark(enabled: Boolean) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            it.copy(watermark = it.watermark.copy(enabled = enabled))
        }
        triggerRender()
    }

    fun updateWatermark(coalesce: Boolean = false, update: (WatermarkState) -> WatermarkState) {
        if (coalesce) {
            beginContinuousEdit()
        } else {
            continuousEditSnapshotted = false
            pushHistory()
        }
        _uiState.update {
            it.copy(watermark = update(it.watermark))
        }
        triggerRender(coalesce = coalesce)
    }

    fun toggleZenFocusMode() {
        _uiState.update { it.copy(isZenFocusMode = !it.isZenFocusMode) }
    }

    fun setZenFocusMode(enabled: Boolean) {
        _uiState.update { it.copy(isZenFocusMode = enabled) }
    }

    fun toggleToolDockCollapsed() {
        _uiState.update { it.copy(isToolDockCollapsed = !it.isToolDockCollapsed) }
    }

    fun setToolDockCollapsed(collapsed: Boolean) {
        _uiState.update { it.copy(isToolDockCollapsed = collapsed) }
    }

    // --- SAVED EDITABLE PROJECTS & DRAFTS LIBRARY (Room + Local Storage) ---
    fun buildCurrentProjectRecipe(state: EditorUiState = _uiState.value): ProjectRecipe {
        return ProjectRecipe(
            adjustments = state.adjustments,
            filterId = state.activePreset.id,
            filterIntensity = state.filterIntensity,
            colorGrade = state.colorGrade,
            curves = state.curves,
            hsl = state.hsl,
            lutId = state.activeLut?.id,
            lutIntensity = state.lutIntensity,
            activeFrame = state.activeFrame,
            stamp = state.stamp,
            watermark = state.watermark,
            smartEnhance = state.smartEnhance,
            hasRetouchEdits = state.hasRetouchEdits,
            hasGeometryEdits = state.hasGeometryEdits,
            isMagicEnhanced = state.isMagicEnhanced
        )
    }

    // --- v1.1.1: Cross-Project Edit Recipe Copy & Paste ---
    fun copyCurrentRecipe() {
        val state = _uiState.value
        val lang = state.settings.appLanguage
        val source = state.currentProjectTitle.ifBlank {
            AppStrings.sessionSourceLabel(state.sessionSource, lang)
        }
        val recipe = buildCurrentProjectRecipe(state)
        _uiState.update {
            it.copy(
                copiedRecipe = recipe,
                copiedRecipeSourceLabel = source,
                statusMessage = AppStrings.recipeCopiedStatus(source, lang),
                statusMessageId = it.statusMessageId + 1L
            )
        }
    }

    fun copyProjectRecipe(project: SavedProject) {
        val lang = _uiState.value.settings.appLanguage
        _uiState.update {
            it.copy(
                copiedRecipe = project.recipe,
                copiedRecipeSourceLabel = project.title,
                statusMessage = AppStrings.recipeCopiedStatus(project.title, lang),
                statusMessageId = it.statusMessageId + 1L
            )
        }
    }

    fun openPasteRecipeDialog() {
        if (_uiState.value.copiedRecipe == null) return
        _uiState.update { it.copy(showPasteRecipeDialog = true) }
    }

    fun dismissPasteRecipeDialog() {
        _uiState.update { it.copy(showPasteRecipeDialog = false) }
    }

    fun pasteCopiedRecipe(options: RecipePasteOptions) {
        val state = _uiState.value
        val copied = state.copiedRecipe ?: return
        val lang = state.settings.appLanguage
        pushHistory()
        val resolvedPreset = if (options.includeFilterAndLut) {
            FilterPresets.ALL_PRESETS.firstOrNull { it.id == copied.filterId } ?: FilterPresets.NONE
        } else {
            state.activePreset
        }
        val resolvedLut = if (options.includeFilterAndLut) {
            copied.lutId?.let { id -> state.availableLuts.firstOrNull { it.id == id } }
        } else {
            state.activeLut
        }
        _uiState.update {
            it.copy(
                showPasteRecipeDialog = false,
                adjustments = if (options.includeAdjustments) copied.adjustments else it.adjustments,
                activePreset = resolvedPreset,
                filterIntensity = if (options.includeFilterAndLut) copied.filterIntensity else it.filterIntensity,
                activeLut = resolvedLut,
                lutIntensity = if (options.includeFilterAndLut) copied.lutIntensity else it.lutIntensity,
                colorGrade = if (options.includeColorGradeCurvesHsl) copied.colorGrade else it.colorGrade,
                curves = if (options.includeColorGradeCurvesHsl) copied.curves else it.curves,
                hsl = if (options.includeColorGradeCurvesHsl) copied.hsl else it.hsl,
                activeFrame = if (options.includeFrameStampWatermark) copied.activeFrame else it.activeFrame,
                stamp = if (options.includeFrameStampWatermark) copied.stamp else it.stamp,
                watermark = if (options.includeFrameStampWatermark) copied.watermark else it.watermark,
                statusMessage = AppStrings.recipePastedStatus(lang),
                statusMessageId = it.statusMessageId + 1L
            )
        }
        triggerRender()
    }

    private fun resolveActiveLookLabel(state: EditorUiState): String {
        return state.activeLut?.name
            ?: state.activePreset.takeIf { it != FilterPresets.NONE }?.name
            ?: state.smartEnhance.mode.takeIf { it != SmartEnhanceMode.OFF }?.label
            ?: if (state.hasRetouchEdits) "Retouched" else "Original"
    }

    private fun scheduleAutoDraftSave() {
        val state = _uiState.value
        if (!state.settings.autoSaveDrafts || !state.hasEnteredEditor) return
        val orig = state.originalBitmap ?: return
        val work = state.workingBitmap ?: return
        val disp = state.displayBitmap ?: work
        if (orig.isRecycled || work.isRecycled || disp.isRecycled) return

        autoDraftJob?.cancel()
        autoDraftJob = viewModelScope.launch {
            delay(1600L)
            val latest = _uiState.value
            val lOrig = latest.originalBitmap ?: return@launch
            val lWork = latest.workingBitmap ?: return@launch
            val lDisp = latest.displayBitmap ?: lWork
            if (lOrig.isRecycled || lWork.isRecycled || lDisp.isRecycled) return@launch
            runCatching {
                projectRepository.saveProject(
                    projectId = latest.currentProjectId ?: ProjectRepository.AUTO_DRAFT_ID,
                    title = latest.currentProjectTitle.ifBlank {
                        AppStrings.sessionSourceLabel(latest.sessionSource, latest.settings.appLanguage)
                    },
                    sourceName = latest.sessionSource.name,
                    originalBitmap = lOrig,
                    workingBitmap = lWork,
                    thumbnailBitmap = lDisp,
                    activeLookLabel = resolveActiveLookLabel(latest),
                    isAutoDraft = latest.currentProjectId == null,
                    recipe = buildCurrentProjectRecipe(latest)
                )
            }
        }
    }

    fun saveCurrentProject(customTitle: String? = null) {
        val state = _uiState.value
        val orig = state.originalBitmap ?: return
        val work = state.workingBitmap ?: return
        val lang = state.settings.appLanguage
        val title = customTitle?.trim()?.takeIf { it.isNotEmpty() }
            ?: state.currentProjectTitle.ifBlank {
                "${AppStrings.sessionSourceLabel(state.sessionSource, lang)} Project"
            }

        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            val fullDisp = ensureFullResolutionRendered() ?: state.displayBitmap ?: work
            val latest = _uiState.value
            val result = runCatching {
                projectRepository.saveProject(
                    projectId = latest.currentProjectId?.takeUnless { it == ProjectRepository.AUTO_DRAFT_ID },
                    title = title,
                    sourceName = latest.sessionSource.name,
                    originalBitmap = orig,
                    workingBitmap = work,
                    thumbnailBitmap = fullDisp,
                    activeLookLabel = resolveActiveLookLabel(latest),
                    isAutoDraft = false,
                    recipe = buildCurrentProjectRecipe(latest)
                )
            }
            result.onSuccess { saved ->
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        currentProjectId = saved.id,
                        currentProjectTitle = saved.title,
                        statusMessage = AppStrings.statusProjectSaved(saved.title, lang)
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusProjectSaveFailed(lang)
                    )
                }
            }
        }
    }

    fun openSavedProject(project: SavedProject) {
        photoLoadJob?.cancel()
        val lang = _uiState.value.settings.appLanguage
        photoLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            try {
                val bitmaps = projectRepository.loadProjectBitmaps(project)
                if (bitmaps == null) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            statusMessage = AppStrings.statusLoadFailed(lang)
                        )
                    }
                    return@launch
                }
                val (orig, work) = bitmaps
                val r = project.recipe
                val preset = FilterPresets.ALL_PRESETS.firstOrNull { it.id == r.filterId } ?: FilterPresets.NONE
                val lut = r.lutId?.let { id ->
                    (_uiState.value.availableLuts + BuiltInLuts.ALL).firstOrNull { it.id == id }
                }
                val sessionSrc = PhotoSessionSource.values()
                    .firstOrNull { it.name == project.sourceName } ?: PhotoSessionSource.GALLERY

                renderJob?.cancel()
                enhanceJob?.cancel()
                sceneAnalyzeJob?.cancel()
                histogramJob?.cancel()
                SmartSceneAnalyzer.invalidateCache()
                lastHistogramBitmap = null
                previewWorkingBitmap = null
                previewWorkingSource = null
                undoStack.clear()
                redoStack.clear()
                continuousEditSnapshotted = false

                _uiState.update {
                    val updated = it.copy(
                        originalBitmap = orig,
                        workingBitmap = work,
                        displayBitmap = work,
                        isDisplayProxy = false,
                        adjustments = r.adjustments,
                        activePreset = preset,
                        filterIntensity = r.filterIntensity,
                        colorGrade = r.colorGrade,
                        curves = r.curves,
                        hsl = r.hsl,
                        activeLut = lut,
                        lutIntensity = r.lutIntensity,
                        activeFrame = r.activeFrame,
                        stamp = r.stamp,
                        watermark = r.watermark,
                        smartEnhance = r.smartEnhance,
                        hasRetouchEdits = r.hasRetouchEdits,
                        hasGeometryEdits = r.hasGeometryEdits,
                        isMagicEnhanced = r.isMagicEnhanced,
                        transform = TransformState(),
                        selectedCropRatio = CropAspectRatio.FREE,
                        activeCustomCropRatio = null,
                        isCropRatioInverted = false,
                        pendingCropRect = CropRect(),
                        pendingStraightenDegrees = 0f,
                        currentProjectId = if (project.isAutoDraft) null else project.id,
                        currentProjectTitle = if (project.isAutoDraft) "" else project.title,
                        sessionSource = sessionSrc,
                        hasEnteredEditor = true,
                        lastEditedAtMillis = project.updatedAtMillis,
                        isZenFocusMode = false,
                        isToolDockCollapsed = false,
                        canUndo = false,
                        canRedo = false,
                        isProcessing = false,
                        isCameraOpen = false,
                        showEditorPhotoPicker = false,
                        currentScreen = AppScreen.EDITOR,
                        statusMessage = AppStrings.statusProjectLoaded(project.title, lang)
                    )
                    syncSavedNavigationState(updated)
                    updated
                }
                triggerRender()
                analyzeCurrentSceneAsync(work)
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusLoadFailed(lang)
                    )
                }
            }
        }
    }

    fun renameSavedProject(projectId: String, newTitle: String) {
        viewModelScope.launch {
            projectRepository.renameProject(projectId, newTitle)
            if (_uiState.value.currentProjectId == projectId) {
                _uiState.update { it.copy(currentProjectTitle = newTitle.trim()) }
            }
        }
    }

    fun duplicateSavedProject(projectId: String) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            val copy = projectRepository.duplicateProject(projectId)
            if (copy != null) {
                _uiState.update { it.copy(statusMessage = AppStrings.statusProjectDuplicated(copy.title, lang)) }
            }
        }
    }

    fun deleteSavedProject(projectId: String) {
        val lang = _uiState.value.settings.appLanguage
        viewModelScope.launch {
            projectRepository.deleteProject(projectId)
            _uiState.update { state ->
                val clearedCurrent = state.currentProjectId == projectId
                state.copy(
                    currentProjectId = if (clearedCurrent) null else state.currentProjectId,
                    currentProjectTitle = if (clearedCurrent) "" else state.currentProjectTitle,
                    statusMessage = AppStrings.statusProjectDeleted(lang)
                )
            }
        }
    }

    // --- BATCH FILTER EXPORT & WATERMARK QUEUE ---
    fun openBatchExportModal(initialUris: List<Uri> = emptyList()) {
        val current = _uiState.value
        _uiState.update { state ->
            state.copy(
                showBatchExportModal = true,
                batchExport = state.batchExport.copy(
                    selectedUris = if (initialUris.isNotEmpty()) initialUris else state.batchExport.selectedUris,
                    watermark = if (!state.batchExport.watermark.enabled && state.watermark.enabled) {
                        state.watermark
                    } else {
                        state.batchExport.watermark
                    },
                    format = current.settings.exportFormat,
                    quality = current.settings.jpegQuality,
                    maxDimension = current.settings.maxResolution,
                    lastSummary = null
                )
            )
        }
    }

    fun closeBatchExportModal() {
        _uiState.update { it.copy(showBatchExportModal = false) }
    }

    // --- COLLAGE & GRID STUDIO (v1.0.0) ---
    fun openCollageModal() {
        _uiState.update {
            it.copy(
                showCollageModal = true,
                collageState = it.collageState.copy(isExporting = false)
            )
        }
    }

    fun closeCollageModal() {
        _uiState.update {
            it.copy(
                showCollageModal = false,
                collageState = it.collageState.copy(selectedCellIndex = null, isExporting = false)
            )
        }
    }

    fun updateCollageState(transform: (CollageState) -> CollageState) {
        _uiState.update { it.copy(collageState = transform(it.collageState)) }
    }

    fun saveCollageBitmap(bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        val currentSettings = _uiState.value.settings
        val lang = currentSettings.appLanguage
        val compressFormat = if (currentSettings.exportFormat == ExportFormat.PNG) {
            Bitmap.CompressFormat.PNG
        } else {
            Bitmap.CompressFormat.JPEG
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    collageState = it.collageState.copy(isExporting = true),
                    statusMessage = AppStrings.statusSaving(lang)
                )
            }
            val result = ImageExporter.saveToGallery(
                context = getApplication(),
                bitmap = bitmap,
                customFilename = "Camma_Collage_${System.currentTimeMillis()}",
                format = compressFormat,
                quality = currentSettings.jpegQuality,
                targetMaxDimension = null,
                stripSensitiveExif = currentSettings.stripSensitiveExif
            )
            _uiState.update { state ->
                if (result.isSuccess) {
                    state.copy(
                        showCollageModal = false,
                        collageState = state.collageState.copy(isExporting = false, selectedCellIndex = null),
                        savedImageInfo = result.getOrNull(),
                        showSaveSuccessModal = true,
                        statusMessage = AppStrings.collageSavedStatus(lang)
                    )
                } else {
                    state.copy(
                        collageState = state.collageState.copy(isExporting = false),
                        statusMessage = AppStrings.statusSaveFailed(lang, result.exceptionOrNull()?.message)
                    )
                }
            }
        }
    }

    fun editCollageInDarkroom(bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        _uiState.update {
            it.copy(
                showCollageModal = false,
                collageState = it.collageState.copy(selectedCellIndex = null, isExporting = false)
            )
        }
        loadCapturedBitmap(bitmap)
    }

    fun setBatchUris(uris: List<Uri>) {
        _uiState.update {
            it.copy(batchExport = it.batchExport.copy(selectedUris = uris.take(20), lastSummary = null))
        }
    }

    fun updateBatchConfig(update: (BatchExportState) -> BatchExportState) {
        _uiState.update { it.copy(batchExport = update(it.batchExport)) }
    }

    fun startBatchExport() {
        val state = _uiState.value
        val batch = state.batchExport
        if (batch.isRunning || batch.selectedUris.isEmpty()) return
        val lang = state.settings.appLanguage

        batchJob?.cancel()
        _uiState.update {
            it.copy(
                batchExport = batch.copy(
                    isRunning = true,
                    completedCount = 0,
                    failedCount = 0,
                    totalCount = batch.selectedUris.size,
                    currentItemLabel = "",
                    lastSummary = null
                )
            )
        }

        val currentRecipe = buildCurrentProjectRecipe(state)
        batchJob = viewModelScope.launch {
            try {
                val res = BatchExportProcessor.runBatchExport(
                    context = getApplication(),
                    batchState = batch,
                    currentRecipe = currentRecipe,
                    allPresets = state.customPresets,
                    allLuts = state.availableLuts,
                    stripSensitiveExif = state.settings.stripSensitiveExif
                ) { completed, failed, total, label ->
                    _uiState.update { cur ->
                        cur.copy(
                            batchExport = cur.batchExport.copy(
                                completedCount = completed,
                                failedCount = failed,
                                totalCount = total,
                                currentItemLabel = label
                            )
                        )
                    }
                }
                val summary = AppStrings.batchExportSummary(res.succeededCount, res.failedCount, lang)
                _uiState.update { cur ->
                    cur.copy(
                        batchExport = cur.batchExport.copy(
                            isRunning = false,
                            completedCount = res.succeededCount + res.failedCount,
                            failedCount = res.failedCount,
                            lastSummary = summary
                        ),
                        statusMessage = summary
                    )
                }
            } catch (c: CancellationException) {
                _uiState.update { cur ->
                    cur.copy(
                        batchExport = cur.batchExport.copy(
                            isRunning = false,
                            lastSummary = AppStrings.batchExportCancelled(lang)
                        )
                    )
                }
                throw c
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Batch export failed"
                _uiState.update { cur ->
                    cur.copy(
                        batchExport = cur.batchExport.copy(
                            isRunning = false,
                            lastSummary = msg
                        ),
                        statusMessage = msg
                    )
                }
            }
        }
    }

    fun cancelBatchExport() {
        batchJob?.cancel()
        batchJob = null
        val lang = _uiState.value.settings.appLanguage
        _uiState.update { cur ->
            cur.copy(
                batchExport = cur.batchExport.copy(
                    isRunning = false,
                    lastSummary = AppStrings.batchExportCancelled(lang)
                )
            )
        }
    }

    // --- CURVES ---
    fun selectCurveChannel(channel: CurveChannel) {
        continuousEditSnapshotted = false
        _uiState.update { it.copy(curves = it.curves.copy(activeChannel = channel)) }
    }

    fun updateActiveCurve(newCurve: SingleCurve) {
        beginContinuousEdit()
        _uiState.update { it.copy(curves = it.curves.updateActiveCurve(newCurve)) }
        triggerRender(coalesce = true)
    }

    fun applyCurvePreset(preset: CurvePreset) {
        continuousEditSnapshotted = false
        val current = _uiState.value.curves.getActiveCurve()
        if (preset.matches(current)) return
        val lang = _uiState.value.settings.appLanguage
        pushHistory()
        _uiState.update {
            it.copy(
                curves = it.curves.updateActiveCurve(preset.toSingleCurve()),
                statusMessage = AppStrings.statusCurvePresetApplied(preset, lang)
            )
        }
        triggerRender()
    }

    fun resetActiveCurve() {
        continuousEditSnapshotted = false
        if (_uiState.value.curves.getActiveCurve().isLinear()) return
        pushHistory()
        _uiState.update { it.copy(curves = it.curves.resetActiveCurve()) }
        triggerRender()
    }

    fun resetAllCurves() {
        continuousEditSnapshotted = false
        if (_uiState.value.curves.isDefault) return
        val lang = _uiState.value.settings.appLanguage
        pushHistory()
        _uiState.update {
            it.copy(
                curves = it.curves.resetAll(),
                statusMessage = AppStrings.statusAllCurvesReset(lang)
            )
        }
        triggerRender()
    }

    private fun refreshCurvesHistogramIfNeeded() {
        val working = _uiState.value.workingBitmap ?: return
        if (working.isRecycled) return
        if (working === lastHistogramBitmap && _uiState.value.curvesHistogram != null) return

        histogramJob?.cancel()
        histogramJob = viewModelScope.launch {
            val hist = withContext(Dispatchers.Default) {
                if (working.isRecycled) null else BitmapProcessor.calculateHistogram(working)
            } ?: return@launch
            ensureActive()
            lastHistogramBitmap = working
            _uiState.update { it.copy(curvesHistogram = hist) }
        }
    }

    // --- COLOUR GRADE (3-Way Tonal Wheels) ---
    fun selectColorGradeTone(tone: ColorGradeTone) {
        continuousEditSnapshotted = false
        _uiState.update { it.copy(colorGrade = it.colorGrade.copy(activeTone = tone)) }
    }

    fun updateActiveColorWheel(wheelValue: ColorWheelValue) {
        beginContinuousEdit()
        _uiState.update { it.copy(colorGrade = it.colorGrade.updateActiveWheel(wheelValue)) }
        triggerRender(coalesce = true)
    }

    fun updateColorGradeBalance(balance: Float) {
        beginContinuousEdit()
        _uiState.update { it.copy(colorGrade = it.colorGrade.copy(balance = balance.coerceIn(-100f, 100f))) }
        triggerRender(coalesce = true)
    }

    fun updateColorGradeIntensity(intensity: Float) {
        beginContinuousEdit()
        _uiState.update { it.copy(colorGrade = it.colorGrade.copy(intensity = intensity.coerceIn(0f, 1f))) }
        triggerRender(coalesce = true)
    }

    fun applyColorGradePreset(preset: ColorGradePreset) {
        continuousEditSnapshotted = false
        val current = _uiState.value.colorGrade
        if (preset.matches(current)) return
        val lang = _uiState.value.settings.appLanguage
        pushHistory()
        _uiState.update {
            it.copy(
                colorGrade = preset.toColorGradeState(current.activeTone),
                statusMessage = AppStrings.statusColorGradePresetApplied(preset, lang)
            )
        }
        triggerRender()
    }

    fun resetActiveColorWheel() {
        continuousEditSnapshotted = false
        if (_uiState.value.colorGrade.getActiveWheel().isDefault) return
        pushHistory()
        _uiState.update { it.copy(colorGrade = it.colorGrade.resetActiveWheel()) }
        triggerRender()
    }

    fun resetAllColorGrade() {
        continuousEditSnapshotted = false
        if (_uiState.value.colorGrade.isDefault) return
        val lang = _uiState.value.settings.appLanguage
        pushHistory()
        _uiState.update {
            it.copy(
                colorGrade = it.colorGrade.resetAll(),
                statusMessage = AppStrings.statusColorGradeResetAll(lang)
            )
        }
        triggerRender()
    }

    // --- HSL ---
    fun selectHslChannel(channel: HslColorChannel) {
        continuousEditSnapshotted = false
        _uiState.update { it.copy(hsl = it.hsl.copy(activeChannel = channel)) }
    }

    fun updateHslAdjustment(adjustment: HslChannelAdjustment) {
        beginContinuousEdit()
        _uiState.update { it.copy(hsl = it.hsl.updateActiveAdjustment(adjustment)) }
        triggerRender(coalesce = true)
    }

    fun resetActiveHslChannel() {
        continuousEditSnapshotted = false
        if (_uiState.value.hsl.getAdjustment(_uiState.value.hsl.activeChannel).isDefault) return
        pushHistory()
        _uiState.update { it.copy(hsl = it.hsl.resetActiveChannel()) }
        triggerRender()
    }

    // --- RETOUCH TOOLS ---
    fun selectRetouchTool(tool: RetouchType) {
        val current = _uiState.value
        retouchToolSettings[current.activeRetouchTool] = RetouchToolSettings(
            radius = current.brushRadius,
            intensity = current.brushIntensity,
            hardness = current.brushHardness,
            texturePreserve = current.texturePreserve
        )
        val restored = retouchToolSettings[tool] ?: RetouchToolSettings.defaultFor(tool)
        _uiState.update {
            it.copy(
                activeRetouchTool = tool,
                brushRadius = restored.radius,
                brushIntensity = restored.intensity,
                brushHardness = restored.hardness,
                texturePreserve = restored.texturePreserve,
                isEraser = false
            )
        }
    }

    fun setBrushRadius(radius: Float) {
        val clamped = radius.coerceIn(10f, 80f)
        _uiState.update { state ->
            val updated = state.copy(brushRadius = clamped)
            retouchToolSettings[state.activeRetouchTool] = RetouchToolSettings(
                radius = clamped,
                intensity = state.brushIntensity,
                hardness = state.brushHardness,
                texturePreserve = state.texturePreserve
            )
            updated
        }
    }

    fun setBrushIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0.1f, 1.0f)
        _uiState.update { state ->
            val updated = state.copy(brushIntensity = clamped)
            retouchToolSettings[state.activeRetouchTool] = RetouchToolSettings(
                radius = state.brushRadius,
                intensity = clamped,
                hardness = state.brushHardness,
                texturePreserve = state.texturePreserve
            )
            updated
        }
    }

    fun setBrushHardness(hardness: Float) {
        val clamped = hardness.coerceIn(0.10f, 1.0f)
        _uiState.update { state ->
            val updated = state.copy(brushHardness = clamped)
            retouchToolSettings[state.activeRetouchTool] = RetouchToolSettings(
                radius = state.brushRadius,
                intensity = state.brushIntensity,
                hardness = clamped,
                texturePreserve = state.texturePreserve
            )
            updated
        }
    }

    fun setTexturePreserve(preserve: Float) {
        val clamped = preserve.coerceIn(0f, 0.75f)
        _uiState.update { state ->
            val updated = state.copy(texturePreserve = clamped)
            retouchToolSettings[state.activeRetouchTool] = RetouchToolSettings(
                radius = state.brushRadius,
                intensity = state.brushIntensity,
                hardness = state.brushHardness,
                texturePreserve = clamped
            )
            updated
        }
    }

    fun selectSculptMode(mode: SculptMode) {
        _uiState.update { it.copy(sculptMode = mode, isEraser = false) }
    }

    fun toggleEraser() {
        _uiState.update { it.copy(isEraser = !it.isEraser) }
    }

    fun resetRetouchLayer() {
        val lang = _uiState.value.settings.appLanguage
        continuousEditSnapshotted = false
        viewModelScope.launch {
            bitmapMutex.withLock {
                val orig = _uiState.value.originalBitmap ?: return@withLock
                pushHistory(isBitmapMutated = false)
                val cleanCopy = withContext(Dispatchers.Default) {
                    orig.copy(Bitmap.Config.ARGB_8888, true)
                }
                previewWorkingBitmap = null
                previewWorkingSource = null
                _uiState.update {
                    it.copy(
                        workingBitmap = cleanCopy,
                        hasRetouchEdits = false,
                        isEraser = false,
                        statusMessage = AppStrings.statusRetouchReset(lang)
                    )
                }
                triggerRender()
            }
        }
    }

    /**
     * Called when the user touches/drags on the canvas while in Retouch mode.
     */
    fun applyRetouchStroke(points: List<StrokePoint>) {
        if (points.isEmpty()) return
        val lang = _uiState.value.settings.appLanguage
        continuousEditSnapshotted = false

        viewModelScope.launch {
            bitmapMutex.withLock {
                val currentWorking = _uiState.value.workingBitmap ?: return@withLock
                // currentWorking is never mutated in-place below, so history retains its exact reference
                pushHistory(isBitmapMutated = false)

                val currentState = _uiState.value
                val stroke = RetouchStroke(
                    type = currentState.activeRetouchTool,
                    points = points,
                    radius = currentState.brushRadius,
                    intensity = currentState.brushIntensity,
                    texturePreserve = currentState.texturePreserve,
                    hardness = currentState.brushHardness,
                    sculptMode = currentState.sculptMode,
                    isEraser = currentState.isEraser
                )

                val updatedWorking = withContext(Dispatchers.Default) {
                    val copy = currentWorking.copy(Bitmap.Config.ARGB_8888, true)
                    BitmapProcessor.applyRetouchStroke(copy, stroke, currentState.originalBitmap)
                    copy
                }

                SmartSceneAnalyzer.invalidateCache()
                previewWorkingBitmap = null
                previewWorkingSource = null
                _uiState.update {
                    it.copy(
                        workingBitmap = updatedWorking,
                        hasRetouchEdits = if (stroke.isEraser) it.hasRetouchEdits else true,
                        recentRetouchPoint = points.lastOrNull(),
                        statusMessage = if (stroke.isEraser) {
                            AppStrings.statusRetouchRestored(lang)
                        } else {
                            AppStrings.statusRetouchApplied(stroke.type, lang)
                        }
                    )
                }
                triggerRender()
            }
        }
    }

    /**
     * Applies full-portrait skin tone detection & bilateral smoothing across the entire image.
     */
    fun applyAutoSkinSmoothing(intensity: Float = 0.70f) {
        val lang = _uiState.value.settings.appLanguage
        val detailPreserve = _uiState.value.texturePreserve
        continuousEditSnapshotted = false

        viewModelScope.launch {
            bitmapMutex.withLock {
                val currentWorking = _uiState.value.workingBitmap ?: return@withLock
                pushHistory(isBitmapMutated = false)
                _uiState.update { it.copy(isProcessing = true) }

                val smoothed = withContext(Dispatchers.Default) {
                    BitmapProcessor.applyPortraitSkinSmoothing(
                        source = currentWorking,
                        intensity = intensity,
                        texturePreserve = detailPreserve
                    )
                }
                SmartSceneAnalyzer.invalidateCache()
                previewWorkingBitmap = null
                previewWorkingSource = null
                _uiState.update {
                    it.copy(
                        workingBitmap = smoothed,
                        hasRetouchEdits = true,
                        isProcessing = false,
                        statusMessage = AppStrings.statusAutoSmoothApplied(lang)
                    )
                }
                triggerRender()
            }
        }
    }

    // --- TRANSFORM & CROP ---
    fun rotateClockwise() {
        continuousEditSnapshotted = false
        applyTransformInternal { it.copy(rotationDegrees = (it.rotationDegrees + 90) % 360) }
    }

    fun rotateCounterClockwise() {
        continuousEditSnapshotted = false
        applyTransformInternal { it.copy(rotationDegrees = (it.rotationDegrees + 270) % 360) }
    }

    fun flipHorizontal() {
        continuousEditSnapshotted = false
        applyTransformInternal { it.copy(flipHorizontal = !it.flipHorizontal) }
    }

    fun flipVertical() {
        continuousEditSnapshotted = false
        applyTransformInternal { it.copy(flipVertical = !it.flipVertical) }
    }

    fun selectCropRatio(ratio: CropAspectRatio) {
        val working = _uiState.value.workingBitmap
        val resetInverted = false
        val fitted = if (working != null) {
            CropRect.fittedForAspectRatio(
                bitmapWidth = working.width,
                bitmapHeight = working.height,
                aspectRatio = ratio,
                invertOrientation = resetInverted
            )
        } else {
            CropRect()
        }
        _uiState.update {
            it.copy(
                selectedCropRatio = ratio,
                activeCustomCropRatio = null,
                isCropRatioInverted = resetInverted,
                pendingCropRect = fitted
            )
        }
    }

    fun selectCustomCropRatio(ratio: CustomCropRatio) {
        if (!ratio.isValid) return
        val working = _uiState.value.workingBitmap
        val fitted = if (working != null) {
            CropRect.fittedForNumericRatio(
                bitmapWidth = working.width,
                bitmapHeight = working.height,
                targetRatio = ratio.numericRatio,
                invertOrientation = false
            )
        } else {
            CropRect()
        }
        _uiState.update {
            it.copy(
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = ratio,
                isCropRatioInverted = false,
                pendingCropRect = fitted
            )
        }
    }

    fun addCustomCropRatio(ratio: CustomCropRatio) {
        if (!ratio.isValid) return
        updateSettings { s ->
            val updated = (listOf(ratio) + s.customCropRatios.filterNot { it.label == ratio.label }).take(6)
            s.copy(customCropRatios = updated)
        }
        selectCustomCropRatio(ratio)
    }

    fun removeCustomCropRatio(label: String) {
        updateSettings { s ->
            s.copy(customCropRatios = s.customCropRatios.filterNot { it.label == label })
        }
        if (_uiState.value.activeCustomCropRatio?.label == label) {
            resetPendingCropRect()
        }
    }

    fun swapCropRatioOrientation() {
        val state = _uiState.value
        val working = state.workingBitmap
        val custom = state.activeCustomCropRatio
        if (custom == null && state.selectedCropRatio == CropAspectRatio.FREE) return
        val nextInverted = !state.isCropRatioInverted
        val fitted = if (working != null) {
            if (custom != null) {
                CropRect.fittedForNumericRatio(
                    bitmapWidth = working.width,
                    bitmapHeight = working.height,
                    targetRatio = custom.numericRatio,
                    invertOrientation = nextInverted
                )
            } else {
                CropRect.fittedForAspectRatio(
                    bitmapWidth = working.width,
                    bitmapHeight = working.height,
                    aspectRatio = state.selectedCropRatio,
                    invertOrientation = nextInverted
                )
            }
        } else {
            CropRect()
        }
        _uiState.update {
            it.copy(
                isCropRatioInverted = nextInverted,
                pendingCropRect = fitted
            )
        }
    }

    fun setPendingStraighten(degrees: Float) {
        val clamped = degrees.coerceIn(-45f, 45f)
        val snapped = if (kotlin.math.abs(clamped) < 0.6f) 0f else clamped
        _uiState.update { it.copy(pendingStraightenDegrees = snapped) }
    }

    fun cycleCropGridStyle() {
        val styles = CropGridStyle.values()
        val current = _uiState.value.cropGridStyle
        val next = styles[(current.ordinal + 1) % styles.size]
        _uiState.update { it.copy(cropGridStyle = next) }
    }

    fun updatePendingCropRect(rect: CropRect) {
        _uiState.update { it.copy(pendingCropRect = rect.clamped()) }
    }

    fun resetPendingCropRect() {
        _uiState.update {
            it.copy(
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = null,
                isCropRatioInverted = false,
                pendingCropRect = CropRect(),
                pendingStraightenDegrees = 0f
            )
        }
    }

    fun applyPendingCrop() {
        continuousEditSnapshotted = false

        viewModelScope.launch {
            bitmapMutex.withLock {
                val cropRect = _uiState.value.pendingCropRect
                val straighten = _uiState.value.pendingStraightenDegrees
                if (cropRect.isFull && kotlin.math.abs(straighten) < 0.1f) return@withLock
                val original = _uiState.value.originalBitmap ?: return@withLock
                val working = _uiState.value.workingBitmap ?: return@withLock
                val lang = _uiState.value.settings.appLanguage
                pushHistory()
                _uiState.update { it.copy(isProcessing = true) }

                val (croppedOrig, croppedWork) = withContext(Dispatchers.Default) {
                    val o = BitmapProcessor.cropAndStraightenBitmap(original, cropRect, straighten)
                    val w = BitmapProcessor.cropAndStraightenBitmap(working, cropRect, straighten)
                    o to w
                }

                SmartSceneAnalyzer.invalidateCache()
                previewWorkingBitmap = null
                previewWorkingSource = null
                _uiState.update {
                    it.copy(
                        originalBitmap = croppedOrig,
                        workingBitmap = croppedWork,
                        transform = TransformState(),
                        selectedCropRatio = CropAspectRatio.FREE,
                        activeCustomCropRatio = null,
                        isCropRatioInverted = false,
                        pendingCropRect = CropRect(),
                        pendingStraightenDegrees = 0f,
                        hasGeometryEdits = true,
                        lastEditedAtMillis = System.currentTimeMillis(),
                        isProcessing = false,
                        statusMessage = AppStrings.statusCropApplied(lang)
                    )
                }
                triggerRender()
                analyzeCurrentSceneAsync(croppedWork)
            }
        }
    }

    fun selectFrame(frame: FrameStyle) {
        if (_uiState.value.activeFrame == frame) return
        val lang = _uiState.value.settings.appLanguage
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            it.copy(
                activeFrame = frame,
                statusMessage = AppStrings.statusFrameApplied(frame, lang)
            )
        }
        triggerRender()
    }

    // --- STUDIO STAMPS ---
    fun openStampsTab() {
        continuousEditSnapshotted = false
        _uiState.update {
            val nextStamp = if (it.stamp.style == StudioStampStyle.NONE) {
                it.stamp.copy(
                    style = StudioStampStyle.EXIF_BADGE,
                    placeInFrameMargin = it.activeFrame != FrameStyle.NONE
                )
            } else {
                it.stamp
            }
            it.copy(
                activeTab = EditorTab.STAMPS,
                stamp = nextStamp
            )
        }
        triggerRender()
    }

    fun selectStampStyle(style: StudioStampStyle) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            it.copy(stamp = it.stamp.copy(style = style))
        }
        triggerRender()
    }

    fun setStampLabel(label: String) {
        val clipped = label.take(StudioStampState.MAX_CUSTOM_STAMP_LABEL_CHARS)
        beginContinuousEdit()
        if (clipped.isNotBlank()) {
            prefs.edit().putString("stamp_saved_label", clipped).apply()
        }
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE && clipped.isNotBlank()) {
                StudioStampStyle.EXIF_BADGE
            } else {
                it.stamp.style
            }
            it.copy(stamp = it.stamp.copy(label = clipped, style = nextStyle))
        }
        triggerRender(coalesce = true)
    }

    fun selectStampPosition(position: StampPosition) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.CIRCULAR_SEAL else it.stamp.style
            it.copy(stamp = it.stamp.copy(position = position, style = nextStyle))
        }
        triggerRender()
    }

    fun selectStampColor(color: StampInkColor) {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.CIRCULAR_SEAL else it.stamp.style
            it.copy(stamp = it.stamp.copy(color = color, style = nextStyle))
        }
        triggerRender()
    }

    fun setStampOpacity(opacity: Float) {
        beginContinuousEdit()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.CIRCULAR_SEAL else it.stamp.style
            it.copy(stamp = it.stamp.copy(opacity = opacity.coerceIn(0.15f, 1.0f), style = nextStyle))
        }
        triggerRender(coalesce = true)
    }

    fun setStampSize(sizeScale: Float) {
        beginContinuousEdit()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.CIRCULAR_SEAL else it.stamp.style
            it.copy(stamp = it.stamp.copy(sizeScale = sizeScale.coerceIn(0.6f, 1.8f), style = nextStyle))
        }
        triggerRender(coalesce = true)
    }

    fun setStampRotation(degrees: Float) {
        val clamped = degrees.coerceIn(-15f, 15f)
        val snapped = if (kotlin.math.abs(clamped) < 0.8f) 0f else clamped
        beginContinuousEdit()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.CIRCULAR_SEAL else it.stamp.style
            it.copy(stamp = it.stamp.copy(rotationDegrees = snapped, style = nextStyle))
        }
        triggerRender(coalesce = true)
    }

    fun toggleStampDate() {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            val nextStyle = if (it.stamp.style == StudioStampStyle.NONE) StudioStampStyle.EXIF_BADGE else it.stamp.style
            it.copy(stamp = it.stamp.copy(includeDate = !it.stamp.includeDate, style = nextStyle))
        }
        triggerRender()
    }

    fun toggleStampFrameMargin() {
        continuousEditSnapshotted = false
        pushHistory()
        _uiState.update {
            val nextMargin = !it.stamp.placeInFrameMargin
            val nextStampStyle = if (nextMargin && it.stamp.style == StudioStampStyle.NONE) {
                StudioStampStyle.EDITION_BLOCK
            } else {
                it.stamp.style
            }
            it.copy(stamp = it.stamp.copy(placeInFrameMargin = nextMargin, style = nextStampStyle))
        }
        triggerRender()
    }

    fun applyStampPreset(preset: StampPreset) {
        val lang = _uiState.value.settings.appLanguage
        continuousEditSnapshotted = false
        pushHistory()
        prefs.edit().putString("stamp_saved_label", preset.label).apply()
        _uiState.update {
            it.copy(
                stamp = it.stamp.copy(
                    style = preset.style,
                    label = preset.label,
                    position = preset.position,
                    color = preset.color,
                    opacity = preset.opacity,
                    sizeScale = preset.sizeScale,
                    rotationDegrees = preset.rotationDegrees,
                    includeDate = preset.includeDate
                ),
                statusMessage = AppStrings.statusStampPresetApplied(preset, lang)
            )
        }
        triggerRender()
    }

    fun resetStamp() {
        val lang = _uiState.value.settings.appLanguage
        continuousEditSnapshotted = false
        pushHistory()
        val savedLabel = prefs.getString("stamp_saved_label", StudioStampState.DEFAULT_STAMP_LABEL)
            ?.takeIf { it.isNotBlank() } ?: StudioStampState.DEFAULT_STAMP_LABEL
        _uiState.update {
            it.copy(
                stamp = StudioStampState(style = StudioStampStyle.NONE, label = savedLabel),
                statusMessage = AppStrings.statusStampReset(lang)
            )
        }
        triggerRender()
    }

    fun resetAllEdits() {
        val state = _uiState.value
        val orig = state.originalBitmap ?: return
        val lang = state.settings.appLanguage
        continuousEditSnapshotted = false
        enhanceJob?.cancel()
        sceneAnalyzeJob?.cancel()
        histogramJob?.cancel()
        SmartSceneAnalyzer.invalidateCache()
        pushHistory(isBitmapMutated = false)
        val cleanCopy = orig.copy(Bitmap.Config.ARGB_8888, true)
        previewWorkingBitmap = null
        previewWorkingSource = null
        val savedLabel = prefs.getString("stamp_saved_label", StudioStampState.DEFAULT_STAMP_LABEL)
            ?.takeIf { it.isNotBlank() } ?: StudioStampState.DEFAULT_STAMP_LABEL
        _uiState.update {
            it.copy(
                workingBitmap = cleanCopy,
                adjustments = AdjustmentState(),
                activePreset = FilterPresets.NONE,
                filterIntensity = 1.0f,
                colorGrade = ColorGradeState(),
                activeLut = null,
                lutIntensity = 1.0f,
                curves = CurvesState(),
                hsl = HslState(),
                transform = TransformState(),
                selectedCropRatio = CropAspectRatio.FREE,
                activeCustomCropRatio = null,
                isCropRatioInverted = false,
                pendingCropRect = CropRect(),
                pendingStraightenDegrees = 0f,
                activeFrame = FrameStyle.NONE,
                stamp = StudioStampState(style = StudioStampStyle.NONE, label = savedLabel),
                watermark = WatermarkState(),
                smartEnhance = SmartEnhanceState(
                    detectedScene = it.smartEnhance.detectedScene,
                    skinCoverageRatio = it.smartEnhance.skinCoverageRatio,
                    sceneConfidence = it.smartEnhance.sceneConfidence
                ),
                hasRetouchEdits = false,
                hasGeometryEdits = false,
                isMagicEnhanced = false,
                lastEditedAtMillis = System.currentTimeMillis(),
                statusMessage = AppStrings.statusAllEditsReset(lang)
            )
        }
        triggerRender()
        analyzeCurrentSceneAsync(cleanCopy)
    }

    private fun applyTransformInternal(transformUpdate: (TransformState) -> TransformState) {
        val lang = _uiState.value.settings.appLanguage

        viewModelScope.launch {
            bitmapMutex.withLock {
                val original = _uiState.value.originalBitmap ?: return@withLock
                val working = _uiState.value.workingBitmap ?: return@withLock
                val newTransform = transformUpdate(_uiState.value.transform)
                pushHistory()
                _uiState.update { it.copy(isProcessing = true) }

                val (transformedOriginal, transformedWorking) = withContext(Dispatchers.Default) {
                    val origT = BitmapProcessor.transformBitmap(
                        original,
                        rotationDegrees = newTransform.rotationDegrees,
                        flipHorizontal = newTransform.flipHorizontal,
                        flipVertical = newTransform.flipVertical,
                        cropRatio = newTransform.cropRatio
                    )
                    val workT = BitmapProcessor.transformBitmap(
                        working,
                        rotationDegrees = newTransform.rotationDegrees,
                        flipHorizontal = newTransform.flipHorizontal,
                        flipVertical = newTransform.flipVertical,
                        cropRatio = newTransform.cropRatio
                    )
                    origT to workT
                }

                SmartSceneAnalyzer.invalidateCache()
                previewWorkingBitmap = null
                previewWorkingSource = null
                _uiState.update {
                    it.copy(
                        originalBitmap = transformedOriginal,
                        workingBitmap = transformedWorking,
                        transform = TransformState(),
                        selectedCropRatio = CropAspectRatio.FREE,
                        activeCustomCropRatio = null,
                        isCropRatioInverted = false,
                        pendingCropRect = CropRect(),
                        pendingStraightenDegrees = 0f,
                        hasGeometryEdits = true,
                        lastEditedAtMillis = System.currentTimeMillis(),
                        isProcessing = false,
                        statusMessage = AppStrings.statusTransformApplied(lang)
                    )
                }
                triggerRender()
                analyzeCurrentSceneAsync(transformedWorking)
            }
        }
    }

    // --- BEFORE / AFTER COMPARE ---
    fun setComparing(isComparing: Boolean) {
        _uiState.update { it.copy(isComparing = isComparing) }
    }

    fun toggleComparing() {
        _uiState.update { it.copy(isComparing = !it.isComparing) }
    }

    fun toggleSplitView() {
        _uiState.update { it.copy(isSplitView = !it.isSplitView) }
    }

    fun setSplitRatio(ratio: Float) {
        _uiState.update { it.copy(splitRatio = ratio.coerceIn(0f, 1f)) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // --- RENDER PIPELINE ---
    private fun getOrCreatePreviewProxy(working: Bitmap): Bitmap {
        val cached = previewWorkingBitmap
        if (previewWorkingSource === working && cached != null && !cached.isRecycled) {
            return cached
        }
        val proxy = BitmapProcessor.createPreviewProxy(working, maxDimension = 1080)
        previewWorkingSource = working
        previewWorkingBitmap = proxy
        return proxy
    }

    private fun triggerRender(coalesce: Boolean = false, forceFullRes: Boolean = false) {
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            if (coalesce) {
                delay(16L)
            }
            val state = _uiState.value
            val working = state.workingBitmap ?: return@launch
            if (working.isRecycled) return@launch

            val useProxy = coalesce && !forceFullRes && (working.width > 1080 || working.height > 1080)
            val renderedPair = withContext(Dispatchers.Default) {
                val sourceBmp = if (useProxy) getOrCreatePreviewProxy(working) else working
                val isProxy = sourceBmp !== working
                val r = BitmapProcessor.renderAdjustments(
                    source = sourceBmp,
                    adjustments = state.adjustments,
                    preset = state.activePreset,
                    filterIntensity = state.filterIntensity,
                    curves = state.curves,
                    hsl = state.hsl,
                    frameStyle = state.activeFrame,
                    colorGrade = state.colorGrade,
                    lut = state.activeLut,
                    lutIntensity = state.lutIntensity,
                    stamp = state.stamp,
                    smartEnhance = state.smartEnhance,
                    watermark = state.watermark
                )
                ensureActive()
                r to isProxy
            }

            _uiState.update {
                it.copy(
                    displayBitmap = renderedPair.first,
                    isDisplayProxy = renderedPair.second
                )
            }
            if (state.activeTab == EditorTab.CURVES && working !== lastHistogramBitmap) {
                refreshCurvesHistogramIfNeeded()
            }
            if (!coalesce) {
                scheduleAutoDraftSave()
            }
        }
    }

    suspend fun ensureFullResolutionRendered(): Bitmap? {
        val currentState = _uiState.value
        val existingDisplay = currentState.displayBitmap
        if (!currentState.isDisplayProxy && existingDisplay != null && !existingDisplay.isRecycled && renderJob?.isActive != true) {
            return existingDisplay
        }
        renderJob?.cancel()
        val state = _uiState.value
        val working = state.workingBitmap ?: return state.displayBitmap
        if (working.isRecycled) return null

        val rendered = withContext(Dispatchers.Default) {
            BitmapProcessor.renderAdjustments(
                source = working,
                adjustments = state.adjustments,
                preset = state.activePreset,
                filterIntensity = state.filterIntensity,
                curves = state.curves,
                hsl = state.hsl,
                frameStyle = state.activeFrame,
                colorGrade = state.colorGrade,
                lut = state.activeLut,
                lutIntensity = state.lutIntensity,
                stamp = state.stamp,
                smartEnhance = state.smartEnhance,
                watermark = state.watermark
            )
        }
        _uiState.update {
            it.copy(
                displayBitmap = rendered,
                isDisplayProxy = false
            )
        }
        return rendered
    }

    // --- EXPORT & SHARE ---
    fun openSaveModal() {
        val lang = _uiState.value.settings.appLanguage
        val current = _uiState.value
        if (current.displayBitmap == null) {
            _uiState.update { it.copy(statusMessage = AppStrings.statusNoPhotoToSave(lang)) }
            return
        }
        if (!current.isDisplayProxy && renderJob?.isActive != true) {
            _uiState.update { it.copy(showSaveModal = true) }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isProcessing = true) }
                val full = ensureFullResolutionRendered()
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        showSaveModal = full != null
                    )
                }
            }
        }
    }

    fun closeSaveModal() {
        _uiState.update { it.copy(showSaveModal = false) }
    }

    fun closeSaveSuccessModal() {
        _uiState.update { it.copy(showSaveSuccessModal = false) }
    }

    fun saveToGallery(
        customFilename: String? = null,
        format: ExportFormat? = null,
        quality: Int? = null,
        targetMaxDimension: Int? = null
    ) {
        if (_uiState.value.displayBitmap == null) return
        val currentSettings = _uiState.value.settings
        val lang = currentSettings.appLanguage
        val targetFormat = format ?: currentSettings.exportFormat
        val targetQuality = quality ?: currentSettings.jpegQuality
        val compressFormat = if (targetFormat == ExportFormat.PNG) {
            Bitmap.CompressFormat.PNG
        } else {
            Bitmap.CompressFormat.JPEG
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    showSaveModal = false,
                    statusMessage = AppStrings.statusSaving(lang)
                )
            }
            val display = ensureFullResolutionRendered()
            if (display == null) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusNoPhotoToSave(lang)
                    )
                }
                return@launch
            }
            val result = ImageExporter.saveToGallery(
                context = getApplication(),
                bitmap = display,
                customFilename = customFilename,
                format = compressFormat,
                quality = targetQuality,
                targetMaxDimension = targetMaxDimension,
                stripSensitiveExif = currentSettings.stripSensitiveExif
            )
            _uiState.update { state ->
                if (result.isSuccess) {
                    val savedInfo = result.getOrNull()
                    state.copy(
                        isProcessing = false,
                        savedImageInfo = savedInfo,
                        showSaveSuccessModal = true,
                        statusMessage = AppStrings.statusSaved(lang)
                    )
                } else {
                    state.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusSaveFailed(lang, result.exceptionOrNull()?.message)
                    )
                }
            }
        }
    }

    fun shareImage(onIntentReady: (android.content.Intent) -> Unit) {
        if (_uiState.value.displayBitmap == null) return
        val currentSettings = _uiState.value.settings
        val lang = currentSettings.appLanguage
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, statusMessage = AppStrings.statusPreparingShare(lang)) }
            val display = ensureFullResolutionRendered()
            if (display == null) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = AppStrings.statusShareFailed(lang, null)
                    )
                }
                return@launch
            }
            val result = ImageExporter.shareBitmap(
                context = getApplication(),
                bitmap = display,
                stripSensitiveExif = currentSettings.stripSensitiveExif
            )
            _uiState.update { it.copy(isProcessing = false) }
            result.onSuccess { intent ->
                onIntentReady(intent)
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = AppStrings.statusShareFailed(lang, err.localizedMessage)) }
            }
        }
    }

    override fun onCleared() {
        renderJob?.cancel()
        enhanceJob?.cancel()
        histogramJob?.cancel()
        photoLoadJob?.cancel()
        updateCheckJob?.cancel()
        batchJob?.cancel()
        autoDraftJob?.cancel()
        sceneAnalyzeJob?.cancel()
        previewWorkingBitmap = null
        previewWorkingSource = null
        lastHistogramBitmap = null
        SmartSceneAnalyzer.invalidateCache()
        super.onCleared()
    }
}
