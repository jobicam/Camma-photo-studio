package com.example.processing

import android.graphics.Bitmap
import com.example.model.CameraCaptureMode
import com.example.model.CameraEnhanceLevel
import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * High-speed, strip-parallel computational photo-quality engine for Camma Camera Studio.
 * Performs adaptive dynamic-range recovery (highlight compression + shadow lift),
 * low-light shadow denoising, and edge-aware micro-contrast sharpening across CPU cores
 * in bounded horizontal strips to minimize capture latency and peak heap usage.
 */
object CameraPhotoQualityProcessor {

    private const val MEGA_STRIP_HEIGHT = 512
    private const val PARALLEL_MIN_PIXELS = 48_000

    private val workerCount: Int = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
    private val workerPool: ExecutorService by lazy {
        Executors.newFixedThreadPool(workerCount) { runnable ->
            Thread(runnable, "CammaQualityWorker").apply { isDaemon = true }
        }
    }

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
        var sumLuma = 0L
        var shadows = 0
        var highlights = 0
        var samples = 0

        var idx = 0
        while (idx < pixels.size) {
            val c = pixels[idx]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val luma255 = (77 * r + 150 * g + 29 * b) ushr 8
            sumLuma += luma255
            if (luma255 < 56) shadows++
            if (luma255 > 219) highlights++
            samples++
            idx += step
        }

        val count = samples.coerceAtLeast(1)
        return QualityAnalysis(
            meanLuminance = (sumLuma.toFloat() / (count * 255f)),
            shadowFraction = shadows.toFloat() / count,
            highlightFraction = highlights.toFloat() / count
        )
    }

    /**
     * Strided exposure analysis directly over [bitmap] rows so 4K frames never require a
     * full-frame pixel array allocation just for scene metering.
     */
    fun analyzeExposure(bitmap: Bitmap): QualityAnalysis {
        val width = bitmap.width
        val height = bitmap.height
        if (bitmap.isRecycled || width <= 0 || height <= 0) {
            return QualityAnalysis(meanLuminance = 0.5f, shadowFraction = 0f, highlightFraction = 0f)
        }
        val total = width * height
        if (total <= 120_000) {
            val smallPixels = IntArray(total)
            bitmap.getPixels(smallPixels, 0, width, 0, 0, width, height)
            return analyzeExposure(smallPixels)
        }

        val rowStep = max(1, height / 128)
        val colStep = max(1, width / 128)
        val rowPixels = IntArray(width)
        var sumLuma = 0L
        var shadows = 0
        var highlights = 0
        var samples = 0

        var y = 0
        while (y < height) {
            bitmap.getPixels(rowPixels, 0, width, 0, y, width, 1)
            var x = 0
            while (x < width) {
                val c = rowPixels[x]
                val r = (c ushr 16) and 0xFF
                val g = (c ushr 8) and 0xFF
                val b = c and 0xFF
                val luma255 = (77 * r + 150 * g + 29 * b) ushr 8
                sumLuma += luma255
                if (luma255 < 56) shadows++
                if (luma255 > 219) highlights++
                samples++
                x += colStep
            }
            y += rowStep
        }

        val count = samples.coerceAtLeast(1)
        return QualityAnalysis(
            meanLuminance = (sumLuma.toFloat() / (count * 255f)),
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

        val working = try {
            if (source.config == Bitmap.Config.ARGB_8888 && source.isMutable) {
                source
            } else {
                source.copy(Bitmap.Config.ARGB_8888, true) ?: return source
            }
        } catch (_: OutOfMemoryError) {
            return source
        }

        val width = working.width
        val height = working.height
        val analysis = analyzeExposure(working)

        val isHdrStudio = captureMode == CameraCaptureMode.HDR_STUDIO
        val isFastZsl = captureMode == CameraCaptureMode.FAST_ZSL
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
        // In Fast ZSL mode with standard Natural profile, skip expensive 3x3 neighborhood filters
        // so burst shots finish in a single ultra-fast LUT pass while preserving tone & color pop.
        val sharpenStrength = when {
            isFastZsl && effectiveLevel == CameraEnhanceLevel.NATURAL -> 0f
            effectiveLevel == CameraEnhanceLevel.OFF -> 0f
            effectiveLevel == CameraEnhanceLevel.NATURAL -> 0.22f
            effectiveLevel == CameraEnhanceLevel.CRISP_PRO -> 0.38f
            else -> 0.16f
        }
        val denoiseShadows = when {
            isFastZsl && effectiveLevel != CameraEnhanceLevel.NIGHT_CLEAN -> false
            effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN -> true
            else -> analysis.meanLuminance < 0.28f && effectiveLevel != CameraEnhanceLevel.CRISP_PRO
        }
        val doSharpen = sharpenStrength > 0.01f && width >= 4 && height >= 4
        val doDenoise = denoiseShadows && width >= 3 && height >= 3

        // Precompute integer 256-entry tone LUT for O(N) branch-free dynamic range recovery
        val toneLut255 = IntArray(256)
        for (i in 0..255) {
            val x = i / 255f
            var y = x

            if (contrastBoost > 0f) {
                val s = (y - 0.5f)
                y += contrastBoost * s * (1f - 4f * s * s).coerceAtLeast(0f) * 1.15f
            }
            if (shadowLiftStrength > 0f && x < 0.55f) {
                val weight = ((0.55f - x) / 0.55f).pow(1.35f)
                y += shadowLiftStrength * 0.28f * weight * (0.35f + 0.65f * x * 2.0f).coerceAtMost(1f)
            }
            if (highlightRecoveryStrength > 0f && x > 0.62f) {
                val hw = ((x - 0.62f) / 0.38f).pow(1.35f)
                y -= highlightRecoveryStrength * 0.16f * hw
            }
            toneLut255[i] = (y.coerceIn(0f, 1f) * 255f + 0.5f).toInt().coerceIn(0, 255)
        }

        val vibBoostQ8 = (vibranceBoost * 256f).roundToInt().coerceAtLeast(0)
        val denoiseStrengthQ8 = ((if (effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN) 0.65f else 0.35f) * 256f).roundToInt()
        val sharpenStrengthQ8 = (sharpenStrength * 1.45f * 256f).roundToInt()
        val noiseCoringQ4 = ((if (effectiveLevel == CameraEnhanceLevel.NIGHT_CLEAN) 4.5f else 2.2f) * 16f).roundToInt()

        val halo = when {
            doDenoise && doSharpen -> 2
            doDenoise || doSharpen -> 1
            else -> 0
        }

        val maxBandRows = min(height, MEGA_STRIP_HEIGHT + halo * 2)
        val maxBandInts = width * maxBandRows
        val bufA: IntArray
        val bufB: IntArray?
        try {
            bufA = IntArray(maxBandInts)
            bufB = if (doDenoise || doSharpen) IntArray(maxBandInts) else null
        } catch (_: OutOfMemoryError) {
            if (working !== source && !working.isRecycled) {
                working.recycle()
            }
            return source
        }

        // Preserve unmodified border halo rows across mega-strips so 3x3 kernels stay seamless
        var prevHaloRows: IntArray? = if (halo > 0 && height > MEGA_STRIP_HEIGHT) IntArray(halo * width) else null
        var prevHaloCount = 0

        var stripTop = 0
        while (stripTop < height) {
            val stripBottom = min(height, stripTop + MEGA_STRIP_HEIGHT)
            val topHaloAvailable = min(halo, stripTop)
            val readTop = stripTop - topHaloAvailable
            val readBottom = min(height, stripBottom + halo)
            val readHeight = readBottom - readTop
            val bottomHaloAvailable = readBottom - stripBottom

            // Copy preserved unmodified top halo rows if present, then read fresh rows from working
            if (topHaloAvailable > 0 && prevHaloRows != null && prevHaloCount == topHaloAvailable) {
                System.arraycopy(prevHaloRows, 0, bufA, 0, topHaloAvailable * width)
                val freshRows = readHeight - topHaloAvailable
                if (freshRows > 0) {
                    working.getPixels(bufA, topHaloAvailable * width, width, 0, stripTop, width, freshRows)
                }
            } else {
                working.getPixels(bufA, 0, width, 0, readTop, width, readHeight)
            }

            // Cache unmodified bottom halo rows for the next mega-strip before working gets overwritten
            if (stripBottom < height && prevHaloRows != null && halo > 0) {
                val saveRows = min(halo, stripBottom - readTop)
                val saveStartRow = (stripBottom - readTop) - saveRows
                System.arraycopy(bufA, saveStartRow * width, prevHaloRows, 0, saveRows * width)
                prevHaloCount = saveRows
            }

            val writeLocalStart = stripTop - readTop
            val writeLocalEnd = stripBottom - readTop

            var curBuf = bufA
            var altBuf = bufB

            // 1. Optional Shadow-Aware Bilateral-Style Denoise (parallelized by row bands)
            if (doDenoise && altBuf != null) {
                val denoiseSrc = curBuf
                val denoiseDst = altBuf
                val denoiseStart = max(0, writeLocalStart - (if (doSharpen) 1 else 0))
                val denoiseEnd = min(readHeight, writeLocalEnd + (if (doSharpen) 1 else 0))
                runParallelRowBands(
                    startRow = denoiseStart,
                    endRow = denoiseEnd,
                    width = width
                ) { bandStart, bandEnd ->
                    denoiseRowBand(
                        src = denoiseSrc,
                        dst = denoiseDst,
                        width = width,
                        totalStripRows = readHeight,
                        globalReadTop = readTop,
                        globalHeight = height,
                        rowStart = bandStart,
                        rowEnd = bandEnd,
                        strengthQ8 = denoiseStrengthQ8
                    )
                }
                curBuf = denoiseDst
                altBuf = denoiseSrc
            }

            // 2. Integer Fixed-Point Tone LUT + Selective Vibrance (parallelized in-place on curBuf)
            val toneBuf = curBuf
            val toneStart = if (doSharpen) max(0, writeLocalStart - 1) else writeLocalStart
            val toneEnd = if (doSharpen) min(readHeight, writeLocalEnd + 1) else writeLocalEnd
            runParallelRowBands(
                startRow = toneStart,
                endRow = toneEnd,
                width = width
            ) { bandStart, bandEnd ->
                applyToneAndVibranceRowBand(
                    pixels = toneBuf,
                    width = width,
                    rowStart = bandStart,
                    rowEnd = bandEnd,
                    toneLut255 = toneLut255,
                    vibBoostQ8 = vibBoostQ8
                )
            }

            // 3. Optional Edge-Aware Luminance Sharpening (reads curBuf, writes altBuf)
            val sharpenDst = altBuf
            val finalStripBuf: IntArray = if (doSharpen && sharpenDst != null) {
                val sharpenSrc = curBuf
                runParallelRowBands(
                    startRow = writeLocalStart,
                    endRow = writeLocalEnd,
                    width = width
                ) { bandStart, bandEnd ->
                    sharpenRowBand(
                        src = sharpenSrc,
                        dst = sharpenDst,
                        width = width,
                        totalStripRows = readHeight,
                        globalReadTop = readTop,
                        globalHeight = height,
                        rowStart = bandStart,
                        rowEnd = bandEnd,
                        strengthQ8 = sharpenStrengthQ8,
                        noiseCoringQ4 = noiseCoringQ4
                    )
                }
                sharpenDst
            } else {
                curBuf
            }

            // Commit only the target [stripTop .. stripBottom) region back into working bitmap
            working.setPixels(
                finalStripBuf,
                writeLocalStart * width,
                width,
                0,
                stripTop,
                width,
                stripBottom - stripTop
            )

            // Guard unused local variable warning
            if (bottomHaloAvailable < 0) break
            stripTop = stripBottom
        }

        prevHaloRows = null
        return working
    }

    private inline fun runParallelRowBands(
        startRow: Int,
        endRow: Int,
        width: Int,
        crossinline block: (bandStart: Int, bandEnd: Int) -> Unit
    ) {
        val rowCount = endRow - startRow
        if (rowCount <= 0) return
        if (rowCount < workerCount * 16 || rowCount * width < PARALLEL_MIN_PIXELS) {
            block(startRow, endRow)
            return
        }

        val tasks = ArrayList<Callable<Unit>>(workerCount)
        val step = (rowCount + workerCount - 1) / workerCount
        var r = startRow
        while (r < endRow) {
            val bStart = r
            val bEnd = min(endRow, r + step)
            tasks.add(Callable { block(bStart, bEnd) })
            r = bEnd
        }
        try {
            val futures = workerPool.invokeAll(tasks)
            for (f in futures) {
                f.get()
            }
        } catch (_: Throwable) {
            block(startRow, endRow)
        }
    }

    private fun denoiseRowBand(
        src: IntArray,
        dst: IntArray,
        width: Int,
        totalStripRows: Int,
        globalReadTop: Int,
        globalHeight: Int,
        rowStart: Int,
        rowEnd: Int,
        strengthQ8: Int
    ) {
        val edgeThreshold = 26
        for (y in rowStart until rowEnd) {
            val offset = y * width
            val globalY = globalReadTop + y
            if (globalY <= 0 || globalY >= globalHeight - 1 || y <= 0 || y >= totalStripRows - 1) {
                System.arraycopy(src, offset, dst, offset, width)
                continue
            }
            dst[offset] = src[offset]
            dst[offset + width - 1] = src[offset + width - 1]

            val prevOff = offset - width
            val nextOff = offset + width
            for (x in 1 until width - 1) {
                val c = src[offset + x]
                val cr = (c ushr 16) and 0xFF
                val cg = (c ushr 8) and 0xFF
                val cb = c and 0xFF
                val cLuma = (77 * cr + 150 * cg + 29 * cb) ushr 8

                if (cLuma > 105) {
                    dst[offset + x] = c
                    continue
                }

                val shadowWeightQ8 = (((105 - cLuma) * strengthQ8) / 105).coerceIn(0, 256)
                var accR = cr * 26
                var accG = cg * 26
                var accB = cb * 26
                var wSum = 26

                // Unrolled 8-neighbor bilateral accumulation in integer arithmetic
                var rowOff = prevOff
                for (dy in -1..1) {
                    val xLeft = x - 1
                    val xRight = x + 1
                    var nx = xLeft
                    while (nx <= xRight) {
                        if (!(dy == 0 && nx == x)) {
                            val nc = src[rowOff + nx]
                            val nr = (nc ushr 16) and 0xFF
                            val ng = (nc ushr 8) and 0xFF
                            val nb = nc and 0xFF
                            val nLuma = (77 * nr + 150 * ng + 29 * nb) ushr 8
                            val diff = abs(nLuma - cLuma)
                            if (diff < edgeThreshold) {
                                val w = edgeThreshold - diff
                                accR += nr * w
                                accG += ng * w
                                accB += nb * w
                                wSum += w
                            }
                        }
                        nx++
                    }
                    rowOff += width
                }

                val avgR = accR / wSum
                val avgG = accG / wSum
                val avgB = accB / wSum
                val a = (c ushr 24) and 0xFF
                val outR = (cr + (((avgR - cr) * shadowWeightQ8) shr 8)).coerceIn(0, 255)
                val outG = (cg + (((avgG - cg) * shadowWeightQ8) shr 8)).coerceIn(0, 255)
                val outB = (cb + (((avgB - cb) * shadowWeightQ8) shr 8)).coerceIn(0, 255)
                dst[offset + x] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }
    }

    private fun applyToneAndVibranceRowBand(
        pixels: IntArray,
        width: Int,
        rowStart: Int,
        rowEnd: Int,
        toneLut255: IntArray,
        vibBoostQ8: Int
    ) {
        val startIdx = rowStart * width
        val endIdx = rowEnd * width
        for (i in startIdx until endIdx) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF

            val origLuma = (77 * r + 150 * g + 29 * b) ushr 8
            val targetLuma = toneLut255[origLuma]

            var nr: Int
            var ng: Int
            var nb: Int
            if (origLuma > 1) {
                val scaleQ8 = ((targetLuma shl 8) / origLuma).coerceIn(174, 404)
                val rDirect = toneLut255[r]
                val gDirect = toneLut255[g]
                val bDirect = toneLut255[b]
                // 65% ratio scaling (166/256) + 35% direct per-channel curve (90/256)
                nr = ((((r * scaleQ8) shr 8) * 166) + (rDirect * 90)) shr 8
                ng = ((((g * scaleQ8) shr 8) * 166) + (gDirect * 90)) shr 8
                nb = ((((b * scaleQ8) shr 8) * 166) + (bDirect * 90)) shr 8
            } else {
                val lift = targetLuma - origLuma
                nr = r + lift
                ng = g + lift
                nb = b + lift
            }

            if (vibBoostQ8 > 0) {
                val maxC = max(nr, max(ng, nb))
                val minC = min(nr, min(ng, nb))
                if (maxC > 1) {
                    val diffC = maxC - minC
                    // sat > 0.04 -> diffC * 25 > maxC
                    if (diffC * 25 > maxC) {
                        val oneMinusSatQ8 = ((diffC shl 8) / maxC).let { 256 - it }.coerceIn(0, 256)
                        val vibScaleQ8 = 256 + ((vibBoostQ8 * oneMinusSatQ8) shr 8)
                        val midLuma = (77 * nr + 150 * ng + 29 * nb) ushr 8
                        nr = midLuma + (((nr - midLuma) * vibScaleQ8) shr 8)
                        ng = midLuma + (((ng - midLuma) * vibScaleQ8) shr 8)
                        nb = midLuma + (((nb - midLuma) * vibScaleQ8) shr 8)
                    }
                }
            }

            pixels[i] = (a shl 24) or
                (nr.coerceIn(0, 255) shl 16) or
                (ng.coerceIn(0, 255) shl 8) or
                nb.coerceIn(0, 255)
        }
    }

    private fun sharpenRowBand(
        src: IntArray,
        dst: IntArray,
        width: Int,
        totalStripRows: Int,
        globalReadTop: Int,
        globalHeight: Int,
        rowStart: Int,
        rowEnd: Int,
        strengthQ8: Int,
        noiseCoringQ4: Int
    ) {
        if (rowStart >= rowEnd) return
        var prevLuma = IntArray(width)
        var currLuma = IntArray(width)
        var nextLuma = IntArray(width)

        var firstPrepared = false
        for (y in rowStart until rowEnd) {
            val offset = y * width
            val globalY = globalReadTop + y
            if (globalY <= 0 || globalY >= globalHeight - 1 || y <= 0 || y >= totalStripRows - 1) {
                System.arraycopy(src, offset, dst, offset, width)
                firstPrepared = false
                continue
            }

            if (!firstPrepared) {
                fillRowLumaQ4(src, (y - 1) * width, width, prevLuma)
                fillRowLumaQ4(src, offset, width, currLuma)
                firstPrepared = true
            }
            fillRowLumaQ4(src, (y + 1) * width, width, nextLuma)

            dst[offset] = src[offset]
            dst[offset + width - 1] = src[offset + width - 1]

            for (x in 1 until width - 1) {
                val cLuma = currLuma[x]
                val blurLuma = (
                    prevLuma[x - 1] + (prevLuma[x] shl 1) + prevLuma[x + 1] +
                        (currLuma[x - 1] shl 1) + (cLuma shl 2) + (currLuma[x + 1] shl 1) +
                        nextLuma[x - 1] + (nextLuma[x] shl 1) + nextLuma[x + 1]
                    ) shr 4

                val detail = cLuma - blurLuma
                val absDetail = abs(detail)
                val c = src[offset + x]
                if (absDetail <= noiseCoringQ4) {
                    dst[offset + x] = c
                    continue
                }

                val cored = if (detail > 0) detail - noiseCoringQ4 else detail + noiseCoringQ4
                val delta = ((cored * strengthQ8) shr 12).coerceIn(-28, 28)

                val a = (c ushr 24) and 0xFF
                val r = (((c ushr 16) and 0xFF) + delta).coerceIn(0, 255)
                val g = (((c ushr 8) and 0xFF) + delta).coerceIn(0, 255)
                val b = ((c and 0xFF) + delta).coerceIn(0, 255)
                dst[offset + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }

            val recycled = prevLuma
            prevLuma = currLuma
            currLuma = nextLuma
            nextLuma = recycled
        }
    }

    private fun fillRowLumaQ4(pixels: IntArray, rowOffset: Int, width: Int, dest: IntArray) {
        for (x in 0 until width) {
            val c = pixels[rowOffset + x]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            // Fixed-point 0..(255*16) luma: (77*R + 150*G + 29*B) >> 4
            dest[x] = (77 * r + 150 * g + 29 * b) ushr 4
        }
    }
}
