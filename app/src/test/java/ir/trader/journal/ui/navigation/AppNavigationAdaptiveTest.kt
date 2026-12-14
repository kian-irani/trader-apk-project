package ir.trader.journal.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.window.core.layout.WindowSizeClass
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppNavigationAdaptiveTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun adaptiveInfo(
        widthDp: Float,
        heightDp: Float,
        isTabletop: Boolean = false,
    ) = WindowAdaptiveInfo(
        windowSizeClass = WindowSizeClass(widthDp, heightDp),
        windowPosture = Posture(isTabletop = isTabletop),
    )

    @Test
    fun compactWindowUsesBottomNavigationBar() {
        assertEquals(
            NavigationSuiteType.NavigationBar,
            appNavigationSuiteType(adaptiveInfo(widthDp = 360f, heightDp = 800f), showNavigation = true),
        )
    }

    @Test
    fun mediumAndExpandedWindowsUseNavigationRail() {
        val medium = appNavigationSuiteType(
            adaptiveInfo(widthDp = 700f, heightDp = 900f),
            showNavigation = true,
        )
        val expanded = appNavigationSuiteType(
            adaptiveInfo(widthDp = 1_000f, heightDp = 900f),
            showNavigation = true,
        )

        assertEquals(NavigationSuiteType.NavigationRail, medium)
        assertEquals(NavigationSuiteType.NavigationRail, expanded)
    }

    @Test
    fun tabletopPostureKeepsNavigationAtTheBottom() {
        assertEquals(
            NavigationSuiteType.NavigationBar,
            appNavigationSuiteType(
                adaptiveInfo(widthDp = 700f, heightDp = 900f, isTabletop = true),
                showNavigation = true,
            ),
        )
    }

    @Test
    fun hiddenDestinationsDoNotRenderNavigation() {
        assertEquals(
            NavigationSuiteType.None,
            appNavigationSuiteType(adaptiveInfo(widthDp = 360f, heightDp = 800f), showNavigation = false),
        )
    }

    @Test
    fun adaptiveShellRendersDestinationLabelsAndForwardsSelection() {
        var selectedDestination: AppDestination? = null
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                AppNavigationSuite(
                    current = AppDestination.TODAY,
                    destinations = listOf(AppDestination.TODAY, AppDestination.PLANNER),
                    showNavigation = true,
                    adaptiveInfo = adaptiveInfo(widthDp = 700f, heightDp = 900f),
                    onNavigate = { selectedDestination = it },
                ) {
                    Text("Adaptive content")
                }
            }
        }

        composeRule.onNodeWithText("Adaptive content").assertIsDisplayed()
        composeRule.onNodeWithText("Today").assertIsDisplayed()
        composeRule.onNodeWithTag("app_navigation_" + AppDestination.PLANNER.route).performClick()

        assertEquals(AppDestination.PLANNER, selectedDestination)
    }

    @Test
    fun hiddenAdaptiveNavigationKeepsContentVisible() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                AppNavigationSuite(
                    current = AppDestination.SETTINGS,
                    destinations = listOf(AppDestination.TODAY, AppDestination.PLANNER),
                    showNavigation = false,
                    adaptiveInfo = adaptiveInfo(widthDp = 1_000f, heightDp = 900f),
                    onNavigate = {},
                ) {
                    Text("Settings content")
                }
            }
        }

        composeRule.onNodeWithText("Settings content").assertIsDisplayed()
        composeRule.onNodeWithTag("app_navigation_" + AppDestination.TODAY.route).assertDoesNotExist()
        composeRule.onNodeWithTag("app_navigation_" + AppDestination.PLANNER.route).assertDoesNotExist()
    }
}
