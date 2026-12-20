package com.example.model

import android.graphics.Color
import android.net.Uri

/**
 * Normalized cell rectangle inside a collage canvas (coordinates in 0f..1f).
 */
data class CollageSlot(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/**
 * Curated multi-photo grid templates for Camma Collage & Grid Studio.
 */
enum class CollageTemplate(
    val id: String,
    val shortLabel: String,
    val slots: List<CollageSlot>
) {
    TWO_SIDE_BY_SIDE(
        id = "two_side",
        shortLabel = "1×2",
        slots = listOf(
            CollageSlot(0f, 0f, 0.5f, 1f),
            CollageSlot(0.5f, 0f, 1f, 1f)
        )
    ),
    TWO_STACKED(
        id = "two_stacked",
        shortLabel = "2×1",
        slots = listOf(
            CollageSlot(0f, 0f, 1f, 0.5f),
            CollageSlot(0f, 0.5f, 1f, 1f)
        )
    ),
    THREE_HERO_LEFT(
        id = "three_hero_left",
        shortLabel = "1+2",
        slots = listOf(
            CollageSlot(0f, 0f, 0.56f, 1f),
            CollageSlot(0.56f, 0f, 1f, 0.5f),
            CollageSlot(0.56f, 0.5f, 1f, 1f)
        )
    ),
    THREE_TRIPTYCH(
        id = "three_triptych",
        shortLabel = "1×3",
        slots = listOf(
            CollageSlot(0f, 0f, 1f / 3f, 1f),
            CollageSlot(1f / 3f, 0f, 2f / 3f, 1f),
            CollageSlot(2f / 3f, 0f, 1f, 1f)
        )
    ),
    FOUR_GRID(
        id = "four_grid",
        shortLabel = "2×2",
        slots = listOf(
            CollageSlot(0f, 0f, 0.5f, 0.5f),
            CollageSlot(0.5f, 0f, 1f, 0.5f),
            CollageSlot(0f, 0.5f, 0.5f, 1f),
            CollageSlot(0.5f, 0.5f, 1f, 1f)
        )
    ),
    FOUR_EDITORIAL(
        id = "four_editorial",
        shortLabel = "1+3",
        slots = listOf(
            CollageSlot(0f, 0f, 1f, 0.62f),
            CollageSlot(0f, 0.62f, 1f / 3f, 1f),
            CollageSlot(1f / 3f, 0.62f, 2f / 3f, 1f),
            CollageSlot(2f / 3f, 0.62f, 1f, 1f)
        )
    ),
    SIX_CONTACT_SHEET(
        id = "six_contact",
        shortLabel = "2×3",
        slots = listOf(
            CollageSlot(0f, 0f, 0.5f, 1f / 3f),
            CollageSlot(0.5f, 0f, 1f, 1f / 3f),
            CollageSlot(0f, 1f / 3f, 0.5f, 2f / 3f),
            CollageSlot(0.5f, 1f / 3f, 1f, 2f / 3f),
            CollageSlot(0f, 2f / 3f, 0.5f, 1f),
            CollageSlot(0.5f, 2f / 3f, 1f, 1f)
        )
    );

    val cellCount: Int get() = slots.size
}

enum class CollageAspectRatio(val label: String, val ratio: Float) {
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    STANDARD_3_4("3:4", 3f / 4f),
    STORY_9_16("9:16", 9f / 16f),
    LANDSCAPE_16_9("16:9", 16f / 9f)
}

/**
 * Interactive zoom and normalized pan transform for an individual collage cell.
 */
data class CollageTileTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
) {
    val isDefault: Boolean
        get() = kotlin.math.abs(scale - 1f) < 0.01f &&
            kotlin.math.abs(offsetX) < 0.005f &&
            kotlin.math.abs(offsetY) < 0.005f

    fun clamped(): CollageTileTransform = copy(
        scale = scale.coerceIn(1f, 4f),
        offsetX = offsetX.coerceIn(-1f, 1f),
        offsetY = offsetY.coerceIn(-1f, 1f)
    )
}

enum class CollageBorderStyle(val id: String) {
    NONE("none"),
    HAIRLINE("hairline"),
    GALLERY_FRAME("gallery")
}

enum class CollageBackground(
    val id: String,
    val colorArgb: Int,
    val isLight: Boolean,
    val gradientEndArgb: Int? = null
) {
    OBSIDIAN("obsidian", Color.rgb(16, 17, 22), false),
    PURE_WHITE("white", Color.rgb(248, 248, 246), true),
    WARM_CREAM("cream", Color.rgb(242, 236, 224), true),
    SLATE("slate", Color.rgb(34, 40, 52), false),
    ROSE_MIST("rose", Color.rgb(238, 224, 226), true),
    MIDNIGHT_AURORA("aurora", Color.rgb(13, 27, 46), false, Color.rgb(34, 62, 78)),
    WARM_SUNSET("sunset", Color.rgb(252, 214, 176), true, Color.rgb(236, 164, 152)),
    LINEN_FADE("linen", Color.rgb(247, 244, 238), true, Color.rgb(218, 210, 196)),
    COOL_SLATE("cool_slate", Color.rgb(26, 32, 48), false, Color.rgb(66, 78, 108))
}

data class CollageState(
    val uris: List<Uri> = emptyList(),
    val template: CollageTemplate = CollageTemplate.FOUR_GRID,
    val aspectRatio: CollageAspectRatio = CollageAspectRatio.SQUARE,
    val spacingPx: Float = 14f,
    val outerMarginPx: Float = 20f,
    val cornerRadiusPx: Float = 12f,
    val background: CollageBackground = CollageBackground.OBSIDIAN,
    val borderStyle: CollageBorderStyle = CollageBorderStyle.NONE,
    val fitInside: Boolean = false,
    val presetId: String = FilterPresets.NONE.id,
    val selectedCellIndex: Int? = null,
    val isTileAdjustMode: Boolean = false,
    val tileTransforms: Map<Int, CollageTileTransform> = emptyMap(),
    val showDateStamp: Boolean = false,
    val captionText: String = "",
    val isExporting: Boolean = false,
    val statusMessage: String? = null
) {
    val activePreset: FilterPreset
        get() = FilterPresets.ALL_PRESETS.firstOrNull { it.id == presetId } ?: FilterPresets.NONE

    fun transformFor(index: Int): CollageTileTransform =
        tileTransforms[index]?.clamped() ?: CollageTileTransform()
}
