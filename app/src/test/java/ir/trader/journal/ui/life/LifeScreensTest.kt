package ir.trader.journal.ui.life

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LifeScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sleepFormValidatesAndPersistsUtcInstants() {
        var saved: SleepRecord? = null
        composeRule.setContent {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = { saved = it },
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                )
            }
        }

        composeRule.onNodeWithTag("sleep_date").performTextClearance()
        composeRule.onNodeWithTag("sleep_date").performTextInput("2026-12-06")
        composeRule.onNodeWithTag("sleep_bedtime").performTextClearance()
        composeRule.onNodeWithTag("sleep_bedtime").performTextInput("23:00")
        composeRule.onNodeWithTag("sleep_wake_date").performTextClearance()
        composeRule.onNodeWithTag("sleep_wake_date").performTextInput("2026-12-07")
        composeRule.onNodeWithTag("sleep_wake_time").performTextClearance()
        composeRule.onNodeWithTag("sleep_wake_time").performTextInput("07:00")
        composeRule.onNodeWithTag("sleep_save").performClick()

        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(480L, saved!!.durationMinutes)
            assertEquals(3, saved!!.quality ?: 0)
        }
    }

    @Test
    fun habitCanBeCreatedAndDailyProgressIsLogged() {
        var savedHabit: Habit? = null
        var savedLog: HabitLog? = null
        val date = LocalDate.now(ZoneId.of("Asia/Tehran"))
        val habit = Habit(id = "water", title = "آب", unit = "لیوان", targetValue = 8.0, createdAtEpochMillis = 1L)
        composeRule.setContent {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = listOf(habit),
                    todayLogs = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = { savedHabit = it },
                    onSaveHabitLog = { savedLog = it },
                )
            }
        }

        composeRule.onNodeWithText("عادت‌ها").performClick()
        composeRule.onNodeWithText("آب").fetchSemanticsNode()
        composeRule.onNodeWithText("ثبت +۱").performClick()
        composeRule.onNodeWithText("افزودن عادت").performClick()
        composeRule.onNodeWithTag("habit_title").performTextInput("مطالعه")
        composeRule.onNodeWithTag("habit_save").performClick()

        composeRule.runOnIdle {
            assertNotNull(savedHabit)
            assertEquals("مطالعه", savedHabit!!.title)
            assertNotNull(savedLog)
            assertEquals("water", savedLog!!.habitId)
            assertEquals(date.toEpochDay(), savedLog!!.dateEpochDay)
            assertEquals(1.0, savedLog!!.value, 0.0)
        }
    }
}
