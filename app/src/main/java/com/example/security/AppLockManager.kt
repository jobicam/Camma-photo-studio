package com.example.security

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.util.Base64
import androidx.core.content.ContextCompat
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

sealed class PinVerifyResult {
    data object Success : PinVerifyResult()
    data class Invalid(val remainingAttempts: Int) : PinVerifyResult()
    data class LockedOut(val remainingSeconds: Long) : PinVerifyResult()
}

/**
 * Handles Studio PIN hashing (PBKDF2-HMAC-SHA256 with random 16-byte salt),
 * brute-force cooldowns, and native platform Biometric / Device Credential unlock.
 */
object AppLockManager {

    private const val PREFS_SECURITY = "camma_security_prefs"
    private const val KEY_PIN_SALT = "studio_pin_salt_b64"
    private const val KEY_PIN_HASH = "studio_pin_hash_b64"
    private const val KEY_FAILED_ATTEMPTS = "studio_pin_failed_attempts"
    private const val KEY_LOCKOUT_UNTIL_MS = "studio_pin_lockout_until_ms"

    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val PBKDF2_KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val MAX_FAILED_ATTEMPTS = 5
    private const val LOCKOUT_DURATION_MS = 30_000L

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_SECURITY, Context.MODE_PRIVATE)

    fun isPinFormatValid(pin: String): Boolean =
        pin.length in 4..6 && pin.all { it in '0'..'9' }

    fun hasStudioPin(context: Context): Boolean {
        val sp = prefs(context)
        return !sp.getString(KEY_PIN_SALT, null).isNullOrBlank() &&
            !sp.getString(KEY_PIN_HASH, null).isNullOrBlank()
    }

    fun setStudioPin(context: Context, pin: String): Boolean {
        if (!isPinFormatValid(pin)) return false
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val hash = derivePinHash(pin, salt)
        prefs(context).edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
            .apply()
        return true
    }

    fun clearStudioPin(context: Context) {
        prefs(context).edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
            .apply()
    }

    fun getLockoutRemainingSeconds(context: Context, nowMs: Long = System.currentTimeMillis()): Long {
        val until = prefs(context).getLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        if (until <= nowMs) return 0L
        return ((until - nowMs) + 999L) / 1000L
    }

    fun verifyStudioPin(
        context: Context,
        candidatePin: String,
        nowMs: Long = System.currentTimeMillis()
    ): PinVerifyResult {
        val remainingLock = getLockoutRemainingSeconds(context, nowMs)
        if (remainingLock > 0L) {
            return PinVerifyResult.LockedOut(remainingLock)
        }
        val sp = prefs(context)
        val saltB64 = sp.getString(KEY_PIN_SALT, null) ?: return PinVerifyResult.Invalid(MAX_FAILED_ATTEMPTS)
        val expectedB64 = sp.getString(KEY_PIN_HASH, null) ?: return PinVerifyResult.Invalid(MAX_FAILED_ATTEMPTS)

        val salt = runCatching { Base64.decode(saltB64, Base64.NO_WRAP) }.getOrNull()
            ?: return PinVerifyResult.Invalid(MAX_FAILED_ATTEMPTS)
        val expectedHash = runCatching { Base64.decode(expectedB64, Base64.NO_WRAP) }.getOrNull()
            ?: return PinVerifyResult.Invalid(MAX_FAILED_ATTEMPTS)

        val actualHash = derivePinHash(candidatePin, salt)
        return if (isPinFormatValid(candidatePin) && MessageDigest.isEqual(actualHash, expectedHash)) {
            sp.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
                .apply()
            PinVerifyResult.Success
        } else {
            val prevFailures = sp.getInt(KEY_FAILED_ATTEMPTS, 0)
            val nextFailures = prevFailures + 1
            if (nextFailures >= MAX_FAILED_ATTEMPTS) {
                sp.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKOUT_UNTIL_MS, nowMs + LOCKOUT_DURATION_MS)
                    .apply()
                PinVerifyResult.LockedOut(LOCKOUT_DURATION_MS / 1000L)
            } else {
                sp.edit().putInt(KEY_FAILED_ATTEMPTS, nextFailures).apply()
                PinVerifyResult.Invalid(MAX_FAILED_ATTEMPTS - nextFailures)
            }
        }
    }

    private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGO)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun isDeviceCredentialAvailable(context: Context): Boolean {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
        return runCatching { keyguard.isDeviceSecure }.getOrDefault(false)
    }

    fun isBiometricHardwareEnrolled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bm = context.getSystemService(BiometricManager::class.java) ?: return false
            val res = runCatching {
                bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            }.getOrDefault(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
            return res == BiometricManager.BIOMETRIC_SUCCESS
        }
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            val bm = context.getSystemService(BiometricManager::class.java) ?: return false
            @Suppress("DEPRECATION")
            val res = runCatching { bm.canAuthenticate() }.getOrDefault(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
            return res == BiometricManager.BIOMETRIC_SUCCESS
        }
        return false
    }

    fun canUseSystemUnlock(context: Context): Boolean {
        return isBiometricHardwareEnrolled(context) || isDeviceCredentialAvailable(context)
    }

    @Suppress("DEPRECATION")
    fun createLegacyCredentialConfirmIntent(
        context: Context,
        title: String,
        subtitle: String
    ): Intent? {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return null
        if (!runCatching { keyguard.isDeviceSecure }.getOrDefault(false)) return null
        return runCatching { keyguard.createConfirmDeviceCredentialIntent(title, subtitle) }.getOrNull()
    }

    fun launchBiometricPrompt(
        activity: Activity,
        title: String,
        subtitle: String,
        fallbackLabel: String,
        hasCustomPin: Boolean,
        onSuccess: () -> Unit,
        onFallbackPin: () -> Unit,
        onError: (String) -> Unit
    ): CancellationSignal? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onFallbackPin()
            return null
        }

        val cancellation = CancellationSignal()
        val executor = ContextCompat.getMainExecutor(activity)

        val builder = BiometricPrompt.Builder(activity)
            .setTitle(title)
            .setSubtitle(subtitle)

        if (hasCustomPin && isBiometricHardwareEnrolled(activity)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
                )
            }
            builder.setNegativeButton(
                fallbackLabel,
                executor,
                DialogInterface.OnClickListener { _, _ -> onFallbackPin() }
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        } else {
            builder.setNegativeButton(
                fallbackLabel,
                executor,
                DialogInterface.OnClickListener { _, _ -> onFallbackPin() }
            )
        }

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                    errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                ) {
                    onFallbackPin()
                } else {
                    onError(errString?.toString().orEmpty())
                }
            }
        }

        return try {
            builder.build().authenticate(cancellation, executor, callback)
            cancellation
        } catch (e: Exception) {
            onError(e.localizedMessage.orEmpty())
            null
        }
    }
}
