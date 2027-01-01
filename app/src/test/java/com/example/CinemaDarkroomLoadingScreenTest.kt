package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.model.AppLanguage
import com.example.ui.components.IntroLoadingScreen
import com.example.ui.theme.CammaTheme
import com.example.util.AppStrings
import com.example.viewmodel.EditorUiState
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
@Config(sdk = [36], qualifiers = "w400dp-h800dp-port")
class CinemaDarkroomLoadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun partialWarmup_showsMilestonesAndHidesQuickActions() {
        composeTestRule.setContent {
            CammaTheme {
                IntroLoadingScreen(
                    isWorkspaceReady = false,
                    areLutsLoaded = true,
                    areProjectsLoaded = false,
                    isSampleEngineReady = false,
                    lang = AppLanguage.ENGLISH,
                    autoDismiss = false,
                    onFinished = {},
                    onOpenCamera = {},
                    onOpenEditor = {},
                    onOpenCollage = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("intro_loading_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_aperture_fstop").assertIsDisplayed().assertTextContains("f/8.0", substring = true)
        composeTestRule.onNodeWithTag("intro_milestone_luts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_milestone_room").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_milestone_engine").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_status_text").assertTextContains("Room", substring = true)
        composeTestRule.onNodeWithTag("intro_quick_actions").assertDoesNotExist()
    }

    @Test
    fun allMilestonesReady_opensApertureAndQuickActionsRouteOnce() {
        var cameraCalls = 0
        var editorCalls = 0
        var collageCalls = 0

        composeTestRule.setContent {
            CammaTheme {
                IntroLoadingScreen(
                    isWorkspaceReady = true,
                    areLutsLoaded = true,
                    areProjectsLoaded = true,
                    isSampleEngineReady = true,
                    lang = AppLanguage.ENGLISH,
                    autoDismiss = false,
                    onFinished = {},
                    onOpenCamera = { cameraCalls++ },
                    onOpenEditor = { editorCalls++ },
                    onOpenCollage = { collageCalls++ }
                )
            }
        }

        composeTestRule.onNodeWithTag("intro_aperture_fstop").assertIsDisplayed().assertTextContains("f/1.4", substring = true)
        composeTestRule.onNodeWithTag("intro_quick_actions").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_quick_camera").assertIsDisplayed().performClick()
        // Dispatch guard ensures subsequent taps do not double-navigate
        composeTestRule.onNodeWithTag("intro_quick_editor").performClick()
        composeTestRule.onNodeWithTag("intro_quick_collage").performClick()

        assertEquals(1, cameraCalls)
        assertEquals(0, editorCalls)
        assertEquals(0, collageCalls)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w800dp-h400dp-land")
    fun landscapeReady_displaysApertureQuickActionsAndCollageRoutes() {
        var collageCalls = 0
        composeTestRule.setContent {
            CammaTheme {
                IntroLoadingScreen(
                    isWorkspaceReady = true,
                    lang = AppLanguage.KHMER,
                    autoDismiss = false,
                    onFinished = {},
                    onOpenCamera = {},
                    onOpenEditor = {},
                    onOpenCollage = { collageCalls++ }
                )
            }
        }

        composeTestRule.onNodeWithTag("intro_loading_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_aperture_fstop").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_milestone_luts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_milestone_room").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_milestone_engine").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_quick_collage").assertIsDisplayed().performClick()
        assertEquals(1, collageCalls)
    }

    @Test
    fun editorUiState_isWorkspaceWarmedUpRequiresAllThreeRealMilestones() {
        assertFalse(EditorUiState().isWorkspaceWarmedUp)
        assertFalse(EditorUiState(areLutsLoaded = true, areProjectsLoaded = true).isWorkspaceWarmedUp)
        assertFalse(EditorUiState(areLutsLoaded = true, isSampleEngineReady = true).isWorkspaceWarmedUp)
        assertFalse(EditorUiState(areProjectsLoaded = true, isSampleEngineReady = true).isWorkspaceWarmedUp)
        assertTrue(
            EditorUiState(
                areLutsLoaded = true,
                areProjectsLoaded = true,
                isSampleEngineReady = true
            ).isWorkspaceWarmedUp
        )
        assertTrue(com.example.processing.AppUpdateChecker.compareSemanticVersions(BuildConfig.VERSION_NAME, "1.1.0") >= 0)
        assertTrue(BuildConfig.VERSION_CODE >= 2)
    }

    @Test
    fun cinemaDarkroomStrings_areBilingualAndNonBlank() {
        val en = AppLanguage.ENGLISH
        val km = AppLanguage.KHMER

        val distinctPairs = listOf(
            AppStrings.introMilestoneLuts(en) to AppStrings.introMilestoneLuts(km),
            AppStrings.introMilestoneRoom(en) to AppStrings.introMilestoneRoom(km),
            AppStrings.introMilestoneEngine(en) to AppStrings.introMilestoneEngine(km),
            AppStrings.introLoadingRoom(en) to AppStrings.introLoadingRoom(km),
            AppStrings.introQuickCamera(en) to AppStrings.introQuickCamera(km),
            AppStrings.introApertureState(false, en) to AppStrings.introApertureState(false, km),
            AppStrings.introApertureState(true, en) to AppStrings.introApertureState(true, km)
        )
        distinctPairs.forEach { (enStr, kmStr) ->
            assertTrue(enStr.isNotBlank())
            assertTrue(kmStr.isNotBlank())
            assertNotEquals(enStr, kmStr)
        }
        assertTrue(AppStrings.introQuickEditor(en).isNotBlank())
        assertTrue(AppStrings.introQuickCollage(en).isNotBlank())
    }
}
