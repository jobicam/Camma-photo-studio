package com.example.model

enum class AdjustCategory(val label: String) {
    LIGHT("Light"),
    COLOR("Color"),
    DETAIL("Detail"),
    EFFECTS("Effects")
}

enum class MotionBlurTarget {
    SCENE,
    BACKGROUND,
    SUBJECT
}

enum class BlurMaskShape {
    RADIAL,
    LINEAR
}

data class AdjustmentState(
    // Light
    val exposure: Float = 0f,       // -100f to 100f
    val contrast: Float = 0f,       // -100f to 100f
    val highlights: Float = 0f,     // -100f to 100f
    val shadows: Float = 0f,        // -100f to 100f
    val whites: Float = 0f,         // -100f to 100f
    val blacks: Float = 0f,         // -100f to 100f

    // Color
    val temperature: Float = 0f,    // -100f (Cool) to 100f (Warm)
    val tint: Float = 0f,           // -100f (Green) to 100f (Magenta)
    val saturation: Float = 0f,     // -100f to 100f
    val vibrance: Float = 0f,       // -100f to 100f

    // Effects & Detail
    val clarity: Float = 0f,        // -100f to 100f
    val sharpness: Float = 0f,      // 0f to 100f
    val backgroundBlur: Float = 0f, // 0f to 100f (Depth Lens Blur)
    val lensBokehBloom: Float = 25f,// 0f to 100f (Specular bokeh glow)
    val blurFocusRadius: Float = 0.32f, // 0.15f to 0.70f
    val blurFocusX: Float = 0.50f,      // 0f to 1f
    val blurFocusY: Float = 0.42f,      // 0f to 1f
    val blurMaskShape: BlurMaskShape = BlurMaskShape.RADIAL,
    val blurMaskAngle: Float = 0f,      // -90f to 90f degrees (Linear band tilt)
    val blurMaskFeather: Float = 0.50f, // 0.1f to 1.0f transition softness
    val blurProtectSubject: Boolean = true,
    val motionBlurTarget: MotionBlurTarget = MotionBlurTarget.BACKGROUND,
    val motionBlurIntensity: Float = 0f, // 0f to 100f
    val motionBlurAngle: Float = 0f,     // 0f to 360f
    val softGlow: Float = 0f,       // 0f to 100f
    val filmHalation: Float = 0f,   // 0f to 100f (Red-amber 35mm highlight bloom)
    val lensFlareStreak: Float = 0f,// 0f to 100f (Anamorphic horizontal specular flare)
    val vignette: Float = 0f,       // -100f (White) to 100f (Dark)
    val grain: Float = 0f,          // 0f to 100f
    val fade: Float = 0f            // 0f to 100f
) {
    val isDefault: Boolean
        get() = exposure == 0f && contrast == 0f && highlights == 0f && shadows == 0f &&
                whites == 0f && blacks == 0f && temperature == 0f && tint == 0f &&
                saturation == 0f && vibrance == 0f && clarity == 0f && sharpness == 0f &&
                backgroundBlur == 0f && motionBlurIntensity == 0f &&
                softGlow == 0f && filmHalation == 0f && lensFlareStreak == 0f &&
                vignette == 0f && grain == 0f && fade == 0f
}
