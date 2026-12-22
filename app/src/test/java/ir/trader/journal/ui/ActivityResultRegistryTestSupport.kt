package ir.trader.journal.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.AndroidComposeTestRule

/**
 * Compose's Android test rule does not consistently expose the Activity Result
 * registry to nested launchers under Robolectric. Supply the real test Activity
 * owner to the composition, matching the production Activity content setup.
 */
internal fun <A : ComponentActivity> AndroidComposeTestRule<*, A>.setContentWithActivityResultRegistryOwner(
    content: @Composable () -> Unit,
) {
    setContent {
        CompositionLocalProvider(
            LocalActivityResultRegistryOwner provides activity,
            content = content,
        )
    }
}
