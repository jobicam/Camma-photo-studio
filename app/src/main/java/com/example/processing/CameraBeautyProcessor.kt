package com.example.processing

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * On-device Camera Studio Beauty Mode engine.
 * Combines skin-probability masking, localized blemish variance softening,
 * edge-preserving skin smoothing with natural pore retention, auto skin-tone brightening,
 * and warm pearlescent facial glow scaled smoothly by [intensity] (0f..1f).
 */
object CameraBeautyProcessor {

    private fun buildKernel1D(radius: Int, sigma: Float): FloatArray {
        val r = radius.coerceAtLeast(1)
        val s = sigma.coerceAtLeast(0.5f)
        val kernel = FloatArray(r * 2 + 1)
        val denom = 2f * s * s
        var sum = 0f
        for (k in -r..r) {
            val w = exp(-(k * k).toFloat() / denom)
            kernel[k + r] = w
            sum += w
        }
        if (sum > 0f) {
            for (i in kernel.indices) kernel[i] /= sum
        }
        return kernel
    }

    private fun blurMaskedChannel(
        channel: FloatArray,
        mask: FloatArray,
        width: Int,
        height: Int,
        radius: Int,
        sigma: Float
    ): FloatArray {
        val kernel = buildKernel1D(radius, sigma)
        val horiz = FloatArray(channel.size)
        val out = FloatArray(channel.size)

        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val idx = row + x
                if (mask[idx] <= 0.005f) {
                    horiz[idx] = channel[idx]
                    continue
                }
                var sum = 0f
                var wSum = 0f
                for (dx in -radius..radius) {
                    val nx = (x + dx).coerceIn(0, width - 1)
                    val nIdx = row + nx
                    val m = mask[nIdx]
                    if (m <= 0.005f) continue
                    val w = kernel[dx + radius] * m
                    sum += channel[nIdx] * w
                    wSum += w
                }
                horiz[idx] = if (wSum > 0f) sum / wSum else channel[idx]
            }
        }

        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val idx = row + x
                if (mask[idx] <= 0.005f) {
                    out[idx] = horiz[idx]
                    continue
                }
                var sum = 0f
                var wSum = 0f
                for (dy in -radius..radius) {
                    val ny = (y + dy).coerceIn(0, height - 1)
                    val nIdx = ny * width + x
                    val m = mask[nIdx]
                    if (m <= 0.005f) continue
                    val w = kernel[dy + radius] * m
                    sum += horiz[nIdx] * w
                    wSum += w
                }
                out[idx] = if (wSum > 0f) sum / wSum else horiz[idx]
            }
        }
        return out
    }

    private fun featherMaskInPlace(
        mask: FloatArray,
        width: Int,
        height: Int,
        radius: Int,
        sigma: Float
    ) {
        val kernel = buildKernel1D(radius, sigma)
        val scratch = FloatArray(mask.size)
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val idx = row + x
                if (mask[idx] <= 0f) continue
                var acc = 0f
                var wSum = 0f
                for (dx in -radius..radius) {
                    val nx = (x + dx).coerceIn(0, width - 1)
                    val k = kernel[dx + radius]
                    acc += mask[row + nx] * k
                    wSum += k
                }
                scratch[idx] = if (wSum > 0f) acc / wSum else mask[idx]
            }
        }
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val idx = row + x
                if (mask[idx] <= 0f) continue
                var acc = 0f
                var wSum = 0f
                for (dy in -radius..radius) {
                    val ny = (y + dy).coerceIn(0, height - 1)
                    val k = kernel[dy + radius]
                    acc += scratch[ny * width + x] * k
                    wSum += k
                }
                mask[idx] = (if (wSum > 0f) acc / wSum else scratch[idx]).coerceIn(0f, 1f)
            }
        }
    }

    private fun sampleBilinear(
        arr: FloatArray,
        row0: Int,
        row1: Int,
        x0: Int,
        x1: Int,
        fx: Float,
        fy: Float
    ): Float {
        val top = arr[row0 + x0] + (arr[row0 + x1] - arr[row0 + x0]) * fx
        val bot = arr[row1 + x0] + (arr[row1 + x1] - arr[row1 + x0]) * fx
        return top + (bot - top) * fy
    }

    fun applyBeauty(
        source: Bitmap,
        intensity: Float
    ): Bitmap {
        val level = intensity.coerceIn(0f, 1f)
        if (source.isRecycled || source.width <= 4 || source.height <= 4 || level <= 0.01f) {
            return source
        }

        val width = source.width
        val height = source.height
        val total = width * height

        val pixels: IntArray
        val skinMask: FloatArray
        val output: Bitmap
        try {
            output = if (source.config == Bitmap.Config.ARGB_8888 && source.isMutable) {
                source
            } else {
                source.copy(Bitmap.Config.ARGB_8888, true) ?: return source
            }
            pixels = IntArray(total)
            output.getPixels(pixels, 0, width, 0, 0, width, height)
            skinMask = FloatArray(total)
        } catch (_: OutOfMemoryError) {
            return source
        }

        var skinPixelCount = 0
        for (i in 0 until total) {
            val c = pixels[i]
            val p = RetouchProcessor.computeSkinProbability(
                (c ushr 16) and 0xFF,
                (c ushr 8) and 0xFF,
                c and 0xFF
            )
            if (p > 0f) {
                skinMask[i] = p
                skinPixelCount++
            }
        }

        if (skinPixelCount < 8) {
            return output
        }

        val maskFeatherRadius = (min(width, height) / 280).coerceIn(1, 3)
        featherMaskInPlace(skinMask, width, height, radius = maskFeatherRadius, sigma = 1.15f)

        // Downsampled 1/2-res buffers for fast smooth skin + local blemish base fields
        val halfW = (width / 2).coerceAtLeast(min(width, 16))
        val halfH = (height / 2).coerceAtLeast(min(height, 16))
        val halfTotal = halfW * halfH
        val halfR: FloatArray
        val halfG: FloatArray
        val halfB: FloatArray
        val halfM: FloatArray
        try {
            halfR = FloatArray(halfTotal)
            halfG = FloatArray(halfTotal)
            halfB = FloatArray(halfTotal)
            halfM = FloatArray(halfTotal)
        } catch (_: OutOfMemoryError) {
            return output
        }

        val sxScale = width.toFloat() / halfW.toFloat()
        val syScale = height.toFloat() / halfH.toFloat()
        for (hy in 0 until halfH) {
            val y0 = (hy * syScale).toInt().coerceIn(0, height - 1)
            val y1 = min(y0 + 1, height - 1)
            val row0 = y0 * width
            val row1 = y1 * width
            val hRow = hy * halfW
            for (hx in 0 until halfW) {
                val x0 = (hx * sxScale).toInt().coerceIn(0, width - 1)
                val x1 = min(x0 + 1, width - 1)
                val i00 = row0 + x0
                val i10 = row0 + x1
                val i01 = row1 + x0
                val i11 = row1 + x1
                val c00 = pixels[i00]
                val c10 = pixels[i10]
                val c01 = pixels[i01]
                val c11 = pixels[i11]
                val idx = hRow + hx
                halfR[idx] = (((c00 ushr 16) and 0xFF) + ((c10 ushr 16) and 0xFF) +
                    ((c01 ushr 16) and 0xFF) + ((c11 ushr 16) and 0xFF)) * 0.25f
                halfG[idx] = (((c00 ushr 8) and 0xFF) + ((c10 ushr 8) and 0xFF) +
                    ((c01 ushr 8) and 0xFF) + ((c11 ushr 8) and 0xFF)) * 0.25f
                halfB[idx] = ((c00 and 0xFF) + (c10 and 0xFF) +
                    (c01 and 0xFF) + (c11 and 0xFF)) * 0.25f
                halfM[idx] = (skinMask[i00] + skinMask[i10] + skinMask[i01] + skinMask[i11]) * 0.25f
            }
        }

        // Wide pass for skin tone evening & smoothing; medium pass for blemish/spot replacement
        val wideRadius = (min(halfW, halfH) / 96).coerceIn(2, 5)
        val wideSigma = (wideRadius * 0.78f).coerceAtLeast(1.25f)
        val wideR = blurMaskedChannel(halfR, halfM, halfW, halfH, wideRadius, wideSigma)
        val wideG = blurMaskedChannel(halfG, halfM, halfW, halfH, wideRadius, wideSigma)
        val wideB = blurMaskedChannel(halfB, halfM, halfW, halfH, wideRadius, wideSigma)

        val smoothStrength = (0.30f + level * 0.56f).coerceIn(0f, 0.88f)
        val blemishSoftenStrength = (level * 0.68f).coerceIn(0f, 0.68f)
        val poreTextureKeep = (0.38f - level * 0.16f).coerceIn(0.18f, 0.42f)
        val toneBrightenAmount = level * 0.12f
        val glowStrength = level * 0.22f
        val edgeThresholdSq = 2f * 32f * 32f

        val halfScaleX = (halfW - 1f) / (width - 1).coerceAtLeast(1)
        val halfScaleY = (halfH - 1f) / (height - 1).coerceAtLeast(1)
        val prevRowOrig = IntArray(width)

        for (y in 0 until height) {
            val rowOffset = y * width
            val hy = y * halfScaleY
            val hy0 = hy.toInt().coerceIn(0, halfH - 1)
            val hy1 = min(hy0 + 1, halfH - 1)
            val hfy = hy - hy0
            val hRow0 = hy0 * halfW
            val hRow1 = hy1 * halfW
            var leftOrig = pixels[rowOffset]

            for (x in 0 until width) {
                val idx = rowOffset + x
                val c = pixels[idx]
                val maskAlpha = skinMask[idx]
                if (maskAlpha <= 0.01f) {
                    prevRowOrig[x] = c
                    leftOrig = c
                    continue
                }

                val cA = (c ushr 24) and 0xFF
                val cR = (c ushr 16) and 0xFF
                val cG = (c ushr 8) and 0xFF
                val cB = c and 0xFF

                val hx = x * halfScaleX
                val hx0 = hx.toInt().coerceIn(0, halfW - 1)
                val hx1 = min(hx0 + 1, halfW - 1)
                val hfx = hx - hx0

                val wR = sampleBilinear(wideR, hRow0, hRow1, hx0, hx1, hfx, hfy)
                val wG = sampleBilinear(wideG, hRow0, hRow1, hx0, hx1, hfx, hfy)
                val wB = sampleBilinear(wideB, hRow0, hRow1, hx0, hx1, hfx, hfy)

                val topC = if (y > 0) prevRowOrig[x] else c
                val botC = if (y + 1 < height) pixels[idx + width] else c
                val lC = if (x > 0) leftOrig else c
                val rC = if (x + 1 < width) pixels[idx + 1] else c

                val fineR = (cR + ((topC ushr 16) and 0xFF) + ((botC ushr 16) and 0xFF) +
                    ((lC ushr 16) and 0xFF) + ((rC ushr 16) and 0xFF)) * 0.2f
                val fineG = (cG + ((topC ushr 8) and 0xFF) + ((botC ushr 8) and 0xFF) +
                    ((lC ushr 8) and 0xFF) + ((rC ushr 8) and 0xFF)) * 0.2f
                val fineB = (cB + (topC and 0xFF) + (botC and 0xFF) +
                    (lC and 0xFF) + (rC and 0xFF)) * 0.2f

                val diffR = cR - wR
                val diffG = cG - wG
                val diffB = cB - wB
                val edgeEnergySq = diffR * diffR + diffG * diffG + diffB * diffB
                val edgePreservation = exp(-edgeEnergySq / edgeThresholdSq)

                // 1. Localized blemish softening: attenuate isolated dark/red skin spots relative to surrounding skin
                val curLum = 0.299f * cR + 0.587f * cG + 0.114f * cB
                val wideLum = 0.299f * wR + 0.587f * wG + 0.114f * wB
                val darkDip = (wideLum - curLum)
                val rednessDiff = (cR - cG) - (wR - wG)
                val blemishSignal = ((darkDip / 18f).coerceIn(0f, 1f) * 0.72f +
                    (rednessDiff / 16f).coerceIn(0f, 1f) * 0.28f)
                    .coerceIn(0f, 1f)
                // Suppress blemish blend at strong structural boundaries (eyes, eyebrows, lips)
                val structuralGuard = exp(-edgeEnergySq / (2f * 42f * 42f))
                val blemishAlpha = (blemishSignal * blemishSoftenStrength * maskAlpha * structuralGuard)
                    .coerceIn(0f, 0.72f)

                val smoothAlpha = (maskAlpha * edgePreservation * smoothStrength).coerceIn(0f, 0.90f)
                val targetR = wR + (cR - fineR) * poreTextureKeep * (1f - blemishAlpha)
                val targetG = wG + (cG - fineG) * poreTextureKeep * (1f - blemishAlpha)
                val targetB = wB + (cB - fineB) * poreTextureKeep * (1f - blemishAlpha)

                val combinedAlpha = max(smoothAlpha, blemishAlpha)
                var outR = cR * (1f - combinedAlpha) + targetR * combinedAlpha
                var outG = cG * (1f - combinedAlpha) + targetG * combinedAlpha
                var outB = cB * (1f - combinedAlpha) + targetB * combinedAlpha

                // 2. Auto tone brighten (highlight-safe lift across midtones/shadows on skin)
                val lumNorm = (curLum / 255f).coerceIn(0f, 1f)
                val liftFactor = 1f + toneBrightenAmount * maskAlpha * (1f - lumNorm * 0.75f).coerceIn(0.15f, 1f)
                outR *= liftFactor
                outG *= liftFactor
                outB *= liftFactor

                // 3. Natural warm facial highlight glow (soft screen blend modulated by mid-highlight skin)
                val glowWeight = glowStrength * maskAlpha * (0.35f + 0.65f * lumNorm)
                if (glowWeight > 0.002f) {
                    val gR = 255f * glowWeight
                    val gG = 244f * glowWeight
                    val gB = 224f * glowWeight
                    outR = 255f - ((255f - outR.coerceIn(0f, 255f)) * (255f - gR) / 255f)
                    outG = 255f - ((255f - outG.coerceIn(0f, 255f)) * (255f - gG) / 255f)
                    outB = 255f - ((255f - outB.coerceIn(0f, 255f)) * (255f - gB) / 255f)
                }

                prevRowOrig[x] = c
                leftOrig = c
                pixels[idx] = (cA shl 24) or
                    (outR.roundToInt().coerceIn(0, 255) shl 16) or
                    (outG.roundToInt().coerceIn(0, 255) shl 8) or
                    outB.roundToInt().coerceIn(0, 255)
            }
        }

        output.setPixels(pixels, 0, width, 0, 0, width, height)
        return output
    }
}
