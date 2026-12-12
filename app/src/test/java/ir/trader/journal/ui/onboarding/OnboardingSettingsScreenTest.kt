package ir.trader.journal.ui.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OnboardingSettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun firstRunShowsWelcomeAndSavesInitialPreferences() {
        var completed: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

        composeRule.onNodeWithText("به ژورنال تریدر خوش آمدید").assertIsDisplayed()
        advanceToProfile()
        advanceToSave()
        composeRule.runOnIdle {
            assertNotNull(completed)
            assertTrue(completed!!.hasCompletedOnboarding)
            assertEquals("Asia/Tehran", completed!!.timezoneId)
            assertEquals("metric", completed!!.unitsSystem)
        }
    }


    @Test
    fun onboardingCanKeepSleepEnabledWhenDailyPlannerIsDisabled() {
        var completed: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) { completed = it } }
        }

        advanceToProfile()
        composeRule.onNodeWithTag("onboarding_module_planner").performScrollTo().performClick()
        advanceToSave()
        composeRule.runOnIdle {
            assertNotNull(completed)
            assertEquals(AppSettings().enabledModules - "planner", completed!!.enabledModules)
        }
    }

    @Test
    fun invalidTimezoneDoesNotCompleteOnboarding() {
        var completed: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

        advanceToProfile()
        composeRule.onNodeWithTag("onboarding_timezone").performTextClearance()
        composeRule.onNodeWithTag("onboarding_timezone").performTextInput("Not/AZone")
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithText("منطقه زمانی معتبر نیست.").fetchSemanticsNode()
        composeRule.runOnIdle { assertFalse(completed?.hasCompletedOnboarding == true) }
    }

    @Test
    fun onboardingCanBeSkippedWithoutChangingExistingDefaults() {
        var completed: AppSettings? = null
        val initial = AppSettings(enabledModules = setOf("planner", "trading"))
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(initial = initial) { completed = it }
            }
        }

        composeRule.onNodeWithTag("onboarding_skip").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertNotNull(completed)
            assertTrue(completed!!.hasCompletedOnboarding)
            assertEquals(initial.enabledModules, completed!!.enabledModules)
            assertEquals(initial.timezoneId, completed!!.timezoneId)
        }
    }

    @Test
    fun onboardingPermissionPageIsOptionalAndDoesNotRequestAccessAutomatically() {
        composeRule.setContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) {} }
        }

        advanceToProfile()
        composeRule.onNodeWithTag("onboarding_permissions_toggle").performScrollTo().performClick()
        composeRule.onNodeWithText("مرکز دسترسی‌ها").fetchSemanticsNode()
        composeRule.onNodeWithText("آلارم دقیق یادآورها").fetchSemanticsNode()
        composeRule.onNodeWithText("دسترسی اعلان‌های MT5").fetchSemanticsNode()
        composeRule.onNodeWithText("آلارم دقیق یادآورها").fetchSemanticsNode()
        composeRule.onNodeWithTag("onboarding_permissions_back").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").assertIsDisplayed()
    }


    private fun advanceToProfile() {
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_timezone").assertIsDisplayed()
    }

    private fun advanceToRoutine() {
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_wake_time").assertIsDisplayed()
    }

    private fun advanceToSave() {
        repeat(3) {
            composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        }
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
    }

    @Test
    fun wizardPersistsRoutineWindowsAndSelectedPlannerTemplateOnlyAtCompletion() {
        var savedProfile: ir.trader.journal.domain.model.OnboardingProfile? = null
        var savedSettings: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    onComplete = {},
                    onProfileSaved = { settings, profile ->
                        savedSettings = settings
                        savedProfile = profile
                    },
                )
            }
        }

        advanceToProfile()
        composeRule.onNodeWithTag("onboarding_broker_utc_offset")
            .performTextClearance()
            .performTextInput("+2")
        advanceToRoutine()
        composeRule.onNodeWithTag("onboarding_wake_time")
            .performTextClearance()
            .performTextInput("07:45")
        composeRule.onNodeWithTag("onboarding_sleep_time")
            .performTextClearance()
            .performTextInput("00:30")
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_window_start_london")
            .performTextClearance()
            .performTextInput("10:30")
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_template_checkbox_builtin:practice")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertNotNull(savedProfile)
            assertNotNull(savedSettings)
            assertEquals(2, savedSettings!!.brokerUtcOffsetHours)
            assertEquals(465, savedProfile!!.wakeMinuteOfDay)
            assertEquals(30, savedProfile!!.sleepMinuteOfDay)
            assertEquals(630, savedProfile!!.tradingWindows.first { it.id == "london" }.startMinuteOfDay)
            assertEquals("builtin:practice", savedProfile!!.selectedPlannerTemplateId)
            assertTrue(savedProfile!!.welcomeTourCompleted)
        }
    }

    @Test
    fun wizardResumesAtTheSavedStepAndCanNavigateBack() {
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    onComplete = {},
                    initialProfile = ir.trader.journal.domain.model.OnboardingProfile(lastCompletedStep = 2),
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_wake_time").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_back").performScrollTo().performClick()
        composeRule.onNodeWithText("پروفایل").assertIsDisplayed()
    }


    @Test
    fun onboardingSavesProfileProgressAndSettingsDraftBeforeFinalConfirmation() {
        var savedProfile: ir.trader.journal.domain.model.OnboardingProfile? = null
        var savedDraft: AppSettings? = null
        var completed = false
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    onComplete = { completed = true },
                    onSaveProgress = { savedProfile = it },
                    onSaveSettingsDraft = { savedDraft = it },
                )
            }
        }

        advanceToProfile()
        composeRule.onNodeWithTag("onboarding_timezone")
            .performTextClearance()
            .performTextInput("Europe/Berlin")
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertNotNull(savedDraft)
            assertEquals("Europe/Berlin", savedDraft!!.timezoneId)
            assertFalse(savedDraft!!.hasCompletedOnboarding)
            assertNotNull(savedProfile)
            assertEquals(2, savedProfile!!.lastCompletedStep)
            assertFalse(completed)
        }
    }

    @Test
    fun settingsResetPreferencesRequiresExplicitConfirmationAndUsesAtomicCallback() {
        var resetCount = 0
        var saveCount = 0
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    onSave = { saveCount++ },
                    onResetPreferences = { resetCount++ },
                )
            }
        }

        composeRule.onNodeWithTag("settings_search")
            .performTextInput("reset")
        composeRule.onNodeWithTag("settings_reset_preferences").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_reset_confirm").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(1, resetCount)
            assertEquals(0, saveCount)
        }
    }

    @Test
    fun settingsCanOpenTheRoutineEditor() {
        var editCount = 0
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    onSave = {},
                    onEditRoutine = { editCount++ },
                )
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("روتین")
        composeRule.onNodeWithTag("settings_edit_routine").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, editCount) }
    }

    @Test
    fun settingsCanSelectAndPersistAmoledTheme() {
        var saved: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithText("AMOLED black").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals("amoled", saved?.themeMode) }
    }

    @Test
    fun settingsExposeBackupAndRestoreEntryPoint() {
        var opened = false
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    onSave = {},
                    onOpenBackup = { opened = true },
                )
            }
        }
        composeRule.onNodeWithTag("settings_open_backup").performScrollTo().performClick()
        composeRule.runOnIdle { assertTrue(opened) }
    }

    @Test
    fun settingsRemainScrollableAtLargeSystemFontScale() {
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.8f),
            ) {
                TraderJournalTheme {
                    SettingsScreen(
                        settings = AppSettings(hasCompletedOnboarding = true),
                        onSave = {},
                        onOpenBackup = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("settings_open_backup").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsRemainReadableAndScrollableInRtlAtLargeFontScale() {
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.6f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    SettingsScreen(
                        settings = AppSettings(hasCompletedOnboarding = true),
                        onSave = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("تنظیمات برنامه").assertIsDisplayed()
        composeRule.onNodeWithText("پوسته").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsRemainReadableAndReachableInRtlAtIntermediateFontScale() {
        var renderedDirection: LayoutDirection? = null
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    SettingsScreen(
                        settings = AppSettings(
                            hasCompletedOnboarding = true,
                            enabledModules = setOf("planner", "sleep", "trading", "journal", "reports"),
                        ),
                        onSave = {},
                        onOpenBackup = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("تنظیمات برنامه").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_module_category_life").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_module_category_trading").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_open_backup").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
        }
    }

    @Test
    fun settingsShowBundledFontAttributionAndLicense() {
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "فونت فارسی: Vazirmatn • فونت لاتین: Inter • مجوز هر دو: SIL Open Font License 1.1",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsGroupModuleControlsIntoClearCategoryCards() {
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(
                        hasCompletedOnboarding = true,
                        enabledModules = setOf("planner", "sleep", "trading", "journal", "reports"),
                    ),
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_category_life")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("settings_module_category_trading")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("settings_module_planner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_module_trading").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun enablingJournalAutomaticallyEnablesItsTradingPrerequisite() {
        var saved: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(
                        hasCompletedOnboarding = true,
                        enabledModules = setOf("planner"),
                    ),
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_journal").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(setOf("planner", "trading", "journal"), saved?.enabledModules)
        }
    }

    @Test
    fun disablingPlannerKeepsStandaloneModulesAndOnlyHidesDependentReports() {
        var saved: AppSettings? = null
        val allModules = setOf(
            "planner", "sleep", "habits", "fitness", "study",
            "personal", "trading", "journal", "reports",
        )
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true, enabledModules = allModules),
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_planner").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_module_dependency_notice").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("داده‌های ثبت‌شده حذف نمی‌شوند", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(setOf("sleep", "habits", "fitness", "study", "personal", "trading", "journal"), saved?.enabledModules)
        }
    }

    @Test
    fun disablingTradingHidesJournalAndReportsButKeepsIndependentLifeModules() {
        var saved: AppSettings? = null
        val allModules = setOf(
            "planner", "sleep", "habits", "fitness", "study",
            "personal", "trading", "journal", "reports",
        )
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true, enabledModules = allModules),
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_trading").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_module_dependency_notice").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("داده‌های ثبت‌شده حذف نمی‌شوند", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(
                setOf("planner", "sleep", "habits", "fitness", "study", "personal"),
                saved?.enabledModules,
            )
        }
    }

    @Test
    fun mt5ConsentMustBeEnabledBeforeOpeningAndroidNotificationSettingsAndIsPersisted() {
        var saved: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(
                        hasCompletedOnboarding = true,
                        autoJournalEnabled = false,
                    ),
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_mt5_notification_access")
            .performScrollTo()
            .assertIsNotEnabled()
        composeRule.onNodeWithTag("settings_mt5_consent")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("settings_mt5_notification_access")
            .assertIsEnabled()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertTrue(saved!!.autoJournalEnabled)
        }
    }

    @Test
    fun settingsExposePermissionCenterAndMt5ConsentControls() {
        var saved: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithText("مرکز دسترسی‌ها").fetchSemanticsNode()
        composeRule.onNodeWithText("آلارم دقیق یادآورها").fetchSemanticsNode()
        composeRule.onNodeWithText("دسترسی اعلان‌های MT5").fetchSemanticsNode()
        composeRule.onNodeWithText("درخواست اجازه اعلان").fetchSemanticsNode()
        composeRule.onNodeWithText(
            "پس از فعال‌کردن رضایت و اعطای دسترسی Android، اعلان‌های معاملاتی MT5 به صف رویدادهای در انتظار بررسی افزوده می‌شوند. اعلان برنامه‌های دیگر پردازش نمی‌شوند و هیچ معامله‌ای بدون تأیید شما نهایی نمی‌شود.",
        ).fetchSemanticsNode()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertTrue(saved!!.hasCompletedOnboarding)
        }
    }
}
