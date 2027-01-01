package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdjustmentState
import com.example.model.AppLanguage
import com.example.model.BlurMaskShape
import com.example.model.MotionBlurTarget
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPink
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings

@Composable
fun DepthLensBlurSection(
    adjustments: AdjustmentState,
    lang: AppLanguage,
    hapticFeedback: Boolean,
    onAdjustmentsChanged: ((AdjustmentState) -> AdjustmentState) -> Unit,
    onEditFinished: () -> Unit
) {
    Text(
        text = AppStrings.depthLensBlurSection(lang).uppercase(),
        color = AccentCyan,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    )

    // Quick 1-tap Blur Presets (Off / Portrait / Tilt-Shift / Soft Bokeh)
    val haptics = LocalHapticFeedback.current
    val isBlurOff = adjustments.backgroundBlur <= 0.5f
    val isPortraitPreset = !isBlurOff &&
        adjustments.blurMaskShape == BlurMaskShape.RADIAL &&
        adjustments.blurProtectSubject &&
        adjustments.backgroundBlur in 38f..62f &&
        adjustments.lensBokehBloom < 45f
    val isTiltShiftPreset = !isBlurOff &&
        adjustments.blurMaskShape == BlurMaskShape.LINEAR
    val isSoftBokehPreset = !isBlurOff &&
        adjustments.blurMaskShape == BlurMaskShape.RADIAL &&
        adjustments.lensBokehBloom >= 50f

    data class BlurPresetChip(
        val tag: String,
        val label: String,
        val selected: Boolean,
        val apply: (AdjustmentState) -> AdjustmentState
    )

    val blurPresets = listOf(
        BlurPresetChip(
            tag = "off",
            label = AppStrings.blurPresetOff(lang),
            selected = isBlurOff
        ) { it.copy(backgroundBlur = 0f) },
        BlurPresetChip(
            tag = "portrait",
            label = AppStrings.blurPresetPortrait(lang),
            selected = isPortraitPreset
        ) {
            it.copy(
                backgroundBlur = 50f,
                lensBokehBloom = 28f,
                blurFocusRadius = 0.34f,
                blurMaskShape = BlurMaskShape.RADIAL,
                blurMaskAngle = 0f,
                blurMaskFeather = 0.55f,
                blurProtectSubject = true
            )
        },
        BlurPresetChip(
            tag = "tilt_shift",
            label = AppStrings.blurPresetTiltShift(lang),
            selected = isTiltShiftPreset
        ) {
            it.copy(
                backgroundBlur = 65f,
                lensBokehBloom = 20f,
                blurFocusRadius = 0.24f,
                blurMaskShape = BlurMaskShape.LINEAR,
                blurMaskAngle = 0f,
                blurMaskFeather = 0.40f,
                blurProtectSubject = false
            )
        },
        BlurPresetChip(
            tag = "soft_bokeh",
            label = AppStrings.blurPresetSoftBokeh(lang),
            selected = isSoftBokehPreset
        ) {
            it.copy(
                backgroundBlur = 72f,
                lensBokehBloom = 68f,
                blurFocusRadius = 0.30f,
                blurMaskShape = BlurMaskShape.RADIAL,
                blurMaskAngle = 0f,
                blurMaskFeather = 0.65f,
                blurProtectSubject = true
            )
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = AppStrings.blurPresetsLabel(lang),
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        blurPresets.forEach { preset ->
            val bg by animateColorAsState(
                targetValue = if (preset.selected) AccentCyan else StudioCard,
                animationSpec = tween(160),
                label = "blur_preset_bg_${preset.tag}"
            )
            val txt by animateColorAsState(
                targetValue = if (preset.selected) Color.Black else TextPrimary,
                animationSpec = tween(160),
                label = "blur_preset_txt_${preset.tag}"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(
                        width = 1.dp,
                        color = if (preset.selected) AccentCyan else StudioBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .bounceClickable(pressedScale = 0.94f) {
                        if (hapticFeedback) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onAdjustmentsChanged(preset.apply)
                        onEditFinished()
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("blur_preset_${preset.tag}")
            ) {
                Text(
                    text = preset.label,
                    color = txt,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontWeight = if (preset.selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    EffectSliderRow(
        label = AppStrings.sliderBackgroundBlur(lang),
        testTagKey = "background_blur",
        value = adjustments.backgroundBlur,
        range = 0f..100f,
        hapticFeedback = hapticFeedback,
        onEditFinished = onEditFinished,
        onValueChange = { v -> onAdjustmentsChanged { it.copy(backgroundBlur = v) } }
    )

    AnimatedVisibility(
        visible = adjustments.backgroundBlur > 0f,
        enter = fadeIn(tween(180)) + expandVertically(tween(200)),
        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            EffectSliderRow(
                label = AppStrings.sliderBokehBloom(lang),
                testTagKey = "lens_bokeh_bloom",
                value = adjustments.lensBokehBloom,
                range = 0f..100f,
                hapticFeedback = hapticFeedback,
                onEditFinished = onEditFinished,
                onValueChange = { v -> onAdjustmentsChanged { it.copy(lensBokehBloom = v) } }
            )
            EffectSliderRow(
                label = AppStrings.sliderFocusSize(lang),
                testTagKey = "blur_focus_size",
                value = (adjustments.blurFocusRadius * 100f).coerceIn(15f, 70f),
                range = 15f..70f,
                hapticFeedback = hapticFeedback,
                onEditFinished = onEditFinished,
                onValueChange = { v ->
                    onAdjustmentsChanged {
                        it.copy(blurFocusRadius = (v / 100f).coerceIn(0.15f, 0.70f))
                    }
                }
            )
            // v1.1.1: Selective Mask Shape (Radial / Linear Tilt-Shift)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.blurMaskShapeLabel(lang),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                BlurMaskShape.values().forEach { shape ->
                    val selected = adjustments.blurMaskShape == shape
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) AccentCyan else StudioCard,
                        animationSpec = tween(160),
                        label = "blur_shape_bg_${shape.name}"
                    )
                    val chipTxt by animateColorAsState(
                        targetValue = if (selected) Color.Black else TextPrimary,
                        animationSpec = tween(160),
                        label = "blur_shape_txt_${shape.name}"
                    )
                    val label = if (shape == BlurMaskShape.RADIAL) {
                        AppStrings.blurMaskRadial(lang)
                    } else {
                        AppStrings.blurMaskLinear(lang)
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(chipBg)
                            .border(1.dp, if (selected) AccentCyan else StudioBorder, RoundedCornerShape(14.dp))
                            .bounceClickable(pressedScale = 0.94f) {
                                onAdjustmentsChanged { it.copy(blurMaskShape = shape) }
                                onEditFinished()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("blur_mask_shape_${shape.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = chipTxt,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = adjustments.blurMaskShape == BlurMaskShape.LINEAR,
                enter = fadeIn(tween(160)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
            ) {
                EffectSliderRow(
                    label = AppStrings.blurMaskAngle(lang),
                    testTagKey = "blur_mask_angle",
                    value = adjustments.blurMaskAngle.coerceIn(-90f, 90f),
                    range = -90f..90f,
                    hapticFeedback = hapticFeedback,
                    onEditFinished = onEditFinished,
                    onValueChange = { v ->
                        onAdjustmentsChanged { it.copy(blurMaskAngle = v.coerceIn(-90f, 90f)) }
                    }
                )
            }
            EffectSliderRow(
                label = AppStrings.blurMaskFeather(lang),
                testTagKey = "blur_mask_feather",
                value = (adjustments.blurMaskFeather * 100f).coerceIn(10f, 100f),
                range = 10f..100f,
                hapticFeedback = hapticFeedback,
                onEditFinished = onEditFinished,
                onValueChange = { v ->
                    onAdjustmentsChanged {
                        it.copy(blurMaskFeather = (v / 100f).coerceIn(0.10f, 1.0f))
                    }
                }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val protectActive = adjustments.blurProtectSubject
                val protectBg by animateColorAsState(
                    targetValue = if (protectActive) AccentCyan.copy(alpha = 0.2f) else StudioCard,
                    animationSpec = tween(160),
                    label = "protect_subject_bg"
                )
                val protectBorder by animateColorAsState(
                    targetValue = if (protectActive) AccentCyan else StudioBorder,
                    animationSpec = tween(160),
                    label = "protect_subject_border"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(protectBg)
                        .border(1.dp, protectBorder, RoundedCornerShape(14.dp))
                        .bounceClickable(pressedScale = 0.94f) {
                            onAdjustmentsChanged { it.copy(blurProtectSubject = !it.blurProtectSubject) }
                            onEditFinished()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("blur_protect_subject_toggle")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = AppStrings.protectSubjectLabel(lang),
                            tint = if (protectActive) AccentCyan else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.protectSubjectLabel(lang),
                            color = if (protectActive) AccentCyan else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (protectActive) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceVariant)
                        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                        .bounceClickable(pressedScale = 0.94f) {
                            onAdjustmentsChanged {
                                it.copy(
                                    blurFocusX = 0.50f,
                                    blurFocusY = 0.42f,
                                    blurFocusRadius = 0.32f,
                                    blurMaskAngle = 0f,
                                    blurMaskFeather = 0.50f
                                )
                            }
                            onEditFinished()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("blur_reset_focus_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = AppStrings.blurResetFocusLabel(lang),
                            tint = TextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.blurResetFocusLabel(lang),
                            color = TextPrimary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MotionBlurSection(
    adjustments: AdjustmentState,
    lang: AppLanguage,
    hapticFeedback: Boolean,
    onAdjustmentsChanged: ((AdjustmentState) -> AdjustmentState) -> Unit,
    onEditFinished: () -> Unit
) {
    Text(
        text = AppStrings.motionBlurSection(lang).uppercase(),
        color = AccentAmber,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp)
    )

    // Target selector: Scene / Background / Subject
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MotionBlurTarget.values().forEach { target ->
            val isSelected = adjustments.motionBlurTarget == target
            val bg by animateColorAsState(
                targetValue = if (isSelected) AccentAmber else StudioCard,
                animationSpec = tween(160),
                label = "motion_target_bg_${target.name}"
            )
            val txt by animateColorAsState(
                targetValue = if (isSelected) Color.Black else TextPrimary,
                animationSpec = tween(160),
                label = "motion_target_txt_${target.name}"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) AccentAmber else StudioBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .bounceClickable(pressedScale = 0.94f) {
                        onAdjustmentsChanged {
                            val nextStrength = if (it.motionBlurIntensity <= 0f) 40f else it.motionBlurIntensity
                            it.copy(motionBlurTarget = target, motionBlurIntensity = nextStrength)
                        }
                        onEditFinished()
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("motion_target_${target.name.lowercase()}")
            ) {
                Text(
                    text = AppStrings.motionTargetLabel(target, lang),
                    color = txt,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    EffectSliderRow(
        label = AppStrings.sliderMotionTrail(lang),
        testTagKey = "motion_blur_intensity",
        value = adjustments.motionBlurIntensity,
        range = 0f..100f,
        hapticFeedback = hapticFeedback,
        onEditFinished = onEditFinished,
        onValueChange = { v -> onAdjustmentsChanged { it.copy(motionBlurIntensity = v) } }
    )

    AnimatedVisibility(
        visible = adjustments.motionBlurIntensity > 0f,
        enter = fadeIn(tween(180)) + expandVertically(tween(200)),
        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.width(86.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = AppStrings.sliderMotionAngle(lang),
                    tint = AccentAmber,
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer { rotationZ = adjustments.motionBlurAngle }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = AppStrings.sliderMotionAngle(lang),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            val haptics = LocalHapticFeedback.current
            var lastAngleStep by remember { mutableIntStateOf(adjustments.motionBlurAngle.toInt()) }
            Slider(
                value = adjustments.motionBlurAngle,
                onValueChange = { angle ->
                    val step = (angle / 5f).toInt()
                    if (hapticFeedback && step != lastAngleStep) {
                        lastAngleStep = step
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onAdjustmentsChanged { it.copy(motionBlurAngle = angle) }
                },
                onValueChangeFinished = onEditFinished,
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = AccentAmber,
                    activeTrackColor = AccentAmber,
                    inactiveTrackColor = StudioBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("slider_motion_blur_angle")
            )
            Text(
                text = "${adjustments.motionBlurAngle.toInt()}°",
                fontSize = 12.sp,
                color = AccentAmber,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(44.dp)
            )
        }
    }
}

@Composable
fun OpticalLensSection(
    adjustments: AdjustmentState,
    lang: AppLanguage,
    hapticFeedback: Boolean,
    onAdjustmentsChanged: ((AdjustmentState) -> AdjustmentState) -> Unit,
    onEditFinished: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Text(
        text = AppStrings.opticalLensSection(lang).uppercase(),
        color = AccentPink,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp)
    )

    // 1-tap Optical Lens Mood Chips
    val isClear = adjustments.filmHalation == 0f && adjustments.lensFlareStreak == 0f && adjustments.softGlow == 0f
    val isHalationLook = adjustments.filmHalation >= 35f && adjustments.lensFlareStreak < 15f
    val isAnamorphicLook = adjustments.lensFlareStreak >= 35f
    val isDreamLook = adjustments.softGlow >= 28f && adjustments.filmHalation >= 20f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        data class LensMoodChip(
            val tag: String,
            val label: String,
            val selected: Boolean,
            val apply: (AdjustmentState) -> AdjustmentState
        )

        val chips = listOf(
            LensMoodChip(
                tag = "clear",
                label = AppStrings.lensPresetClear(lang),
                selected = isClear
            ) { it.copy(filmHalation = 0f, lensFlareStreak = 0f, softGlow = 0f) },
            LensMoodChip(
                tag = "halation",
                label = AppStrings.lensPresetHalation(lang),
                selected = isHalationLook && !isDreamLook
            ) { it.copy(filmHalation = 52f, lensFlareStreak = 0f, softGlow = 12f) },
            LensMoodChip(
                tag = "anamorphic",
                label = AppStrings.lensPresetAnamorphic(lang),
                selected = isAnamorphicLook
            ) { it.copy(filmHalation = 22f, lensFlareStreak = 58f, softGlow = 8f) },
            LensMoodChip(
                tag = "dream",
                label = AppStrings.lensPresetDream(lang),
                selected = isDreamLook
            ) { it.copy(filmHalation = 36f, lensFlareStreak = 16f, softGlow = 42f) }
        )

        chips.forEach { chip ->
            val bg by animateColorAsState(
                targetValue = if (chip.selected) AccentPink else StudioCard,
                animationSpec = tween(160),
                label = "lens_chip_bg_${chip.tag}"
            )
            val txt by animateColorAsState(
                targetValue = if (chip.selected) Color.Black else TextPrimary,
                animationSpec = tween(160),
                label = "lens_chip_txt_${chip.tag}"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(
                        width = 1.dp,
                        color = if (chip.selected) AccentPink else StudioBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .bounceClickable(pressedScale = 0.94f) {
                        if (hapticFeedback) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onAdjustmentsChanged(chip.apply)
                        onEditFinished()
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("lens_mood_${chip.tag}")
            ) {
                Text(
                    text = chip.label,
                    color = txt,
                    fontSize = 11.sp,
                    fontWeight = if (chip.selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    EffectSliderRow(
        label = AppStrings.sliderFilmHalation(lang),
        testTagKey = "film_halation",
        value = adjustments.filmHalation,
        range = 0f..100f,
        hapticFeedback = hapticFeedback,
        onEditFinished = onEditFinished,
        onValueChange = { v -> onAdjustmentsChanged { it.copy(filmHalation = v) } }
    )

    EffectSliderRow(
        label = AppStrings.sliderLensStreak(lang),
        testTagKey = "lens_streak",
        value = adjustments.lensFlareStreak,
        range = 0f..100f,
        hapticFeedback = hapticFeedback,
        onEditFinished = onEditFinished,
        onValueChange = { v -> onAdjustmentsChanged { it.copy(lensFlareStreak = v) } }
    )
}

@Composable
private fun EffectSliderRow(
    label: String,
    testTagKey: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    hapticFeedback: Boolean,
    onEditFinished: () -> Unit,
    onValueChange: (Float) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var lastStep by remember(testTagKey) { mutableIntStateOf(value.toInt()) }
    val isModified = kotlin.math.abs(value - range.start) >= 0.5f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (isModified) TextPrimary else TextSecondary,
            fontWeight = if (isModified) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.width(86.dp)
        )
        Slider(
            value = value,
            onValueChange = { v ->
                val step = v.toInt()
                if (hapticFeedback && step != lastStep) {
                    lastStep = step
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onValueChange(v)
            },
            onValueChangeFinished = onEditFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = StudioBorder
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("slider_$testTagKey")
        )
        Box(
            modifier = Modifier
                .width(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isModified) AccentCyan.copy(alpha = 0.14f) else Color.Transparent)
                .clickable(enabled = isModified) {
                    onValueChange(0f)
                    onEditFinished()
                }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "${value.toInt()}",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = if (isModified) AccentCyan else TextSecondary,
                fontWeight = if (isModified) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}
