package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CustomCropRatio
import com.example.model.RecipePasteOptions
import com.example.processing.PresetPackPreview
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSheetSurface
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings

@Composable
fun PasteRecipeDialog(
    sourceLabel: String,
    lang: AppLanguage,
    onApply: (RecipePasteOptions) -> Unit,
    onDismiss: () -> Unit
) {
    var includeAdjustments by remember { mutableStateOf(true) }
    var includeFilterLut by remember { mutableStateOf(true) }
    var includeGradeCurvesHsl by remember { mutableStateOf(true) }
    var includeFramesStamps by remember { mutableStateOf(false) }

    val hasSelection = includeAdjustments || includeFilterLut || includeGradeCurvesHsl || includeFramesStamps

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSheetSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = AppStrings.recipePasteDialogTitle(lang),
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (sourceLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sourceLabel,
                        color = AccentCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PasteOptionRow(
                    label = AppStrings.recipePasteAdjustments(lang),
                    checked = includeAdjustments,
                    testTag = "paste_option_adjustments",
                    onToggle = { includeAdjustments = !includeAdjustments }
                )
                PasteOptionRow(
                    label = AppStrings.recipePasteFilterLut(lang),
                    checked = includeFilterLut,
                    testTag = "paste_option_filter_lut",
                    onToggle = { includeFilterLut = !includeFilterLut }
                )
                PasteOptionRow(
                    label = AppStrings.recipePasteColorGrade(lang),
                    checked = includeGradeCurvesHsl,
                    testTag = "paste_option_color_grade",
                    onToggle = { includeGradeCurvesHsl = !includeGradeCurvesHsl }
                )
                PasteOptionRow(
                    label = AppStrings.recipePasteFramesStamps(lang),
                    checked = includeFramesStamps,
                    testTag = "paste_option_frames_stamps",
                    onToggle = { includeFramesStamps = !includeFramesStamps }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        RecipePasteOptions(
                            includeAdjustments = includeAdjustments,
                            includeFilterAndLut = includeFilterLut,
                            includeColorGradeCurvesHsl = includeGradeCurvesHsl,
                            includeFrameStampWatermark = includeFramesStamps
                        )
                    )
                },
                enabled = hasSelection,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color.Black
                ),
                modifier = Modifier.testTag("confirm_paste_recipe_button")
            ) {
                Text(AppStrings.recipePasteApply(lang), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_paste_recipe_button")
            ) {
                Text(AppStrings.cancel(lang), color = TextSecondary)
            }
        }
    )
}

@Composable
private fun PasteOptionRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (checked) AccentCyan.copy(alpha = 0.08f) else StudioCard)
            .border(
                width = 1.dp,
                color = if (checked) AccentCyan.copy(alpha = 0.45f) else StudioBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = AccentCyan,
                checkmarkColor = Color.Black,
                uncheckedColor = TextSecondary
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (checked) TextPrimary else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun PresetPackImportDialog(
    preview: PresetPackPreview,
    lang: AppLanguage,
    onImportKeepBoth: () -> Unit,
    onImportSkipDuplicates: () -> Unit,
    onDismiss: () -> Unit
) {
    val dupList = preview.duplicateNames.take(5).joinToString(", ")
    val extraCount = (preview.duplicateNames.size - 5).coerceAtLeast(0)
    val dupSummary = if (extraCount > 0) "$dupList (+$extraCount)" else dupList

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSheetSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = AppStrings.presetPackImportDialogTitle(lang),
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = AppStrings.presetPackImportCountLine(
                        packName = preview.pack.packName,
                        count = preview.totalCount,
                        lang = lang
                    ),
                    color = AccentCyan,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = AppStrings.presetPackImportDuplicatesLine(
                        dupCount = preview.duplicateNames.size,
                        dupSummary = dupSummary,
                        lang = lang
                    ),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onImportSkipDuplicates,
                    modifier = Modifier.testTag("pack_import_skip_dupes_button")
                ) {
                    Text(AppStrings.presetPackImportSkipDupes(lang), color = AccentAmber, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onImportKeepBoth,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                    modifier = Modifier.testTag("pack_import_keep_both_button")
                ) {
                    Text(AppStrings.presetPackImportKeepBoth(lang), fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(lang), color = TextSecondary)
            }
        }
    )
}

@Composable
fun CustomCropRatioDialog(
    lang: AppLanguage,
    onSave: (CustomCropRatio) -> Unit,
    onDismiss: () -> Unit
) {
    var widthInput by remember { mutableStateOf("4") }
    var heightInput by remember { mutableStateOf("3") }

    val parsedW = widthInput.trim().toFloatOrNull()
    val parsedH = heightInput.trim().toFloatOrNull()
    val candidate = if (parsedW != null && parsedH != null) CustomCropRatio(parsedW, parsedH) else null
    val isValid = candidate?.isValid == true

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSheetSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = AppStrings.customRatioDialogTitle(lang),
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = widthInput,
                        onValueChange = { widthInput = it.take(5) },
                        label = { Text(AppStrings.customRatioWidthLabel(lang), fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = AccentCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_ratio_width_input")
                    )
                    Text(":", color = TextSecondary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it.take(5) },
                        label = { Text(AppStrings.customRatioHeightLabel(lang), fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = AccentCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_ratio_height_input")
                    )
                }
                if (!isValid) {
                    Text(
                        text = AppStrings.customRatioErrorRange(lang),
                        color = ErrorRed,
                        fontSize = 11.sp
                    )
                } else {
                    Text(
                        text = AppStrings.customRatioPreviewLabel(candidate?.label.orEmpty(), lang),
                        fontFamily = MonoFontFamily,
                        color = AccentCyan,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { candidate?.let(onSave) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_custom_ratio_button")
            ) {
                Text(AppStrings.customRatioSaveApply(lang), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(lang), color = TextSecondary)
            }
        }
    )
}
