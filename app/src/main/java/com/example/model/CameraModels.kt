package com.example.model

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.hardware.camera2.CaptureRequest
import android.view.Surface
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class CameraAspectRatio(val label: String, val portraitRatio: Float?) {
    FULL("Full", null),
    RATIO_4_3("4:3", 3f / 4f),
    RATIO_16_9("16:9", 9f / 16f),
    RATIO_1_1("1:1", 1f);

    /**
     * Returns the target width/height ratio matching the source orientation so
     * portrait frames stay vertical (e.g. 3:4) and landscape frames stay horizontal (e.g. 4:3).
     */
    fun targetWidthToHeight(width: Int, height: Int): Float? {
        val base = portraitRatio ?: return null
        if (base == 1f) return 1f
        return if (width > height) 1f / base else base
    }
}

enum class CameraTimerMode(val seconds: Int, val shortLabel: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_10(10, "10s")
}

enum class CameraGridMode {
    OFF,
    RULE_OF_THIRDS,
    GOLDEN_RATIO,
    CROSSHAIR
}

enum class CameraFlashMode {
    OFF,
    AUTO,
    ON,
    TORCH
}

/**
 * Hardware + computational capture priority profile.
 */
enum class CameraCaptureMode(val shortBadge: String) {
    MAX_QUALITY("HQ"),
    HDR_STUDIO("HDR+"),
    NIGHT("NIGHT"),
    FAST_ZSL("ZSL")
}

/**
 * On-device Camera Studio portrait Beauty intensity profile.
 */
enum class CameraBeautyMode(val defaultIntensity: Float, val shortBadge: String) {
    OFF(0f, "OFF"),
    SUBTLE(0.45f, "SOFT"),
    PRO(0.85f, "PRO");

    companion object {
        fun fromIntensity(intensity: Float): CameraBeautyMode {
            val clamped = intensity.coerceIn(0f, 1f)
            return when {
                clamped <= 0.02f -> OFF
                clamped <= 0.60f -> SUBTLE
                else -> PRO
            }
        }
    }
}

enum class CameraLightCondition {
    NORMAL,
    LOW_LIGHT
}

/**
 * On-device post-capture computational clarity & denoising profile.
 */
enum class CameraEnhanceLevel {
    OFF,
    NATURAL,
    CRISP_PRO,
    NIGHT_CLEAN
}

/**
 * Hardware Camera2 Auto-White-Balance preset mapping.
 */
enum class CameraWhiteBalance(val awbMetadataMode: Int, val shortBadge: String) {
    AUTO(CaptureRequest.CONTROL_AWB_MODE_AUTO, "AWB"),
    DAYLIGHT(CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT, "DAY"),
    CLOUDY(CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT, "CLD"),
    TUNGSTEN(CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT, "TNG"),
    SHADE(CaptureRequest.CONTROL_AWB_MODE_SHADE, "SHD")
}

/**
 * Maximum capture dimension preserved from Camera Studio into Quick Review / Editor.
 */
enum class CameraResolutionTier(val maxDimension: Int, val badge: String) {
    STUDIO_2K(2048, "2K"),
    ULTRA_4K(3840, "4K")
}

enum class CameraFocusMode(val shortBadge: String) {
    CONTINUOUS_AF("AF-C"),
    SINGLE_TAP_AF("AF-S")
}

enum class CameraFocusStatus {
    HUNTING,
    LOCKED,
    FAILED_LOW_CONTRAST,
    AE_METERING_ONLY,
    AE_AF_LOCKED
}

data class CameraFocusPoint(
    val x: Float,
    val y: Float,
    val locked: Boolean = false,
    val isAeAfLocked: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
    val status: CameraFocusStatus = when {
        isAeAfLocked -> CameraFocusStatus.AE_AF_LOCKED
        locked -> CameraFocusStatus.LOCKED
        else -> CameraFocusStatus.HUNTING
    },
    val isAfSupported: Boolean = true
)

object CameraStudioUtils {

    const val AF_POINT_SIZE = 0.12f
    const val AE_AWB_POINT_SIZE = 0.22f

    fun autoFocusControlMode(
        focusMode: CameraFocusMode,
        isAfSupported: Boolean
    ): Int = when {
        !isAfSupported -> CaptureRequest.CONTROL_AF_MODE_OFF
        focusMode == CameraFocusMode.CONTINUOUS_AF -> CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
        else -> CaptureRequest.CONTROL_AF_MODE_AUTO
    }

    fun resolveFocusStatusAfterMetering(
        isAfSupported: Boolean,
        isFocusSuccessful: Boolean,
        isAeAfLocked: Boolean
    ): CameraFocusStatus = when {
        isAeAfLocked -> CameraFocusStatus.AE_AF_LOCKED
        !isAfSupported -> CameraFocusStatus.AE_METERING_ONLY
        isFocusSuccessful -> CameraFocusStatus.LOCKED
        else -> CameraFocusStatus.FAILED_LOW_CONTRAST
    }

    fun focusClearDelayMs(status: CameraFocusStatus): Long? = when (status) {
        CameraFocusStatus.AE_AF_LOCKED -> null
        CameraFocusStatus.FAILED_LOW_CONTRAST -> 2200L
        CameraFocusStatus.HUNTING -> 4500L
        CameraFocusStatus.LOCKED, CameraFocusStatus.AE_METERING_ONLY -> 2800L
    }

    fun cropBitmapToAspectRatio(
        source: Bitmap,
        aspectRatio: CameraAspectRatio
    ): Bitmap {
        val targetRatio = aspectRatio.targetWidthToHeight(source.width, source.height) ?: return source
        val srcW = source.width
        val srcH = source.height
        if (srcW <= 1 || srcH <= 1) return source

        val srcRatio = srcW.toFloat() / srcH.toFloat()
        if (abs(srcRatio - targetRatio) < 0.01f) return source

        val cropW: Int
        val cropH: Int
        if (srcRatio > targetRatio) {
            cropH = srcH
            cropW = (srcH * targetRatio).roundToInt().coerceIn(1, srcW)
        } else {
            cropW = srcW
            cropH = (srcW / targetRatio).roundToInt().coerceIn(1, srcH)
        }

        val left = ((srcW - cropW) / 2).coerceAtLeast(0)
        val top = ((srcH - cropH) / 2).coerceAtLeast(0)
        return Bitmap.createBitmap(source, left, top, cropW, cropH)
    }

    /**
     * Maps raw sensor orientation degrees (0..359) to Android Surface rotation constants,
     * returning null when the device orientation is unknown (e.g. lying flat).
     */
    fun surfaceRotationForOrientationDegrees(orientationDegrees: Int): Int? {
        if (orientationDegrees < 0) return null
        val normalized = orientationDegrees % 360
        return when (normalized) {
            in 45 until 135 -> Surface.ROTATION_270
            in 135 until 225 -> Surface.ROTATION_180
            in 225 until 315 -> Surface.ROTATION_90
            else -> Surface.ROTATION_0
        }
    }

    /**
     * Resolves the hardware CameraX stream aspect ratio aligned to [aspectRatio].
     */
    fun effectiveSensorAspectRatio(aspectRatio: CameraAspectRatio): CameraAspectRatio =
        if (aspectRatio == CameraAspectRatio.RATIO_16_9) {
            CameraAspectRatio.RATIO_16_9
        } else {
            CameraAspectRatio.RATIO_4_3
        }

    /**
     * Decodes captured JPEG bytes with power-of-2 [BitmapFactory.Options.inSampleSize] and native
     * [BitmapFactory.Options.inDensity]/[BitmapFactory.Options.inTargetDensity] scaling into a
     * mutable ARGB_8888 bitmap, avoiding full-sensor 48MP+ heap spikes and extra copies.
     */
    fun decodeJpegBytesBounded(
        jpegBytes: ByteArray,
        maxDimension: Int
    ): Bitmap? {
        if (jpegBytes.isEmpty()) return null
        val boundsOpts = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        val rawLongest = max(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        if (maxDimension > 0 && rawLongest > maxDimension * 2) {
            while ((rawLongest / (sampleSize * 2)) >= maxDimension) {
                sampleSize *= 2
            }
        }
        val sampledLongest = (rawLongest / sampleSize).coerceAtLeast(1)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inMutable = true
            if (maxDimension > 0 && sampledLongest > (maxDimension * 1.25f).roundToInt()) {
                inScaled = true
                inDensity = sampledLongest
                inTargetDensity = maxDimension
            }
        }
        return BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size, decodeOpts)
    }

    /**
     * Decodes JPEG bytes bounded to [maxDimension], stepping down automatically if native heap
     * allocation raises [OutOfMemoryError] on memory-constrained devices.
     */
    fun decodeJpegBytesWithOomFallback(
        jpegBytes: ByteArray,
        maxDimension: Int
    ): Bitmap? {
        if (jpegBytes.isEmpty()) return null
        val fallbackDims = buildList {
            add(maxDimension)
            if (maxDimension > 2048) add(2048)
            if (maxDimension > 1440) add(1440)
        }
        for (idx in fallbackDims.indices) {
            try {
                return decodeJpegBytesBounded(jpegBytes, fallbackDims[idx])
            } catch (_: OutOfMemoryError) {
                if (idx == fallbackDims.lastIndex) return null
                System.gc()
            }
        }
        return null
    }

    /**
     * Resolves the crop width-to-height ratio for [aspectRatio]. For [CameraAspectRatio.FULL],
     * aligns to the visible edge-to-edge [viewfinderWidth] x [viewfinderHeight] orientation
     * whenever known so what fills the viewfinder matches the captured frame.
     */
    fun resolveCaptureAspectRatio(
        aspectRatio: CameraAspectRatio,
        orientedWidth: Int,
        orientedHeight: Int,
        viewfinderWidth: Int = 0,
        viewfinderHeight: Int = 0
    ): Float? {
        if (aspectRatio != CameraAspectRatio.FULL) {
            return aspectRatio.targetWidthToHeight(orientedWidth, orientedHeight)
        }
        if (viewfinderWidth <= 1 || viewfinderHeight <= 1) return null
        val shortSide = minOf(viewfinderWidth, viewfinderHeight).toFloat()
        val longSide = maxOf(viewfinderWidth, viewfinderHeight).toFloat()
        val isLandscapeCapture = orientedWidth > orientedHeight
        val rawRatio = if (isLandscapeCapture) longSide / shortSide else shortSide / longSide
        return rawRatio.coerceIn(0.35f, 2.85f)
    }

    /**
     * Combines orientation rotation, horizontal selfie mirroring, centered aspect-ratio cropping,
     * and bounded resolution downscaling into a single output bitmap allocation to minimize
     * capture latency and peak memory pressure on high-megapixel sensors.
     */
    fun transformCapturedBitmap(
        source: Bitmap,
        rotationDegrees: Int,
        mirrorHorizontal: Boolean,
        aspectRatio: CameraAspectRatio,
        maxDimension: Int,
        viewfinderWidth: Int = 0,
        viewfinderHeight: Int = 0
    ): Bitmap {
        if (source.isRecycled || source.width <= 1 || source.height <= 1) return source

        val normalizedRot = ((rotationDegrees % 360) + 360) % 360
        val swapAxes = normalizedRot == 90 || normalizedRot == 270
        val orientedW = if (swapAxes) source.height else source.width
        val orientedH = if (swapAxes) source.width else source.height

        val targetRatio = resolveCaptureAspectRatio(
            aspectRatio = aspectRatio,
            orientedWidth = orientedW,
            orientedHeight = orientedH,
            viewfinderWidth = viewfinderWidth,
            viewfinderHeight = viewfinderHeight
        )
        val cropW: Int
        val cropH: Int
        if (targetRatio == null) {
            cropW = orientedW
            cropH = orientedH
        } else {
            val srcRatio = orientedW.toFloat() / orientedH.toFloat()
            if (abs(srcRatio - targetRatio) < 0.01f) {
                cropW = orientedW
                cropH = orientedH
            } else if (srcRatio > targetRatio) {
                cropH = orientedH
                cropW = (orientedH * targetRatio).roundToInt().coerceIn(1, orientedW)
            } else {
                cropW = orientedW
                cropH = (orientedW / targetRatio).roundToInt().coerceIn(1, orientedH)
            }
        }

        val longest = maxOf(cropW, cropH)
        val initialCap = if (maxDimension > 0) minOf(longest, maxDimension) else longest
        val candidateCaps = if (initialCap > 1600) listOf(initialCap, 1600) else listOf(initialCap)

        for (idx in candidateCaps.indices) {
            val cap = candidateCaps[idx]
            val scale = if (longest > cap) cap.toFloat() / longest.toFloat() else 1f
            val targetW = (cropW * scale).roundToInt().coerceAtLeast(1)
            val targetH = (cropH * scale).roundToInt().coerceAtLeast(1)

            if (normalizedRot == 0 && !mirrorHorizontal && targetW == source.width && targetH == source.height) {
                return source
            }

            try {
                val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(output)
                val matrix = Matrix().apply {
                    postTranslate(-source.width / 2f, -source.height / 2f)
                    if (normalizedRot != 0) {
                        postRotate(normalizedRot.toFloat())
                    }
                    val sx = if (mirrorHorizontal) -scale else scale
                    postScale(sx, scale)
                    postTranslate(targetW / 2f, targetH / 2f)
                }
                val needsBilinear = scale < 0.999f || (normalizedRot % 90 != 0)
                val paint = Paint(if (needsBilinear) Paint.FILTER_BITMAP_FLAG else 0)
                canvas.drawBitmap(source, matrix, paint)
                return output
            } catch (_: OutOfMemoryError) {
                if (idx == candidateCaps.lastIndex) return source
                System.gc()
            }
        }
        return source
    }

    fun buildZoomPresets(minZoom: Float, maxZoom: Float): List<Float> {
        val safeMin = minZoom.coerceAtLeast(0.4f)
        val safeMax = maxZoom.coerceAtLeast(safeMin)
        val candidates = mutableListOf<Float>()
        if (safeMin < 0.92f) {
            candidates.add((safeMin * 10f).roundToInt() / 10f)
        }
        listOf(1.0f, 2.0f, 3.0f, 5.0f).forEach { target ->
            if (target >= safeMin - 0.05f && target <= safeMax + 0.05f) {
                candidates.add(target.coerceIn(safeMin, safeMax))
            }
        }
        if (candidates.isEmpty()) {
            candidates.add(1.0f.coerceIn(safeMin, safeMax))
        }
        return candidates.distinctBy { (it * 10f).roundToInt() }
    }

    fun formatZoomLabel(zoom: Float): String {
        val rounded = (zoom * 10f).roundToInt() / 10f
        return if (abs(rounded - rounded.roundToInt()) < 0.05f && rounded >= 1f) {
            "${rounded.roundToInt()}x"
        } else {
            String.format(Locale.US, "%.1fx", rounded)
        }
    }

    fun formatExposureEv(index: Int, stepEv: Float): String {
        val ev = index * stepEv
        return if (abs(ev) < 0.05f) {
            "0.0 EV"
        } else {
            String.format(Locale.US, "%+.1f EV", ev)
        }
    }

    /**
     * Computes live horizon roll tilt in degrees within [-90, 90] normalized for the current
     * display rotation. Returns null when the phone is held nearly flat face-up/face-down.
     */
    fun computeHorizonRollDegrees(
        ax: Float,
        ay: Float,
        az: Float,
        displayRotation: Int
    ): Float? {
        val planarMag = sqrt((ax * ax + ay * ay).toDouble()).toFloat()
        if (planarMag < 2.2f || abs(az) > 9.35f) return null

        // Rotate gravity vector into display coordinates (upright portrait -> down = (0, +g))
        val (gx, gy) = when (displayRotation) {
            Surface.ROTATION_90 -> -ay to ax
            Surface.ROTATION_180 -> -ax to -ay
            Surface.ROTATION_270 -> ay to -ax
            else -> ax to ay
        }

        val angleRad = atan2(gx.toDouble(), gy.toDouble())
        var deg = Math.toDegrees(angleRad).toFloat()
        if (deg > 90f) deg -= 180f
        if (deg < -90f) deg += 180f
        return deg.coerceIn(-45f, 45f)
    }

    fun isHorizonLevel(rollDegrees: Float?): Boolean =
        rollDegrees != null && abs(rollDegrees) <= 1.5f

    fun formatHorizonTilt(rollDegrees: Float): String {
        val rounded = (rollDegrees * 10f).roundToInt() / 10f
        return if (abs(rounded) < 0.2f) "0.0°" else String.format(Locale.US, "%+.1f°", rounded)
    }

    const val LOW_LIGHT_LUMA_THRESHOLD = 0.23f
    const val STEADY_ACCEL_DELTA_THRESHOLD = 0.48f

    fun isLowLightLuma(normalizedLuma: Float): Boolean =
        normalizedLuma.coerceIn(0f, 1f) < LOW_LIGHT_LUMA_THRESHOLD

    /**
     * Fast strided average luminance estimation (0f..1f) from CameraX YUV_420_888 plane-0 bytes.
     */
    fun computeLowLightSceneLuma(
        yBytes: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int
    ): Float {
        if (yBytes.isEmpty() || width <= 0 || height <= 0 || rowStride <= 0) return 0.5f
        val rowStep = (height / 24).coerceAtLeast(1)
        val colStep = (width / 24).coerceAtLeast(1)
        var sum = 0L
        var count = 0
        var y = 0
        while (y < height) {
            val rowOffset = y * rowStride
            if (rowOffset >= yBytes.size) break
            var x = 0
            while (x < width && rowOffset + x < yBytes.size) {
                sum += (yBytes[rowOffset + x].toInt() and 0xFF)
                count++
                x += colStep
            }
            y += rowStep
        }
        return if (count == 0) 0.5f else (sum.toFloat() / (count * 255f)).coerceIn(0f, 1f)
    }

    /**
     * Computes a safe low-light viewfinder AE compensation index so dark previews brighten
     * without blowing out streetlamps/highlights, while strictly deferring to manual EV edits.
     */
    fun resolveNightPreviewExposureBias(
        userExposureIndex: Int,
        exposureMin: Int,
        exposureMax: Int,
        exposureStep: Float,
        isNightMode: Boolean,
        isLowLight: Boolean
    ): Int {
        if (userExposureIndex != 0) return userExposureIndex.coerceIn(exposureMin, exposureMax)
        if (!isNightMode || exposureMax <= 0) return 0
        val step = exposureStep.coerceIn(0.10f, 1.0f)
        val targetEv = if (isLowLight) 0.72f else 0.35f
        val maxSafeSteps = max(1, (1.0f / step).roundToInt()).coerceAtMost(exposureMax)
        return (targetEv / step).roundToInt().coerceIn(1, maxSafeSteps)
    }

    /**
     * Tracks frame-to-frame accelerometer magnitude delta (m/s^2) for Night Mode steady-hold detection.
     */
    fun computeAccelerationDelta(
        ax: Float,
        ay: Float,
        az: Float,
        previousMagnitude: Float?
    ): Pair<Float, Float> {
        val mag = sqrt((ax * ax + ay * ay + az * az).toDouble()).toFloat()
        val delta = if (previousMagnitude == null) 0f else abs(mag - previousMagnitude)
        return mag to delta
    }

    fun isCameraSteady(accelDelta: Float?): Boolean =
        accelDelta == null || accelDelta <= STEADY_ACCEL_DELTA_THRESHOLD
}
