package app.kody

import android.app.Activity
import android.app.KeyguardManager
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal

/** Fingerprint or screen lock gate in front of the UI. */
object Lock {
    fun unlock(activity: Activity, onSuccess: () -> Unit) {
        // Without a screen lock there is nothing to check against.
        if (!activity.getSystemService(KeyguardManager::class.java).isDeviceSecure) {
            onSuccess()
            return
        }
        BiometricPrompt.Builder(activity)
            .setTitle(activity.getString(R.string.app_name))
            .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG or Authenticators.DEVICE_CREDENTIAL)
            .build()
            .authenticate(
                CancellationSignal(),
                activity.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) =
                        onSuccess()
                },
            )
    }
}
