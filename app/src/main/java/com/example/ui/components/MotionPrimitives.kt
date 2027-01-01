package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSpecularBorder

/**
 * Shared motion tokens, tactile haptics, and darkroom surface helpers for Camma Photo Studio.
 */
object StudioMotion {
    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    val PanelHeightSpring = spring<Dp>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val SlideSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val ColorSpring = spring<Color>(
        stiffness = Spring.StiffnessMediumLow
    )

    const val FADE_IN_MS = 200
    const val FADE_OUT_MS = 150
}

/** Triggers a subtle tactile tick without throwing on devices lacking haptics. */
fun HapticFeedback.studioTick() {
    runCatching { performHapticFeedback(HapticFeedbackType.TextHandleMove) }
}

/** Triggers a crisp confirmation pulse for shutters, saves, and major switches. */
fun HapticFeedback.studioPress() {
    runCatching { performHapticFeedback(HapticFeedbackType.LongPress) }
}

/**
 * Refined cinematic darkroom card container with subtle top-lit vertical gradient
 * and a delicate specular top hairline border.
 */
fun Modifier.darkroomSurface(
    shape: Shape = RoundedCornerShape(18.dp),
    topColor: Color = StudioCardElevated.copy(alpha = 0.72f),
    bottomColor: Color = StudioCard.copy(alpha = 0.96f),
    borderColor: Color = StudioBorder,
    borderWidth: Dp = 1.dp,
    specularTop: Boolean = true
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(colors = listOf(topColor, bottomColor))
    )
    .border(
        width = borderWidth,
        brush = if (specularTop) {
            Brush.verticalGradient(
                colors = listOf(StudioSpecularBorder, borderColor.copy(alpha = 0.85f))
            )
        } else {
            Brush.verticalGradient(colors = listOf(borderColor, borderColor))
        },
        shape = shape
    )

@Composable
fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f,
    enabled: Boolean = true
): State<Float> {
    val isPressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = StudioMotion.PressSpring,
        label = "press_scale"
    )
}

/**
 * Applies a responsive spring scale-down on press without intercepting pointer events,
 * keeping Material ripples, accessibility semantics, and testTags intact.
 */
fun Modifier.pressBounce(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f,
    enabled: Boolean = true
): Modifier = composed {
    val scale by rememberPressScale(
        interactionSource = interactionSource,
        pressedScale = pressedScale,
        enabled = enabled
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Combines a tactile spring press-bounce, optional subtle haptic tick, and standard Material ripple.
 */
fun Modifier.bounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    haptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val hapticFeedback = LocalHapticFeedback.current
    val scale by rememberPressScale(
        interactionSource = interactionSource,
        pressedScale = pressedScale,
        enabled = enabled
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = {
                if (haptic) hapticFeedback.studioTick()
                onClick()
            }
        )
}

@Composable
fun rememberAnimatedAccentColor(
    targetColor: Color,
    label: String = "animated_color"
): State<Color> = animateColorAsState(
    targetValue = targetColor,
    animationSpec = tween(durationMillis = 180),
    label = label
)
