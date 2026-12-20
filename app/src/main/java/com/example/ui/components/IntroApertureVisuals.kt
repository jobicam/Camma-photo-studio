package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.SuccessGreen
import com.example.util.AppStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class GrainSpeck(
    val xFrac: Float,
    val yFrac: Float,
    val radiusPx: Float,
    val alpha: Float,
    val isWarm: Boolean
)

/**
 * Cinema Darkroom background atmosphere with radial safelight glow,
 * precomputed lightweight film grain, and a slow diagonal specular light sweep.
 */
@Composable
internal fun FilmGrainAndSweepOverlay(
    isReady: Boolean,
    modifier: Modifier = Modifier
) {
    val grainSpecks = remember {
        val rng = Random(2027)
        List(160) {
            GrainSpeck(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusPx = 0.8f + rng.nextFloat() * 1.6f,
                alpha = 0.025f + rng.nextFloat() * 0.055f,
                isWarm = rng.nextFloat() > 0.72f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "darkroom_atmosphere")
    val sweepFraction by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "darkroom_light_sweep"
    )
    val grainJitter by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "darkroom_grain_shimmer"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val maxDim = size.maxDimension

        // Soft safelight radial blooms
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isReady) SuccessGreen else AccentCyan).copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.24f, h * 0.20f),
                radius = maxDim * 0.56f
            ),
            center = Offset(w * 0.24f, h * 0.20f),
            radius = maxDim * 0.56f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AccentPurple.copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.78f),
                radius = maxDim * 0.52f
            ),
            center = Offset(w * 0.82f, h * 0.78f),
            radius = maxDim * 0.52f
        )

        // Subtle diagonal optical light sweep across the darkroom backdrop
        val sweepX = w * sweepFraction
        val bandWidth = maxDim * 0.26f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    AccentCyan.copy(alpha = if (isReady) 0.08f else 0.045f),
                    Color.White.copy(alpha = if (isReady) 0.06f else 0.03f),
                    Color.Transparent
                ),
                start = Offset(sweepX - bandWidth, 0f),
                end = Offset(sweepX + bandWidth, h * 0.65f)
            )
        )

        // Precomputed film grain overlay with gentle opacity shimmer
        val grainOffset = (grainJitter - 0.5f) * 3f
        for (speck in grainSpecks) {
            val baseColor = if (speck.isWarm) AccentAmber else Color.White
            drawCircle(
                color = baseColor.copy(alpha = speck.alpha),
                radius = speck.radiusPx,
                center = Offset(
                    x = (speck.xFrac * w + grainOffset).coerceIn(0f, w),
                    y = (speck.yFrac * h - grainOffset * 0.6f).coerceIn(0f, h)
                )
            )
        }

        // Subtle edge vignette for cinema framing
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, StudioBackground.copy(alpha = 0.58f)),
                center = Offset(w / 2f, h / 2f),
                radius = maxDim * 0.78f
            )
        )
    }
}

/**
 * Mechanical 8-blade cinema lens aperture emblem with calibrated barrel ticks,
 * dynamic iris opening tied directly to warmup progress, and optical glass glint.
 */
@Composable
internal fun ApertureIrisEmblem(
    emblemSize: Dp,
    openRatio: Float,
    isReady: Boolean,
    modifier: Modifier = Modifier
) {
    val clampedOpen = openRatio.coerceIn(0f, 1f)
    val infinite = rememberInfiniteTransition(label = "aperture_iris_anim")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aperture_ring_rotation"
    )
    val glassPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aperture_glass_pulse"
    )

    val bladePath = remember { Path() }
    val irisClipPath = remember { Path() }

    Box(
        modifier = modifier.size(emblemSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val lensRadius = radius * 0.68f
            val barrelOuter = radius * 0.94f
            val barrelInner = radius * 0.80f

            // Ambient optical glow behind lens barrel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isReady) SuccessGreen else AccentCyan).copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * glassPulse
                ),
                radius = radius * glassPulse,
                center = center
            )

            // Outer rotating telemetry arc
            rotate(degrees = ringRotation, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            AccentCyan,
                            AccentPurple,
                            AccentCyan.copy(alpha = 0.14f),
                            AccentAmber,
                            AccentCyan
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(center.x - barrelOuter, center.y - barrelOuter),
                    size = Size(barrelOuter * 2f, barrelOuter * 2f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Machined outer barrel ring & 24 engraved f-stop tick marks
            drawCircle(
                color = StudioSurface,
                radius = barrelInner,
                center = center
            )
            drawCircle(
                color = StudioBorder,
                radius = barrelInner,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
            val tickCount = 24
            for (i in 0 until tickCount) {
                val angleRad = (i * 360f / tickCount) * (PI / 180.0)
                val isMajor = i % 3 == 0
                val innerR = barrelInner - (if (isMajor) 7.dp.toPx() else 4.dp.toPx())
                val outerR = barrelInner - 1.dp.toPx()
                val sx = center.x + (cos(angleRad) * innerR).toFloat()
                val sy = center.y + (sin(angleRad) * innerR).toFloat()
                val ex = center.x + (cos(angleRad) * outerR).toFloat()
                val ey = center.y + (sin(angleRad) * outerR).toFloat()
                drawLine(
                    color = if (isMajor) AccentAmber.copy(alpha = 0.72f) else StudioBorder.copy(alpha = 0.9f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Deep optical chamber background inside lens
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isReady) SuccessGreen else AccentCyan).copy(alpha = 0.22f + clampedOpen * 0.20f),
                        StudioCard,
                        StudioBackground
                    ),
                    center = center,
                    radius = lensRadius
                ),
                radius = lensRadius,
                center = center
            )

            // 8 overlapping mechanical shutter blades pivoting open from f/8.0 to f/1.4
            irisClipPath.reset()
            irisClipPath.addOval(
                androidx.compose.ui.geometry.Rect(
                    left = center.x - lensRadius,
                    top = center.y - lensRadius,
                    right = center.x + lensRadius,
                    bottom = center.y + lensRadius
                )
            )
            val bladeCount = 8
            val pivotAngle = 14f + clampedOpen * 54f
            val innerBladeRadius = lensRadius * (0.30f + clampedOpen * 0.62f)
            clipPath(irisClipPath) {
                for (i in 0 until bladeCount) {
                    val baseDeg = i * (360f / bladeCount) + pivotAngle * 0.55f
                    rotate(degrees = baseDeg, pivot = center) {
                        bladePath.reset()
                        // Curved metallic shutter blade anchoring outside the barrel edge
                        bladePath.moveTo(center.x + innerBladeRadius, center.y - lensRadius * 0.14f)
                        bladePath.lineTo(center.x + lensRadius * 1.18f, center.y - lensRadius * 0.48f)
                        bladePath.lineTo(center.x + lensRadius * 1.18f, center.y + lensRadius * 0.95f)
                        bladePath.quadraticTo(
                            center.x + innerBladeRadius * 0.95f,
                            center.y + lensRadius * 0.52f,
                            center.x + innerBladeRadius * 0.55f,
                            center.y + lensRadius * 0.36f
                        )
                        bladePath.close()

                        drawPath(
                            path = bladePath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    StudioSurfaceVariant.copy(alpha = 0.96f),
                                    StudioCard.copy(alpha = 0.98f),
                                    StudioBackground.copy(alpha = 0.99f)
                                ),
                                start = Offset(center.x + innerBladeRadius * 0.5f, center.y - lensRadius * 0.2f),
                                end = Offset(center.x + lensRadius, center.y + lensRadius * 0.7f)
                            )
                        )
                        drawPath(
                            path = bladePath,
                            color = (if (isReady) SuccessGreen else AccentCyan).copy(alpha = 0.28f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                // Subtle curved lens coating glint on upper-left quadrant
                drawArc(
                    color = Color.White.copy(alpha = 0.18f),
                    startAngle = 205f,
                    sweepAngle = 52f,
                    useCenter = false,
                    topLeft = Offset(center.x - lensRadius * 0.80f, center.y - lensRadius * 0.80f),
                    size = Size(lensRadius * 1.60f, lensRadius * 1.60f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Inner lens bezel ring
            drawCircle(
                color = (if (isReady) SuccessGreen else AccentCyan).copy(alpha = 0.58f),
                radius = lensRadius,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        // Center optical badge revealed clearly as the aperture widens
        Icon(
            imageVector = Icons.Default.Camera,
            contentDescription = AppStrings.introBrandSubtitle(AppLanguage.ENGLISH),
            tint = if (isReady) SuccessGreen else AccentCyan,
            modifier = Modifier
                .size(emblemSize * 0.22f)
                .graphicsLayer {
                    val scale = 0.82f + clampedOpen * 0.26f
                    scaleX = scale
                    scaleY = scale
                    alpha = 0.65f + clampedOpen * 0.35f
                }
        )
    }
}
