package com.example.processing

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.BlurMaskShape
import com.example.model.ColorGradeState
import com.example.model.ColorWheelValue
import com.example.model.MotionBlurTarget
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object EffectsProcessor {

    /**
     * Optical Depth Lens Blur:
     * Combines an aperture disc bokeh gather weighted by specular highlight bloom
     * with a natural radial + depth-plane + portrait-subject focus mask.
     */
    fun applyDepthLensBlurInPlace(
        bitmap: Bitmap,
        blurStrength: Float,
        bokehBloom: Float = 25f,
        focusX: Float = 0.50f,
        focusY: Float = 0.42f,
        focusRadius: Float = 0.32f,
        protectSubject: Boolean = true,
        maskShape: BlurMaskShape = BlurMaskShape.RADIAL,
        maskAngle: Float = 0f,
        maskFeather: Float = 0.50f
    ) {
        val strengthNorm = (blurStrength / 100f).coerceIn(0f, 1f)
        if (strengthNorm <= 0.01f) return

        val width = bitmap.width
        val height = bitmap.height
        val maxDim = max(width, height)
        // Adaptive downscale buffer balances silky optical bokeh with snappy real-time preview drags
        val workScale = (440f / maxDim.toFloat()).coerceIn(0.22f, 1.0f)
        val smallW = (width * workScale).roundToInt().coerceAtLeast(16)
        val smallH = (height * workScale).roundToInt().coerceAtLeast(16)

        val smallBmp = if (smallW == width && smallH == height) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            Bitmap.createScaledBitmap(bitmap, smallW, smallH, true)
        }

        val smallTotal = smallW * smallH
        val smallPixels = IntArray(smallTotal)
        smallBmp.getPixels(smallPixels, 0, smallW, 0, 0, smallW, smallH)
        if (smallBmp !== bitmap && !smallBmp.isRecycled) smallBmp.recycle()

        // 1. Optional subject protection mask (skin-tone foreground protection + dilation + feather)
        val subjectMask = if (protectSubject) {
            val rawMask = FloatArray(smallTotal)
            for (i in 0 until smallTotal) {
                val c = smallPixels[i]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                rawMask[i] = BitmapProcessor.computeSkinProbability(r, g, b)
            }
            val dilateR = (min(smallW, smallH) * 0.045f).roundToInt().coerceIn(2, 14)
            val dilated = dilateMask(rawMask, smallW, smallH, dilateR)
            boxBlurFloatMask(dilated, smallW, smallH, (dilateR / 2).coerceAtLeast(2))
        } else {
            null
        }

        // 2. Optical aperture disc bokeh gather with specular highlight bloom weighting
        val blurRadiusPx = (min(smallW, smallH) * 0.068f * strengthNorm).coerceIn(1.5f, 22f)
        val bloomBoost = (bokehBloom / 100f).coerceIn(0f, 1f) * 3.8f
        val blurredSmall = applyDiscBokeh(smallPixels, smallW, smallH, blurRadiusPx, bloomBoost)

        // 3. Composite blurred pixels onto original full-res buffer via feathered radial + depth mask
        val origPixels = IntArray(width * height)
        bitmap.getPixels(origPixels, 0, width, 0, 0, width, height)

        val featherNorm = maskFeather.coerceIn(0.10f, 1.0f)
        val innerR = focusRadius.coerceIn(0.10f, 0.72f) * 0.72f
        val featherSpan = (0.08f + featherNorm * 0.42f)
        val outerR = (innerR + featherSpan).coerceAtMost(1.35f)
        val invSpan = 1f / (outerR - innerR).coerceAtLeast(0.05f)
        val aspectRatio = width.toFloat() / height.toFloat().coerceAtLeast(1f)
        val focusCx = focusX.coerceIn(0f, 1f)
        val focusCy = focusY.coerceIn(0f, 1f)
        val angleRad = Math.toRadians(maskAngle.coerceIn(-90f, 90f).toDouble())
        val normalX = -sin(angleRad).toFloat()
        val normalY = cos(angleRad).toFloat()
        val isLinearMask = maskShape == BlurMaskShape.LINEAR
        val scaleXToSmall = (smallW - 1f) / (width - 1).coerceAtLeast(1)
        val scaleYToSmall = (smallH - 1f) / (height - 1).coerceAtLeast(1)

        for (y in 0 until height) {
            val ny = y.toFloat() / height
            val dy = ny - focusCy
            // Subtle foreground/background depth gradient for radial mode only
            val depthBoost = if (isLinearMask) 1.0f else (1.0f + (focusCy - ny) * 0.16f).coerceIn(0.88f, 1.15f)
            val sy = y * scaleYToSmall
            val sy0 = sy.toInt().coerceIn(0, smallH - 1)
            val sy1 = min(sy0 + 1, smallH - 1)
            val fy = sy - sy0
            val rowOffset = y * width
            val sRow0 = sy0 * smallW
            val sRow1 = sy1 * smallW

            for (x in 0 until width) {
                val nx = x.toFloat() / width
                val dx = (nx - focusCx) * aspectRatio
                val dist = if (isLinearMask) {
                    abs(dx * normalX + dy * normalY)
                } else {
                    sqrt(dx * dx + dy * dy)
                }
                val radialT = ((dist - innerR) * invSpan).coerceIn(0f, 1f)
                // Quintic smootherstep for seamless, band-free optical mask transitions
                var blurAlpha = radialT * radialT * radialT * (radialT * (radialT * 6f - 15f) + 10f)
                blurAlpha = (blurAlpha * depthBoost).coerceIn(0f, 1f)

                if (blurAlpha > 0.004f) {
                    val sx = x * scaleXToSmall
                    val sx0 = sx.toInt().coerceIn(0, smallW - 1)
                    val sx1 = min(sx0 + 1, smallW - 1)
                    val fx = sx - sx0

                    if (subjectMask != null) {
                        val sm = bilinearFloat(subjectMask, sRow0, sRow1, sx0, sx1, fx, fy)
                        blurAlpha *= (1f - (sm * 1.18f).coerceIn(0f, 1f))
                    }

                    if (blurAlpha > 0.004f) {
                        val idx = rowOffset + x
                        val orig = origPixels[idx]
                        val a = (orig ushr 24) and 0xFF
                        val oR = (orig shr 16) and 0xFF
                        val oG = (orig shr 8) and 0xFF
                        val oB = orig and 0xFF

                        val c00 = blurredSmall[sRow0 + sx0]
                        val c10 = blurredSmall[sRow0 + sx1]
                        val c01 = blurredSmall[sRow1 + sx0]
                        val c11 = blurredSmall[sRow1 + sx1]
                        val w00 = (1f - fx) * (1f - fy)
                        val w10 = fx * (1f - fy)
                        val w01 = (1f - fx) * fy
                        val w11 = fx * fy

                        val bR = ((c00 shr 16) and 0xFF) * w00 +
                            ((c10 shr 16) and 0xFF) * w10 +
                            ((c01 shr 16) and 0xFF) * w01 +
                            ((c11 shr 16) and 0xFF) * w11
                        val bG = ((c00 shr 8) and 0xFF) * w00 +
                            ((c10 shr 8) and 0xFF) * w10 +
                            ((c01 shr 8) and 0xFF) * w01 +
                            ((c11 shr 8) and 0xFF) * w11
                        val bB = (c00 and 0xFF) * w00 +
                            (c10 and 0xFF) * w10 +
                            (c01 and 0xFF) * w01 +
                            (c11 and 0xFF) * w11

                        val inv = 1f - blurAlpha
                        val outR = (oR * inv + bR * blurAlpha).roundToInt().coerceIn(0, 255)
                        val outG = (oG * inv + bG * blurAlpha).roundToInt().coerceIn(0, 255)
                        val outB = (oB * inv + bB * blurAlpha).roundToInt().coerceIn(0, 255)
                        origPixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
                    }
                }
            }
        }

        bitmap.setPixels(origPixels, 0, width, 0, 0, width, height)
    }

    /**
     * Directional Motion Blur engine supporting Scene, Background, or Subject isolation.
     */
    fun applyMotionBlurInPlace(
        bitmap: Bitmap,
        intensity: Float,
        angleDegrees: Float,
        target: MotionBlurTarget,
        focusX: Float = 0.50f,
        focusY: Float = 0.42f,
        focusRadius: Float = 0.32f,
        protectSkinSubject: Boolean = true
    ) {
        val strengthNorm = (intensity / 100f).coerceIn(0f, 1f)
        if (strengthNorm <= 0.01f) return

        val width = bitmap.width
        val height = bitmap.height
        val total = width * height
        val srcPixels = IntArray(total)
        bitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)
        val outPixels = srcPixels.copyOf()

        val rad = angleDegrees * (PI.toFloat() / 180f)
        val dirX = cos(rad)
        val dirY = sin(rad)
        val maxTrailPx = (max(width, height) * 0.085f * strengthNorm).coerceIn(2f, 90f)
        val taps = 17
        val halfTaps = taps / 2

        // Precompute tap offsets and symmetric Gaussian-like directional trail weights
        val tapOffsetsX = FloatArray(taps)
        val tapOffsetsY = FloatArray(taps)
        val tapWeights = FloatArray(taps)
        for (k in 0 until taps) {
            val t = (k - halfTaps).toFloat() / halfTaps.toFloat() // -1..1
            tapOffsetsX[k] = t * maxTrailPx * dirX
            tapOffsetsY[k] = t * maxTrailPx * dirY
            // Center-weighted directional falloff for clean, non-stepped motion trails
            tapWeights[k] = 1.0f - 0.55f * (t * t)
        }

        // Build downscaled subject mask when targeting BACKGROUND or SUBJECT (cuts memory & blur cost ~90%)
        val smallMaxDim = 360f
        val maskScale = (smallMaxDim / max(width, height).toFloat()).coerceIn(0.20f, 1.0f)
        val maskW = (width * maskScale).roundToInt().coerceAtLeast(16)
        val maskH = (height * maskScale).roundToInt().coerceAtLeast(16)
        val skinMask: FloatArray? = if (target != MotionBlurTarget.SCENE && protectSkinSubject) {
            val smallBmp = if (maskW == width && maskH == height) {
                null
            } else {
                Bitmap.createScaledBitmap(bitmap, maskW, maskH, true)
            }
            val maskPixels = if (smallBmp != null) {
                IntArray(maskW * maskH).also { arr ->
                    smallBmp.getPixels(arr, 0, maskW, 0, 0, maskW, maskH)
                    if (!smallBmp.isRecycled) smallBmp.recycle()
                }
            } else {
                srcPixels
            }
            val raw = FloatArray(maskPixels.size)
            for (i in maskPixels.indices) {
                val c = maskPixels[i]
                raw[i] = BitmapProcessor.computeSkinProbability(
                    (c shr 16) and 0xFF,
                    (c shr 8) and 0xFF,
                    c and 0xFF
                )
            }
            boxBlurFloatMask(raw, maskW, maskH, (min(maskW, maskH) * 0.025f).roundToInt().coerceIn(1, 8))
        } else {
            null
        }

        val innerR = focusRadius.coerceIn(0.10f, 0.72f) * 0.78f
        val outerR = (innerR + 0.24f).coerceAtMost(1.1f)
        val invSpan = 1f / (outerR - innerR).coerceAtLeast(0.05f)
        val aspectRatio = width.toFloat() / height.toFloat().coerceAtLeast(1f)
        val focusCx = focusX.coerceIn(0f, 1f)
        val focusCy = focusY.coerceIn(0f, 1f)
        val maskScaleX = (maskW - 1f) / (width - 1).coerceAtLeast(1)
        val maskScaleY = (maskH - 1f) / (height - 1).coerceAtLeast(1)

        for (y in 0 until height) {
            val ny = y.toFloat() / height
            val dy = ny - focusCy
            val rowOffset = y * width
            val my = y * maskScaleY
            val my0 = my.toInt().coerceIn(0, maskH - 1)
            val my1 = min(my0 + 1, maskH - 1)
            val mfy = my - my0
            val mRow0 = my0 * maskW
            val mRow1 = my1 * maskW

            for (x in 0 until width) {
                val idx = rowOffset + x
                val motionAlpha = when (target) {
                    MotionBlurTarget.SCENE -> 1f
                    MotionBlurTarget.BACKGROUND, MotionBlurTarget.SUBJECT -> {
                        val nx = x.toFloat() / width
                        val dx = (nx - focusCx) * aspectRatio
                        val dist = sqrt(dx * dx + dy * dy)
                        val t = ((dist - innerR) * invSpan).coerceIn(0f, 1f)
                        val smoothOuter = t * t * (3f - 2f * t)
                        var subjectPresence = 1f - smoothOuter
                        if (skinMask != null) {
                            val mx = x * maskScaleX
                            val mx0 = mx.toInt().coerceIn(0, maskW - 1)
                            val mx1 = min(mx0 + 1, maskW - 1)
                            val sampledMask = bilinearFloat(skinMask, mRow0, mRow1, mx0, mx1, mx - mx0, mfy)
                            subjectPresence = max(subjectPresence, (sampledMask * 1.15f).coerceIn(0f, 1f))
                        }
                        if (target == MotionBlurTarget.BACKGROUND) {
                            1f - subjectPresence
                        } else {
                            subjectPresence
                        }
                    }
                }

                if (motionAlpha <= 0.01f) continue

                var sumR = 0f
                var sumG = 0f
                var sumB = 0f
                var wSum = 0f

                for (k in 0 until taps) {
                    val sx = (x + tapOffsetsX[k] * motionAlpha).roundToInt().coerceIn(0, width - 1)
                    val sy = (y + tapOffsetsY[k] * motionAlpha).roundToInt().coerceIn(0, height - 1)
                    val sample = srcPixels[sy * width + sx]
                    val sr = (sample shr 16) and 0xFF
                    val sg = (sample shr 8) and 0xFF
                    val sb = sample and 0xFF
                    // Slight bright-highlight streak boost so specular reflections trail realistically
                    val lum = (sr * 0.299f + sg * 0.587f + sb * 0.114f) / 255f
                    val highlightBoost = if (lum > 0.72f) 1f + (lum - 0.72f) * 1.6f else 1f
                    val w = tapWeights[k] * highlightBoost
                    sumR += sr * w
                    sumG += sg * w
                    sumB += sb * w
                    wSum += w
                }

                val orig = srcPixels[idx]
                val a = (orig ushr 24) and 0xFF
                val oR = (orig shr 16) and 0xFF
                val oG = (orig shr 8) and 0xFF
                val oB = orig and 0xFF

                val mR = sumR / wSum
                val mG = sumG / wSum
                val mB = sumB / wSum
                val inv = 1f - motionAlpha

                val outR = (oR * inv + mR * motionAlpha).roundToInt().coerceIn(0, 255)
                val outG = (oG * inv + mG * motionAlpha).roundToInt().coerceIn(0, 255)
                val outB = (oB * inv + mB * motionAlpha).roundToInt().coerceIn(0, 255)
                outPixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }

        bitmap.setPixels(outPixels, 0, width, 0, 0, width, height)
    }

    /**
     * Applies 3-Way Tonal Color Grading (Shadows, Midtones, Highlights color wheels + Balance + Intensity).
     * Uses partition-of-unity tonal weights so crossover transitions stay smooth without brightness spikes,
     * plus gentle toe/shoulder protection on pure black and pure white pixels.
     */
    fun applyColorGradingInPlace(bitmap: Bitmap, colorGrade: ColorGradeState) {
        if (!colorGrade.hasVisibleEffect) return

        val mix = colorGrade.intensity.coerceIn(0f, 1f)
        val (shR, shG, shB, shL) = wheelToRgbOffset(colorGrade.shadows)
        val (midR, midG, midB, midL) = wheelToRgbOffset(colorGrade.midtones)
        val (hiR, hiG, hiB, hiL) = wheelToRgbOffset(colorGrade.highlights)
        val balShift = (colorGrade.balance.coerceIn(-100f, 100f) / 100f) * 0.42f

        val width = bitmap.width
        val height = bitmap.height
        val total = width * height
        val pixels = IntArray(total)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Precompute 1024-entry 1D luminance LUTs for zero-smoothstep per-pixel grading (~3-4x faster)
        val lutSize = 1024
        val chromaDeltaRLut = FloatArray(lutSize)
        val chromaDeltaGLut = FloatArray(lutSize)
        val chromaDeltaBLut = FloatArray(lutSize)
        val softLumLut = FloatArray(lutSize)

        for (k in 0 until lutSize) {
            val rawLum = k / 1023f
            val lum = (rawLum + balShift * rawLum * (1f - rawLum) * 2.2f).coerceIn(0f, 1f)

            val wShadow = 1f - smoothstep(0.0f, 0.55f, lum)
            val wHighlight = smoothstep(0.45f, 1.0f, lum)
            val wMidtone = (1f - wShadow - wHighlight).coerceAtLeast(0f)

            val chromaToe = 0.25f + 0.75f * smoothstep(0.0f, 0.06f, rawLum)
            val chromaShoulder = 0.25f + 0.75f * (1f - smoothstep(0.94f, 1.0f, rawLum))
            val chromaEnv = min(chromaToe, chromaShoulder) * mix

            chromaDeltaRLut[k] = (wShadow * shR + wMidtone * midR + wHighlight * hiR) * chromaEnv * 255f
            chromaDeltaGLut[k] = (wShadow * shG + wMidtone * midG + wHighlight * hiG) * chromaEnv * 255f
            chromaDeltaBLut[k] = (wShadow * shB + wMidtone * midB + wHighlight * hiB) * chromaEnv * 255f

            val lumDelta = (wShadow * shL + wMidtone * midL + wHighlight * hiL) * mix
            softLumLut[k] = when {
                lumDelta > 0f -> lumDelta * (0.35f + 0.65f * (1f - rawLum)) * 255f
                lumDelta < 0f -> lumDelta * (0.35f + 0.65f * rawLum) * 255f
                else -> 0f
            }
        }

        for (i in 0 until total) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            val rInt = (c shr 16) and 0xFF
            val gInt = (c shr 8) and 0xFF
            val bInt = c and 0xFF

            // Integer approximation to 0.299*r + 0.587*g + 0.114*b mapped to 0..1023
            val lIdx = ((rInt * 1226 + gInt * 2407 + bInt * 467) shr 10).coerceIn(0, 1023)
            val lumShift = softLumLut[lIdx]

            val outR = (rInt + chromaDeltaRLut[lIdx] + lumShift).roundToInt().coerceIn(0, 255)
            val outG = (gInt + chromaDeltaGLut[lIdx] + lumShift).roundToInt().coerceIn(0, 255)
            val outB = (bInt + chromaDeltaBLut[lIdx] + lumShift).roundToInt().coerceIn(0, 255)
            pixels[i] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private data class WheelDelta(val r: Float, val g: Float, val b: Float, val lum: Float)

    private fun wheelToRgbOffset(wheel: ColorWheelValue): WheelDelta {
        val sat = wheel.saturation.coerceIn(0f, 1f)
        val lumShift = (wheel.luminance.coerceIn(-100f, 100f) / 100f) * 0.24f
        if (sat <= 0.005f) {
            return WheelDelta(0f, 0f, 0f, lumShift)
        }
        val argb = Color.HSVToColor(floatArrayOf(((wheel.hueDegrees % 360f) + 360f) % 360f, 1f, 1f))
        val hr = Color.red(argb) / 255f
        val hg = Color.green(argb) / 255f
        val hb = Color.blue(argb) / 255f
        // Zero-mean chromatic push so hue wheels shift color cleanly without unwanted brightness clipping
        val mean = (hr + hg + hb) / 3f
        val gain = (0.24f * sat + 0.14f * sat * sat)
        return WheelDelta(
            r = (hr - mean) * gain,
            g = (hg - mean) * gain,
            b = (hb - mean) * gain,
            lum = lumShift
        )
    }

    private fun applyDiscBokeh(
        src: IntArray,
        w: Int,
        h: Int,
        radius: Float,
        bloomBoost: Float
    ): IntArray {
        val out = IntArray(w * h)
        // 37-point golden-angle Vogel disc kernel for smoother, creamier circular aperture bokeh
        val numTaps = 37
        val tapX = IntArray(numTaps)
        val tapY = IntArray(numTaps)
        val tapFalloff = FloatArray(numTaps)
        val goldenAngle = 2.3999632f
        for (i in 0 until numTaps) {
            val frac = (i + 0.5f) / numTaps
            val radialFrac = sqrt(frac)
            val r = radius * radialFrac
            val theta = i * goldenAngle
            tapX[i] = (cos(theta) * r).roundToInt()
            tapY[i] = (sin(theta) * r).roundToInt()
            // Subtle edge softening avoids harsh disc-ring artifacts while preserving circular bokeh feel
            tapFalloff[i] = 1f - 0.18f * (radialFrac * radialFrac)
        }

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                var sumR = 0f
                var sumG = 0f
                var sumB = 0f
                var wSum = 0f

                for (k in 0 until numTaps) {
                    val sx = (x + tapX[k]).coerceIn(0, w - 1)
                    val sy = (y + tapY[k]).coerceIn(0, h - 1)
                    val sample = src[sy * w + sx]
                    val sr = (sample shr 16) and 0xFF
                    val sg = (sample shr 8) and 0xFF
                    val sb = sample and 0xFF
                    val lum = (sr * 0.299f + sg * 0.587f + sb * 0.114f) / 255f
                    val baseW = tapFalloff[k]
                    val weight = if (bloomBoost > 0f && lum > 0.62f) {
                        val spec = ((lum - 0.62f) / 0.38f).coerceIn(0f, 1f)
                        val softKnee = spec * spec * (1.25f - 0.25f * spec)
                        baseW * (1f + bloomBoost * softKnee)
                    } else {
                        baseW
                    }
                    sumR += sr * weight
                    sumG += sg * weight
                    sumB += sb * weight
                    wSum += weight
                }

                val centerA = (src[rowOffset + x] ushr 24) and 0xFF
                val outR = (sumR / wSum).roundToInt().coerceIn(0, 255)
                val outG = (sumG / wSum).roundToInt().coerceIn(0, 255)
                val outB = (sumB / wSum).roundToInt().coerceIn(0, 255)
                out[rowOffset + x] = (centerA shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }
        return out
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun bilinearFloat(
        mask: FloatArray,
        row0: Int,
        row1: Int,
        x0: Int,
        x1: Int,
        fx: Float,
        fy: Float
    ): Float {
        val v00 = mask[row0 + x0]
        val v10 = mask[row0 + x1]
        val v01 = mask[row1 + x0]
        val v11 = mask[row1 + x1]
        val top = v00 + (v10 - v00) * fx
        val bottom = v01 + (v11 - v01) * fx
        return top + (bottom - top) * fy
    }

    private fun dilateMask(src: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        val temp = FloatArray(src.size)
        val dst = FloatArray(src.size)
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                var maxVal = 0f
                val xStart = max(0, x - radius)
                val xEnd = min(w - 1, x + radius)
                for (nx in xStart..xEnd) {
                    val v = src[rowOffset + nx]
                    if (v > maxVal) maxVal = v
                }
                temp[rowOffset + x] = maxVal
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) {
                var maxVal = 0f
                val yStart = max(0, y - radius)
                val yEnd = min(h - 1, y + radius)
                for (ny in yStart..yEnd) {
                    val v = temp[ny * w + x]
                    if (v > maxVal) maxVal = v
                }
                dst[y * w + x] = maxVal
            }
        }
        return dst
    }

    private fun boxBlurFloatMask(src: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        if (radius <= 0) return src
        val temp = FloatArray(src.size)
        val dst = FloatArray(src.size)
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                var sum = 0f
                var count = 0
                val xStart = max(0, x - radius)
                val xEnd = min(w - 1, x + radius)
                for (nx in xStart..xEnd) {
                    sum += src[rowOffset + nx]
                    count++
                }
                temp[rowOffset + x] = sum / count
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) {
                var sum = 0f
                var count = 0
                val yStart = max(0, y - radius)
                val yEnd = min(h - 1, y + radius)
                for (ny in yStart..yEnd) {
                    sum += temp[ny * w + x]
                    count++
                }
                dst[y * w + x] = sum / count
            }
        }
        return dst
    }

    /**
     * Authentic 35mm Film Halation:
     * Isolates bright specular highlights into a downscaled buffer tinted warm red-amber,
     * diffuses radially with two smooth box-blur passes, and screen-blends over the image.
     */
    fun applyFilmHalationInPlace(bitmap: Bitmap, intensity: Float) {
        val norm = (intensity / 100f).coerceIn(0f, 1f)
        if (norm <= 0.01f || bitmap.width < 4 || bitmap.height < 4) return

        val width = bitmap.width
        val height = bitmap.height
        val smallW = (width / 6).coerceIn(24, 240)
        val smallH = (height / 6).coerceIn(24, 240)

        val smallBmp = Bitmap.createScaledBitmap(bitmap, smallW, smallH, true)
        try {
            val total = smallW * smallH
            val px = IntArray(total)
            smallBmp.getPixels(px, 0, smallW, 0, 0, smallW, smallH)

            val rCh = FloatArray(total)
            val gCh = FloatArray(total)
            val bCh = FloatArray(total)

            for (i in 0 until total) {
                val c = px[i]
                val r = ((c shr 16) and 0xFF) / 255f
                val g = ((c shr 8) and 0xFF) / 255f
                val b = (c and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val spec = ((lum - 0.66f) / 0.34f).coerceIn(0f, 1f)
                val energy = spec * spec
                rCh[i] = (r * 0.65f + 0.35f) * energy * 255f
                gCh[i] = (g * 0.42f + 0.12f) * energy * 115f
                bCh[i] = b * energy * 45f
            }

            val radius = (min(smallW, smallH) * (0.045f + 0.04f * norm)).roundToInt().coerceIn(2, 14)
            val rBlur = boxBlurFloatMask(boxBlurFloatMask(rCh, smallW, smallH, radius), smallW, smallH, max(1, radius / 2))
            val gBlur = boxBlurFloatMask(boxBlurFloatMask(gCh, smallW, smallH, radius), smallW, smallH, max(1, radius / 2))
            val bBlur = boxBlurFloatMask(boxBlurFloatMask(bCh, smallW, smallH, radius), smallW, smallH, max(1, radius / 2))

            screenBlendSmallRgbInPlace(
                bitmap = bitmap,
                rCh = rBlur,
                gCh = gBlur,
                bCh = bBlur,
                smallW = smallW,
                smallH = smallH,
                alphaMix = (norm * 0.85f).coerceIn(0f, 0.90f)
            )
        } finally {
            if (!smallBmp.isRecycled) smallBmp.recycle()
        }
    }

    /**
     * Anamorphic Lens Flare Streak:
     * Extracts intense specular light sources and smears them horizontally into crisp
     * cyan-silver optical streaks blended onto the frame via Screen mode.
     */
    fun applyAnamorphicStreakInPlace(bitmap: Bitmap, intensity: Float) {
        val norm = (intensity / 100f).coerceIn(0f, 1f)
        if (norm <= 0.01f || bitmap.width < 4 || bitmap.height < 4) return

        val width = bitmap.width
        val height = bitmap.height
        val smallW = (width / 5).coerceIn(32, 300)
        val smallH = (height / 5).coerceIn(24, 240)

        val smallBmp = Bitmap.createScaledBitmap(bitmap, smallW, smallH, true)
        try {
            val total = smallW * smallH
            val px = IntArray(total)
            smallBmp.getPixels(px, 0, smallW, 0, 0, smallW, smallH)

            val rCh = FloatArray(total)
            val gCh = FloatArray(total)
            val bCh = FloatArray(total)

            for (i in 0 until total) {
                val c = px[i]
                val r = ((c shr 16) and 0xFF) / 255f
                val g = ((c shr 8) and 0xFF) / 255f
                val b = (c and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val spec = ((lum - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val energy = spec * spec * 1.55f
                rCh[i] = (r * 0.48f + 0.20f) * energy * 220f
                gCh[i] = (g * 0.74f + 0.24f) * energy * 245f
                bCh[i] = (b * 0.85f + 0.35f) * energy * 255f
            }

            val hRadius = (smallW * (0.10f + 0.12f * norm)).roundToInt().coerceIn(4, 52)
            val rStreak = horizontalBoxBlurMask(horizontalBoxBlurMask(rCh, smallW, smallH, hRadius), smallW, smallH, hRadius / 2)
            val gStreak = horizontalBoxBlurMask(horizontalBoxBlurMask(gCh, smallW, smallH, hRadius), smallW, smallH, hRadius / 2)
            val bStreak = horizontalBoxBlurMask(horizontalBoxBlurMask(bCh, smallW, smallH, hRadius), smallW, smallH, hRadius / 2)

            screenBlendSmallRgbInPlace(
                bitmap = bitmap,
                rCh = rStreak,
                gCh = gStreak,
                bCh = bStreak,
                smallW = smallW,
                smallH = smallH,
                alphaMix = (norm * 0.90f).coerceIn(0f, 0.92f)
            )
        } finally {
            if (!smallBmp.isRecycled) smallBmp.recycle()
        }
    }

    private fun screenBlendSmallRgbInPlace(
        bitmap: Bitmap,
        rCh: FloatArray,
        gCh: FloatArray,
        bCh: FloatArray,
        smallW: Int,
        smallH: Int,
        alphaMix: Float
    ) {
        if (alphaMix <= 0.005f) return
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val scaleX = (smallW - 1f) / (width - 1).coerceAtLeast(1)
        val scaleY = (smallH - 1f) / (height - 1).coerceAtLeast(1)

        for (y in 0 until height) {
            val sy = y * scaleY
            val sy0 = sy.toInt().coerceIn(0, smallH - 1)
            val sy1 = min(sy0 + 1, smallH - 1)
            val fy = sy - sy0
            val sRow0 = sy0 * smallW
            val sRow1 = sy1 * smallW
            val rowOffset = y * width

            for (x in 0 until width) {
                val sx = x * scaleX
                val sx0 = sx.toInt().coerceIn(0, smallW - 1)
                val sx1 = min(sx0 + 1, smallW - 1)
                val fx = sx - sx0

                val gR = bilinearFloat(rCh, sRow0, sRow1, sx0, sx1, fx, fy).coerceIn(0f, 255f) * alphaMix
                val gG = bilinearFloat(gCh, sRow0, sRow1, sx0, sx1, fx, fy).coerceIn(0f, 255f) * alphaMix
                val gB = bilinearFloat(bCh, sRow0, sRow1, sx0, sx1, fx, fy).coerceIn(0f, 255f) * alphaMix

                if (gR > 0.4f || gG > 0.4f || gB > 0.4f) {
                    val idx = rowOffset + x
                    val orig = pixels[idx]
                    val a = (orig ushr 24) and 0xFF
                    val dR = (orig shr 16) and 0xFF
                    val dG = (orig shr 8) and 0xFF
                    val dB = orig and 0xFF

                    val outR = (dR + gR - (dR * gR) / 255f).roundToInt().coerceIn(0, 255)
                    val outG = (dG + gG - (dG * gG) / 255f).roundToInt().coerceIn(0, 255)
                    val outB = (dB + gB - (dB * gB) / 255f).roundToInt().coerceIn(0, 255)
                    pixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
                }
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun horizontalBoxBlurMask(src: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        if (radius <= 0) return src
        val dst = FloatArray(src.size)
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                var sum = 0f
                var count = 0
                val xStart = max(0, x - radius)
                val xEnd = min(w - 1, x + radius)
                for (nx in xStart..xEnd) {
                    sum += src[rowOffset + nx]
                    count++
                }
                dst[rowOffset + x] = sum / count
            }
        }
        return dst
    }
}
