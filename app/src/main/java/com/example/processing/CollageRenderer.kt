package com.example.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.model.AdjustmentState
import com.example.model.CollageAspectRatio
import com.example.model.CollageBackground
import com.example.model.CollageSlot
import com.example.model.CollageState
import com.example.model.CollageTemplate
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin geometry and rendering engine for Camma Collage & Grid Studio.
 */
object CollageRenderer {

    /**
     * Resolves integer canvas pixel dimensions respecting [aspectRatio] and keeping the long edge
     * bounded by [maxLongEdgePx].
     */
    fun resolveOutputDimensions(aspectRatio: CollageAspectRatio, maxLongEdgePx: Int): Pair<Int, Int> {
        val safeMax = maxLongEdgePx.coerceAtLeast(120)
        val r = aspectRatio.ratio.coerceAtLeast(0.1f)
        return if (r >= 1f) {
            val w = safeMax
            val h = (safeMax / r).roundToInt().coerceAtLeast(1)
            w to h
        } else {
            val h = safeMax
            val w = (safeMax * r).roundToInt().coerceAtLeast(1)
            w to h
        }
    }

    /**
     * Computes exact non-overlapping pixel [RectF] bounds for every [CollageSlot] in [template],
     * accounting for outer margin and interior gutter spacing.
     */
    fun computeCellRects(
        canvasWidth: Int,
        canvasHeight: Int,
        template: CollageTemplate,
        spacingPx: Float,
        outerMarginPx: Float
    ): List<RectF> {
        val w = canvasWidth.toFloat().coerceAtLeast(1f)
        val h = canvasHeight.toFloat().coerceAtLeast(1f)
        val maxMargin = min(w, h) * 0.16f
        val margin = outerMarginPx.coerceIn(0f, maxMargin)
        val innerW = (w - margin * 2f).coerceAtLeast(1f)
        val innerH = (h - margin * 2f).coerceAtLeast(1f)
        val halfGap = (spacingPx.coerceIn(0f, min(innerW, innerH) * 0.12f)) * 0.5f

        val eps = 0.002f
        return template.slots.map { slot: CollageSlot ->
            val baseL = margin + slot.left * innerW
            val baseT = margin + slot.top * innerH
            val baseR = margin + slot.right * innerW
            val baseB = margin + slot.bottom * innerH

            val insetL = if (slot.left > eps) halfGap else 0f
            val insetT = if (slot.top > eps) halfGap else 0f
            val insetR = if (slot.right < 1f - eps) halfGap else 0f
            val insetB = if (slot.bottom < 1f - eps) halfGap else 0f

            val l = (baseL + insetL).coerceIn(0f, w - 1f)
            val t = (baseT + insetT).coerceIn(0f, h - 1f)
            val r = (baseR - insetR).coerceIn(l + 1f, w)
            val b = (baseB - insetB).coerceIn(t + 1f, h)
            RectF(l, t, r, b)
        }
    }

    /**
     * Computes source-to-destination rectangle mapping inside [dst] using either center-crop fill
     * (`fitInside == false`) or letterboxed aspect fit (`fitInside == true`).
     */
    fun computeImageDrawRect(
        srcWidth: Int,
        srcHeight: Int,
        dst: RectF,
        fitInside: Boolean
    ): RectF {
        if (srcWidth <= 0 || srcHeight <= 0 || dst.width() <= 0f || dst.height() <= 0f) {
            return RectF(dst)
        }
        val srcRatio = srcWidth.toFloat() / srcHeight.toFloat()
        val dstRatio = dst.width() / dst.height()
        if (abs(srcRatio - dstRatio) <= 0.001f) {
            return RectF(dst)
        }
        val drawW: Float
        val drawH: Float
        if (fitInside) {
            if (srcRatio > dstRatio) {
                drawW = dst.width()
                drawH = drawW / srcRatio
            } else {
                drawH = dst.height()
                drawW = drawH * srcRatio
            }
        } else {
            if (srcRatio > dstRatio) {
                drawH = dst.height()
                drawW = drawH * srcRatio
            } else {
                drawW = dst.width()
                drawH = drawW / srcRatio
            }
        }
        val left = dst.centerX() - drawW * 0.5f
        val top = dst.centerY() - drawH * 0.5f
        return RectF(left, top, left + drawW, top + drawH)
    }

    /**
     * Renders a collage composition into a fresh ARGB_8888 [Bitmap] bounded by [maxLongEdgePx].
     * Scales spacing, outer margin, and corner radius proportionally from a 1080px reference edge
     * so previews and full-resolution exports match visually.
     */
    fun renderCollage(
        cellBitmaps: List<Bitmap?>,
        state: CollageState,
        maxLongEdgePx: Int = 1800,
        highlightCellIndex: Int? = null
    ): Bitmap {
        val (outW, outH) = resolveOutputDimensions(state.aspectRatio, maxLongEdgePx)
        val scale = max(outW, outH).toFloat() / 1080f
        val scaledSpacing = state.spacingPx * scale
        val scaledMargin = state.outerMarginPx * scale
        val scaledRadius = (state.cornerRadiusPx * scale).coerceAtLeast(0f)

        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(state.background.colorArgb)

        val cellRects = computeCellRects(
            canvasWidth = outW,
            canvasHeight = outH,
            template = state.template,
            spacingPx = scaledSpacing,
            outerMarginPx = scaledMargin
        )

        val placeholderColor = if (state.background.isLight) {
            android.graphics.Color.rgb(224, 220, 212)
        } else {
            android.graphics.Color.rgb(30, 34, 48)
        }
        val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = placeholderColor
            style = Paint.Style.FILL
        }
        val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (state.background.isLight) {
                android.graphics.Color.argb(120, 50, 55, 68)
            } else {
                android.graphics.Color.argb(150, 154, 163, 184)
            }
            strokeWidth = (3f * scale).coerceAtLeast(1.5f)
            strokeCap = Paint.Cap.ROUND
        }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val clipPath = Path()
        val preset: FilterPreset = state.activePreset
        val applyPreset = preset != FilterPresets.NONE

        val slotBgPaint = if (state.fitInside) {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (state.background.isLight) {
                    android.graphics.Color.rgb(236, 233, 228)
                } else {
                    android.graphics.Color.rgb(22, 26, 36)
                }
                style = Paint.Style.FILL
            }
        } else null

        cellRects.forEachIndexed { index, rect ->
            val maxR = min(rect.width(), rect.height()) * 0.45f
            val r = scaledRadius.coerceAtMost(maxR)
            val rawBmp = cellBitmaps.getOrNull(index)?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }

            canvas.save()
            clipPath.reset()
            if (r > 0.5f) {
                clipPath.addRoundRect(rect, r, r, Path.Direction.CW)
                canvas.clipPath(clipPath)
            } else {
                canvas.clipRect(rect)
            }

            if (rawBmp != null) {
                if (slotBgPaint != null) {
                    canvas.drawRect(rect, slotBgPaint)
                }
                val drawBmp = if (applyPreset) {
                    BitmapProcessor.renderAdjustments(
                        source = rawBmp,
                        adjustments = AdjustmentState(),
                        preset = preset,
                        filterIntensity = 1.0f
                    )
                } else {
                    rawBmp
                }
                val drawRect = computeImageDrawRect(
                    srcWidth = drawBmp.width,
                    srcHeight = drawBmp.height,
                    dst = rect,
                    fitInside = state.fitInside
                )
                canvas.drawBitmap(drawBmp, null, drawRect, bitmapPaint)
                if (drawBmp !== rawBmp && !drawBmp.isRecycled) {
                    drawBmp.recycle()
                }
            } else {
                canvas.drawRect(rect, placeholderPaint)
                val arm = (min(rect.width(), rect.height()) * 0.09f).coerceIn(8f, 36f * scale)
                canvas.drawLine(rect.centerX() - arm, rect.centerY(), rect.centerX() + arm, rect.centerY(), plusPaint)
                canvas.drawLine(rect.centerX(), rect.centerY() - arm, rect.centerX(), rect.centerY() + arm, plusPaint)
            }
            canvas.restore()

            if (highlightCellIndex == index) {
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = android.graphics.Color.rgb(0, 229, 255) // AccentCyan
                    strokeWidth = (4.5f * scale).coerceAtLeast(2.5f)
                }
                val inset = borderPaint.strokeWidth * 0.5f
                val hiRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
                if (r > 0.5f) {
                    canvas.drawRoundRect(hiRect, (r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f), borderPaint)
                } else {
                    canvas.drawRect(hiRect, borderPaint)
                }
            }
        }
        return out
    }
}
