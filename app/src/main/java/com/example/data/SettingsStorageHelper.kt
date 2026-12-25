package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppLanguage
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import com.example.model.CameraResolutionTier
import com.example.model.CameraWhiteBalance
import com.example.model.CropGridStyle
import com.example.model.CustomCropRatio
import com.example.model.ExportFormat
import com.example.model.StampInkColor
import com.example.model.StampPosition
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import com.example.model.UserSettings
import com.example.processing.AppUpdateChecker

/**
 * Encapsulates reading and writing [UserSettings] in SharedPreferences.
 * Extracted from PhotoEditorViewModel with zero key or default changes.
 */
object SettingsStorageHelper {

    fun load(prefs: SharedPreferences, context: Context): UserSettings {
        val langCode = prefs.getString("app_language", AppLanguage.SYSTEM.code)
        val lang = AppLanguage.values().firstOrNull { it.code == langCode } ?: AppLanguage.SYSTEM
        val fmtName = prefs.getString("export_format", ExportFormat.JPEG.name)
        val fmt = ExportFormat.values().firstOrNull { it.name == fmtName } ?: ExportFormat.JPEG
        val gridName = prefs.getString("default_crop_grid_style", CropGridStyle.RULE_OF_THIRDS.name)
        val gridStyle = CropGridStyle.values().firstOrNull { it.name == gridName } ?: CropGridStyle.RULE_OF_THIRDS
        val tabOrder = UserSettings.parseTabOrder(prefs.getString("editor_tab_order", null))
        val camStampStyleName = prefs.getString("camera_stamp_style", StudioStampStyle.NONE.name)
        val camStampStyle = StudioStampStyle.values().firstOrNull { it.name == camStampStyleName } ?: StudioStampStyle.NONE
        val camStampPosName = prefs.getString("camera_stamp_position", StampPosition.BOTTOM_LEFT.name)
        val camStampPos = StampPosition.values().firstOrNull { it.name == camStampPosName } ?: StampPosition.BOTTOM_LEFT
        val camStampColorName = prefs.getString("camera_stamp_color", StampInkColor.WHITE.name)
        val camStampColor = StampInkColor.values().firstOrNull { it.name == camStampColorName } ?: StampInkColor.WHITE
        val camStampLabel = StudioStampState.resolveCameraStampLabel(
            existingLabel = prefs.getString("camera_stamp_label", null),
            context = context
        )
        val camStampIncludeDate = prefs.getBoolean("camera_stamp_include_date", true)
        val camCaptureModeName = prefs.getString("camera_capture_mode", CameraCaptureMode.MAX_QUALITY.name)
        val camCaptureMode = CameraCaptureMode.values().firstOrNull { it.name == camCaptureModeName }
            ?: CameraCaptureMode.MAX_QUALITY
        val camEnhanceLevelName = prefs.getString("camera_enhance_level", CameraEnhanceLevel.NATURAL.name)
        val camEnhanceLevel = CameraEnhanceLevel.values().firstOrNull { it.name == camEnhanceLevelName }
            ?: CameraEnhanceLevel.NATURAL
        val camWhiteBalanceName = prefs.getString("camera_white_balance", CameraWhiteBalance.AUTO.name)
        val camWhiteBalance = CameraWhiteBalance.values().firstOrNull { it.name == camWhiteBalanceName }
            ?: CameraWhiteBalance.AUTO
        val camResolutionTierName = prefs.getString("camera_resolution_tier", CameraResolutionTier.ULTRA_4K.name)
        val camResolutionTier = CameraResolutionTier.values().firstOrNull { it.name == camResolutionTierName }
            ?: CameraResolutionTier.ULTRA_4K
        val camQuickReview = prefs.getBoolean("camera_quick_review", false)
        val camBeautyIntensity = prefs.getFloat("camera_beauty_intensity", 0f).coerceIn(0f, 1f)
        val storedFeedUrl = prefs.getString("update_feed_url", null)?.takeIf { it.isNotBlank() }
        val resolvedFeedUrl = AppUpdateChecker.resolveEffectiveFeedUrl(
            storedFeedUrl ?: AppUpdateChecker.DEFAULT_UPDATE_FEED_URL
        )
        if (!AppUpdateChecker.isCustomLinkEnabled() && storedFeedUrl != null && storedFeedUrl != resolvedFeedUrl) {
            prefs.edit().putString("update_feed_url", resolvedFeedUrl).apply()
        }
        return UserSettings(
            appLanguage = lang,
            exportFormat = fmt,
            jpegQuality = prefs.getInt("jpeg_quality", 95).coerceIn(70, 100),
            maxResolution = prefs.getInt("max_resolution", 2048),
            defaultFrontCamera = prefs.getBoolean("default_front_camera", false),
            mirrorFrontCamera = prefs.getBoolean("mirror_front_camera", true),
            showGridOverlay = prefs.getBoolean("show_grid_overlay", false),
            hapticFeedback = prefs.getBoolean("haptic_feedback", true),
            autoSaveDrafts = prefs.getBoolean("auto_save_drafts", true),
            autoCheckUpdates = prefs.getBoolean("auto_check_updates", true),
            updateFeedUrl = resolvedFeedUrl,
            editorTabOrder = tabOrder,
            defaultCropGridStyle = gridStyle,
            cameraStamp = StudioStampState(
                style = camStampStyle,
                label = camStampLabel,
                position = camStampPos,
                color = camStampColor,
                includeDate = camStampIncludeDate
            ),
            cameraCaptureMode = camCaptureMode,
            cameraEnhanceLevel = camEnhanceLevel,
            cameraWhiteBalance = camWhiteBalance,
            cameraResolutionTier = camResolutionTier,
            cameraQuickReview = camQuickReview,
            cameraBeautyIntensity = camBeautyIntensity,
            appLockEnabled = prefs.getBoolean("app_lock_enabled", false),
            biometricUnlockEnabled = prefs.getBoolean("biometric_unlock_enabled", true),
            lockOnBackground = prefs.getBoolean("lock_on_background", true),
            stripSensitiveExif = prefs.getBoolean("strip_sensitive_exif", true),
            favoritePresetIds = prefs.getStringSet("favorite_preset_ids", emptySet())?.toSet() ?: emptySet(),
            customCropRatios = CustomCropRatio.parseList(prefs.getString("custom_crop_ratios", null))
        )
    }

    fun persist(prefs: SharedPreferences, s: UserSettings) {
        val persistedFeedUrl = AppUpdateChecker.resolveEffectiveFeedUrl(s.updateFeedUrl)
        prefs.edit()
            .putString("app_language", s.appLanguage.code)
            .putString("export_format", s.exportFormat.name)
            .putInt("jpeg_quality", s.jpegQuality)
            .putInt("max_resolution", s.maxResolution)
            .putBoolean("default_front_camera", s.defaultFrontCamera)
            .putBoolean("mirror_front_camera", s.mirrorFrontCamera)
            .putBoolean("show_grid_overlay", s.showGridOverlay)
            .putBoolean("haptic_feedback", s.hapticFeedback)
            .putBoolean("auto_save_drafts", s.autoSaveDrafts)
            .putBoolean("auto_check_updates", s.autoCheckUpdates)
            .putString("update_feed_url", persistedFeedUrl)
            .putString("editor_tab_order", UserSettings.serializeTabOrder(s.editorTabOrder))
            .putString("default_crop_grid_style", s.defaultCropGridStyle.name)
            .putString("camera_stamp_style", s.cameraStamp.style.name)
            .putString("camera_stamp_label", s.cameraStamp.label)
            .putString("camera_stamp_position", s.cameraStamp.position.name)
            .putString("camera_stamp_color", s.cameraStamp.color.name)
            .putBoolean("camera_stamp_include_date", s.cameraStamp.includeDate)
            .putString("camera_capture_mode", s.cameraCaptureMode.name)
            .putString("camera_enhance_level", s.cameraEnhanceLevel.name)
            .putString("camera_white_balance", s.cameraWhiteBalance.name)
            .putString("camera_resolution_tier", s.cameraResolutionTier.name)
            .putBoolean("camera_quick_review", s.cameraQuickReview)
            .putFloat("camera_beauty_intensity", s.cameraBeautyIntensity.coerceIn(0f, 1f))
            .putBoolean("app_lock_enabled", s.appLockEnabled)
            .putBoolean("biometric_unlock_enabled", s.biometricUnlockEnabled)
            .putBoolean("lock_on_background", s.lockOnBackground)
            .putBoolean("strip_sensitive_exif", s.stripSensitiveExif)
            .putStringSet("favorite_preset_ids", s.favoritePresetIds.toSet())
            .putString("custom_crop_ratios", CustomCropRatio.serializeList(s.customCropRatios))
            .apply()
    }
}
