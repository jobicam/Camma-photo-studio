package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.LegalNoticeCategory
import com.example.model.LicenseFilterOption
import com.example.model.OpenSourceDependencyScope
import com.example.model.OpenSourceLicenseCatalog
import com.example.model.OpenSourceLicenseEntry
import com.example.model.OpenSourceLicenseType
import com.example.model.ReleaseReadinessCatalog
import com.example.model.ReleaseReadinessCheck
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings

enum class LicensesSheetTab {
    OPEN_SOURCE,
    LEGAL_LAWS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenSourceAndLegalSheet(
    lang: AppLanguage = AppLanguage.SYSTEM,
    initialTab: LicensesSheetTab = LicensesSheetTab.OPEN_SOURCE,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LicenseFilterOption.ALL) }
    var expandedEntryId by remember { mutableStateOf<String?>(null) }
    var copiedEntryId by remember { mutableStateOf<String?>(null) }

    val clipboardManager = LocalClipboardManager.current
    val filteredEntries = remember(searchQuery, selectedFilter) {
        OpenSourceLicenseCatalog.filter(searchQuery, selectedFilter)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .fillMaxHeight(0.88f)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .testTag("licenses_sheet_root")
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(AccentCyan.copy(alpha = 0.24f), AccentPurple.copy(alpha = 0.22f))
                                    )
                                )
                                .border(1.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = AppStrings.licensesSheetTitle(lang),
                                tint = AccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.licensesSheetTitle(lang),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = AppStrings.licensesSheetSubtitle(lang),
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val closeInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onDismiss,
                        interactionSource = closeInteraction,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .pressBounce(closeInteraction, pressedScale = 0.90f)
                            .testTag("close_licenses_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Proprietary App Ownership Summary Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(StudioCard, AccentAmber.copy(alpha = 0.10f))
                            )
                        )
                        .border(1.dp, AccentAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Camma Photo Studio · v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = AppStrings.proprietaryAppSub(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentAmber.copy(alpha = 0.16f))
                            .border(1.dp, AccentAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = AppStrings.proprietaryRightsBadge(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentAmber,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Segmented Tab Switcher (Open-Source Licenses vs Legal & Compliance)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioBackground)
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LicensesSheetTabButton(
                        label = AppStrings.licensesTabOss(lang),
                        countBadge = "${OpenSourceLicenseCatalog.ENTRIES.size}",
                        selected = selectedTab == LicensesSheetTab.OPEN_SOURCE,
                        accentColor = AccentCyan,
                        testTag = "licenses_tab_oss",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = LicensesSheetTab.OPEN_SOURCE }
                    )
                    LicensesSheetTabButton(
                        label = AppStrings.licensesTabLegal(lang),
                        countBadge = "${LegalNoticeCategory.entries.size}",
                        selected = selectedTab == LicensesSheetTab.LEGAL_LAWS,
                        accentColor = AccentAmber,
                        testTag = "licenses_tab_legal",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = LicensesSheetTab.LEGAL_LAWS }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == LicensesSheetTab.OPEN_SOURCE) {
                    // Search bar + filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = AppStrings.searchLicensesPlaceholder(lang),
                                    fontSize = 12.sp,
                                    color = TextDisabled
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 13.sp
                                ),
                                cursorBrush = SolidColor(AccentCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("license_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("license_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LicenseFilterOption.entries.forEach { option ->
                            val isSelected = selectedFilter == option
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) AccentCyan else StudioCard,
                                animationSpec = tween(160),
                                label = "lic_filter_bg_${option.name}"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = if (isSelected) AccentCyan else StudioBorder,
                                animationSpec = tween(160),
                                label = "lic_filter_border_${option.name}"
                            )
                            val filterTag = when (option) {
                                LicenseFilterOption.ALL -> "license_filter_all"
                                LicenseFilterOption.APACHE_2 -> "license_filter_apache"
                                LicenseFilterOption.MIT -> "license_filter_mit"
                                LicenseFilterOption.FONT_OFL -> "license_filter_ofl"
                                LicenseFilterOption.TESTING -> "license_filter_testing"
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bgColor)
                                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                    .clickable { selectedFilter = option }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag(filterTag),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = AppStrings.licenseFilterLabel(option, lang),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.Black else TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("licenses_oss_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        if (filteredEntries.isEmpty()) {
                            item(key = "empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(StudioCard)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = AppStrings.noLicensesMatch(lang),
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        } else {
                            items(filteredEntries, key = { it.id }) { entry ->
                                val isExpanded = expandedEntryId == entry.id
                                OpenSourceLicenseCard(
                                    entry = entry,
                                    lang = lang,
                                    expanded = isExpanded,
                                    copied = copiedEntryId == entry.id,
                                    onToggleExpand = {
                                        expandedEntryId = if (isExpanded) null else entry.id
                                    },
                                    onCopyNotice = {
                                        val payload = buildString {
                                            appendLine("${entry.name} (${entry.versionNote})")
                                            appendLine(entry.copyrightNotice)
                                            appendLine("License: ${entry.licenseType.spdxId}")
                                            appendLine()
                                            append(entry.licenseType.fullLicenseText)
                                        }
                                        clipboardManager.setText(AnnotatedString(payload))
                                        copiedEntryId = entry.id
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("licenses_legal_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        item(key = "legal_intro") {
                            Text(
                                text = AppStrings.legalComplianceIntro(lang),
                                fontSize = 12.sp,
                                color = TextSecondary,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            )
                        }
                        items(LegalNoticeCategory.entries, key = { it.name }) { category ->
                            LegalComplianceCard(
                                category = category,
                                lang = lang
                            )
                        }
                        item(key = "play_readiness_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SuccessGreen.copy(alpha = 0.10f))
                                    .border(1.dp, SuccessGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("play_readiness_section"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.playReadinessSectionHeader(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SuccessGreen.copy(alpha = 0.18f))
                                        .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = AppStrings.playReadinessPassBadge(lang),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        items(ReleaseReadinessCatalog.CHECKS, key = { "readiness_${it.id}" }) { check ->
                            PlayReadinessCard(
                                check = check,
                                lang = lang
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LicensesSheetTabButton(
    label: String,
    countBadge: String,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(180),
        label = "tab_bg_$testTag"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = tween(180),
        label = "tab_border_$testTag"
    )
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) accentColor else StudioSurfaceVariant)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = countBadge,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.Black else TextSecondary
            )
        }
    }
}

@Composable
private fun OpenSourceLicenseCard(
    entry: OpenSourceLicenseEntry,
    lang: AppLanguage,
    expanded: Boolean,
    copied: Boolean,
    onToggleExpand: () -> Unit,
    onCopyNotice: () -> Unit
) {
    val isKhmer = AppStrings.isKhmer(lang)
    val badgeColor = when (entry.licenseType) {
        OpenSourceLicenseType.APACHE_2 -> AccentCyan
        OpenSourceLicenseType.MIT -> AccentPurple
        OpenSourceLicenseType.SIL_OFL_1_1 -> SuccessGreen
        OpenSourceLicenseType.EPL_1 -> AccentAmber
    }
    val scopeColor = when (entry.scope) {
        OpenSourceDependencyScope.RUNTIME -> SuccessGreen
        OpenSourceDependencyScope.FONT_ASSET -> AccentPurple
        OpenSourceDependencyScope.TESTING -> TextSecondary
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200),
        label = "lic_chevron_${entry.id}"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioCard)
            .border(
                width = 1.dp,
                color = if (expanded) badgeColor.copy(alpha = 0.45f) else StudioBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onToggleExpand)
            .padding(14.dp)
            .testTag("license_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${entry.organization} · ${entry.versionNote}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.42f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = entry.licenseType.shortLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) AppStrings.hideFullLicense(lang) else AppStrings.viewFullLicense(lang),
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isKhmer) entry.purposeKm else entry.purposeEn,
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.licenseScopeLabel(entry.scope, lang),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = scopeColor
            )
            Text(
                text = if (expanded) AppStrings.hideFullLicense(lang) else AppStrings.viewFullLicense(lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = badgeColor
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
        ) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPDX: ${entry.licenseType.spdxId}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeColor
                    )
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (copied) SuccessGreen.copy(alpha = 0.18f) else StudioSurfaceVariant)
                            .border(
                                1.dp,
                                if (copied) SuccessGreen.copy(alpha = 0.5f) else StudioBorder,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable(onClick = onCopyNotice)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("license_copy_${entry.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = AppStrings.copyLicenseNotice(lang),
                            tint = if (copied) SuccessGreen else AccentCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (copied) AppStrings.copiedLicenseNotice(lang) else AppStrings.copyLicenseNotice(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (copied) SuccessGreen else TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioBackground)
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${entry.copyrightNotice} · SPDX: ${entry.licenseType.spdxId}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = entry.licenseType.fullLicenseText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalComplianceCard(
    category: LegalNoticeCategory,
    lang: AppLanguage
) {
    val (icon: ImageVector, accentColor: Color) = when (category) {
        LegalNoticeCategory.PROPRIETARY_APP -> Icons.Default.Shield to AccentCyan
        LegalNoticeCategory.PRIVACY_BIOMETRICS -> Icons.Default.Security to SuccessGreen
        LegalNoticeCategory.CAMERA_EXPORT_CONSENT -> Icons.Default.CameraAlt to AccentAmber
        LegalNoticeCategory.TRADEMARK_WARRANTY -> Icons.Default.VerifiedUser to AccentPurple
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioCard)
            .border(1.dp, accentColor.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("legal_notice_${category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                SettingsIconBadge(icon = icon, tint = accentColor)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = AppStrings.legalNoticeTitle(category, lang),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = AppStrings.legalNoticeBadge(category, lang),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = AppStrings.legalNoticeBody(category, lang),
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioBackground.copy(alpha = 0.78f))
                .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = AppStrings.legalNoticeLawNote(category, lang),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun PlayReadinessCard(
    check: ReleaseReadinessCheck,
    lang: AppLanguage
) {
    val isKhmer = AppStrings.isKhmer(lang)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioCard)
            .border(1.dp, SuccessGreen.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("play_readiness_${check.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isKhmer) check.titleKm else check.titleEn,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(SuccessGreen.copy(alpha = 0.14f))
                    .border(1.dp, SuccessGreen.copy(alpha = 0.38f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = AppStrings.playReadinessPassBadge(lang),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isKhmer) check.detailKm else check.detailEn,
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = check.policyRef,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = AccentCyan
        )
    }
}
