package ir.trader.journal.ui.life

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.Instant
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
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun renderReminderTime(localeTag: String) {
        val reminder = Reminder(
            id = "locale-reminder",
            title = "Wake up",
            hour = 7,
            minute = 5,
            daysMask = 127,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L,
        )
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = localeTag) {
                ReminderSection(
                    reminders = listOf(reminder),
                    notificationsGranted = true,
                    onRequestNotificationPermission = {},
                    onSave = {},
                    onDelete = {},
                )
            }
        }
    }

    private fun renderSleepDateRange(localeTag: String) {
        val bedtime = Instant.parse("2026-12-16T22:00:00Z").toEpochMilli()
        val wakeTime = Instant.parse("2026-12-17T05:30:00Z").toEpochMilli()
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = localeTag) {
                LifeScreen(
                    sleepRecords = listOf(
                        SleepRecord(id = "locale-sleep", bedtimeEpochMillis = bedtime, wakeTimeEpochMillis = wakeTime, createdAtEpochMillis = 1L),
                    ),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                    enabledModules = setOf("sleep"),
                )
            }
        }
    }

    @Test
    fun sleepDateAndTimeRespectEnglishLocale() {
        renderSleepDateRange("en-US")
        composeRule.onNodeWithText("2026/12/17 • 01:30 to 09:00").assertIsDisplayed()
        composeRule.onNodeWithText("Sleep duration: 7 h 30 min").assertIsDisplayed()
    }

    @Test
    fun sleepDateAndTimeRespectPersianLocale() {
        renderSleepDateRange("fa-IR")
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۶ • ۰۱:۳۰ تا ۰۹:۰۰").assertIsDisplayed()
        composeRule.onNodeWithText("مدت خواب: ۷ ساعت و ۳۰ دقیقه").assertIsDisplayed()
    }

    @Test
    fun englishLocaleUsesEnglishResourcesAcrossLifeSections() {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = "en-US") {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                    enabledModules = setOf("sleep", "habits", "planner"),
                )
            }
        }

        composeRule.onNodeWithText("Health & habits").assertIsDisplayed()
        composeRule.onNodeWithText("Sleep").performClick()
        composeRule.onNodeWithText("Automatic sleep tracking").assertIsDisplayed()
        composeRule.onNodeWithText("Sleep history").assertIsDisplayed()
        composeRule.onNodeWithText("Habits").performClick()
        composeRule.onNodeWithText("My habits").assertIsDisplayed()
        composeRule.onNodeWithText("No habits have been created yet.").assertIsDisplayed()
        composeRule.onNodeWithText("Reminders").performClick()
        composeRule.onNodeWithText("Daily reminders").assertIsDisplayed()
        composeRule.onNodeWithText("No active reminders have been recorded.").assertIsDisplayed()
    }

    @Test
    fun localRepositoryLoadingHasAConsistentAccessibleState() {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                    isLoading = true,
                    enabledModules = setOf("sleep"),
                )
            }
        }
        composeRule.onNodeWithTag("life_loading").assertIsDisplayed()
        composeRule.onNodeWithText("در حال بارگذاری اطلاعات…").assertIsDisplayed()
    }

    @Test
    fun sleepTrackingUsesHealthConnectInsteadOfManualEntry() {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                )
            }
        }

        composeRule.onNodeWithTag("life_screen_header").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت خودکار خواب").fetchSemanticsNode()
        composeRule.onNodeWithText(
            "اطلاعات خواب از برنامه‌های سلامت متصل به Health Connect خوانده می‌شود؛ ثبت دستی خواب در این بخش انجام نمی‌شود.",
        ).fetchSemanticsNode()
        assertEquals(0, composeRule.onAllNodesWithTag("sleep_date").fetchSemanticsNodes().size)
    }

    @Test
    fun emptyLifeSectionsExplainWhatCanBeAddedOrConnected() {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                )
            }
        }
        composeRule.onNodeWithTag("life_sleep_empty").assertIsDisplayed()
        composeRule.onNodeWithText("هنوز داده‌ای از Health Connect وارد نشده است.").assertIsDisplayed()
        composeRule.onNodeWithText("عادت‌ها").performClick()
        composeRule.onNodeWithTag("life_habits_empty").assertIsDisplayed()
        composeRule.onNodeWithText("یادآورها").performClick()
        composeRule.onNodeWithTag("life_reminders_empty").assertIsDisplayed()
    }

    @Test
    fun habitCanBeCreatedAndDailyProgressIsLogged() {
        var savedHabit: Habit? = null
        var savedLog: HabitLog? = null
        val date = LocalDate.now(ZoneId.of("Asia/Tehran"))
        val habit = Habit(id = "water", title = "آب", unit = "لیوان", targetValue = 8.0, createdAtEpochMillis = 1L)
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = "fa-IR") {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = listOf(habit),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = { savedHabit = it },
                    onSaveHabitLog = { savedLog = it },
                    onSaveReminder = {},
                    onDeleteReminder = {},
                )
            }
        }

        composeRule.onNodeWithText("عادت‌ها").performClick()
        composeRule.onNodeWithText("آب").assertIsDisplayed()
        composeRule.onNodeWithText("پیشرفت امروز: ۰ از ۸ لیوان").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت +۱").performClick()
        composeRule.onNodeWithText("افزودن عادت").performClick()
        composeRule.onNodeWithTag("habit_title").performTextInput("مطالعه")
        composeRule.onNodeWithTag("habit_target").performTextClearance()
        composeRule.onNodeWithTag("habit_target").performTextInput("۸٫۵")
        composeRule.onNodeWithTag("habit_save").performClick()

        composeRule.runOnIdle {
            assertNotNull(savedHabit)
            assertEquals("مطالعه", savedHabit!!.title)
            assertEquals(8.5, savedHabit!!.targetValue, 0.0)
            assertNotNull(savedLog)
            assertEquals("water", savedLog!!.habitId)
            assertEquals(date.toEpochDay(), savedLog!!.dateEpochDay)
            assertEquals(1.0, savedLog!!.value, 0.0)
        }
    }
    @Test
    fun sleepAndHabitsStayAvailableAndRemindersStayHiddenWithoutPlanner() {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = {},
                    onDeleteReminder = {},
                    enabledModules = setOf("sleep", "habits"),
                )
            }
        }

        composeRule.onNodeWithTag("life_tab_sleep").assertIsDisplayed()
        composeRule.onNodeWithTag("life_tab_habits").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("life_tab_reminders").fetchSemanticsNodes().size)
    }

    @Test
    fun reminderDisplayTimeUsesEnglishDigits() {
        renderReminderTime("en-US")
        composeRule.onNodeWithText("07:05").assertIsDisplayed()
    }

    @Test
    fun reminderDisplayTimeUsesPersianDigits() {
        renderReminderTime("fa-IR")
        composeRule.onNodeWithText("۰۷:۰۵").assertIsDisplayed()
    }

    @Test
    fun reminderCanBeCreatedWithWeeklyRecurrence() {
        var saved: Reminder? = null
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                LifeScreen(
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    todayLogs = emptyList(),
                    reminders = emptyList(),
                    timezoneId = "Asia/Tehran",
                    onSaveSleep = {},
                    onDeleteSleep = {},
                    onSaveHabit = {},
                    onSaveHabitLog = {},
                    onSaveReminder = { saved = it },
                    onDeleteReminder = {},
                )
            }
        }

        composeRule.onNodeWithText("یادآورها").performClick()
        composeRule.onNodeWithTag("reminder_add").performClick()
        composeRule.onNodeWithTag("reminder_title").performTextInput("آب خوردن")
        composeRule.onNodeWithTag("reminder_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("آب خوردن", saved!!.title)
            assertEquals(8, saved!!.hour)
            assertEquals(0, saved!!.minute)
            assertEquals(127, saved!!.daysMask)
        }
    }

}
