package com.example.model

enum class CropAspectRatio(val label: String, val ratio: Float?) {
    FREE("Free", null),
    ORIGINAL("Original", null),
    SQUARE("1:1", 1.0f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    STORY_9_16("9:16", 9f / 16f),
    LANDSCAPE_16_9("16:9", 16f / 9f),
    STANDARD_3_4("3:4", 3f / 4f),
    CLASSIC_2_3("2:3", 2f / 3f),
    ULTRAWIDE_21_9("21:9", 21f / 9f),
    CINEMA_239_1("2.39:1", 2.39f)
}

data class CustomCropRatio(
    val widthRatio: Float,
    val heightRatio: Float
) {
    val label: String
        get() {
            val w = if (widthRatio % 1f == 0f) widthRatio.toInt().toString() else String.format(java.util.Locale.US, "%.1f", widthRatio)
            val h = if (heightRatio % 1f == 0f) heightRatio.toInt().toString() else String.format(java.util.Locale.US, "%.1f", heightRatio)
            return "$w:$h"
        }

    val numericRatio: Float get() = widthRatio / heightRatio

    val isValid: Boolean
        get() = widthRatio > 0f && heightRatio > 0f && numericRatio in 0.20f..5.0f

    companion object {
        fun serializeList(list: List<CustomCropRatio>): String =
            list.filter { it.isValid }.distinctBy { it.label }.take(6)
                .joinToString(",") { "${it.widthRatio}:${it.heightRatio}" }

        fun parseList(raw: String?): List<CustomCropRatio> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(",").mapNotNull { token ->
                val parts = token.trim().split(":")
                if (parts.size != 2) return@mapNotNull null
                val w = parts[0].toFloatOrNull() ?: return@mapNotNull null
                val h = parts[1].toFloatOrNull() ?: return@mapNotNull null
                CustomCropRatio(w, h).takeIf { it.isValid }
            }.distinctBy { it.label }.take(6)
        }
    }
}

enum class FrameStyle(val label: String, val isLightMatte: Boolean = false) {
    NONE("None", false),
    CLASSIC_WHITE("White", true),
    POLAROID("Instant", true),
    CINEMA("Cinema", false),
    OBSIDIAN("Obsidian", false),
    EDITORIAL_MATTE("Editorial", true),
    FILMSTRIP_35MM("Filmstrip", false),
    WARM_SEPIA("Warm Linen", true),
    MIDNIGHT_BRASS("Midnight Brass", false)
}

enum class CropGridStyle(val label: String) {
    RULE_OF_THIRDS("3×3"),
    GOLDEN_RATIO("Golden"),
    SQUARE_GRID("Grid"),
    SAFE_4_5("4:5 Safe"),
    SAFE_9_16("9:16 Safe"),
    DIAGONAL_CROSS("Cross"),
    NONE("Off")
}

data class CropRect(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f
) {
    val width: Float get() = (right - left).coerceIn(0f, 1f)
    val height: Float get() = (bottom - top).coerceIn(0f, 1f)
    val isFull: Boolean
        get() = left <= 0.002f && top <= 0.002f && right >= 0.998f && bottom >= 0.998f

    fun clamped(minSpan: Float = 0.12f): CropRect {
        val span = minSpan.coerceIn(0.05f, 0.5f)
        val l = left.coerceIn(0f, 1f - span)
        val t = top.coerceIn(0f, 1f - span)
        val r = right.coerceIn(l + span, 1f)
        val b = bottom.coerceIn(t + span, 1f)
        return CropRect(l, t, r, b)
    }

    companion object {
        fun effectiveRatio(
            bitmapWidth: Int,
            bitmapHeight: Int,
            aspectRatio: CropAspectRatio,
            invertOrientation: Boolean = false
        ): Float? {
            val base = when (aspectRatio) {
                CropAspectRatio.FREE -> null
                CropAspectRatio.ORIGINAL -> if (bitmapWidth > 0 && bitmapHeight > 0) {
                    bitmapWidth.toFloat() / bitmapHeight.toFloat()
                } else null
                else -> aspectRatio.ratio
            } ?: return null
            return if (invertOrientation && base > 0f) 1f / base else base
        }

        fun fittedForAspectRatio(
            bitmapWidth: Int,
            bitmapHeight: Int,
            aspectRatio: CropAspectRatio,
            invertOrientation: Boolean = false
        ): CropRect {
            if (bitmapWidth <= 0 || bitmapHeight <= 0) return CropRect()
            val targetRatio = effectiveRatio(
                bitmapWidth = bitmapWidth,
                bitmapHeight = bitmapHeight,
                aspectRatio = aspectRatio,
                invertOrientation = invertOrientation
            ) ?: return CropRect()
            val imgRatio = bitmapWidth.toFloat() / bitmapHeight.toFloat()
            if (kotlin.math.abs(imgRatio - targetRatio) <= 0.005f) return CropRect()

            val normW: Float
            val normH: Float
            if (imgRatio > targetRatio) {
                normH = 1f
                normW = (targetRatio / imgRatio).coerceIn(0.12f, 1f)
            } else {
                normW = 1f
                normH = (imgRatio / targetRatio).coerceIn(0.12f, 1f)
            }
            val left = (1f - normW) / 2f
            val top = (1f - normH) / 2f
            return CropRect(
                left = left,
                top = top,
                right = left + normW,
                bottom = top + normH
            )
        }

        fun fittedForNumericRatio(
            bitmapWidth: Int,
            bitmapHeight: Int,
            targetRatio: Float,
            invertOrientation: Boolean = false
        ): CropRect {
            if (bitmapWidth <= 0 || bitmapHeight <= 0 || targetRatio <= 0f) return CropRect()
            val effective = if (invertOrientation) 1f / targetRatio else targetRatio
            val imgRatio = bitmapWidth.toFloat() / bitmapHeight.toFloat()
            if (kotlin.math.abs(imgRatio - effective) <= 0.005f) return CropRect()
            val normW: Float
            val normH: Float
            if (imgRatio > effective) {
                normH = 1f
                normW = (effective / imgRatio).coerceIn(0.12f, 1f)
            } else {
                normW = 1f
                normH = (imgRatio / effective).coerceIn(0.12f, 1f)
            }
            val left = (1f - normW) / 2f
            val top = (1f - normH) / 2f
            return CropRect(left, top, left + normW, top + normH)
        }

        /**
         * Minimum uniform scale required so an axis-aligned rectangle of size [width] x [height]
         * rotated around its center by [angleDegrees] remains filled without empty corner gaps.
         */
        fun straightenAutoScale(angleDegrees: Float, width: Int, height: Int): Float {
            if (kotlin.math.abs(angleDegrees) < 0.01f || width <= 0 || height <= 0) return 1f
            val rad = Math.toRadians(kotlin.math.abs(angleDegrees).toDouble())
            val cosA = kotlin.math.cos(rad)
            val sinA = kotlin.math.sin(rad)
            val w = width.toDouble()
            val h = height.toDouble()
            val aspectMax = maxOf(w / h, h / w)
            return (cosA + sinA * aspectMax).toFloat().coerceAtLeast(1f)
        }
    }
}

data class TransformState(
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val cropRatio: CropAspectRatio = CropAspectRatio.ORIGINAL
) {
    val isDefault: Boolean
        get() = rotationDegrees == 0 && !flipHorizontal && !flipVertical && cropRatio == CropAspectRatio.ORIGINAL
}
