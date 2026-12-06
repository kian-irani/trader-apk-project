package ir.trader.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.ui.navigation.AppNavigation
import ir.trader.journal.ui.theme.TraderJournalTheme

class NativeMainActivity : ComponentActivity() {
    private val appContainer by lazy { TraderAppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TraderJournalTheme {
                AppNavigation(appContainer)
            }
        }
    }
}
