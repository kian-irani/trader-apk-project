package ir.trader.journal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import ir.trader.journal.data.TraderAppContainer

@Composable
internal fun AppNavigationGraph(
    navController: NavHostController,
    container: TraderAppContainer,
    state: AppNavigationState,
    modifier: Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.ONBOARDING.route,
        modifier = modifier,
    ) {
        registerOnboardingRoutes(navController, container, state)
        registerDailyRoutes(navController, container, state)
        registerPersonalTradingRoutes(navController, container, state)
        registerReportsPlannerRoutes(navController, container, state)
    }
}
