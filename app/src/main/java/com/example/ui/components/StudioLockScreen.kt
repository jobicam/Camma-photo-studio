package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.security.AppLockManager
import com.example.security.PinVerifyResult
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.delay

@Composable
fun StudioLockScreen(
    hasCustomPin: Boolean,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    hapticFeedback: Boolean,
    lang: AppLanguage,
    onRequestBiometricUnlock: () -> Unit,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lockoutSeconds by remember { mutableLongStateOf(AppLockManager.getLockoutRemainingSeconds(context)) }
    var pinVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(lockoutSeconds, pinVersion) {
        if (lockoutSeconds > 0L) {
            while (lockoutSeconds > 0L) {
                delay(1000L)
                lockoutSeconds = AppLockManager.getLockoutRemainingSeconds(context)
                if (lockoutSeconds > 0L) {
                    errorMessage = AppStrings.lockScreenLockedOut(lockoutSeconds, lang)
                } else {
                    errorMessage = null
                }
            }
        }
    }

    fun submitPin() {
        if (enteredPin.length < 4) {
            errorMessage = AppStrings.pinLengthError(lang)
            return
        }
        when (val result = AppLockManager.verifyStudioPin(context, enteredPin)) {
            PinVerifyResult.Success -> {
                enteredPin = ""
                errorMessage = null
                if (hapticFeedback) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onUnlocked()
            }
            is PinVerifyResult.Invalid -> {
                enteredPin = ""
                errorMessage = AppStrings.lockScreenWrongPin(result.remainingAttempts, lang)
                if (hapticFeedback) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
            is PinVerifyResult.LockedOut -> {
                enteredPin = ""
                lockoutSeconds = result.remainingSeconds
                pinVersion += 1
                errorMessage = AppStrings.lockScreenLockedOut(result.remainingSeconds, lang)
                if (hapticFeedback) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.12f),
                        radius = size.width * 0.78f
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.12f),
                    radius = size.width * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentPurple.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.85f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.85f),
                    radius = size.width * 0.68f
                )
            }
            .safeDrawingPadding()
            .pointerInput(Unit) { detectTapGestures {} }
            .testTag("app_lock_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(AccentCyan.copy(alpha = 0.24f), AccentPurple.copy(alpha = 0.24f))
                        )
                    )
                    .border(1.5.dp, AccentCyan.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = AppStrings.lockScreenTitle(lang),
                    tint = AccentCyan,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = AppStrings.lockScreenTitle(lang),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = AppStrings.lockScreenSubtitle(lang),
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ErrorRed.copy(alpha = 0.14f))
                        .border(1.dp, ErrorRed.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("app_lock_error_banner"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ErrorRed,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (hasCustomPin) {
                // PIN dot indicators
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .testTag("app_lock_pin_dots"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { index ->
                        val filled = index < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(if (filled) 14.dp else 12.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        filled -> AccentCyan
                                        index < 4 -> StudioSurfaceVariant
                                        else -> StudioCard.copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (filled) AccentCyan else StudioBorder,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Keypad 1..9, Backspace, 0, Submit
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    keypadRows.forEach { rowDigits ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowDigits.forEach { digit ->
                                LockKeypadDigitButton(
                                    digit = digit,
                                    enabled = lockoutSeconds <= 0L,
                                    onClick = {
                                        if (enteredPin.length < 6) {
                                            enteredPin += digit
                                            errorMessage = null
                                            if (hapticFeedback) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("app_lock_key_$digit")
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Backspace
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(StudioCard)
                                .border(1.dp, StudioBorder, CircleShape)
                                .bounceClickable(pressedScale = 0.90f) {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                }
                                .testTag("app_lock_key_backspace"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = AppStrings.clear(lang),
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        LockKeypadDigitButton(
                            digit = "0",
                            enabled = lockoutSeconds <= 0L,
                            onClick = {
                                if (enteredPin.length < 6) {
                                    enteredPin += "0"
                                    errorMessage = null
                                    if (hapticFeedback) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("app_lock_key_0")
                        )

                        // Confirm PIN button
                        val canSubmit = enteredPin.length >= 4 && lockoutSeconds <= 0L
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(if (canSubmit) AccentCyan else StudioSurfaceVariant)
                                .border(
                                    1.dp,
                                    if (canSubmit) AccentCyan else StudioBorder,
                                    CircleShape
                                )
                                .bounceClickable(pressedScale = 0.90f) {
                                    if (lockoutSeconds <= 0L) submitPin()
                                }
                                .testTag("app_lock_submit_pin"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Unlock",
                                tint = if (canSubmit) Color.Black else TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            if (biometricEnabled && biometricAvailable) {
                Spacer(modifier = Modifier.height(20.dp))
                if (hasCustomPin) {
                    OutlinedButton(
                        onClick = onRequestBiometricUnlock,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("app_lock_biometric_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.lockScreenUnlockWithBio(lang),
                            color = AccentCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onRequestBiometricUnlock,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("app_lock_biometric_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.lockScreenUnlockWithBio(lang),
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (!hasCustomPin) {
                // Edge safety net: if biometric hardware was removed since last lock
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onUnlocked,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = AppStrings.gotItLetsEdit(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LockKeypadDigitButton(
    digit: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(StudioCard)
            .border(1.dp, StudioBorder, CircleShape)
            .bounceClickable(pressedScale = 0.90f) {
                if (enabled) onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) TextPrimary else TextSecondary
        )
    }
}
