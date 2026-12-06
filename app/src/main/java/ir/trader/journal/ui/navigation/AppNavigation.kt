package ir.trader.journal.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.onboarding.OnboardingScreen
import ir.trader.journal.ui.onboarding.SettingsScreen
import ir.trader.journal.ui.planner.TodayDashboard
import ir.trader.journal.ui.planner.PlannerScreen
import ir.trader.journal.ui.planner.ChecklistScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(container: TraderAppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = AppDestination.fromRoute(backStackEntry?.destination?.route)
    val settings by container.settings.settings.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    LaunchedEffect(settings.hasCompletedOnboarding, current) {
        if (settings.hasCompletedOnboarding && current == AppDestination.ONBOARDING) {
            navController.navigate(AppDestination.TODAY.route) {
                popUpTo(AppDestination.ONBOARDING.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        topBar = {
            if (current != AppDestination.ONBOARDING) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "دستیار زندگی و ترید",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (current == AppDestination.SETTINGS) {
                        TextButton(onClick = { navController.popBackStack() }) { Text("بازگشت") }
                    } else {
                        TextButton(onClick = { navController.navigate(AppDestination.SETTINGS.route) }) {
                            Text("تنظیمات")
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (current != AppDestination.SETTINGS && current != AppDestination.ONBOARDING) {
                NavigationBar {
                    AppDestination.primary.forEach { destination ->
                        NavigationBarItem(
                            selected = current == destination,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(destination.glyph, style = MaterialTheme.typography.titleMedium) },
                            label = { Text(destination.label, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.ONBOARDING.route,
            modifier = Modifier.padding(contentPadding).fillMaxSize(),
        ) {
            composable(AppDestination.ONBOARDING.route) {
                OnboardingScreen(
                    initial = settings,
                    onComplete = { completed ->
                        scope.launch {
                            container.settings.update { completed }
                        }
                    },
                )
            }
            composable(AppDestination.SETTINGS.route) {
                SettingsScreen(
                    settings = settings,
                    onSave = { updated ->
                        scope.launch { container.settings.update { updated } }
                    },
                )
            }
            composable(AppDestination.TODAY.route) {
                TodayDashboard(container.plannerRepository, settings.timezoneId, scope)
            }
            composable(AppDestination.PLANNER.route) {
                PlannerScreen(container.plannerRepository, scope, settings.timezoneId)
            }
            composable(AppDestination.CHECKLIST.route) {
                ChecklistScreen(container.plannerRepository, scope, settings.timezoneId)
            }
            composable(AppDestination.TRADING.route) {
                DestinationPlaceholder(AppDestination.TRADING) { navController.navigate(AppDestination.SETTINGS.route) }
            }
            composable(AppDestination.REPORTS.route) {
                DestinationPlaceholder(AppDestination.REPORTS) { navController.navigate(AppDestination.SETTINGS.route) }
            }
        }
    }
}

@Composable
private fun DestinationPlaceholder(
    destination: AppDestination,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = destination.label,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when (destination) {
                AppDestination.ONBOARDING -> "راه‌اندازی اولیه"
                AppDestination.TODAY -> "پایه بومی آماده است؛ داشبورد در NATIVE-05 ساخته می‌شود."
                AppDestination.PLANNER -> "برنامه‌ریز بومی در NATIVE-05 پیاده‌سازی می‌شود."
                AppDestination.CHECKLIST -> "چک‌لیست و ذخیره‌سازی در NATIVE-05 پیاده‌سازی می‌شوند."
                AppDestination.TRADING -> "برنامه‌ریز و ژورنال ترید در NATIVE-09 پیاده‌سازی می‌شوند."
                AppDestination.REPORTS -> "گزارش‌ها و تحلیل‌ها در NATIVE-12 پیاده‌سازی می‌شوند."
                AppDestination.SETTINGS -> "تنظیمات برنامه"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (destination != AppDestination.SETTINGS && destination != AppDestination.ONBOARDING) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onOpenSettings) { Text("رفتن به تنظیمات") }
        }
    }
}
