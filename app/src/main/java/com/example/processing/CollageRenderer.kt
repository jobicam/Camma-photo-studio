package com.example.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.model.AdjustmentState
import com.example.model.CollageAspectRatio
import com.example.model.CollageBackground
import com.example.model.CollageBorderStyle
import com.example.model.CollageSlot
import com.example.model.CollageState
import com.example.model.CollageTemplate
import com.example.model.CollageTileTransform
import com.example.model.FilterPreset
import com.example.model.FilterPresets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
     * Applies per-tile zoom and normalized pan transform to [baseRect], clamped cleanly so zoomed
     * fill-mode images never expose blank interior gaps inside [cellBounds].
     */
    fun applyTileTransform(
        baseRect: RectF,
        cellBounds: RectF,
        transform: CollageTileTransform,
        fitInside: Boolean
    ): RectF {
        val safe = transform.clamped()
        if (safe.isDefault) return RectF(baseRect)
        val scaledW = baseRect.width() * safe.scale
        val scaledH = baseRect.height() * safe.scale
        val maxShiftX = if (fitInside) {
            max(scaledW, cellBounds.width()) * 0.35f
        } else {
            ((scaledW - cellBounds.width()) * 0.5f).coerceAtLeast(0f)
        }
        val maxShiftY = if (fitInside) {
            max(scaledH, cellBounds.height()) * 0.35f
        } else {
            ((scaledH - cellBounds.height()) * 0.5f).coerceAtLeast(0f)
        }
        val cx = baseRect.centerX() + safe.offsetX * maxShiftX
        val cy = baseRect.centerY() + safe.offsetY * maxShiftY
        return RectF(
            cx - scaledW * 0.5f,
            cy - scaledH * 0.5f,
            cx + scaledW * 0.5f,
            cy + scaledH * 0.5f
        )
    }

    /**
     * Computes reserved footer height in pixels when date stamp or caption text is enabled.
     */
    fun resolveFooterHeightPx(outH: Int, state: CollageState): Float {
        val hasFooter = state.showDateStamp || state.captionText.isNotBlank()
        if (!hasFooter) return 0f
        return (outH * 0.085f).coerceIn(34f, 118f)
    }

    /**
     * Renders a collage composition into a fresh ARGB_8888 [Bitmap] bounded by [maxLongEdgePx].
     * When [areBitmapsPreFiltered] is true, skips redundant ColorMatrix passes for responsive
     * live pan/zoom/border redraws.
     */
    fun renderCollage(
        cellBitmaps: List<Bitmap?>,
        state: CollageState,
        maxLongEdgePx: Int = 1800,
        highlightCellIndex: Int? = null,
        areBitmapsPreFiltered: Boolean = false,
        dateOverride: String? = null
    ): Bitmap {
        val (outW, outH) = resolveOutputDimensions(state.aspectRatio, maxLongEdgePx)
        val scale = max(outW, outH).toFloat() / 1080f
        val scaledSpacing = state.spacingPx * scale
        val scaledMargin = state.outerMarginPx * scale
        val scaledRadius = (state.cornerRadiusPx * scale).coerceAtLeast(0f)
        val footerHeight = resolveFooterHeightPx(outH, state)

        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val gradEnd = state.background.gradientEndArgb
        if (gradEnd != null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, outW.toFloat(), outH.toFloat(),
                    state.background.colorArgb, gradEnd, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, outW.toFloat(), outH.toFloat(), bgPaint)
        } else {
            canvas.drawColor(state.background.colorArgb)
        }

        // Compute layout bounds leaving clean breathing room for optional footer stamp
        val gridHeight = (outH - footerHeight).roundToInt().coerceAtLeast(40)
        val cellRects = computeCellRects(
            canvasWidth = outW,
            canvasHeight = gridHeight,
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
        val applyPreset = !areBitmapsPreFiltered && preset != FilterPresets.NONE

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

            if (rawBmp != null && !rawBmp.isRecycled) {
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
                val baseDrawRect = computeImageDrawRect(
                    srcWidth = drawBmp.width,
                    srcHeight = drawBmp.height,
                    dst = rect,
                    fitInside = state.fitInside
                )
                val finalDrawRect = applyTileTransform(
                    baseRect = baseDrawRect,
                    cellBounds = rect,
                    transform = state.transformFor(index),
                    fitInside = state.fitInside
                )
                canvas.drawBitmap(drawBmp, null, finalDrawRect, bitmapPaint)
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
                    color = if (state.isTileAdjustMode) {
                        android.graphics.Color.rgb(255, 193, 7) // AccentAmber when pan/zoom active
                    } else {
                        android.graphics.Color.rgb(0, 229, 255) // AccentCyan when swap-selected
                    }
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

        // Optional outer editorial border
        when (state.borderStyle) {
            CollageBorderStyle.NONE -> Unit
            CollageBorderStyle.HAIRLINE -> {
                val ink = if (state.background.isLight) {
                    android.graphics.Color.argb(120, 42, 46, 56)
                } else {
                    android.graphics.Color.argb(115, 225, 232, 245)
                }
                val stroke = (2.2f * scale).coerceAtLeast(1.5f)
                val inset = (8f * scale).coerceAtLeast(4f)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ink
                    strokeWidth = stroke
                }
                canvas.drawRect(inset, inset, outW - inset, outH - inset, borderPaint)
            }
            CollageBorderStyle.GALLERY_FRAME -> {
                val outerInk = if (state.background.isLight) {
                    android.graphics.Color.argb(175, 48, 44, 40)
                } else {
                    android.graphics.Color.argb(165, 212, 182, 122)
                }
                val innerInk = if (state.background.isLight) {
                    android.graphics.Color.argb(90, 48, 44, 40)
                } else {
                    android.graphics.Color.argb(95, 212, 182, 122)
                }
                val outerStroke = (3.5f * scale).coerceAtLeast(2f)
                val innerStroke = (1.5f * scale).coerceAtLeast(1f)
                val oInset = (10f * scale).coerceAtLeast(5f)
                val iInset = oInset + (6f * scale).coerceAtLeast(3f)
                canvas.drawRect(
                    oInset, oInset, outW - oInset, outH - oInset,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = outerInk
                        strokeWidth = outerStroke
                    }
                )
                canvas.drawRect(
                    iInset, iInset, outW - iInset, outH - iInset,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = innerInk
                        strokeWidth = innerStroke
                    }
                )
            }
        }

        // Optional date stamp & caption footer
        if (footerHeight > 0f) {
            val cleanCaption = state.captionText.trim().take(48)
            val dateText = if (state.showDateStamp) {
                dateOverride ?: SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
            } else {
                ""
            }
            val footerLabel = when {
                cleanCaption.isNotEmpty() && dateText.isNotEmpty() -> "$cleanCaption  •  $dateText"
                cleanCaption.isNotEmpty() -> cleanCaption
                else -> "CAMMA  •  $dateText"
            }
            val inkColor = if (state.background.isLight) {
                android.graphics.Color.argb(215, 28, 30, 36)
            } else {
                android.graphics.Color.argb(225, 240, 242, 248)
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkColor
                textSize = (footerHeight * 0.31f).coerceIn(13f, 34f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
            }
            val maxTextW = outW * 0.86f
            val measured = textPaint.measureText(footerLabel)
            if (measured > maxTextW && measured > 0f) {
                textPaint.textSize = (textPaint.textSize * (maxTextW / measured)).coerceAtLeast(10f)
            }
            val centerY = outH - footerHeight * 0.52f - (textPaint.descent() + textPaint.ascent()) * 0.5f
            canvas.drawText(footerLabel, outW * 0.5f, centerY, textPaint)
        }

        return out
    }
}
