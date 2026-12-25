package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.BetaMilestone
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.SuccessGreen
import com.example.util.AppStrings

/**
 * Single source of truth for active release card/row metadata and roadmap
 * milestone colors shared across SettingsScreen and UpdateDialogModal.
 */
internal data class ActiveReleaseDisplayInfo(
    val cardTag: String,
    val settingsRowTag: String,
    val title: String,
    val dateLabel: String,
    val badge: String,
    val summary: String
)

internal object ReleaseStatusHelper {

    fun shouldShowActiveReleaseRow(versionName: String = BuildConfig.VERSION_NAME): Boolean =
        !versionName.contains("-") ||
            versionName.contains("rc.", ignoreCase = true) ||
            versionName.contains("beta.5", ignoreCase = true) ||
            versionName.contains("beta.4", ignoreCase = true)

    fun activeReleaseInfo(
        lang: AppLanguage,
        versionName: String = BuildConfig.VERSION_NAME
    ): ActiveReleaseDisplayInfo {
        return when {
            !versionName.contains("-") -> ActiveReleaseDisplayInfo(
                cardTag = "stable100_active_release_card",
                settingsRowTag = "settings_stable100_active_row",
                title = AppStrings.stable100ActiveTitle(lang),
                dateLabel = AppStrings.stable100ReleaseDateLabel(lang),
                badge = AppStrings.stable100ActiveBadge(lang),
                summary = AppStrings.stable100ActiveSummary(lang)
            )
            versionName.contains("rc.4", ignoreCase = true) -> ActiveReleaseDisplayInfo(
                cardTag = "rc4_active_release_card",
                settingsRowTag = "settings_rc4_active_row",
                title = AppStrings.rc4ActiveTitle(lang),
                dateLabel = AppStrings.rc4ReleaseDateLabel(lang),
                badge = AppStrings.rc4ActiveBadge(lang),
                summary = AppStrings.rc4ActiveSummary(lang)
            )
            versionName.contains("rc.3", ignoreCase = true) -> ActiveReleaseDisplayInfo(
                cardTag = "rc3_active_release_card",
                settingsRowTag = "settings_rc3_active_row",
                title = AppStrings.rc3ActiveTitle(lang),
                dateLabel = AppStrings.rc3ReleaseDateLabel(lang),
                badge = AppStrings.rc3ActiveBadge(lang),
                summary = AppStrings.rc3ActiveSummary(lang)
            )
            versionName.contains("rc.2", ignoreCase = true) -> ActiveReleaseDisplayInfo(
                cardTag = "rc2_active_release_card",
                settingsRowTag = "settings_rc2_active_row",
                title = AppStrings.rc2ActiveTitle(lang),
                dateLabel = AppStrings.rc2ReleaseDateLabel(lang),
                badge = AppStrings.rc2ActiveBadge(lang),
                summary = AppStrings.rc2ActiveSummary(lang)
            )
            versionName.contains("rc.", ignoreCase = true) -> ActiveReleaseDisplayInfo(
                cardTag = "rc1_active_release_card",
                settingsRowTag = "settings_rc1_active_row",
                title = AppStrings.rc1ActiveTitle(lang),
                dateLabel = AppStrings.rc1ReleaseDateLabel(lang),
                badge = AppStrings.rc1ActiveBadge(lang),
                summary = AppStrings.rc1ActiveSummary(lang)
            )
            versionName.contains("beta.5", ignoreCase = true) -> ActiveReleaseDisplayInfo(
                cardTag = "beta5_active_release_card",
                settingsRowTag = "settings_beta5_active_row",
                title = AppStrings.beta5ActiveTitle(lang),
                dateLabel = AppStrings.beta5ReleaseDateLabel(lang),
                badge = AppStrings.beta5ActiveBadge(lang),
                summary = AppStrings.beta5ActiveSummary(lang)
            )
            else -> ActiveReleaseDisplayInfo(
                cardTag = "beta4_active_release_card",
                settingsRowTag = "settings_beta4_active_row",
                title = AppStrings.beta4ActiveTitle(lang),
                dateLabel = AppStrings.beta4ReleaseDateLabel(lang),
                badge = AppStrings.beta4ActiveBadge(lang),
                summary = AppStrings.beta4ActiveSummary(lang)
            )
        }
    }

    fun milestoneBadgeColor(milestone: BetaMilestone, daysLeft: Long): Color = when {
        daysLeft <= 0L -> SuccessGreen
        milestone.id == "v111" -> AccentPurple
        milestone.id == "v110" -> AccentCyan
        milestone.id == "rc1" -> SuccessGreen
        milestone.id == "beta5" -> AccentCyan
        milestone.id == "beta4" -> AccentPurple
        milestone.id == "beta3" -> AccentCyan
        else -> AccentAmber
    }
}
