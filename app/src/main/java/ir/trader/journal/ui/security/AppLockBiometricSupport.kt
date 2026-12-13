package ir.trader.journal.ui.security

import android.content.Context
import androidx.biometric.BiometricManager

object AppLockBiometricSupport {
    fun isStrongBiometricAvailable(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
}
