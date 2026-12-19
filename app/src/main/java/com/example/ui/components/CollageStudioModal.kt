package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CollageAspectRatio
import com.example.model.CollageBackground
import com.example.model.CollageState
import com.example.model.CollageTemplate
import com.example.model.FilterPresets
import com.example.processing.BitmapProcessor
import com.example.processing.CollageRenderer
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Full-featured on-device Collage & Grid Studio modal backed by zero-permission Android Photo Picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollageStudioModal(
    collageState: CollageState,
    lang: AppLanguage,
    hapticFeedback: Boolean = true,
    onUpdateState: ((CollageState) -> CollageState) -> Unit,
    onSaveCollage: (Bitmap) -> Unit,
    onEditInDarkroom: (Bitmap) -> Unit,
    onBeforeOpenPicker: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var pendingReplaceIndex by remember { mutableIntStateOf(-1) }
    var decodedBitmaps by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRenderingPreview by remember { mutableStateOf(false) }

    val multiPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { picked ->
        if (picked.isNotEmpty()) {
            val limited = picked.take(6)
            val bestTemplate = when (limited.size) {
                1, 2 -> CollageTemplate.TWO_SIDE_BY_SIDE
                3 -> CollageTemplate.THREE_HERO_LEFT
                4 -> CollageTemplate.FOUR_GRID
                else -> CollageTemplate.SIX_CONTACT_SHEET
            }
            onUpdateState {
                it.copy(
                    uris = limited,
                    template = bestTemplate,
                    selectedCellIndex = null
                )
            }
        }
    }

    val singleReplaceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val idx = pendingReplaceIndex
        pendingReplaceIndex = -1
        if (uri != null && idx >= 0) {
            onUpdateState { current ->
                val list = current.uris.toMutableList()
                while (list.size <= idx) list.add(uri)
                list[idx] = uri
                current.copy(uris = list.take(6), selectedCellIndex = null)
            }
        }
    }

    // Decode & cache bounded thumbnails for selected URIs
    LaunchedEffect(collageState.uris) {
        val activeKeys = collageState.uris.map { it.toString() }.toSet()
        val missing = collageState.uris.filter { it.toString() !in decodedBitmaps }
        if (missing.isEmpty() && decodedBitmaps.keys.all { it in activeKeys }) return@LaunchedEffect

        val nextMap = decodedBitmaps.filterKeys { it in activeKeys }.toMutableMap()
        val loaded = withContext(Dispatchers.IO) {
            missing.mapNotNull { uri ->
                val bmp = runCatching { BitmapProcessor.loadBitmapFromUri(context, uri, 960) }.getOrNull()
                if (bmp != null) uri.toString() to bmp else null
            }
        }
        loaded.forEach { (k, v) -> nextMap[k] = v }
        decodedBitmaps = nextMap
    }

    // Re-render live preview bitmap whenever layout, styling, or photos change
    LaunchedEffect(
        decodedBitmaps,
        collageState.uris,
        collageState.template,
        collageState.aspectRatio,
        collageState.spacingPx,
        collageState.outerMarginPx,
        collageState.cornerRadiusPx,
        collageState.background,
        collageState.fitInside,
        collageState.presetId,
        collageState.selectedCellIndex
    ) {
        isRenderingPreview = true
        val cells = List(collageState.template.cellCount) { idx ->
            collageState.uris.getOrNull(idx)?.let { decodedBitmaps[it.toString()] }
        }
        val rendered = withContext(Dispatchers.Default) {
            CollageRenderer.renderCollage(
                cellBitmaps = cells,
                state = collageState,
                maxLongEdgePx = 760,
                highlightCellIndex = collageState.selectedCellIndex
            )
        }
        previewBitmap = rendered
        isRenderingPreview = false
    }

    DisposableEffect(Unit) {
        onDispose {
            decodedBitmaps = emptyMap()
            previewBitmap = null
        }
    }

    BackHandler(enabled = !collageState.isExporting) { onDismiss() }

    val quickLooks = remember {
        listOf(
            FilterPresets.NONE,
            FilterPresets.ALL_PRESETS.first { it.id == "amber_dusk_160" },
            FilterPresets.ALL_PRESETS.first { it.id == "silver_gelatin_100" },
            FilterPresets.ALL_PRESETS.first { it.id == "harbor_cyan_400" },
            FilterPresets.ALL_PRESETS.first { it.id == "matinee_fade_200" },
            FilterPresets.ALL_PRESETS.first { it.id == "botanical_mist_80" },
            FilterPresets.ALL_PRESETS.first { it.id == "porcelain_bloom_50" },
            FilterPresets.ALL_PRESETS.first { it.id == "gold_200" },
            FilterPresets.ALL_PRESETS.first { it.id == "cinestill_800t" }
        )
    }

    ModalBottomSheet(
        onDismissRequest = { if (!collageState.isExporting) onDismiss() },
        sheetState = sheetState,
        containerColor = StudioSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
                .testTag("collage_studio_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AccentCyan.copy(alpha = 0.14f))
                            .border(1.dp, AccentCyan.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.collageModalTitle(lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.collageModalSubtitle(lang),
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !collageState.isExporting,
                    modifier = Modifier.testTag("close_collage_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            // Live Interactive Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = 330.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = previewBitmap
                if (bmp != null) {
                    val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = AppStrings.collageModalTitle(lang),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .aspectRatio(collageState.aspectRatio.ratio)
                            .clip(RoundedCornerShape(8.dp))
                            .pointerInput(collageState.template, collageState.uris, collageState.selectedCellIndex) {
                                detectTapGestures { tapOffset ->
                                    val rects = CollageRenderer.computeCellRects(
                                        canvasWidth = size.width,
                                        canvasHeight = size.height,
                                        template = collageState.template,
                                        spacingPx = collageState.spacingPx * (maxOf(size.width, size.height) / 1080f),
                                        outerMarginPx = collageState.outerMarginPx * (maxOf(size.width, size.height) / 1080f)
                                    )
                                    val hitIdx = rects.indexOfFirst { r ->
                                        tapOffset.x in r.left..r.right && tapOffset.y in r.top..r.bottom
                                    }
                                    if (hitIdx < 0) return@detectTapGestures
                                    if (hapticFeedback) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    val hasPhoto = hitIdx < collageState.uris.size
                                    val currentSel = collageState.selectedCellIndex
                                    when {
                                        !hasPhoto -> {
                                            pendingReplaceIndex = hitIdx
                                            onBeforeOpenPicker()
                                            singleReplaceLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        currentSel == null -> {
                                            onUpdateState { it.copy(selectedCellIndex = hitIdx) }
                                        }
                                        currentSel == hitIdx -> {
                                            onUpdateState { it.copy(selectedCellIndex = null) }
                                        }
                                        else -> {
                                            onUpdateState { cur ->
                                                val list = cur.uris.toMutableList()
                                                if (currentSel in list.indices && hitIdx in list.indices) {
                                                    val tmp = list[currentSel]
                                                    list[currentSel] = list[hitIdx]
                                                    list[hitIdx] = tmp
                                                }
                                                cur.copy(uris = list, selectedCellIndex = null)
                                            }
                                        }
                                    }
                                }
                            }
                            .testTag("collage_preview_canvas")
                    )
                } else {
                    CircularProgressIndicator(
                        color = AccentCyan,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
                if (isRenderingPreview || collageState.isExporting) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(StudioSurface.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AccentCyan,
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            // Hint or Selected Tile Action Bar
            val selIdx = collageState.selectedCellIndex
            AnimatedVisibility(
                visible = selIdx != null,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(140))
            ) {
                val safeIdx = selIdx ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentCyan.copy(alpha = 0.12f))
                        .border(1.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.collageSelectedHint(safeIdx, lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                pendingReplaceIndex = safeIdx
                                onBeforeOpenPicker()
                                singleReplaceLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("collage_replace_cell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = AppStrings.collageReplaceCell(lang),
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onUpdateState { cur ->
                                    val list = cur.uris.toMutableList()
                                    if (safeIdx in list.indices) list.removeAt(safeIdx)
                                    cur.copy(uris = list, selectedCellIndex = null)
                                }
                            },
                            modifier = Modifier.testTag("collage_remove_cell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = AppStrings.collageClearCell(lang),
                                tint = ErrorRed,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            if (selIdx == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (collageState.uris.isEmpty()) {
                            AppStrings.collageEmptyHint(lang)
                        } else {
                            AppStrings.collageSwapHint(lang)
                        },
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioCard)
                            .border(1.dp, AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .bounceClickable(pressedScale = 0.94f) {
                                onBeforeOpenPicker()
                                multiPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("collage_pick_photos_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = AppStrings.collagePickPhotos(lang),
                                tint = AccentCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = AppStrings.collagePickPhotos(lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Layout Templates Row
            CollageSectionTitle(AppStrings.collageLayoutLabel(lang))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CollageTemplate.entries.forEach { template ->
                    val selected = collageState.template == template
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) AccentCyan else StudioBorder,
                        animationSpec = tween(150),
                        label = "collage_tpl_border_${template.id}"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) AccentCyan.copy(alpha = 0.14f) else StudioCard,
                        animationSpec = tween(150),
                        label = "collage_tpl_bg_${template.id}"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
                            .bounceClickable(pressedScale = 0.94f) {
                                if (hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateState { it.copy(template = template, selectedCellIndex = null) }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("collage_template_${template.id}")
                    ) {
                        Canvas(modifier = Modifier.size(30.dp)) {
                            val gap = 2.dp.toPx()
                            template.slots.forEach { slot ->
                                val l = slot.left * size.width + gap * 0.5f
                                val t = slot.top * size.height + gap * 0.5f
                                val r = slot.right * size.width - gap * 0.5f
                                val b = slot.bottom * size.height - gap * 0.5f
                                drawRoundRect(
                                    color = if (selected) AccentCyan else TextSecondary.copy(alpha = 0.72f),
                                    topLeft = Offset(l, t),
                                    size = Size((r - l).coerceAtLeast(1f), (b - t).coerceAtLeast(1f)),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = template.shortLabel,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) AccentCyan else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Ratio + Fit/Fill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CollageAspectRatio.entries.forEach { ratio ->
                        val selected = collageState.aspectRatio == ratio
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) AccentCyan else StudioCard)
                                .border(1.dp, if (selected) AccentCyan else StudioBorder, RoundedCornerShape(10.dp))
                                .bounceClickable(pressedScale = 0.94f) {
                                    onUpdateState { it.copy(aspectRatio = ratio) }
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                                .testTag("collage_ratio_${ratio.label.replace(":", "_")}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ratio.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.Black else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (collageState.fitInside) AccentAmber.copy(alpha = 0.16f) else StudioCard)
                        .border(
                            1.dp,
                            if (collageState.fitInside) AccentAmber else StudioBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .bounceClickable(pressedScale = 0.94f) {
                            onUpdateState { it.copy(fitInside = !it.fitInside) }
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("collage_fit_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FitScreen,
                            contentDescription = null,
                            tint = if (collageState.fitInside) AccentAmber else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.collageFitToggle(collageState.fitInside, lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (collageState.fitInside) AccentAmber else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Spacing / Margin / Radius Sliders
            CollageSectionTitle(AppStrings.collageStyleLabel(lang))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CollageCompactSlider(
                    label = AppStrings.collageSpacingLabel(lang),
                    value = collageState.spacingPx,
                    range = 0f..48f,
                    sliderTag = "collage_spacing_slider",
                    onValueChange = { v -> onUpdateState { it.copy(spacingPx = v) } }
                )
                CollageCompactSlider(
                    label = AppStrings.collageMarginLabel(lang),
                    value = collageState.outerMarginPx,
                    range = 0f..64f,
                    sliderTag = "collage_margin_slider",
                    onValueChange = { v -> onUpdateState { it.copy(outerMarginPx = v) } }
                )
                CollageCompactSlider(
                    label = AppStrings.collageRadiusLabel(lang),
                    value = collageState.cornerRadiusPx,
                    range = 0f..48f,
                    sliderTag = "collage_radius_slider",
                    onValueChange = { v -> onUpdateState { it.copy(cornerRadiusPx = v) } }
                )
            }

            // Background Swatches
            CollageSectionTitle(AppStrings.collageBackgroundLabel(lang))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CollageBackground.entries.forEach { bg ->
                    val selected = collageState.background == bg
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(bg.colorArgb))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) AccentCyan else StudioBorder,
                                shape = CircleShape
                            )
                            .bounceClickable(pressedScale = 0.92f) {
                                onUpdateState { it.copy(background = bg) }
                            }
                            .testTag("collage_bg_${bg.id}")
                    )
                }
            }

            // Unified Film Look Strip
            CollageSectionTitle(AppStrings.collageLookLabel(lang))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                quickLooks.forEach { look ->
                    val selected = collageState.presetId == look.id
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AccentPurple.copy(alpha = 0.2f) else StudioCard)
                            .border(1.dp, if (selected) AccentPurple else StudioBorder, RoundedCornerShape(10.dp))
                            .bounceClickable(pressedScale = 0.94f) {
                                onUpdateState { it.copy(presetId = look.id) }
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("collage_look_${look.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = look.name,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Dual Action Buttons
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val canExport = collageState.uris.isNotEmpty() && !collageState.isExporting
                OutlinedButton(
                    onClick = {
                        val cells = List(collageState.template.cellCount) { idx ->
                            collageState.uris.getOrNull(idx)?.let { decodedBitmaps[it.toString()] }
                        }
                        val full = CollageRenderer.renderCollage(cells, collageState, maxLongEdgePx = 1920)
                        onEditInDarkroom(full)
                    },
                    enabled = canExport,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("collage_edit_darkroom_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        tint = if (canExport) AccentCyan else TextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.collageOpenInEditor(lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canExport) AccentCyan else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        val cells = List(collageState.template.cellCount) { idx ->
                            collageState.uris.getOrNull(idx)?.let { decodedBitmaps[it.toString()] }
                        }
                        val full = CollageRenderer.renderCollage(cells, collageState, maxLongEdgePx = 2048)
                        onSaveCollage(full)
                    },
                    enabled = canExport,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("collage_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SaveAlt,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.collageSaveButton(lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CollageSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun CollageCompactSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    sliderTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${value.roundToInt()}px",
                fontSize = 11.sp,
                color = AccentCyan,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AccentCyan,
                activeTrackColor = AccentCyan,
                inactiveTrackColor = StudioBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag(sliderTag)
        )
    }
}
