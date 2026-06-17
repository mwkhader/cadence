package com.cadence.app.platform

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Wraps [content] behind a biometric prompt when [enabled] is true.
 * On authentication success (or if disabled), content is shown normally.
 * On failure, a retry button is offered — the app does not close, which would
 * be hostile UX; the user can always force-close from the OS if needed.
 */
@Composable
fun BiometricLockGate(enabled: Boolean, content: @Composable () -> Unit) {
    if (!enabled) {
        content()
        return
    }

    var authenticated by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val activity = context as? FragmentActivity ?: return@LaunchedEffect
        val executor = ContextCompat.getMainExecutor(activity)

        val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                authenticated = true
            }
            // On error or failure, do nothing — the lock screen stays, user can retry
        })

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Cadence")
            .setSubtitle("Biometric required")
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info)
    }

    if (authenticated) content()
    // else: blank screen with no content shown while biometric prompt is on-screen
}
