package com.example.processing

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * On-device computational photo-quality engine for Camma Camera Studio.
 * Performs adaptive dynamic-range recovery (highlight compression + shadow lift),
 * low-light shadow denoising, and edge-aware micro-contrast sharpening while
 * preserving skin-tone and color ratios.
 */
object CameraPhotoQualityProcessor {

    data class QualityAnalysis(
        val meanLuminance: Float,
        val shadowFraction: Float,
        val highlightFraction: Float
    )

    fun analyzeExposure(pixels: IntArray): QualityAnalysis {
        if (pixels.isEmpty()) {
            return QualityAnalysis(meanLuminance = 0.5f, shadowFraction = 0f, highlightFraction = 0f)
        }
        val step = max(1, pixels.size / 16384)
        var sumLuma = 0.0
        var shadows = 0
        var highlights = 0
        var samples = 0

        var idx = 0
        while (idx < pixels.size) {
            val c = pixels[idx]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val luma = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            sumLuma += luma
            if (luma < 0.22f) shadows++
            if (luma > 0.86f) highlights++
            samples++
            idx += step
        }

        val count = samples.coerceAtLeast(1)
        return QualityAnalysis(
            meanLuminance = (sumLuma / count).toFloat(),
            shadowFraction = shadows.toFloat() / count,
            highlightFraction = highlights.toFloat() / count
        )
    }

    fun enhanceCapturedPhoto(
        source: Bitmap,
        captureMode: CameraCaptureMode,
        enhanceLevel: CameraEnhanceLevel
    ): Bitmap {
        if (source.isRecycled || source.width <= 2 || source.height <= 2) {
            return source
        }

        val effectiveLevel = if (captureMode == CameraCaptureMode.HDR_STUDIO && enhanceLevel == CameraEnhanceLevel.OFF) {
            CameraEnhanceLevel.NATURAL
        } else {
            enhanceLevel
        }

        if (effectiveLevel == CameraEnhanceLevel.OFF) {
            return source
        }

        val working = if (source.config == Bitmap.Config.ARGB_8888) {
            source
        } else {
            source.copy(Bitmap.Config.ARGB_8888, false)
        }

        val width = working.width
        val height = working.height
        val count = width * height
        val pixels = IntArray(count)
        working.getPixels(pixels, 0, width, 0, 0, width, height)

        val analysis = analyzeExposure(pixels)

        val isHdrStudio = captureMode == CameraCaptureMode.HDR_STUDIO
        val shadowLiftStrength = when (effectiveLevel) {
            CameraEnhanceLevel.OFF -> 0f
            CameraEnhanceLevel.NATURAL -> if (isHdrStudio) 0.28f else 0.14f + (analysis.shadowFraction * 0.16f).coerceAtMost(0.14f)
            CameraEnhanceLevel.CRISP_PRO -> if (isHdrStudio) 0.30f else 0.18f
            CameraEnhanceLevel.NIGHT_CLEAN -> 0.34f + ((0.42f - analysis.meanLuminance).coerceAtLeast(0f) * 0.35f).coerceAtMost(0.18f)
        }
        val highlightRecoveryStrength = when (effectiveLevel) {
            CameraEnhanceLevel.OFF -> 0f
            CameraEnhanceLevel.NATURAL -> if (isHdrStudio) 0.34f else 0.16f + (analysis.highlightFraction * 0.35f).coerceAtMost(0.18f)
            CameraEnhanceLevel.CRISP_PRO -> if (isHdrStudio) 0.36f else 0.20f
            CameraEnhanceLevel.NIGHT_CLEAN -> 0.18f
        }
        val contrastBoost = when (effectiveLevel) {
            CameraEnhanceLevel.OFF -> 0f
            CameraEnhanceLevel.NATURAL -> if (isHdrStudio) 0.10f else 0.06f
            CameraEnhanceLevel.CRISP_PRO -> 0.14f
            CameraEnhanceLevel.NIGHT_CLEAN -> 0.07f
        }
        val vibranceBoost = when (effectiveLevel) {
            CameraEnhanceLevel.OFF -> 0f
            CameraEnhanceLevel.NATURAL -> if (isHdrStudio) 0.10f else 0.07f
            CameraEnhanceLevel.CRISP_PRO -> 0.12f
            CameraEnhanceLevel.NIGHT_CLEAN -> 0.05f
        }
        val sharpenStrength = when (effectiveLevel) {
            CameraEnhanceLevel.OFF -> 0f
            CameraEnhanceLevel.NATURAL -> 0.22f
            CameraEnhanceLevel.CRISP_PRO -> 0.38f
            CameraEnhanceLevel.NIGHT_CLEAN -> 0.16f
        }
        val denoiseShadows = effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN ||
            (analysis.meanLuminance < 0.28f && effectiveLevel != CameraEnhanceLevel.CRISP_PRO)

        // Precompute 256-entry tone-mapping lookup curve for fast O(N) dynamic range recovery
        val toneLut = FloatArray(256)
        for (i in 0..255) {
            val x = i / 255f
            var y = x

            // Mild filmlike midtone S-curve contrast applied first
            if (contrastBoost > 0f) {
                val s = (y - 0.5f)
                y += contrastBoost * s * (1f - 4f * s * s).coerceAtLeast(0f) * 1.15f
            }

            // Gentle toe lift for crushed shadows (anchors true black near 0 while lifting shadow detail)
            if (shadowLiftStrength > 0f && x < 0.55f) {
                val weight = ((0.55f - x) / 0.55f).pow(1.35f)
                y += shadowLiftStrength * 0.28f * weight * (0.35f + 0.65f * x * 2.0f).coerceAtMost(1f)
            }

            // Highlight roll-off compression for bright skies & specular regions
            if (highlightRecoveryStrength > 0f && x > 0.62f) {
                val hw = ((x - 0.62f) / 0.38f).pow(1.35f)
                y -= highlightRecoveryStrength * 0.16f * hw
            }

            toneLut[i] = y.coerceIn(0f, 1f)
        }

        // Optional low-light shadow bilateral-style denoise before sharpening
        val basePixels = if (denoiseShadows) {
            applyShadowAwareDenoise(
                src = pixels,
                width = width,
                height = height,
                strength = if (effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN) 0.65f else 0.35f
            )
        } else {
            pixels
        }

        val toned = IntArray(count)
        val lumaBuffer = FloatArray(count)

        for (i in 0 until count) {
            val c = basePixels[i]
            val a = (c ushr 24) and 0xFF
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF

            val origLuma = (0.299f * r + 0.587f * g + 0.114f * b)
            val lumaIdx = origLuma.roundToInt().coerceIn(0, 255)
            val targetLuma = toneLut[lumaIdx] * 255f

            val nr: Float
            val ng: Float
            val nb: Float
            if (origLuma > 1.5f) {
                val scale = (targetLuma / origLuma).coerceIn(0.68f, 1.58f)
                // Blend ratio scaling with direct per-channel curve to avoid oversaturating shadows
                val rDirect = toneLut[r] * 255f
                val gDirect = toneLut[g] * 255f
                val bDirect = toneLut[b] * 255f
                val ratioMix = 0.65f
                nr = (r * scale) * ratioMix + rDirect * (1f - ratioMix)
                ng = (g * scale) * ratioMix + gDirect * (1f - ratioMix)
                nb = (b * scale) * ratioMix + bDirect * (1f - ratioMix)
            } else {
                val lift = targetLuma
                nr = r + (lift - origLuma)
                ng = g + (lift - origLuma)
                nb = b + (lift - origLuma)
            }

            // Selective vibrance (boost muted colors softly, protect already saturated tones / skin)
            val maxC = max(nr, max(ng, nb))
            val minC = min(nr, min(ng, nb))
            val sat = if (maxC > 1f) (maxC - minC) / maxC else 0f
            val vibScale = 1f + vibranceBoost * (1f - sat) * (if (sat > 0.04f) 1f else 0f)
            val midLuma = 0.299f * nr + 0.587f * ng + 0.114f * nb
            val fr = (midLuma + (nr - midLuma) * vibScale).roundToInt().coerceIn(0, 255)
            val fg = (midLuma + (ng - midLuma) * vibScale).roundToInt().coerceIn(0, 255)
            val fb = (midLuma + (nb - midLuma) * vibScale).roundToInt().coerceIn(0, 255)

            toned[i] = (a shl 24) or (fr shl 16) or (fg shl 8) or fb
            lumaBuffer[i] = 0.299f * fr + 0.587f * fg + 0.114f * fb
        }

        val finalPixels = if (sharpenStrength > 0.01f && width >= 4 && height >= 4) {
            applyEdgeAwareLuminanceSharpen(
                pixels = toned,
                luma = lumaBuffer,
                width = width,
                height = height,
                strength = sharpenStrength,
                noiseCoring = if (effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN) 4.5f else 2.2f
            )
        } else {
            toned
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(finalPixels, 0, width, 0, 0, width, height)
        if (working !== source && !working.isRecycled) {
            working.recycle()
        }
        return output
    }

    /**
     * Smooths dark-region sensor noise without blurring bright textures or strong edges.
     */
    private fun applyShadowAwareDenoise(
        src: IntArray,
        width: Int,
        height: Int,
        strength: Float
    ): IntArray {
        val dst = src.copyOf()
        if (width < 3 || height < 3 || strength <= 0.01f) return dst

        val edgeThreshold = 26f
        for (y in 1 until height - 1) {
            val rowOffset = y * width
            for (x in 1 until width - 1) {
                val idx = rowOffset + x
                val c = src[idx]
                val a = (c ushr 24) and 0xFF
                val cr = (c ushr 16) and 0xFF
                val cg = (c ushr 8) and 0xFF
                val cb = c and 0xFF
                val cLuma = 0.299f * cr + 0.587f * cg + 0.114f * cb

                // Only denoise shadows / low-midtones so well-lit details remain untouched
                if (cLuma > 105f) continue

                val shadowWeight = ((105f - cLuma) / 105f).coerceIn(0f, 1f) * strength
                var accR = cr.toFloat()
                var accG = cg.toFloat()
                var accB = cb.toFloat()
                var wSum = 1f

                for (dy in -1..1) {
                    val nRow = (y + dy) * width
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nc = src[nRow + x + dx]
                        val nr = (nc ushr 16) and 0xFF
                        val ng = (nc ushr 8) and 0xFF
                        val nb = nc and 0xFF
                        val nLuma = 0.299f * nr + 0.587f * ng + 0.114f * nb
                        val diff = abs(nLuma - cLuma)
                        if (diff < edgeThreshold) {
                            val w = 1f - (diff / edgeThreshold)
                            accR += nr * w
                            accG += ng * w
                            accB += nb * w
                            wSum += w
                        }
                    }
                }

                val avgR = accR / wSum
                val avgG = accG / wSum
                val avgB = accB / wSum
                val outR = (cr + (avgR - cr) * shadowWeight).roundToInt().coerceIn(0, 255)
                val outG = (cg + (avgG - cg) * shadowWeight).roundToInt().coerceIn(0, 255)
                val outB = (cb + (avgB - cb) * shadowWeight).roundToInt().coerceIn(0, 255)
                dst[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }
        return dst
    }

    /**
     * Unsharp-mask luminance crispness pass with noise coring and halo clamping.
     */
    private fun applyEdgeAwareLuminanceSharpen(
        pixels: IntArray,
        luma: FloatArray,
        width: Int,
        height: Int,
        strength: Float,
        noiseCoring: Float
    ): IntArray {
        val out = pixels.copyOf()
        for (y in 1 until height - 1) {
            val row = y * width
            val prevRow = row - width
            val nextRow = row + width
            for (x in 1 until width - 1) {
                val idx = row + x
                val cLuma = luma[idx]

                // 3x3 weighted Gaussian-like blur of luminance
                val blurLuma = (
                    luma[prevRow + x - 1] + 2f * luma[prevRow + x] + luma[prevRow + x + 1] +
                        2f * luma[row + x - 1] + 4f * cLuma + 2f * luma[row + x + 1] +
                        luma[nextRow + x - 1] + 2f * luma[nextRow + x] + luma[nextRow + x + 1]
                    ) / 16f

                val detail = cLuma - blurLuma
                val absDetail = abs(detail)
                if (absDetail <= noiseCoring) continue

                val cored = if (detail > 0f) detail - noiseCoring else detail + noiseCoring
                val delta = (cored * strength * 1.45f).coerceIn(-28f, 28f)

                val c = pixels[idx]
                val a = (c ushr 24) and 0xFF
                val r = (((c ushr 16) and 0xFF) + delta).roundToInt().coerceIn(0, 255)
                val g = (((c ushr 8) and 0xFF) + delta).roundToInt().coerceIn(0, 255)
                val b = ((c and 0xFF) + delta).roundToInt().coerceIn(0, 255)
                out[idx] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return out
    }
}
