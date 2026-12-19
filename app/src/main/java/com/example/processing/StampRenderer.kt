package com.example.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.FrameStyle
import com.example.model.StampInkColor
import com.example.model.StampPosition
import com.example.model.StudioStampState
import com.example.model.StudioStampStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

object StampRenderer {

    /**
     * Renders a non-destructive proportional vector Studio Stamp onto a copy of [source].
     * Returns [source] directly if [stamp] is NONE.
     */
    fun applyStudioStamp(
        source: Bitmap,
        stamp: StudioStampState,
        dateOverride: String? = null
    ): Bitmap {
        if (!stamp.hasVisibleEffect) return source
        val w = source.width
        val h = source.height
        if (w <= 1 || h <= 1) return source

        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        drawStampOnCanvas(Canvas(output), w, h, stamp, dateOverride)
        return output
    }

    /**
     * Renders a transparent [width]x[height] ARGB_8888 bitmap containing only [stamp]
     * for live WYSIWYG camera viewfinder overlays. Returns null if [stamp] is NONE.
     */
    fun createStampOverlayBitmap(
        width: Int,
        height: Int,
        stamp: StudioStampState,
        dateOverride: String? = null
    ): Bitmap? {
        if (!stamp.hasVisibleEffect || width <= 1 || height <= 1) return null
        val overlay = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawStampOnCanvas(Canvas(overlay), width, height, stamp, dateOverride)
        return overlay
    }

    internal data class FrameMarginStampLayout(
        val lines: List<String>,
        val textSize: Float,
        val maxLineWidth: Float,
        val lineSpacingPx: Float,
        val fontMetrics: Paint.FontMetrics,
        val sideInset: Float,
        val padX: Float,
        val padY: Float,
        val pillDotR: Float,
        val emblemOffset: Float,
        val totalContentW: Float,
        val requiredMarginHeight: Float
    )

    internal fun baseFrameBottomMargin(sourceW: Int, sourceH: Int, frameStyle: FrameStyle): Float {
        val minDim = min(sourceW, sourceH).toFloat()
        return when (frameStyle) {
            FrameStyle.POLAROID -> (minDim * 0.19f).roundToInt().coerceAtLeast(28).toFloat()
            FrameStyle.CLASSIC_WHITE -> (minDim * 0.048f).roundToInt().coerceAtLeast(8).toFloat()
            FrameStyle.CINEMA -> (sourceH * 0.105f).roundToInt().coerceAtLeast(12).coerceAtMost(sourceH / 3).toFloat()
            FrameStyle.OBSIDIAN -> (minDim * 0.048f).roundToInt().coerceAtLeast(8).toFloat()
            FrameStyle.EDITORIAL_MATTE -> (minDim * 0.115f).roundToInt().coerceAtLeast(20).toFloat()
            FrameStyle.FILMSTRIP_35MM -> (minDim * 0.095f).roundToInt().coerceAtLeast(18).toFloat()
            FrameStyle.WARM_SEPIA -> (minDim * 0.095f).roundToInt().coerceAtLeast(16).toFloat()
            FrameStyle.MIDNIGHT_BRASS -> (minDim * 0.085f).roundToInt().coerceAtLeast(15).toFloat()
            FrameStyle.NONE -> 0f
        }
    }

    internal fun wrapStampLines(
        label: String,
        paint: Paint,
        maxWidth: Float,
        maxLines: Int = 2
    ): List<String> {
        val clean = label.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return listOf(StudioStampState.DEFAULT_STAMP_LABEL)
        if (maxLines <= 1 || maxWidth <= 1f || paint.measureText(clean) <= maxWidth) {
            return listOf(clean)
        }

        // Priority 1: Semantic split at date separator " · "
        val middotIndex = clean.lastIndexOf(" · ")
        if (middotIndex > 0) {
            val left = clean.substring(0, middotIndex).trim()
            val right = clean.substring(middotIndex + 1).trim() // keeps "· yyyy.MM.dd"
            if (left.isNotEmpty() && right.isNotEmpty()) {
                return listOf(left, right)
            }
        }

        // Priority 2: Balanced word-boundary split minimizing wider line width
        val spaceIndices = clean.mapIndexedNotNull { idx, ch -> if (ch == ' ') idx else null }
        if (spaceIndices.isNotEmpty()) {
            var bestSplit = -1
            var bestMaxWidth = Float.MAX_VALUE
            for (idx in spaceIndices) {
                val l1 = clean.substring(0, idx).trim()
                val l2 = clean.substring(idx + 1).trim()
                if (l1.isEmpty() || l2.isEmpty()) continue
                val wMax = maxOf(paint.measureText(l1), paint.measureText(l2))
                if (wMax < bestMaxWidth) {
                    bestMaxWidth = wMax
                    bestSplit = idx
                }
            }
            if (bestSplit > 0) {
                return listOf(
                    clean.substring(0, bestSplit).trim(),
                    clean.substring(bestSplit + 1).trim()
                )
            }
        }

        // Priority 3: Hard balanced split for single unbroken token
        if (clean.length >= 2) {
            val mid = clean.length / 2
            return listOf(clean.substring(0, mid), clean.substring(mid))
        }
        return listOf(clean)
    }

    internal fun resolveFrameMarginLayout(
        framedWidth: Int,
        framedHeight: Int,
        frameStyle: FrameStyle,
        stamp: StudioStampState,
        dateOverride: String? = null,
        actualMarginHeightOverride: Float? = null
    ): FrameMarginStampLayout {
        val minDim = min(framedWidth, framedHeight).toFloat()
        val rawBaseMargin = when (frameStyle) {
            FrameStyle.POLAROID -> (minDim * 0.16f).roundToInt().coerceAtLeast(24).toFloat()
            FrameStyle.CLASSIC_WHITE -> (minDim * 0.048f).roundToInt().coerceAtLeast(10).toFloat()
            FrameStyle.CINEMA -> (framedHeight * 0.105f).roundToInt().coerceAtLeast(12).coerceAtMost(framedHeight / 3).toFloat()
            FrameStyle.OBSIDIAN -> (minDim * 0.048f).roundToInt().coerceAtLeast(10).toFloat()
            FrameStyle.EDITORIAL_MATTE -> (minDim * 0.105f).roundToInt().coerceAtLeast(18).toFloat()
            FrameStyle.FILMSTRIP_35MM -> (minDim * 0.085f).roundToInt().coerceAtLeast(16).toFloat()
            FrameStyle.WARM_SEPIA -> (minDim * 0.088f).roundToInt().coerceAtLeast(15).toFloat()
            FrameStyle.MIDNIGHT_BRASS -> (minDim * 0.078f).roundToInt().coerceAtLeast(14).toFloat()
            FrameStyle.NONE -> 0f
        }
        val baseMargin = (actualMarginHeightOverride ?: rawBaseMargin).coerceAtLeast(8f)
        val sideInset = (minDim * 0.055f).coerceAtLeast(12f)
        val availableRowWidth = (framedWidth - sideInset * 2f).coerceAtLeast(24f)

        val userScale = stamp.sizeScale.coerceIn(0.6f, 1.4f)
        val baseTextSize = when (frameStyle) {
            FrameStyle.POLAROID -> (rawBaseMargin * 0.24f * userScale).coerceIn(minOf(6f, rawBaseMargin * 0.42f), rawBaseMargin * 0.44f)
            FrameStyle.CINEMA, FrameStyle.FILMSTRIP_35MM -> (rawBaseMargin * 0.32f * userScale).coerceIn(minOf(6f, rawBaseMargin * 0.44f), rawBaseMargin * 0.46f)
            FrameStyle.EDITORIAL_MATTE, FrameStyle.WARM_SEPIA, FrameStyle.MIDNIGHT_BRASS ->
                (rawBaseMargin * 0.30f * userScale).coerceIn(minOf(6f, rawBaseMargin * 0.48f), rawBaseMargin * 0.48f)
            FrameStyle.CLASSIC_WHITE, FrameStyle.OBSIDIAN -> (rawBaseMargin * 0.42f * userScale).coerceIn(minOf(5.5f, rawBaseMargin * 0.56f), rawBaseMargin * 0.56f)
            FrameStyle.NONE -> 10f
        }

        val label = stamp.resolvedStampLabel(dateOverride)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.09f
        }

        fun overheadFor(ts: Float): Float {
            return if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
                ts * 0.90f
            } else {
                val r = (ts * 0.22f).coerceAtLeast(2f)
                r * 3f + 4f
            }
        }

        // Step 1: Check 1-line fit at baseTextSize, or gently scaled down to 0.86x
        val singleWAtBase = paint.measureText(label)
        val maxSingleTextW = (availableRowWidth - overheadFor(baseTextSize)).coerceAtLeast(16f)

        val finalLines: List<String>
        var finalTextSize = baseTextSize

        if (singleWAtBase <= maxSingleTextW) {
            finalLines = listOf(label)
        } else {
            val gentleScaleSize = (baseTextSize * (maxSingleTextW / singleWAtBase)).coerceAtLeast(minOf(4f, baseTextSize * 0.5f))
            if (gentleScaleSize >= baseTextSize * 0.86f &&
                paint.apply { textSize = gentleScaleSize }.measureText(label) <= (availableRowWidth - overheadFor(gentleScaleSize)).coerceAtLeast(16f)
            ) {
                finalLines = listOf(label)
                finalTextSize = gentleScaleSize
            } else {
                // Step 2: Wrap up to 2 lines and auto-scale evenly so longest line never overflows
                paint.textSize = baseTextSize
                finalLines = wrapStampLines(
                    label = label,
                    paint = paint,
                    maxWidth = maxSingleTextW,
                    maxLines = 2
                )
                val targetTwoLineBase = if (finalLines.size > 1) {
                    (baseTextSize * 0.88f).coerceAtLeast(minOf(5f, baseTextSize))
                } else {
                    baseTextSize
                }
                paint.textSize = targetTwoLineBase
                val longestLine = finalLines.maxOf { paint.measureText(it) }.coerceAtLeast(1f)
                val maxTwoLineTextW = (availableRowWidth - overheadFor(targetTwoLineBase)).coerceAtLeast(16f)
                finalTextSize = if (longestLine > maxTwoLineTextW) {
                    (targetTwoLineBase * (maxTwoLineTextW / longestLine) * 0.96f)
                        .coerceAtLeast(minOf(3.5f, targetTwoLineBase))
                } else {
                    targetTwoLineBase
                }
            }
        }

        paint.textSize = finalTextSize
        val fm = paint.fontMetrics
        val singleLineH = (fm.descent - fm.ascent).coerceAtLeast(finalTextSize)
        val lineSpacingPx = if (finalLines.size > 1) (finalTextSize * 0.22f).coerceAtLeast(2f) else 0f
        val maxLineW = finalLines.maxOf { paint.measureText(it) }
            .coerceAtMost((availableRowWidth - overheadFor(finalTextSize)).coerceAtLeast(8f))
        val padX = finalTextSize * 0.45f
        val padY = finalTextSize * 0.30f
        val pillDotR = (finalTextSize * 0.22f).coerceAtLeast(2f)
        val emblemOffset = pillDotR * 3f + 4f
        val totalContentW = if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
            maxLineW + padX * 2f
        } else {
            emblemOffset + maxLineW
        }.coerceAtMost(availableRowWidth)

        val totalTextBlockH = singleLineH * finalLines.size + lineSpacingPx * (finalLines.size - 1)
        val neededVertical = if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
            totalTextBlockH + padY * 2f + finalTextSize * 0.65f
        } else {
            totalTextBlockH + finalTextSize * 0.70f
        }
        val requiredMargin = if (finalLines.size > 1) {
            maxOf(baseMargin, neededVertical.coerceAtLeast(baseMargin))
        } else {
            baseMargin
        }

        return FrameMarginStampLayout(
            lines = finalLines,
            textSize = finalTextSize,
            maxLineWidth = maxLineW,
            lineSpacingPx = lineSpacingPx,
            fontMetrics = fm,
            sideInset = sideInset,
            padX = padX,
            padY = padY,
            pillDotR = pillDotR,
            emblemOffset = emblemOffset,
            totalContentW = totalContentW,
            requiredMarginHeight = requiredMargin
        )
    }

    /**
     * Renders the active Studio Stamp neatly inside the bottom margin of an active [FrameStyle]
     * with frame-aware auto-contrast ink, horizontal alignment, and 2-line auto-scaling so long
     * labels never clip or overflow.
     */
    fun applyFrameMarginStamp(
        framedSource: Bitmap,
        frameStyle: FrameStyle,
        stamp: StudioStampState,
        dateOverride: String? = null,
        actualBottomMarginPx: Int? = null
    ): Bitmap {
        if (frameStyle == FrameStyle.NONE || !stamp.hasVisibleEffect) return framedSource
        val w = framedSource.width
        val h = framedSource.height
        if (w <= 10 || h <= 10) return framedSource

        val output = framedSource.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)

        val layout = resolveFrameMarginLayout(
            framedWidth = w,
            framedHeight = h,
            frameStyle = frameStyle,
            stamp = stamp,
            dateOverride = dateOverride,
            actualMarginHeightOverride = actualBottomMarginPx?.toFloat()
        )
        val marginHeight = actualBottomMarginPx?.toFloat() ?: when (frameStyle) {
            FrameStyle.POLAROID -> (min(w, h) * 0.16f).roundToInt().coerceAtLeast(24).toFloat()
            FrameStyle.CLASSIC_WHITE,
            FrameStyle.OBSIDIAN,
            FrameStyle.EDITORIAL_MATTE,
            FrameStyle.WARM_SEPIA,
            FrameStyle.MIDNIGHT_BRASS -> layout.requiredMarginHeight
            FrameStyle.CINEMA -> (h * 0.105f).roundToInt().coerceAtLeast(12).coerceAtMost(h / 3).toFloat()
            FrameStyle.FILMSTRIP_35MM -> (min(w, h) * 0.085f).roundToInt().coerceAtLeast(16).toFloat()
            FrameStyle.NONE -> 0f
        }
        if (marginHeight <= 6f) return output

        val isLightMatte = frameStyle.isLightMatte
        val centerY = h - marginHeight * 0.5f

        val autoInk = when {
            isLightMatte && stamp.color == StampInkColor.WHITE -> Color.rgb(28, 30, 38)
            !isLightMatte && stamp.color == StampInkColor.OBSIDIAN -> Color.rgb(236, 238, 244)
            else -> stamp.color.argb
        }

        val stampAlpha = (stamp.opacity.coerceIn(0.15f, 1.0f) * 255f).roundToInt().coerceIn(30, 255)
        val stampInk = withAlpha(autoInk, stampAlpha)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampInk
            textSize = layout.textSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.09f
        }

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampInk
            style = Paint.Style.STROKE
            strokeWidth = (layout.textSize * 0.11f).coerceAtLeast(1f)
        }

        val startX = when (stamp.position) {
            StampPosition.TOP_LEFT, StampPosition.BOTTOM_LEFT -> layout.sideInset
            StampPosition.TOP_CENTER, StampPosition.CENTER, StampPosition.BOTTOM_CENTER ->
                ((w - layout.totalContentW) / 2f).coerceAtLeast(layout.sideInset)
            StampPosition.TOP_RIGHT, StampPosition.BOTTOM_RIGHT ->
                (w - layout.sideInset - layout.totalContentW).coerceAtLeast(layout.sideInset)
        }

        val fm = layout.fontMetrics
        val lineH = (fm.descent - fm.ascent).coerceAtLeast(layout.textSize)
        val blockH = lineH * layout.lines.size + layout.lineSpacingPx * (layout.lines.size - 1)
        val blockTopY = centerY - blockH * 0.5f

        if (stamp.style == StudioStampStyle.EDITION_BLOCK) {
            val boxTop = blockTopY - layout.padY
            val boxBot = blockTopY + blockH + layout.padY
            canvas.drawRect(startX, boxTop, startX + layout.totalContentW, boxBot, badgePaint)
            layout.lines.forEachIndexed { idx, line ->
                val lineCenterY = blockTopY + idx * (lineH + layout.lineSpacingPx) + lineH * 0.5f
                val baselineY = lineCenterY - (fm.ascent + fm.descent) / 2f
                canvas.drawText(line, startX + layout.padX, baselineY, paint)
            }
        } else {
            canvas.drawCircle(startX + layout.pillDotR, centerY, layout.pillDotR, badgePaint)
            layout.lines.forEachIndexed { idx, line ->
                val lineCenterY = blockTopY + idx * (lineH + layout.lineSpacingPx) + lineH * 0.5f
                val baselineY = lineCenterY - (fm.ascent + fm.descent) / 2f
                canvas.drawText(line, startX + layout.emblemOffset, baselineY, paint)
            }
        }

        return output
    }

    private fun drawStampOnCanvas(
        canvas: Canvas,
        w: Int,
        h: Int,
        stamp: StudioStampState,
        dateOverride: String?
    ) {
        if (!stamp.hasVisibleEffect) return
        val minDim = min(w, h).toFloat()
        val alphaInt = (stamp.opacity.coerceIn(0.15f, 1.0f) * 255f).roundToInt().coerceIn(28, 255)
        val scale = stamp.sizeScale.coerceIn(0.6f, 1.8f)
        val tilt = stamp.rotationDegrees.coerceIn(-15f, 15f)
        val label = stamp.resolvedStampLabel(dateOverride)
        val yearStr = dateOverride?.take(4) ?: SimpleDateFormat("yyyy", Locale.US).format(Date())

        when (stamp.style) {
            StudioStampStyle.NONE -> Unit
            StudioStampStyle.CIRCULAR_SEAL -> drawCircularSealStamp(canvas, w, h, minDim, label, yearStr, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.EXIF_BADGE -> drawExifCameraBadge(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.FILM_BORDER_MARK -> drawFilm35mmCode(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.EDITION_BLOCK -> drawEditionBlockStamp(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
            StudioStampStyle.VERIFIED_TICK -> drawVerifiedSealStamp(canvas, w, h, minDim, label, stamp.position, stamp.color, alphaInt, scale, tilt)
        }
    }

    private fun withOptionalTilt(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        tiltDegrees: Float,
        block: () -> Unit
    ) {
        if (kotlin.math.abs(tiltDegrees) < 0.25f) {
            block()
        } else {
            canvas.save()
            canvas.rotate(tiltDegrees, cx, cy)
            block()
            canvas.restore()
        }
    }

    private fun drawCircularSealStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        yearStr: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val diameter = (minDim * 0.165f * scale).coerceAtLeast(48f)
        val radius = diameter * 0.5f
        val origin = anchorBoxOrigin(w, h, minDim, diameter, diameter, position)
        val cx = origin.first + radius
        val cy = origin.second + radius

        val ink = withAlpha(colorPreset.argb, alphaInt)
        val subtleBg = if (colorPreset == StampInkColor.OBSIDIAN) {
            Color.argb((alphaInt * 0.28f).roundToInt(), 245, 246, 250)
        } else {
            Color.argb((alphaInt * 0.28f).roundToInt(), 10, 12, 18)
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = subtleBg
        }
        val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (diameter * 0.042f).coerceAtLeast(1.8f)
            color = ink
        }
        val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (diameter * 0.020f).coerceAtLeast(1f)
            color = withAlpha(colorPreset.argb, (alphaInt * 0.72f).roundToInt())
            pathEffect = DashPathEffect(floatArrayOf(diameter * 0.07f, diameter * 0.045f), 0f)
        }

        withOptionalTilt(canvas, cx, cy, tiltDegrees) {
            canvas.drawCircle(cx, cy, radius, bgPaint)
            canvas.drawCircle(cx, cy, radius - outerRing.strokeWidth * 0.5f, outerRing)
            canvas.drawCircle(cx, cy, radius * 0.79f, innerRing)

            val barHalfH = radius * 0.25f
            val barRect = RectF(cx - radius * 0.94f, cy - barHalfH, cx + radius * 0.94f, cy + barHalfH)
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = if (colorPreset == StampInkColor.OBSIDIAN) {
                    Color.argb((alphaInt * 0.85f).roundToInt(), 245, 246, 248)
                } else {
                    Color.argb((alphaInt * 0.72f).roundToInt(), 14, 16, 24)
                }
            }
            canvas.drawRoundRect(barRect, barHalfH * 0.45f, barHalfH * 0.45f, barPaint)
            canvas.drawRoundRect(barRect, barHalfH * 0.45f, barHalfH * 0.45f, outerRing.apply {
                strokeWidth = (diameter * 0.022f).coerceAtLeast(1f)
            })

            val shortText = label.take(28)
            val mainTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink
                textSize = (diameter * 0.145f).coerceAtLeast(8f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.07f
                textAlign = Paint.Align.CENTER
            }
            val maxBarTextW = barRect.width() * 0.84f
            val measured = mainTextPaint.measureText(shortText)
            if (measured > maxBarTextW && measured > 1f) {
                mainTextPaint.textSize *= (maxBarTextW / measured)
            }
            val fm = mainTextPaint.fontMetrics
            canvas.drawText(shortText, cx, cy - (fm.ascent + fm.descent) / 2f, mainTextPaint)

            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(colorPreset.argb, (alphaInt * 0.86f).roundToInt())
                textSize = (diameter * 0.115f).coerceAtLeast(6.5f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                letterSpacing = 0.12f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("★ CAMMA ★", cx, cy - radius * 0.46f, metaPaint)
            canvas.drawText(yearStr, cx, cy + radius * 0.58f, metaPaint)
        }
    }

    private fun drawExifCameraBadge(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.026f * scale).coerceAtLeast(9.5f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(colorPreset.argb, alphaInt)
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val maxPillW = (w - margin * 2f).coerceAtLeast(60f)
        // Overhead outside textW scales roughly with 3.7x textSize; reserve proportion cleanly
        val approxOverhead = (baseTextSize * 3.8f).coerceAtLeast(32f)
        fitTextToMaxWidth(
            paint = textPaint,
            text = label,
            maxTextWidth = (maxPillW - approxOverhead).coerceAtLeast(24f),
            minTextSize = 6.5f
        )
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.72f).coerceAtLeast(6f)
        val padV = (textSize * 0.48f).coerceAtLeast(4f)
        val lensR = (textSize * 0.42f).coerceAtLeast(4f)
        val gap = lensR * 1.1f
        val dividerW = (textSize * 0.1f).coerceAtLeast(1f)

        val pillW = (padH + lensR * 2f + gap * 1.4f + dividerW + textW + padH).coerceAtMost(maxPillW)
        val pillH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, pillW, pillH, position)
        val rect = RectF(origin.first, origin.second, origin.first + pillW, origin.second + pillH)
        val corner = pillH * 0.28f

        val isLightInk = colorPreset != StampInkColor.OBSIDIAN
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (isLightInk) {
                Color.argb((alphaInt * 0.56f).roundToInt(), 12, 14, 20)
            } else {
                Color.argb((alphaInt * 0.70f).roundToInt(), 244, 245, 248)
            }
        }
        val strokeColor = withAlpha(colorPreset.argb, (alphaInt * 0.65f).roundToInt())
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0022f).coerceAtLeast(1.2f)
            color = strokeColor
        }

        withOptionalTilt(canvas, rect.centerX(), rect.centerY(), tiltDegrees) {
            canvas.drawRoundRect(rect, corner, corner, bgPaint)
            canvas.drawRoundRect(rect, corner, corner, borderPaint)

            val lensCx = rect.left + padH + lensR
            val lensCy = rect.centerY()
            val apertureColor = if (colorPreset == StampInkColor.WHITE) Color.rgb(0, 229, 255) else colorPreset.argb
            val lensOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (textSize * 0.13f).coerceAtLeast(1.3f)
                color = withAlpha(apertureColor, alphaInt)
            }
            val lensInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = withAlpha(apertureColor, alphaInt)
            }
            canvas.drawCircle(lensCx, lensCy, lensR, lensOuter)
            canvas.drawCircle(lensCx, lensCy, lensR * 0.42f, lensInner)

            val divX = rect.left + padH + lensR * 2f + gap * 0.7f
            canvas.drawLine(divX, rect.top + padV * 0.7f, divX, rect.bottom - padV * 0.7f, borderPaint)

            val fm = textPaint.fontMetrics
            val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, divX + gap * 0.7f, baseline, textPaint)
        }
    }

    private fun drawFilm35mmCode(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.028f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val effColor = if (colorPreset == StampInkColor.WHITE) StampInkColor.FILM_AMBER.argb else colorPreset.argb
        val ink = withAlpha(effColor, alphaInt)
        val displayCode = "▸ EXP 24 · $label"
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.10f
        }
        val maxContentW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(paint, displayCode, maxContentW, minTextSize = 6.5f)
        val textSize = paint.textSize
        paint.setShadowLayer(textSize * 0.22f, 0f, 0f, Color.argb((alphaInt * 0.65f).roundToInt(), 0, 0, 0))
        val textW = paint.measureText(displayCode)
        val sprocketH = (textSize * 0.34f).coerceAtLeast(3.5f)
        val sprocketGap = (textSize * 0.35f).coerceAtLeast(4f)
        val totalH = textSize + sprocketH + sprocketGap

        val origin = anchorBoxOrigin(w, h, minDim, textW, totalH, position)
        withOptionalTilt(canvas, origin.first + textW * 0.5f, origin.second + totalH * 0.5f, tiltDegrees) {
            val spPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = withAlpha(effColor, (alphaInt * 0.78f).roundToInt())
            }
            val holeW = (sprocketH * 1.35f).coerceAtLeast(4.5f)
            val step = holeW * 2.15f
            var sx = origin.first
            while (sx + holeW <= origin.first + textW) {
                canvas.drawRoundRect(
                    RectF(sx, origin.second, sx + holeW, origin.second + sprocketH),
                    sprocketH * 0.25f,
                    sprocketH * 0.25f,
                    spPaint
                )
                sx += step
            }
            val fm = paint.fontMetrics
            val baseline = origin.second + sprocketH + sprocketGap - fm.ascent * 0.85f
            canvas.drawText(displayCode, origin.first, baseline, paint)
        }
    }

    private fun drawEditionBlockStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.027f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val ink = withAlpha(colorPreset.argb, alphaInt)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        val maxBoxW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(textPaint, label, (maxBoxW - baseTextSize * 1.7f).coerceAtLeast(24f), minTextSize = 6.5f)
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.85f).coerceAtLeast(8f)
        val padV = (textSize * 0.55f).coerceAtLeast(5f)
        val boxW = (textW + padH * 2f).coerceAtMost(maxBoxW)
        val boxH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, boxW, boxH, position)
        val outer = RectF(origin.first, origin.second, origin.first + boxW, origin.second + boxH)
        val inset = (textSize * 0.24f).coerceAtLeast(2.5f)
        val inner = RectF(outer.left + inset, outer.top + inset, outer.right - inset, outer.bottom - inset)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (colorPreset == StampInkColor.OBSIDIAN) {
                Color.argb((alphaInt * 0.42f).roundToInt(), 246, 247, 250)
            } else {
                Color.argb((alphaInt * 0.36f).roundToInt(), 12, 14, 20)
            }
        }
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0028f).coerceAtLeast(1.4f)
            color = ink
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0014f).coerceAtLeast(0.8f)
            color = withAlpha(colorPreset.argb, (alphaInt * 0.58f).roundToInt())
        }

        withOptionalTilt(canvas, outer.centerX(), outer.centerY(), tiltDegrees) {
            canvas.drawRect(outer, bgPaint)
            canvas.drawRect(outer, outerBorder)
            canvas.drawRect(inner, innerBorder)

            val fm = textPaint.fontMetrics
            val baseline = outer.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, outer.left + padH, baseline, textPaint)
        }
    }

    private fun drawVerifiedSealStamp(
        canvas: Canvas,
        w: Int,
        h: Int,
        minDim: Float,
        label: String,
        position: StampPosition,
        colorPreset: StampInkColor,
        alphaInt: Int,
        scale: Float,
        tiltDegrees: Float
    ) {
        val baseTextSize = (minDim * 0.027f * scale).coerceAtLeast(10f)
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val accentRgb = if (colorPreset == StampInkColor.WHITE) Color.rgb(0, 229, 255) else colorPreset.argb
        val ink = withAlpha(colorPreset.argb, alphaInt)
        val accentInk = withAlpha(accentRgb, alphaInt)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            this.textSize = baseTextSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val maxPillW = (w - margin * 2f).coerceAtLeast(60f)
        fitTextToMaxWidth(textPaint, label, (maxPillW - baseTextSize * 3.1f).coerceAtLeast(24f), minTextSize = 6.5f)
        val textSize = textPaint.textSize
        val textW = textPaint.measureText(label)
        val padH = (textSize * 0.72f).coerceAtLeast(6f)
        val padV = (textSize * 0.46f).coerceAtLeast(4f)
        val badgeR = (textSize * 0.48f).coerceAtLeast(4f)
        val gap = badgeR * 0.75f

        val pillW = (padH + badgeR * 2f + gap + textW + padH).coerceAtMost(maxPillW)
        val pillH = textSize + padV * 2f
        val origin = anchorBoxOrigin(w, h, minDim, pillW, pillH, position)
        val rect = RectF(origin.first, origin.second, origin.first + pillW, origin.second + pillH)
        val corner = pillH * 0.5f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (colorPreset == StampInkColor.OBSIDIAN) {
                Color.argb((alphaInt * 0.68f).roundToInt(), 244, 246, 250)
            } else {
                Color.argb((alphaInt * 0.52f).roundToInt(), 12, 14, 20)
            }
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minDim * 0.0022f).coerceAtLeast(1.2f)
            color = withAlpha(accentRgb, (alphaInt * 0.72f).roundToInt())
        }

        withOptionalTilt(canvas, rect.centerX(), rect.centerY(), tiltDegrees) {
            canvas.drawRoundRect(rect, corner, corner, bgPaint)
            canvas.drawRoundRect(rect, corner, corner, borderPaint)

            val cx = rect.left + padH + badgeR
            val cy = rect.centerY()
            val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = accentInk
            }
            canvas.drawCircle(cx, cy, badgeR, circlePaint)

            val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (badgeR * 0.34f).coerceAtLeast(1.4f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = if (colorPreset == StampInkColor.OBSIDIAN) Color.WHITE else Color.rgb(12, 14, 20)
            }
            val checkPath = Path().apply {
                moveTo(cx - badgeR * 0.42f, cy + badgeR * 0.02f)
                lineTo(cx - badgeR * 0.10f, cy + badgeR * 0.34f)
                lineTo(cx + badgeR * 0.45f, cy - badgeR * 0.30f)
            }
            canvas.drawPath(checkPath, checkPaint)

            val fm = textPaint.fontMetrics
            val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(label, cx + badgeR + gap, baseline, textPaint)
        }
    }

    internal fun anchorBoxOrigin(
        w: Int,
        h: Int,
        minDim: Float,
        boxW: Float,
        boxH: Float,
        position: StampPosition
    ): Pair<Float, Float> {
        val margin = (minDim * 0.042f).coerceAtLeast(10f)
        val maxX = (w - boxW - margin).coerceAtLeast(margin)
        val maxY = (h - boxH - margin).coerceAtLeast(margin)
        val centerX = ((w - boxW) / 2f).coerceAtLeast(margin)
        val centerY = ((h - boxH) / 2f).coerceAtLeast(margin)

        val x = when (position) {
            StampPosition.TOP_LEFT, StampPosition.BOTTOM_LEFT -> margin
            StampPosition.TOP_CENTER, StampPosition.CENTER, StampPosition.BOTTOM_CENTER -> centerX
            StampPosition.TOP_RIGHT, StampPosition.BOTTOM_RIGHT -> maxX
        }
        val y = when (position) {
            StampPosition.TOP_LEFT, StampPosition.TOP_CENTER, StampPosition.TOP_RIGHT -> margin
            StampPosition.CENTER -> centerY
            StampPosition.BOTTOM_LEFT, StampPosition.BOTTOM_CENTER, StampPosition.BOTTOM_RIGHT -> maxY
        }
        return x to y
    }

    private fun fitTextToMaxWidth(
        paint: Paint,
        text: String,
        maxTextWidth: Float,
        minTextSize: Float
    ) {
        val measured = paint.measureText(text)
        if (measured > maxTextWidth && measured > 1f) {
            paint.textSize = (paint.textSize * (maxTextWidth / measured)).coerceAtLeast(minTextSize)
        }
    }

    private fun withAlpha(argb: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(argb),
            Color.green(argb),
            Color.blue(argb)
        )
    }
}
