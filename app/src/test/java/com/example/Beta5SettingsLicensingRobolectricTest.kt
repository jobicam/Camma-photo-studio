package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.BetaReleaseSchedule
import com.example.model.LegalNoticeCategory
import com.example.model.LicenseFilterOption
import com.example.model.OpenSourceDependencyScope
import com.example.model.OpenSourceLicenseCatalog
import com.example.model.SettingsCategory
import com.example.processing.AppUpdateChecker
import com.example.ui.SettingsScreen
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class Beta5SettingsLicensingRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun openSourceCatalog_hasUniqueAttributionsAndExcludesDisabledCloudSdks() {
        val entries = OpenSourceLicenseCatalog.ENTRIES
        assertTrue(entries.size >= 10)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)

        // Ensure bundled font and core runtime libraries are attributed
        assertTrue(entries.any { it.id == "kantumruy_pro_font" })
        assertTrue(entries.any { it.id == "androidx_camerax" })
        assertTrue(entries.any { it.id == "androidx_compose" })

        // Ensure disabled metered cloud SDKs are not falsely listed
        val combinedNames = entries.joinToString(" ") { "${it.id} ${it.name}".lowercase() }
        assertFalse(combinedNames.contains("firebase"))
        assertFalse(combinedNames.contains("recaptcha"))
        assertFalse(combinedNames.contains("retrofit"))

        // Filter and search behavior
        val oflOnly = OpenSourceLicenseCatalog.filter("", LicenseFilterOption.FONT_OFL)
        assertEquals(1, oflOnly.size)
        assertEquals("kantumruy_pro_font", oflOnly.first().id)

        val mitOnly = OpenSourceLicenseCatalog.filter("", LicenseFilterOption.MIT)
        assertTrue(mitOnly.any { it.id == "robolectric" })

        val searchSquare = OpenSourceLicenseCatalog.filter("square", LicenseFilterOption.ALL)
        assertEquals(2, searchSquare.size)
    }

    @Test
    fun beta5VersionAndBilingualLicensingStrings_areCompleteInEnglishAndKhmer() {
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
        assertTrue(
            AppUpdateChecker.compareSemanticVersions(
                BetaReleaseSchedule.BETA_5.versionName,
                BetaReleaseSchedule.BETA_4.versionName
            ) > 0
        )

        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER
        val pairs = mutableListOf(
            AppStrings.aboutAndPrivacy(en) to AppStrings.aboutAndPrivacy(km),
            AppStrings.proprietaryRightsBadge(en) to AppStrings.proprietaryRightsBadge(km),
            AppStrings.proprietaryAppSub(en) to AppStrings.proprietaryAppSub(km),
            AppStrings.openSourceLicensesTitle(en) to AppStrings.openSourceLicensesTitle(km),
            AppStrings.privacyBiometricsTitle(en) to AppStrings.privacyBiometricsTitle(km),
            AppStrings.licensesSheetTitle(en) to AppStrings.licensesSheetTitle(km),
            AppStrings.licensesSheetSubtitle(en) to AppStrings.licensesSheetSubtitle(km),
            AppStrings.licensesTabOss(en) to AppStrings.licensesTabOss(km),
            AppStrings.licensesTabLegal(en) to AppStrings.licensesTabLegal(km),
            AppStrings.beta5ActiveBadge(en) to AppStrings.beta5ActiveBadge(km),
            AppStrings.beta5ActiveSummary(en) to AppStrings.beta5ActiveSummary(km),
            AppStrings.introReleaseBadge("3.0.0-beta.5", en) to AppStrings.introReleaseBadge("3.0.0-beta.5", km)
        )
        LegalNoticeCategory.entries.forEach { cat ->
            pairs.add(AppStrings.legalNoticeTitle(cat, en) to AppStrings.legalNoticeTitle(cat, km))
            pairs.add(AppStrings.legalNoticeBadge(cat, en) to AppStrings.legalNoticeBadge(cat, km))
            pairs.add(AppStrings.legalNoticeBody(cat, en) to AppStrings.legalNoticeBody(cat, km))
            pairs.add(AppStrings.legalNoticeLawNote(cat, en) to AppStrings.legalNoticeLawNote(cat, km))
        }
        LicenseFilterOption.entries.forEach { opt ->
            pairs.add(AppStrings.licenseFilterLabel(opt, en) to AppStrings.licenseFilterLabel(opt, km))
        }
        OpenSourceDependencyScope.entries.forEach { scope ->
            pairs.add(AppStrings.licenseScopeLabel(scope, en) to AppStrings.licenseScopeLabel(scope, km))
        }
        pairs.forEach { (enStr, kmStr) ->
            assertTrue("English string must not be blank", enStr.isNotBlank())
            assertTrue("Khmer string must not be blank", kmStr.isNotBlank())
        }
        assertTrue(AppStrings.introReleaseBadge("3.0.0-beta.5", en).contains("Beta 5"))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h915dp-port")
    fun settingsAboutRedesign_opensInteractiveLicensesAndLegalComplianceSheet() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = PhotoEditorViewModel(app)
        vm.updateSettings { it.copy(appLanguage = AppLanguage.ENGLISH) }
        vm.selectSettingsCategory(SettingsCategory.SYSTEM)

        composeTestRule.setContent {
            CammaTheme {
                SettingsScreen(viewModel = vm)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_about_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_about_identity_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_stable100_active_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_play_readiness_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_open_source_licenses_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_privacy_biometrics_row").performScrollTo().assertIsDisplayed()

        // Open interactive Licenses & Legal sheet on Open-Source tab
        composeTestRule.onNodeWithTag("settings_open_source_licenses_row").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("licenses_sheet_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("licenses_tab_oss").assertIsDisplayed()
        composeTestRule.onNodeWithTag("licenses_tab_legal").assertIsDisplayed()

        // Filter to Font / OFL, expand Kantumruy Pro card, and copy notice
        composeTestRule.onNodeWithTag("license_filter_ofl").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("license_card_kantumruy_pro_font").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(350)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("license_copy_kantumruy_pro_font").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Copied!").assertIsDisplayed()

        // Switch back to All and search for CameraX
        composeTestRule.onNodeWithTag("license_filter_all").performClick()
        composeTestRule.onNodeWithTag("license_search_input").performTextInput("CameraX")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("license_card_androidx_camerax").assertIsDisplayed()

        // Switch to Legal & Laws tab and verify all 4 compliance cards render
        composeTestRule.onNodeWithTag("licenses_tab_legal").performClick()
        composeTestRule.waitForIdle()
        listOf(
            "legal_notice_proprietary_app",
            "legal_notice_privacy_biometrics",
            "legal_notice_camera_export_consent",
            "legal_notice_trademark_warranty"
        ).forEach { tag ->
            composeTestRule.onNodeWithTag("licenses_legal_list").performScrollToNode(hasTestTag(tag))
            composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
        }

        // Close sheet
        composeTestRule.onNodeWithTag("close_licenses_sheet_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("licenses_sheet_root").assertDoesNotExist()
    }
}
