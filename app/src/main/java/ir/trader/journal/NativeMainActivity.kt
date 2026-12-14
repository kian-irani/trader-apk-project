package ir.trader.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.navigation.AppNavigation
import ir.trader.journal.ui.theme.TraderJournalTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class NativeMainActivity : ComponentActivity() {
    private val appContainer by lazy { TraderAppContainer(applicationContext) }
    @Volatile
    private var startupReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !startupReady }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        recoverBeforeShowingApp()
    }

    private fun recoverBeforeShowingApp() {
        lifecycleScope.launch {
            try {
                appContainer.fullAppBackupRepository.recoverInterruptedRestore()
                runCatching { appContainer.tradeAttachmentRepository.pruneOrphanFiles() }
                startupReady = true
                showAppContent()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                startupReady = true
                showRecoveryFailure()
            }
        }
    }

    private fun showAppContent() {
        setContent {
            val settings by appContainer.settings.settings.collectAsState(initial = AppSettings())
            TraderJournalTheme(
                themeMode = settings.themeMode,
                localeTag = settings.localeTag,
                reduceMotionEnabled = settings.reduceMotion,
            ) {
                AppNavigation(appContainer)
            }
        }
    }

    private fun showRecoveryFailure() {
        setContent {
            TraderJournalTheme {
                RestoreRecoveryFailureScreen(onRetry = {
                    startupReady = false
                    recoverBeforeShowingApp()
                })
            }
        }
    }
}

@Composable
private fun RestoreRecoveryFailureScreen(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.restore_recovery_failed),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text(stringResource(R.string.restore_recovery_retry))
        }
    }
}
