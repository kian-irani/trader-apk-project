package ir.trader.journal.ui.planner

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlannerAccessibilityRegressionTest {
    @get:Rule val composeRule = createComposeRule()

    private val date = LocalDate.of(2026, 12, 8)

    private fun task(id: String, title: String, minute: Int) = PlannerTask(
        id = id,
        title = title,
        scheduledDateEpochDay = date.toEpochDay(),
        startMinuteOfDay = minute,
        priority = 2,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun todayDashboardRemainsReadableAndReachableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        val scheduledTask = task("large-font-task", "تمرین قدرتی", 600)

        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 2f),
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    TodayScreen(
                        tasks = listOf(scheduledTask),
                        statuses = listOf(
                            DailyTaskStatus(
                                taskId = scheduledTask.id,
                                dateEpochDay = date.toEpochDay(),
                                state = DailyTaskState.DONE,
                            ),
                        ),
                        date = date,
                        localeTag = "fa-IR",
                        currentMinuteOfDay = 500,
                        onOpenPlanner = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("امروز").assertIsDisplayed()
        composeRule.onNodeWithTag("today_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پیشرفت امروز").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("10:00، تمرین قدرتی، انجام‌شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("today_open_planner").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
        }
    }

    @Test
    fun plannerCanReachItsTaskAndPrimaryActionAtLargeFontScale() {
        val scheduledTask = task("planner-large-font", "مطالعه زبان", 450)
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.8f),
            ) {
                TraderJournalTheme {
                    PlannerScreen(
                        tasks = listOf(scheduledTask),
                        statuses = emptyList(),
                        selectedDate = date,
                        localeTag = "fa-IR",
                        onDateChange = {},
                        onSaveTask = {},
                        onDeleteTask = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("برنامه‌ریز").assertIsDisplayed()
        composeRule.onNodeWithTag("planner_task_${scheduledTask.id}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("planner_add_task").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun todayDashboardRemainsReachableAtIntermediateFontScale() {
        var renderedDirection: LayoutDirection? = null
        val scheduledTask = task("medium-font-task", "مطالعه روزانه", 600)
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    TodayScreen(
                        tasks = listOf(scheduledTask),
                        statuses = listOf(
                            DailyTaskStatus(
                                taskId = scheduledTask.id,
                                dateEpochDay = date.toEpochDay(),
                                state = DailyTaskState.DONE,
                            ),
                        ),
                        date = date,
                        localeTag = "fa-IR",
                        currentMinuteOfDay = 500,
                        onOpenPlanner = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("امروز").assertIsDisplayed()
        composeRule.onNodeWithTag("today_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پیشرفت امروز").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("10:00، مطالعه روزانه، انجام‌شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("today_open_planner").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
        }
    }

}
