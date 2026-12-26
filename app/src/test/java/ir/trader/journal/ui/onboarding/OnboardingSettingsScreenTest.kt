package ir.trader.journal.ui.onboarding

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.CompositionLocalProvider
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.defaultPlannerTemplates
import java.time.LocalDate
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
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun welcomeTourAndTemplateSelectionPreviewApplyBeforeCompletingSetup() {
        var completed: AppSettings? = null
        var applied: ir.trader.journal.domain.model.PlannerGenerationPreview? = null
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    templates = defaultPlannerTemplates(),
                    existingTasks = emptyList(),
                    existingStatuses = emptyList(),
                    existingReminders = emptyList(),
                    today = LocalDate.of(2026, 12, 12),
                    showWelcomeTour = true,
                    showTemplateSelection = true,
                    onApplyTemplate = { applied = it },
                    onComplete = { completed = it },
                )
            }
        }

        composeRule.onNodeWithTag("welcome_tour_start").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_template_builtin:no-trade").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { applied != null && completed != null }

        composeRule.runOnIdle {
            assertEquals("builtin:no-trade", completed?.selectedPlannerTemplateId)
            assertTrue((applied?.tasksToUpsert?.size ?: 0) > 0)
            assertTrue(completed?.hasCompletedOnboarding == true)
        }
    }

    @Test
    fun settingsCanReopenTheWelcomeGuideWithoutResettingOnboarding() {
        var openedWelcomeGuide = false
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    onOpenWelcomeTour = { openedWelcomeGuide = true },
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_general").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_open_welcome_tour").performScrollTo().performClick()
        composeRule.runOnIdle { assertTrue(openedWelcomeGuide) }
    }

    @Test
    fun reduceMotionPreferenceCanBeEnabledAndSavedFromAppearanceSettings() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    initialGroup = "appearance",
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_reduce_motion").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()

        composeRule.runOnIdle { assertTrue(saved?.reduceMotion == true) }
    }

    @Test
    fun settingsCanOpenDirectlyToAppearanceGroup() {
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    initialGroup = "appearance",
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_appearance").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پوسته").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("settings_trading_windows").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun settingsGroupChipsFilterRiskAndHealthSections() {
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true), onSave = {})
            }
        }

        composeRule.onNodeWithTag("settings_group_health").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_group_placeholder").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("settings_trading_windows").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("settings_group_risk").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_group_placeholder").assertIsDisplayed()
    }

    @Test
    fun preferenceResetRequiresConfirmationAndUsesDedicatedCallback() {
        var reset = false
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true, displayName = "Trader"),
                    onResetPreferences = { reset = true },
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_privacy").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_reset_preferences").performScrollTo().performClick()
        composeRule.onNodeWithText("مطمئن هستید؟ فقط تنظیمات تغییر می‌کنند و سوابق محلی دست‌نخورده می‌مانند.").assertIsDisplayed()
        composeRule.onNodeWithText("انصراف").performClick()
        composeRule.runOnIdle { assertFalse(reset) }

        composeRule.onNodeWithTag("settings_reset_preferences").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_reset_confirm").performClick()
        composeRule.runOnIdle { assertTrue(reset) }
    }

    @Test
    fun welcomeTourRemainsReadableInRtlAtLargeFontScaleAndCanBeSkipped() {
        var completed: AppSettings? = null
        var renderedDirection: LayoutDirection? = null
        setPersianContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    OnboardingScreen(
                        initial = AppSettings(),
                        showWelcomeTour = true,
                        onComplete = { completed = it },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("welcome_tour_start").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_tour_skip").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_step_title").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
            assertEquals(null, completed)
        }
    }

    @Test
    fun firstRunShowsWelcomeAndSavesInitialPreferences() {
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

        composeRule.onNodeWithText("به دستیار زندگی و ترید خوش آمدید").fetchSemanticsNode()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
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
        setPersianContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) { completed = it } }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("trader_choice_planner").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertNotNull(completed)
            assertEquals(setOf("sleep", "trading"), completed!!.enabledModules)
        }
    }

    @Test
    fun invalidTimezoneDoesNotCompleteOnboarding() {
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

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
        setPersianContent {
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
        setPersianContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) {} }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_permissions_toggle").performScrollTo().performClick()
        composeRule.onNodeWithText("مرکز دسترسی‌ها").fetchSemanticsNode()
        composeRule.onNodeWithText("آلارم دقیق یادآورها").fetchSemanticsNode()
        composeRule.onNodeWithText("دسترسی اعلان‌های MT5").fetchSemanticsNode()
        composeRule.onNodeWithText("آلارم دقیق یادآورها").fetchSemanticsNode()
        composeRule.onNodeWithTag("onboarding_permissions_back").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").fetchSemanticsNode()
    }


    @Test
    fun onboardingWizardPersistsRoutineAndSupportsBackNavigation() {
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) { completed = it } }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_wake_time").performTextClearance()
        composeRule.onNodeWithTag("onboarding_wake_time").performTextInput("06:45")
        composeRule.onNodeWithTag("onboarding_sleep_time").performTextClearance()
        composeRule.onNodeWithTag("onboarding_sleep_time").performTextInput("23:15")
        composeRule.onNodeWithTag("onboarding_training_day_1").performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_back").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals("06:45", completed?.wakeTimeLocal)
            assertEquals("23:15", completed?.sleepTimeLocal)
            assertTrue((completed?.trainingDaysMask ?: 0) and 1 != 0)
        }
    }

    @Test
    fun onboardingRejectsMalformedRoutineTimeWithoutCompleting() {
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) { completed = it } }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_wake_time").performTextClearance()
        composeRule.onNodeWithTag("onboarding_wake_time").performTextInput("25:70")
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithText("ساعت بیداری باید با قالب HH:mm وارد شود.").fetchSemanticsNode()
        composeRule.runOnIdle { assertFalse(completed?.hasCompletedOnboarding == true) }
    }


    @Test
    fun settingsExposeAndSaveTypedRoutinePreferences() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithTag("settings_wake_time").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("settings_wake_time").performTextInput("06:30")
        composeRule.onNodeWithTag("settings_sleep_time").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("settings_sleep_time").performTextInput("23:30")
        composeRule.onNodeWithTag("settings_training_day_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals("06:30", saved?.wakeTimeLocal)
            assertEquals("23:30", saved?.sleepTimeLocal)
            assertTrue((saved?.trainingDaysMask ?: 0) and 1 == 0)
        }
    }

    @Test
    fun PersianTrainingWeekdayChipsUseMondayFirstStorageMask() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme { OnboardingScreen(initial = AppSettings()) { saved = it } }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_training_day_32").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()

        composeRule.runOnIdle { assertEquals(63, saved?.trainingDaysMask) }
    }

    @Test
    fun settingsCanConfigureAnOvernightTradingWindow() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithTag("settings_trading_windows").performScrollTo().performTextInput("22:00-02:00")
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(1, saved?.tradingWindows?.size)
            assertEquals(22 * 60, saved?.tradingWindows?.single()?.startMinuteOfDay)
            assertEquals(4 * 60, saved?.tradingWindows?.single()?.durationMinutes)
        }
    }

    @Test
    fun settingsRejectMalformedTradingWindowWithoutSaving() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithTag("settings_trading_windows").performScrollTo().performTextInput("25:00-26:00")
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_error").assertExists()
        composeRule.runOnIdle { assertEquals(null, saved) }
    }

    @Test
    fun settingsCanSelectAndPersistAmoledTheme() {
        var saved: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithText("مشکی AMOLED").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_save").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals("amoled", saved?.themeMode) }
    }

    @Test
    fun settingsExposeBackupAndRestoreEntryPoint() {
        var opened = false
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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
        AppModuleRegistry.modules.forEach { module ->
            composeRule.onNodeWithTag("settings_module_${module.id}")
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun enablingJournalAutomaticallyEnablesItsTradingPrerequisite() {
        var saved: AppSettings? = null
        setPersianContent {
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
        composeRule.onNodeWithText(
            "برای فعال‌کردن ژورنال معاملات، پیش‌نیازهای آن نیز فعال شدند: ترید",
        ).assertIsDisplayed()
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
        setPersianContent {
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
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true, enabledModules = allModules),
                    onSave = { saved = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_trading").performScrollTo().performClick()
        composeRule.onNodeWithText(
            "با غیرفعال‌کردن ترید، بخش‌های وابسته پنهان شدند: ژورنال معاملات، گزارش‌ها و تحلیل. داده‌های ذخیره‌شده حذف نشدند.",
        ).assertIsDisplayed()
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
        setPersianContent {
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
        setPersianContent {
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

    @Test
    fun riskSteppersUseExistingValidationBoundsAndPersistOnlyExplicitSelections() {
        var savedRisk: ir.trader.journal.data.settings.TradeRiskSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    riskSettings = ir.trader.journal.data.settings.TradeRiskSettings(),
                    onSaveRiskSettings = { savedRisk = it },
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_risk").performClick()
        composeRule.onNodeWithTag("risk_max_trades_stepper").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("افزایش، حداکثر معامله در روز، ۱ معامله").performClick()
        composeRule.onNodeWithContentDescription("افزایش، حداکثر معامله در روز، ۱ معامله").performClick()
        composeRule.onNodeWithContentDescription("افزایش، توقف پس از زیان (دقیقه)، ۵ دقیقه").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("افزایش، حداکثر افت سرمایه (%)، ۰٫۵ درصد").performScrollTo().performClick()
        composeRule.onNodeWithTag("risk_initial_balance").performScrollTo().performTextInput("10000")

        composeRule.onNodeWithTag("risk_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals("2", savedRisk?.maxTradesPerDay)
            assertEquals("1", savedRisk?.cooldownMinutes)
            assertEquals("0.01", savedRisk?.maxDrawdownPercent)
        }
        composeRule.onNodeWithTag("risk_settings_success").assertIsDisplayed()
    }

    @Test
    fun riskSaveFailureKeepsStepperValuesAndAllowsRetry() {
        var attempts = 0
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    riskSettings = ir.trader.journal.data.settings.TradeRiskSettings(maxTradesPerDay = "3"),
                    onSaveRiskSettings = {
                        attempts++
                        if (attempts == 1) error("temporary DataStore failure")
                    },
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_risk").performClick()
        composeRule.onNodeWithTag("risk_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("risk_settings_error").assertIsDisplayed()
        composeRule.onNodeWithText("3").assertIsDisplayed()
        composeRule.onNodeWithTag("risk_settings_save").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(2, attempts) }
        composeRule.onNodeWithTag("risk_settings_success").assertIsDisplayed()
    }

    @Test
    fun riskSettingsShowManualProfileAndSaveLocallyEnteredRules() {
        var savedRisk: ir.trader.journal.data.settings.TradeRiskSettings? = null
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(hasCompletedOnboarding = true),
                    riskSettings = ir.trader.journal.data.settings.TradeRiskSettings(),
                    onSaveRiskSettings = { savedRisk = it },
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_group_risk").performClick()
        composeRule.onNodeWithTag("risk_settings_card").assertIsDisplayed()
        composeRule.onNodeWithTag("risk_prop_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("risk_settings_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertNotNull(savedRisk) }
    }

    @Test
    fun onboardingModuleChipsEnableTransitiveDependenciesAndPersistSmartDefaults() {
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(enabledModules = setOf("sleep")),
                    onComplete = { completed = it },
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_module_choices").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("گزارش‌ها و تحلیل").assertExists()
        composeRule.onNodeWithTag("trader_choice_reports").performScrollTo().performClick()
        composeRule.onNodeWithText(
            "برای فعال‌کردن گزارش‌ها و تحلیل، پیش‌نیازهای آن نیز فعال شدند: برنامه‌ریزی روزانه، ترید",
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(
                setOf("sleep", "planner", "trading", "reports"),
                completed?.enabledModules,
            )
            assertTrue(completed?.hasCompletedOnboarding == true)
        }
    }

    @Test
    fun welcomeHeroUsesSharedV2ComponentAndKeepsStartAndSkipActions() {
        setPersianContent {
            TraderJournalTheme {
                WelcomeTourScreen(onStart = {}, onSkip = {})
            }
        }

        composeRule.onNodeWithTag("welcome_tour_hero").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("0%").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("welcome_tour_feature_0").assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_tour_start").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_tour_skip").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun onboardingRestoresWizardStepAndModuleChoicesAfterSavedStateRecreation() {
        var completed: AppSettings? = null
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    onComplete = { completed = it },
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("trader_choice_habits").performScrollTo().performClick()
        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithTag("onboarding_module_choices").assertIsDisplayed()
        composeRule.onNodeWithTag("trader_choice_habits").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertTrue(completed?.hasCompletedOnboarding == true)
            assertTrue("habits" in completed!!.enabledModules)
        }
    }

    @Test
    fun settingsModuleNamesAndDescriptionsUseLocalizedResources() {
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(
                    settings = AppSettings(
                        hasCompletedOnboarding = true,
                        enabledModules = setOf("planner", "trading"),
                    ),
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithTag("settings_module_planner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("برنامه‌ریزی روزانه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("برنامه روزانه، زمان‌بندی و چک‌لیست فعالیت‌ها")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun onboardingModuleChoicesRemainReachableInRtlAtLargeFontScale() {
        setPersianContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    OnboardingScreen(initial = AppSettings(), onComplete = {})
                }
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_module_choices").performScrollTo().assertIsDisplayed()
        AppModuleRegistry.modules.forEach { module ->
            composeRule.onNodeWithTag("trader_choice_${module.id}").assertExists()
        }
    }

    @Test
    fun templatePreviewShowsLoadingUntilPlannerDataIsAvailable() {
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    existingDataLoaded = false,
                    showTemplateSelection = true,
                    onComplete = {},
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_template_builtin:no-trade").performScrollTo().performClick()
        composeRule.onNodeWithText("برای پیش‌نمایش ایمن، داده‌های فعلی برنامه در حال بارگذاری است…")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun templateSelectionHasAnExplicitEmptyErrorWhenNoTemplateExists() {
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    templates = emptyList(),
                    showTemplateSelection = true,
                    onComplete = {},
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithText("یک قالب برنامه انتخاب کنید.").assertIsDisplayed()
    }

    @Test
    fun templateApplyFailureKeepsReviewStepAndCanBeRetried() {
        var attempts = 0
        var completed: AppSettings? = null
        setPersianContent {
            TraderJournalTheme {
                OnboardingScreen(
                    initial = AppSettings(),
                    templates = defaultPlannerTemplates(),
                    showTemplateSelection = true,
                    onApplyTemplate = {
                        attempts++
                        error("temporary planner storage failure")
                    },
                    onComplete = { completed = it },
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_template_builtin:no-trade").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("اعمال قالب انتخاب‌شده انجام نشد. قالب را بررسی و دوباره تلاش کنید.")
            .assertIsDisplayed()

        composeRule.onNodeWithTag("onboarding_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(2, attempts)
            assertEquals(null, completed)
        }
        composeRule.onNodeWithTag("onboarding_error").assertIsDisplayed()
    }

    @Test
    fun onboardingProgressHeaderUsesEnglishResources() {
        composeRule.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme(localeTag = "en-US") {
                    OnboardingScreen(
                        initial = AppSettings(),
                        onComplete = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Welcome to Life & Trading Assistant").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_step_title").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Your information stays on this device. You can skip any step and change it later in Settings.",
        ).assertIsDisplayed()
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        composeRule.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("fa-IR"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
