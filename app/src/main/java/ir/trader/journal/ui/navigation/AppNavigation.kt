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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = AppDestination.fromRoute(backStackEntry?.destination?.route)

    Scaffold(
        topBar = {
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
                if (current != AppDestination.SETTINGS) {
                    TextButton(onClick = { navController.navigate(AppDestination.SETTINGS.route) }) {
                        Text("تنظیمات")
                    }
                }
            }
        },
        bottomBar = {
            if (current != AppDestination.SETTINGS) {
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
            startDestination = AppDestination.TODAY.route,
            modifier = Modifier.padding(contentPadding).fillMaxSize(),
        ) {
            AppDestination.entries.forEach { destination ->
                composable(destination.route) {
                    DestinationPlaceholder(
                        destination = destination,
                        onOpenSettings = { navController.navigate(AppDestination.SETTINGS.route) },
                    )
                }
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
                AppDestination.TODAY -> "پایه بومی آماده است؛ داشبورد در NATIVE-05 ساخته می‌شود."
                AppDestination.PLANNER -> "برنامه‌ریز بومی در NATIVE-05 پیاده‌سازی می‌شود."
                AppDestination.CHECKLIST -> "چک‌لیست و ذخیره‌سازی در NATIVE-05 پیاده‌سازی می‌شوند."
                AppDestination.TRADING -> "برنامه‌ریز و ژورنال ترید در NATIVE-09 پیاده‌سازی می‌شوند."
                AppDestination.REPORTS -> "گزارش‌ها و تحلیل‌ها در NATIVE-12 پیاده‌سازی می‌شوند."
                AppDestination.SETTINGS -> "خوشامدگویی، تنظیمات و مدیریت مجوزها در NATIVE-03 پیاده‌سازی می‌شوند."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (destination != AppDestination.SETTINGS) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onOpenSettings) { Text("رفتن به تنظیمات") }
        }
    }
}
