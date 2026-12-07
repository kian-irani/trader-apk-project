package ir.trader.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.navigation.AppNavigation
import ir.trader.journal.ui.theme.TraderJournalTheme

class NativeMainActivity : ComponentActivity() {
    private val appContainer by lazy { TraderAppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            val settings by appContainer.settings.settings.collectAsState(initial = AppSettings())
            TraderJournalTheme(themeMode = settings.themeMode) {
                AppNavigation(appContainer)
            }
        }
    }
}
