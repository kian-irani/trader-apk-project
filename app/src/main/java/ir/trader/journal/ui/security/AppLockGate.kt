package ir.trader.journal.ui.security

import android.app.KeyguardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.trader.journal.R
import ir.trader.journal.data.security.AppLockOperationResult
import ir.trader.journal.data.security.AppLockRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppLockGate(
    repository: AppLockRepository,
    onBiometricAuthentication: (onSuccess: () -> Unit) -> Unit,
    onDeviceCredentialAuthentication: (onSuccess: () -> Unit) -> Unit,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val config by repository.config.collectAsState(initial = null)
    var requiresUnlock by remember { mutableStateOf(true) }
    var recoveryMode by remember { mutableStateOf(false) }
    var deviceCredentialConfirmed by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(config) {
        val loaded = config ?: return@LaunchedEffect
        requiresUnlock = if (loaded.enabled) repository.requiresUnlock(System.currentTimeMillis()) else false
        if (loaded.enabled && !loaded.pinConfigured) {
            requiresUnlock = true
            recoveryMode = true
        }
    }

    LaunchedEffect(requiresUnlock, recoveryMode) {
        while (requiresUnlock || recoveryMode) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    DisposableEffect(lifecycleOwner, repository) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> scope.launch {
                    repository.markBackgrounded(System.currentTimeMillis())
                }
                Lifecycle.Event.ON_START -> scope.launch {
                    requiresUnlock = repository.evaluateForeground(System.currentTimeMillis())
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val loaded = config
    if (loaded == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!loaded.enabled || (!requiresUnlock && !recoveryMode)) {
        content()
        return
    }

    val biometricAvailable = loaded.biometricEnabled && AppLockBiometricSupport.isStrongBiometricAvailable(context)
    val keyguard = remember(context) { context.getSystemService(KeyguardManager::class.java) }
    val deviceCredentialAvailable = keyguard?.isDeviceSecure == true
    val remainingLockout = (loaded.state.lockedUntilEpochMillis - nowMillis).coerceAtLeast(0L)

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(if (recoveryMode) R.string.app_lock_recovery_pin_title else R.string.app_lock_gate_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(if (recoveryMode) R.string.app_lock_recovery_pin_detail else R.string.app_lock_gate_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        if (recoveryMode && deviceCredentialConfirmed) {
            PinField(
                value = pin,
                onValueChange = { pin = it; message = null },
                label = stringResource(R.string.app_lock_new_pin),
            )
            Spacer(Modifier.height(12.dp))
            PinField(
                value = confirmPin,
                onValueChange = { confirmPin = it; message = null },
                label = stringResource(R.string.app_lock_confirm_new_pin),
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (pin != confirmPin) {
                        message = context.getString(R.string.app_lock_pin_mismatch)
                    } else {
                        scope.launch {
                            val result = repository.recoverPinAfterDeviceCredential(pin.toCharArray(), System.currentTimeMillis())
                            pin = ""
                            confirmPin = ""
                            message = resultMessage(context, result)
                            if (result is AppLockOperationResult.Success) {
                                recoveryMode = false
                                requiresUnlock = false
                                deviceCredentialConfirmed = false
                            }
                        }
                    }
                },
                enabled = pin.isNotBlank() && confirmPin.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.app_lock_save_pin)) }
        } else {
            PinField(
                value = pin,
                onValueChange = { pin = it; message = null },
                label = stringResource(R.string.app_lock_pin_label),
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    scope.launch {
                        val result = repository.verifyPin(pin.toCharArray(), System.currentTimeMillis())
                        pin = ""
                        message = resultMessage(context, result)
                        if (result is AppLockOperationResult.Success) requiresUnlock = false
                    }
                },
                enabled = pin.isNotBlank() && remainingLockout == 0L && !recoveryMode,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.app_lock_unlock_button)) }
            if (remainingLockout > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.app_lock_locked_out, (remainingLockout / 1_000L).coerceAtLeast(1L)),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (biometricAvailable) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        onBiometricAuthentication {
                            scope.launch {
                                repository.markBiometricUnlocked(System.currentTimeMillis())
                                requiresUnlock = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.app_lock_use_biometrics_button)) }
            }
            if (deviceCredentialAvailable) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        onDeviceCredentialAuthentication {
                            deviceCredentialConfirmed = true
                            recoveryMode = true
                            pin = ""
                            confirmPin = ""
                            message = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.app_lock_recovery_button)) }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.app_lock_recovery_unavailable),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        message?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PinField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            if (next.length <= 8 && next.all { it in '0'..'9' }) onValueChange(next)
        },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun resultMessage(context: android.content.Context, result: AppLockOperationResult): String? =
    when (result) {
        AppLockOperationResult.Success -> null
        AppLockOperationResult.WrongPin -> context.getString(R.string.app_lock_wrong_pin)
        AppLockOperationResult.NotConfigured -> context.getString(R.string.app_lock_not_configured)
        AppLockOperationResult.RecoveryRequired -> context.getString(R.string.app_lock_recovery_required)
        is AppLockOperationResult.InvalidPin -> context.getString(R.string.app_lock_pin_invalid)
        is AppLockOperationResult.LockedOut -> context.getString(
            R.string.app_lock_locked_out,
            (result.remainingMillis / 1_000L).coerceAtLeast(1L),
        )
    }
