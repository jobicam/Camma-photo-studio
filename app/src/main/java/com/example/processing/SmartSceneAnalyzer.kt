package com.example.processing

import android.graphics.Bitmap
import android.util.LruCache
import com.example.model.AdjustmentState
import com.example.model.SmartEnhanceMode
import com.example.model.SmartEnhanceState
import com.example.model.SmartSceneAnalysisResult
import com.example.model.SmartSceneType
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 100% on-device offline Scene Analyzer & Subject Isolation Engine.
 * Zero network / cloud AI calls; uses cached 220px saliency/skin masks and
 * memory-lean half-resolution skin polish for fast real-time scrubbing.
 */
object SmartSceneAnalyzer {

    private data class CachedSceneMasks(
        val width: Int,
        val height: Int,
        val smallW: Int,
        val smallH: Int,
        val featheredSubject: FloatArray,
        val featheredSkin: FloatArray,
        val hasSkin: Boolean
    )

    private data class SmartAdjustmentProfile(
        val exposure: Float = 0f,
        val contrast: Float = 0f,
        val highlights: Float = 0f,
        val shadows: Float = 0f,
        val whites: Float = 0f,
        val blacks: Float = 0f,
        val temperature: Float = 0f,
        val tint: Float = 0f,
        val vibrance: Float = 0f,
        val saturation: Float = 0f,
        val clarity: Float = 0f,
        val sharpness: Float = 0f,
        val softGlow: Float = 0f
    )

    private val maskCache = object : LruCache<Int, CachedSceneMasks>(6) {}

    fun invalidateCache() {
        synchronized(maskCache) {
            maskCache.evictAll()
        }
    }

    fun analyzeScene(bitmap: Bitmap): SmartSceneAnalysisResult {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 1 || h <= 1 || bitmap.isRecycled) {
            return SmartSceneAnalysisResult(
                detectedScene = SmartSceneType.BALANCED,
                averageLuminance = 128f,
                dynamicRangeSpread = 140f,
                averageSaturation = 0.25f,
                skinCoverageRatio = 0f,
                recommendedAdjustments = AdjustmentState(),
                recommendedMode = SmartEnhanceMode.AUTO_SCENE,
                recommendedSubjectPop = 0.25f,
                sceneConfidence = 0.72f
            )
        }

        val rowStep = max(1, h / 160)
        val colStep = max(1, w / 160)
        val rowPixels = IntArray(w)
        val lumHist = IntArray(256)

        var sampleCount = 0
        var lumSum = 0.0
        var satSum = 0.0
        var skinHits = 0f
        var skyHits = 0
        var foliageHits = 0
        var warmSunsetHits = 0
        var upperSunsetHits = 0
        var upperCount = 0
        var warmFoodHits = 0
        var shadowHits = 0
        var highlightHits = 0
        var centerLumSum = 0.0
        var centerSatSum = 0.0
        var centerCount = 0
        var borderLumSum = 0.0
        var borderCount = 0

        var y = 0
        while (y < h) {
            bitmap.getPixels(rowPixels, 0, w, 0, y, w, 1)
            val ny = y.toFloat() / h
            var x = 0
            while (x < w) {
                val nx = x.toFloat() / w
                val c = rowPixels[x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val lum = ((r * 299) + (g * 587) + (b * 114)) / 1000
                lumHist[lum]++
                lumSum += lum
                if (lum < 52) shadowHits++
                if (lum > 215) highlightHits++

                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val sat = if (maxC > 0) (maxC - minC).toFloat() / maxC.toFloat() else 0f
                satSum += sat

                val inCenter = nx in 0.24f..0.76f && ny in 0.22f..0.78f
                if (inCenter) {
                    centerLumSum += lum
                    centerSatSum += sat
                    centerCount++
                } else {
                    borderLumSum += lum
                    borderCount++
                }

                val skinProb = RetouchProcessor.computeSkinProbability(r, g, b)
                if (skinProb > 0.45f && sat <= 0.64f) {
                    skinHits += skinProb
                }

                val isSky = ny < 0.62f && b > r + 14 && b >= g - 4 && sat > 0.14f
                val isFoliage = g > r + 10 && g > b + 6 && sat > 0.16f
                if (isSky) skyHits++
                if (isFoliage) foliageHits++

                val isGoldenGlow = (r > g + 14 && g > b + 16 && r > 118 && sat > 0.22f) ||
                    (ny < 0.65f && r > b + 28 && r >= g - 6 && sat > 0.20f)
                if (isGoldenGlow) warmSunsetHits++
                if (ny < 0.52f) {
                    upperCount++
                    if (isGoldenGlow) upperSunsetHits++
                }

                // Appetizing warm reds/oranges/yellows in foreground center without blue sky
                val isCenterFoodTone = inCenter && !isSky && sat > 0.30f && lum in 55..235 &&
                    (r > b + 24 && (r >= g || g - r < 22))
                if (isCenterFoodTone) warmFoodHits++

                sampleCount++
                x += colStep
            }
            y += rowStep
        }

        val safeCount = sampleCount.coerceAtLeast(1)
        val avgLum = (lumSum / safeCount).toFloat()
        val avgSat = (satSum / safeCount).toFloat()
        val skinRatio = (skinHits / safeCount).coerceIn(0f, 1f)
        val skyRatio = skyHits.toFloat() / safeCount.toFloat()
        val sceneryRatio = (skyHits + foliageHits).toFloat() / safeCount.toFloat()
        val sunsetRatio = warmSunsetHits.toFloat() / safeCount.toFloat()
        val upperSunsetRatio = upperSunsetHits.toFloat() / upperCount.coerceAtLeast(1).toFloat()
        val foodRatio = warmFoodHits.toFloat() / centerCount.coerceAtLeast(1).toFloat()
        val shadowRatio = shadowHits.toFloat() / safeCount.toFloat()
        val highlightRatio = highlightHits.toFloat() / safeCount.toFloat()
        val centerAvgLum = if (centerCount > 0) (centerLumSum / centerCount).toFloat() else avgLum
        val centerAvgSat = if (centerCount > 0) (centerSatSum / centerCount).toFloat() else avgSat
        val borderAvgLum = if (borderCount > 0) (borderLumSum / borderCount).toFloat() else avgLum

        var p5 = 0
        var p50 = 128
        var p95 = 255
        var cum = 0
        val t5 = (safeCount * 0.05f).toInt()
        val t50 = (safeCount * 0.50f).toInt()
        val t95 = (safeCount * 0.95f).toInt()
        var found5 = false
        var found50 = false
        for (i in 0..255) {
            cum += lumHist[i]
            if (!found5 && cum >= t5) { p5 = i; found5 = true }
            if (!found50 && cum >= t50) { p50 = i; found50 = true }
            if (cum >= t95) { p95 = i; break }
        }
        val spread = (p95 - p5).toFloat().coerceAtLeast(1f)

        val isBacklit = (borderAvgLum - centerAvgLum >= 36f && centerAvgLum < 124f && highlightRatio >= 0.14f) ||
            (shadowRatio >= 0.20f && highlightRatio >= 0.16f && spread >= 165f)
        val isSunset = upperSunsetRatio >= 0.32f && sunsetRatio >= 0.28f && avgLum in 62f..208f && skinRatio < 0.07f
        val isFoodMacro = foodRatio >= 0.30f && centerAvgSat >= 0.30f && skyRatio < 0.08f && skinRatio < 0.07f

        val scene = when {
            skinRatio >= 0.07f -> SmartSceneType.PORTRAIT
            p50 < 82 || avgLum < 84f -> SmartSceneType.LOW_LIGHT
            isBacklit -> SmartSceneType.BACKLIT
            isSunset -> SmartSceneType.SUNSET_WARM
            isFoodMacro -> SmartSceneType.FOOD_MACRO
            sceneryRatio >= 0.18f -> SmartSceneType.LANDSCAPE
            else -> SmartSceneType.BALANCED
        }

        val confidence = when (scene) {
            SmartSceneType.PORTRAIT -> (0.76f + skinRatio * 0.85f).coerceIn(0.76f, 0.98f)
            SmartSceneType.LOW_LIGHT -> (0.74f + ((92f - avgLum).coerceAtLeast(0f) / 140f)).coerceIn(0.74f, 0.96f)
            SmartSceneType.BACKLIT -> (0.75f + (spread - 150f).coerceAtLeast(0f) / 220f).coerceIn(0.75f, 0.95f)
            SmartSceneType.SUNSET_WARM -> (0.75f + sunsetRatio * 0.45f).coerceIn(0.75f, 0.96f)
            SmartSceneType.FOOD_MACRO -> (0.74f + foodRatio * 0.35f).coerceIn(0.74f, 0.95f)
            SmartSceneType.LANDSCAPE -> (0.74f + sceneryRatio * 0.38f).coerceIn(0.74f, 0.96f)
            SmartSceneType.BALANCED -> 0.80f
        }

        val recommendedMode = when (scene) {
            SmartSceneType.PORTRAIT -> SmartEnhanceMode.PORTRAIT_GLOW
            SmartSceneType.LANDSCAPE -> SmartEnhanceMode.VIVID_LANDSCAPE
            SmartSceneType.LOW_LIGHT -> SmartEnhanceMode.LOW_LIGHT_RECOVERY
            SmartSceneType.SUNSET_WARM -> SmartEnhanceMode.GOLDEN_SUNSET
            SmartSceneType.BACKLIT -> SmartEnhanceMode.BACKLIT_HDR
            SmartSceneType.FOOD_MACRO -> SmartEnhanceMode.FOOD_POP
            SmartSceneType.BALANCED -> SmartEnhanceMode.AUTO_SCENE
        }

        val rawAnalysis = SmartSceneAnalysisResult(
            detectedScene = scene,
            averageLuminance = avgLum,
            dynamicRangeSpread = spread,
            averageSaturation = avgSat,
            skinCoverageRatio = skinRatio,
            recommendedAdjustments = AdjustmentState(),
            recommendedMode = recommendedMode,
            recommendedSubjectPop = defaultSubjectPopForMode(recommendedMode),
            sceneConfidence = confidence
        )
        return rawAnalysis.copy(
            recommendedAdjustments = buildAdjustmentsForMode(rawAnalysis, recommendedMode)
        )
    }

    fun defaultSubjectPopForMode(mode: SmartEnhanceMode): Float = when (mode) {
        SmartEnhanceMode.OFF -> 0f
        SmartEnhanceMode.AUTO_SCENE -> 0.32f
        SmartEnhanceMode.PORTRAIT_GLOW -> 0.45f
        SmartEnhanceMode.VIVID_LANDSCAPE -> 0.30f
        SmartEnhanceMode.LOW_LIGHT_RECOVERY -> 0.28f
        SmartEnhanceMode.GOLDEN_SUNSET -> 0.34f
        SmartEnhanceMode.BACKLIT_HDR -> 0.44f
        SmartEnhanceMode.FOOD_POP -> 0.40f
    }

    fun defaultSubjectSmoothForMode(mode: SmartEnhanceMode): Float = when (mode) {
        SmartEnhanceMode.PORTRAIT_GLOW -> 0.40f
        else -> 0f
    }

    fun buildAdjustmentsForMode(
        analysis: SmartSceneAnalysisResult,
        mode: SmartEnhanceMode,
        baseAdjustments: AdjustmentState = AdjustmentState(),
        intensity: Float = 1.0f
    ): AdjustmentState {
        val effIntensity = if (mode == SmartEnhanceMode.OFF) 0f else intensity.coerceIn(0f, 1f)
        if (effIntensity <= 0.005f) {
            return baseAdjustments.copy(
                exposure = 0f,
                contrast = 0f,
                highlights = 0f,
                shadows = 0f,
                whites = 0f,
                blacks = 0f,
                temperature = 0f,
                tint = 0f,
                saturation = 0f,
                vibrance = 0f,
                clarity = 0f,
                sharpness = 0f,
                softGlow = 0f
            )
        }

        val exposureTarget = ((126f - analysis.averageLuminance) / 3.1f).coerceIn(-22f, 28f)
        val contrastTarget = ((168f - analysis.dynamicRangeSpread) / 5.2f).coerceIn(4f, 22f)
        val vibranceTarget = ((0.38f - analysis.averageSaturation) * 68f).coerceIn(8f, 34f)

        val profile = when (mode) {
            SmartEnhanceMode.OFF -> SmartAdjustmentProfile()
            SmartEnhanceMode.AUTO_SCENE -> SmartAdjustmentProfile(
                exposure = exposureTarget,
                contrast = contrastTarget,
                highlights = if (analysis.averageLuminance > 150f) -18f else -8f,
                shadows = if (analysis.averageLuminance < 115f) 24f else 12f,
                whites = 8f,
                blacks = if (analysis.dynamicRangeSpread < 130f) -6f else 0f,
                vibrance = vibranceTarget,
                saturation = (vibranceTarget * 0.28f).coerceIn(4f, 10f),
                clarity = 12f,
                sharpness = 10f
            )
            SmartEnhanceMode.PORTRAIT_GLOW -> SmartAdjustmentProfile(
                exposure = (exposureTarget * 0.7f + 4f).coerceIn(-12f, 20f),
                contrast = 8f,
                highlights = -12f,
                shadows = 22f,
                whites = 4f,
                temperature = 6f,
                vibrance = 16f,
                saturation = 4f,
                clarity = -6f,
                softGlow = 14f,
                sharpness = 6f
            )
            SmartEnhanceMode.VIVID_LANDSCAPE -> SmartAdjustmentProfile(
                exposure = (exposureTarget * 0.5f).coerceIn(-16f, 16f),
                contrast = (contrastTarget + 6f).coerceIn(10f, 26f),
                highlights = -24f,
                shadows = 18f,
                whites = 10f,
                blacks = -8f,
                vibrance = (vibranceTarget + 10f).coerceIn(18f, 42f),
                saturation = 10f,
                clarity = 22f,
                sharpness = 16f
            )
            SmartEnhanceMode.LOW_LIGHT_RECOVERY -> SmartAdjustmentProfile(
                exposure = (exposureTarget + 10f).coerceIn(8f, 36f),
                contrast = 10f,
                highlights = -10f,
                shadows = 38f,
                whites = 6f,
                blacks = 10f,
                vibrance = 18f,
                saturation = 5f,
                clarity = 8f,
                sharpness = 12f
            )
            SmartEnhanceMode.GOLDEN_SUNSET -> SmartAdjustmentProfile(
                exposure = (exposureTarget * 0.45f).coerceIn(-14f, 14f),
                contrast = 12f,
                highlights = -22f,
                shadows = 18f,
                whites = 6f,
                blacks = -4f,
                temperature = 16f,
                tint = 5f,
                vibrance = 24f,
                saturation = 8f,
                clarity = 10f,
                sharpness = 8f,
                softGlow = 10f
            )
            SmartEnhanceMode.BACKLIT_HDR -> SmartAdjustmentProfile(
                exposure = (exposureTarget * 0.55f + 6f).coerceIn(-6f, 22f),
                contrast = 14f,
                highlights = -32f,
                shadows = 44f,
                whites = -6f,
                blacks = 8f,
                vibrance = 18f,
                saturation = 6f,
                clarity = 16f,
                sharpness = 12f
            )
            SmartEnhanceMode.FOOD_POP -> SmartAdjustmentProfile(
                exposure = (exposureTarget * 0.55f + 3f).coerceIn(-8f, 16f),
                contrast = 12f,
                highlights = -12f,
                shadows = 14f,
                whites = 8f,
                blacks = -4f,
                temperature = 7f,
                vibrance = 26f,
                saturation = 10f,
                clarity = 22f,
                sharpness = 18f
            )
        }

        // Apply ALL 13 smart-managed fields explicitly so switching scenes never leaks stale values
        return baseAdjustments.copy(
            exposure = profile.exposure * effIntensity,
            contrast = profile.contrast * effIntensity,
            highlights = profile.highlights * effIntensity,
            shadows = profile.shadows * effIntensity,
            whites = profile.whites * effIntensity,
            blacks = profile.blacks * effIntensity,
            temperature = profile.temperature * effIntensity,
            tint = profile.tint * effIntensity,
            vibrance = profile.vibrance * effIntensity,
            saturation = profile.saturation * effIntensity,
            clarity = profile.clarity * effIntensity,
            sharpness = profile.sharpness * effIntensity,
            softGlow = profile.softGlow * effIntensity
        )
    }

    /**
     * Applies non-destructive offline Subject Pop (luminance-safe foreground contrast & highlight guard)
     * and memory-lean half-resolution Skin Polish in-place on [bitmap].
     */
    fun applySubjectEnhancementInPlace(
        bitmap: Bitmap,
        smartEnhance: SmartEnhanceState,
        maskCacheKey: Int = 0
    ) {
        val pop = smartEnhance.subjectPop.coerceIn(0f, 1f)
        val smooth = smartEnhance.subjectSmooth.coerceIn(0f, 1f)
        if (pop <= 0.01f && smooth <= 0.01f) return

        val width = bitmap.width
        val height = bitmap.height
        if (width <= 8 || height <= 8 || bitmap.isRecycled) return

        val masks = getOrBuildMasks(bitmap, width, height, maskCacheKey)
        val smallW = masks.smallW
        val smallH = masks.smallH
        val featheredSubject = masks.featheredSubject
        val featheredSkin = masks.featheredSkin
        val useSkinSmooth = smooth > 0.01f && masks.hasSkin

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Half-resolution blurred base RGB for skin smoothing (reduces heap churn by >85%)
        var halfW = 0
        var halfH = 0
        var halfR: FloatArray? = null
        var halfG: FloatArray? = null
        var halfB: FloatArray? = null
        var halfScaleX = 0f
        var halfScaleY = 0f
        if (useSkinSmooth) {
            halfW = (width / 2).coerceAtLeast(min(width, 16))
            halfH = (height / 2).coerceAtLeast(min(height, 16))
            val (hr, hg, hb) = buildHalfResSmoothedRgb(pixels, width, height, halfW, halfH)
            halfR = hr
            halfG = hg
            halfB = hb
            halfScaleX = (halfW - 1f) / (width - 1).coerceAtLeast(1)
            halfScaleY = (halfH - 1f) / (height - 1).coerceAtLeast(1)
        }

        val scaleX = (smallW - 1f) / (width - 1).coerceAtLeast(1)
        val scaleY = (smallH - 1f) / (height - 1).coerceAtLeast(1)
        val skinBlendBase = (smooth * 0.78f).coerceIn(0f, 0.88f)
        val detailKeep = 0.36f
        val edgeThresholdSq = 2f * 36f * 36f
        val prevRowOrig = if (useSkinSmooth) IntArray(width) else null

        for (y in 0 until height) {
            val sy = y * scaleY
            val sy0 = sy.toInt().coerceIn(0, smallH - 1)
            val sy1 = min(sy0 + 1, smallH - 1)
            val fy = sy - sy0
            val sRow0 = sy0 * smallW
            val sRow1 = sy1 * smallW
            val rowOffset = y * width

            val hy = if (useSkinSmooth) y * halfScaleY else 0f
            val hy0 = hy.toInt().coerceIn(0, max(0, halfH - 1))
            val hy1 = min(hy0 + 1, max(0, halfH - 1))
            val hfy = hy - hy0
            val hRow0 = hy0 * halfW
            val hRow1 = hy1 * halfW
            var leftOrig = pixels[rowOffset]

            for (x in 0 until width) {
                val idx = rowOffset + x
                val c = pixels[idx]
                val a = (c ushr 24) and 0xFF
                val origR = (c shr 16) and 0xFF
                val origG = (c shr 8) and 0xFF
                val origB = c and 0xFF
                var r = origR.toFloat()
                var g = origG.toFloat()
                var b = origB.toFloat()

                val sx = x * scaleX
                val sx0 = sx.toInt().coerceIn(0, smallW - 1)
                val sx1 = min(sx0 + 1, smallW - 1)
                val fx = sx - sx0

                // 1. Memory-lean frequency-separated Subject Skin Polish
                if (useSkinSmooth && halfR != null && halfG != null && halfB != null && prevRowOrig != null) {
                    val skinMaskW = sampleBilinear(featheredSkin, sRow0, sRow1, sx0, sx1, fx, fy)
                    if (skinMaskW > 0.02f) {
                        val hx = x * halfScaleX
                        val hx0 = hx.toInt().coerceIn(0, halfW - 1)
                        val hx1 = min(hx0 + 1, halfW - 1)
                        val hfx = hx - hx0

                        val wideR = sampleBilinear(halfR, hRow0, hRow1, hx0, hx1, hfx, hfy)
                        val wideG = sampleBilinear(halfG, hRow0, hRow1, hx0, hx1, hfx, hfy)
                        val wideB = sampleBilinear(halfB, hRow0, hRow1, hx0, hx1, hfx, hfy)

                        val topC = if (y > 0) prevRowOrig[x] else c
                        val botC = if (y + 1 < height) pixels[idx + width] else c
                        val lC = if (x > 0) leftOrig else c
                        val rC = if (x + 1 < width) pixels[idx + 1] else c

                        val fineAvgR = (origR + ((topC shr 16) and 0xFF) + ((botC shr 16) and 0xFF) +
                            ((lC shr 16) and 0xFF) + ((rC shr 16) and 0xFF)) * 0.2f
                        val fineAvgG = (origG + ((topC shr 8) and 0xFF) + ((botC shr 8) and 0xFF) +
                            ((lC shr 8) and 0xFF) + ((rC shr 8) and 0xFF)) * 0.2f
                        val fineAvgB = (origB + (topC and 0xFF) + (botC and 0xFF) +
                            (lC and 0xFF) + (rC and 0xFF)) * 0.2f

                        val dR = r - wideR
                        val dG = g - wideG
                        val dB = b - wideB
                        val edgePreservation = exp(-(dR * dR + dG * dG + dB * dB) / edgeThresholdSq)
                        val alpha = (skinMaskW * skinBlendBase * edgePreservation).coerceIn(0f, 1f)

                        val targetR = wideR + (r - fineAvgR) * detailKeep
                        val targetG = wideG + (g - fineAvgG) * detailKeep
                        val targetB = wideB + (b - fineAvgB) * detailKeep

                        r += (targetR - r) * alpha
                        g += (targetG - g) * alpha
                        b += (targetB - b) * alpha
                    }
                    prevRowOrig[x] = c
                    leftOrig = c
                }

                // 2. Luminance-preserving Subject Pop with highlight protection
                if (pop > 0.01f) {
                    val subjWeight = sampleBilinear(featheredSubject, sRow0, sRow1, sx0, sx1, fx, fy)
                    val bgWeight = 1f - subjWeight
                    val lum = 0.299f * r + 0.587f * g + 0.114f * b
                    val hlGuard = ((246f - lum) / 96f).coerceIn(0.18f, 1f)
                    val localScale = subjWeight * (1f + pop * 0.14f * hlGuard) +
                        bgWeight * (1f - pop * 0.08f)
                    val lift = subjWeight * pop * 9.5f * hlGuard
                    val bgAttenuate = bgWeight * pop * 4.5f
                    val mid = 124f
                    val targetLum = ((lum - mid) * localScale + mid + lift - bgAttenuate).coerceIn(0f, 255f)
                    val lumDelta = targetLum - lum
                    val chromaBoost = 1f + subjWeight * pop * 0.08f * hlGuard
                    r = lum + (r - lum) * chromaBoost + lumDelta
                    g = lum + (g - lum) * chromaBoost + lumDelta
                    b = lum + (b - lum) * chromaBoost + lumDelta
                }

                val outR = r.roundToInt().coerceIn(0, 255)
                val outG = g.roundToInt().coerceIn(0, 255)
                val outB = b.roundToInt().coerceIn(0, 255)
                pixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun getOrBuildMasks(
        bitmap: Bitmap,
        width: Int,
        height: Int,
        cacheKey: Int
    ): CachedSceneMasks {
        if (cacheKey != 0) {
            synchronized(maskCache) {
                val cached = maskCache.get(cacheKey)
                if (cached != null && cached.width == width && cached.height == height) {
                    return cached
                }
            }
        }

        val maxSide = max(width, height)
        val scale = (220f / maxSide.toFloat()).coerceIn(0.10f, 1f)
        val smallW = (width * scale).roundToInt().coerceAtLeast(16).coerceAtMost(width)
        val smallH = (height * scale).roundToInt().coerceAtLeast(16).coerceAtMost(height)

        val smallBmp = if (smallW == width && smallH == height) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, smallW, smallH, true)
        }

        val smallTotal = smallW * smallH
        val smallPixels = IntArray(smallTotal)
        smallBmp.getPixels(smallPixels, 0, smallW, 0, 0, smallW, smallH)
        if (smallBmp !== bitmap && !smallBmp.isRecycled) smallBmp.recycle()

        val skinMask = FloatArray(smallTotal)
        val subjectMask = FloatArray(smallTotal)
        var hasSkin = false

        for (sy in 0 until smallH) {
            val ny = sy.toFloat() / smallH.toFloat()
            val dy = (ny - 0.45f) / 0.42f
            val rowOffset = sy * smallW
            for (sx in 0 until smallW) {
                val nx = sx.toFloat() / smallW.toFloat()
                val dx = (nx - 0.50f) / 0.38f
                val idx = rowOffset + sx
                val c = smallPixels[idx]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val skin = RetouchProcessor.computeSkinProbability(r, g, b)
                skinMask[idx] = skin
                if (skin > 0.02f) hasSkin = true

                val centerPrior = exp(-0.5f * (dx * dx + dy * dy)).coerceIn(0f, 1f)
                val neighbor = if (sx + 1 < smallW) smallPixels[idx + 1] else c
                val edgeDiff = (abs(r - ((neighbor shr 16) and 0xFF)) +
                    abs(g - ((neighbor shr 8) and 0xFF)) +
                    abs(b - (neighbor and 0xFF))) / (3f * 255f)
                val edgeSalience = (edgeDiff * 3.2f).coerceIn(0f, 1f)

                subjectMask[idx] = (skin * 0.85f + centerPrior * 0.58f + edgeSalience * 0.28f * centerPrior)
                    .coerceIn(0f, 1f)
            }
        }

        val featheredSubject = blurMask(subjectMask, smallW, smallH, radius = 3)
        val featheredSkin = if (hasSkin) blurMask(skinMask, smallW, smallH, radius = 2) else skinMask
        val built = CachedSceneMasks(
            width = width,
            height = height,
            smallW = smallW,
            smallH = smallH,
            featheredSubject = featheredSubject,
            featheredSkin = featheredSkin,
            hasSkin = hasSkin
        )
        if (cacheKey != 0) {
            synchronized(maskCache) {
                maskCache.put(cacheKey, built)
            }
        }
        return built
    }

    private fun buildHalfResSmoothedRgb(
        pixels: IntArray,
        width: Int,
        height: Int,
        halfW: Int,
        halfH: Int
    ): Triple<FloatArray, FloatArray, FloatArray> {
        val total = halfW * halfH
        val rArr = FloatArray(total)
        val gArr = FloatArray(total)
        val bArr = FloatArray(total)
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
                val c00 = pixels[row0 + x0]
                val c10 = pixels[row0 + x1]
                val c01 = pixels[row1 + x0]
                val c11 = pixels[row1 + x1]
                val idx = hRow + hx
                rArr[idx] = (((c00 shr 16) and 0xFF) + ((c10 shr 16) and 0xFF) +
                    ((c01 shr 16) and 0xFF) + ((c11 shr 16) and 0xFF)) * 0.25f
                gArr[idx] = (((c00 shr 8) and 0xFF) + ((c10 shr 8) and 0xFF) +
                    ((c01 shr 8) and 0xFF) + ((c11 shr 8) and 0xFF)) * 0.25f
                bArr[idx] = ((c00 and 0xFF) + (c10 and 0xFF) +
                    (c01 and 0xFF) + (c11 and 0xFF)) * 0.25f
            }
        }

        val radius = (min(halfW, halfH) / 96).coerceIn(2, 4)
        val scratch = FloatArray(total)
        separableBoxBlurChannel(rArr, scratch, halfW, halfH, radius)
        separableBoxBlurChannel(gArr, scratch, halfW, halfH, radius)
        separableBoxBlurChannel(bArr, scratch, halfW, halfH, radius)
        return Triple(rArr, gArr, bArr)
    }

    private fun separableBoxBlurChannel(
        channel: FloatArray,
        scratch: FloatArray,
        width: Int,
        height: Int,
        radius: Int
    ) {
        val invWin = 1f / (radius * 2 + 1).toFloat()
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dx in -radius..radius) {
                    sum += channel[row + (x + dx).coerceIn(0, width - 1)]
                }
                scratch[row + x] = sum * invWin
            }
        }
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dy in -radius..radius) {
                    sum += scratch[(y + dy).coerceIn(0, height - 1) * width + x]
                }
                channel[row + x] = sum * invWin
            }
        }
    }

    private fun blurMask(mask: FloatArray, width: Int, height: Int, radius: Int): FloatArray {
        val temp = FloatArray(mask.size)
        val out = FloatArray(mask.size)
        val win = (radius * 2 + 1).toFloat()
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dx in -radius..radius) {
                    sum += mask[row + (x + dx).coerceIn(0, width - 1)]
                }
                temp[row + x] = sum / win
            }
        }
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var sum = 0f
                for (dy in -radius..radius) {
                    sum += temp[(y + dy).coerceIn(0, height - 1) * width + x]
                }
                out[row + x] = (sum / win).coerceIn(0f, 1f)
            }
        }
        return out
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
}
