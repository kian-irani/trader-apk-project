package ir.trader.journal.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

private val AppContentMaxWidth = 1_280.dp

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
internal fun appNavigationSuiteType(
    adaptiveInfo: WindowAdaptiveInfo,
    showNavigation: Boolean,
): NavigationSuiteType = if (showNavigation) {
    NavigationSuiteScaffoldDefaults.navigationSuiteType(adaptiveInfo)
} else {
    NavigationSuiteType.None
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
internal fun AppNavigationSuite(
    current: AppDestination,
    destinations: List<AppDestination>,
    showNavigation: Boolean,
    adaptiveInfo: WindowAdaptiveInfo,
    modifier: Modifier = Modifier,
    onNavigate: (AppDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = appNavigationSuiteType(adaptiveInfo, showNavigation),
        navigationItems = {
            if (showNavigation) {
                destinations.forEach { destination ->
                    NavigationSuiteItem(
                        modifier = Modifier.testTag("app_navigation_\${destination.route}"),
                        selected = current == destination,
                        onClick = { onNavigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.labelRes), maxLines = 1) },
                    )
                }
            }
        },
    ) {
        Box(
            modifier = Modifier.fillMaxSize().testTag("adaptive_content_container"),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = AppContentMaxWidth)
                    .fillMaxSize()
                    .testTag("adaptive_content_frame"),
            ) {
                content()
            }
        }
    }
}
