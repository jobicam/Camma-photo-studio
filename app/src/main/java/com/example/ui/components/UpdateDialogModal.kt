package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.BetaMilestone
import com.example.model.BetaReleaseSchedule
import com.example.model.UpdateStatus
import com.example.processing.AppUpdateChecker
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCheckerModal(
    updateStatus: UpdateStatus,
    lastCheckedMillis: Long,
    lang: AppLanguage = AppLanguage.SYSTEM,
    onCheckAgain: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onBeforeExternalLaunch: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val formattedTime = remember(lastCheckedMillis) {
        if (lastCheckedMillis <= 0L) {
            AppStrings.neverChecked(lang)
        } else {
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(lastCheckedMillis))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("update_checker_modal")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val badgeColor = when (updateStatus) {
                        is UpdateStatus.UpdateAvailable -> AccentAmber
                        is UpdateStatus.Error -> ErrorRed
                        else -> AccentCyan
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(badgeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        when (updateStatus) {
                            is UpdateStatus.Checking -> CircularProgressIndicator(
                                color = AccentCyan,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            is UpdateStatus.UpToDate -> Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = AppStrings.upToDateTitle(lang),
                                tint = AccentCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            is UpdateStatus.UpdateAvailable -> Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = AppStrings.updateAvailableTitle(lang),
                                tint = AccentAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            is UpdateStatus.Error -> Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = AppStrings.updateCheckFailedTitle(lang),
                                tint = ErrorRed,
                                modifier = Modifier.size(22.dp)
                            )
                            is UpdateStatus.Idle -> Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = AppStrings.checkForUpdates(lang),
                                tint = AccentCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = when (updateStatus) {
                                is UpdateStatus.Checking -> AppStrings.checkingForUpdates(lang)
                                is UpdateStatus.UpToDate -> AppStrings.upToDateTitle(lang)
                                is UpdateStatus.UpdateAvailable -> AppStrings.updateAvailableTitle(lang)
                                is UpdateStatus.Error -> AppStrings.updateCheckFailedTitle(lang)
                                is UpdateStatus.Idle -> AppStrings.checkForUpdates(lang)
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${AppStrings.lastCheckedLabel(lang)}: $formattedTime",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                val closeUpdateInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = onDismiss,
                    interactionSource = closeUpdateInteraction,
                    modifier = Modifier
                        .pressBounce(closeUpdateInteraction, pressedScale = 0.90f)
                        .testTag("close_update_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Installed Version & Result Details Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.installedVersionLabel(lang),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                }

                when (updateStatus) {
                    is UpdateStatus.UpToDate -> {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = updateStatus.sourceLabel,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    is UpdateStatus.UpdateAvailable -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.latestVersionLabel(lang),
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            val latestLabel = if (updateStatus.latestVersionCode > 0L) {
                                "v${updateStatus.latestVersionName} (Build ${updateStatus.latestVersionCode})"
                            } else {
                                "v${updateStatus.latestVersionName}"
                            }
                            Text(
                                text = latestLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentAmber
                            )
                        }
                        if (updateStatus.releaseNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = updateStatus.releaseNotes,
                                fontSize = 12.sp,
                                color = TextPrimary,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    is UpdateStatus.Error -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = updateStatus.message,
                            fontSize = 12.sp,
                            color = ErrorRed,
                            lineHeight = 17.sp
                        )
                    }
                    else -> {}
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("built_in_update_source_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppStrings.updateSourceLabel(lang),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppUpdateChecker.DEFAULT_UPDATE_FEED_URL.removePrefix("https://"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val customLinkEnabled = AppUpdateChecker.isCustomLinkEnabled()
                if (!customLinkEnabled) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.customLinkDisabledNote(lang),
                        fontSize = 10.sp,
                        color = TextSecondary,
                        lineHeight = 14.sp
                    )
                }
            }

            val customLinkEnabled = AppUpdateChecker.isCustomLinkEnabled()

            // Play-Compliant External Release Page CTA when available
            AnimatedVisibility(
                visible = updateStatus is UpdateStatus.UpdateAvailable,
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                if (updateStatus is UpdateStatus.UpdateAvailable) {
                    val resolvedReleaseUrl = AppUpdateChecker.resolveExternalReleaseUrl(updateStatus.downloadUrl)
                    val openBrowserAction = {
                        if (customLinkEnabled) {
                            try {
                                onBeforeExternalLaunch()
                                context.startActivity(
                                    AppUpdateChecker.createOpenReleasePageIntent(resolvedReleaseUrl)
                                )
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open update link", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    Column {
                        Spacer(modifier = Modifier.height(12.dp))

                        if (customLinkEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val openReleaseInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = openBrowserAction,
                                    interactionSource = openReleaseInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .pressBounce(openReleaseInteraction, pressedScale = 0.96f)
                                        .testTag("open_update_url_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.downloadUpdate(lang),
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                val copyInteraction = remember { MutableInteractionSource() }
                                OutlinedButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(resolvedReleaseUrl))
                                        Toast.makeText(context, AppStrings.linkCopiedToast(lang), Toast.LENGTH_SHORT).show()
                                    },
                                    interactionSource = copyInteraction,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .pressBounce(copyInteraction, pressedScale = 0.92f)
                                        .testTag("copy_update_url_button"),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = AppStrings.copyUpdateLinkLabel(lang),
                                        tint = AccentAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudioCard)
                                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .testTag("custom_link_disabled_banner"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppStrings.externalLinksDisabledInBeta1Note(lang),
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AppStrings.playCompliantUpdateHint(lang),
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            val upcomingMilestones = remember(updateStatus) {
                if (updateStatus is UpdateStatus.UpdateAvailable) {
                    emptyList()
                } else {
                    BetaReleaseSchedule.upcomingMilestones(
                        currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                        currentVersionName = BuildConfig.VERSION_NAME,
                        compareSemVer = AppUpdateChecker::compareSemanticVersions
                    )
                }
            }
            if (updateStatus !is UpdateStatus.UpdateAvailable &&
                (!BuildConfig.VERSION_NAME.contains("-") ||
                    BuildConfig.VERSION_NAME.contains("rc.", ignoreCase = true) ||
                    BuildConfig.VERSION_NAME.contains("beta.5", ignoreCase = true) ||
                    BuildConfig.VERSION_NAME.contains("beta.4", ignoreCase = true))
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                ActiveBetaReleaseCard(
                    lang = lang,
                    onClick = if (updateStatus !is UpdateStatus.Checking) onCheckAgain else null
                )
            }
            if (upcomingMilestones.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcomingMilestones.forEach { milestone ->
                        BetaMilestoneCard(
                            milestone = milestone,
                            lang = lang,
                            onClick = if (updateStatus !is UpdateStatus.Checking) onCheckAgain else null
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val whatsNewInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenWhatsNew()
                    },
                    interactionSource = whatsNewInteraction,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .pressBounce(whatsNewInteraction, pressedScale = 0.96f)
                        .testTag("open_whats_new_from_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.whatsNew(lang),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                val recheckInteraction = remember { MutableInteractionSource() }
                val canRecheck = updateStatus !is UpdateStatus.Checking
                Button(
                    onClick = onCheckAgain,
                    enabled = canRecheck,
                    interactionSource = recheckInteraction,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .pressBounce(recheckInteraction, pressedScale = 0.96f, enabled = canRecheck)
                        .testTag("recheck_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = AppStrings.checkAgain(lang),
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.checkAgain(lang),
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun Beta2ScheduleCard(
    lang: AppLanguage,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BetaMilestoneCard(
        milestone = BetaReleaseSchedule.BETA_2,
        lang = lang,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun BetaMilestoneCard(
    milestone: BetaMilestone,
    lang: AppLanguage,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val daysLeft = remember(milestone.id) { BetaReleaseSchedule.daysUntil(milestone) }
    val badgeColor = when {
        daysLeft <= 0L -> SuccessGreen
        milestone.id == "rc1" -> SuccessGreen
        milestone.id == "beta5" -> AccentCyan
        milestone.id == "beta4" -> AccentPurple
        milestone.id == "beta3" -> AccentCyan
        else -> AccentAmber
    }
    val cardModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(StudioCard)
        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
        .let { base ->
            if (onClick != null) {
                base.bounceClickable(
                    pressedScale = 0.98f,
                    onClick = onClick
                )
            } else {
                base
            }
        }
        .padding(12.dp)
        .testTag("${milestone.id}_schedule_card")

    Column(
        modifier = cardModifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = AppStrings.betaMilestoneTitle(milestone, lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = AppStrings.betaMilestoneDateLabel(milestone, lang),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeColor.copy(alpha = 0.16f))
                    .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = AppStrings.beta2CountdownBadge(daysLeft, lang),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Text(
            text = AppStrings.betaMilestoneSummary(milestone, lang),
            fontSize = 11.sp,
            color = TextSecondary,
            lineHeight = 15.sp
        )
    }
}

@Composable
fun ActiveBetaReleaseCard(
    lang: AppLanguage,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isStable100 = !BuildConfig.VERSION_NAME.contains("-")
    val isRc4 = !isStable100 && BuildConfig.VERSION_NAME.contains("rc.4", ignoreCase = true)
    val isRc3 = !isStable100 && !isRc4 && BuildConfig.VERSION_NAME.contains("rc.3", ignoreCase = true)
    val isRc2 = !isStable100 && !isRc4 && !isRc3 && BuildConfig.VERSION_NAME.contains("rc.2", ignoreCase = true)
    val isRc1 = !isStable100 && !isRc4 && !isRc3 && !isRc2 && BuildConfig.VERSION_NAME.contains("rc.", ignoreCase = true)
    val isBeta5 = !isStable100 && BuildConfig.VERSION_NAME.contains("beta.5", ignoreCase = true)
    val cardTag = when {
        isStable100 -> "stable100_active_release_card"
        isRc4 -> "rc4_active_release_card"
        isRc3 -> "rc3_active_release_card"
        isRc2 -> "rc2_active_release_card"
        isRc1 -> "rc1_active_release_card"
        isBeta5 -> "beta5_active_release_card"
        else -> "beta4_active_release_card"
    }
    val cardTitle = when {
        isStable100 -> AppStrings.stable100ActiveTitle(lang)
        isRc4 -> AppStrings.rc4ActiveTitle(lang)
        isRc3 -> AppStrings.rc3ActiveTitle(lang)
        isRc2 -> AppStrings.rc2ActiveTitle(lang)
        isRc1 -> AppStrings.rc1ActiveTitle(lang)
        isBeta5 -> AppStrings.beta5ActiveTitle(lang)
        else -> AppStrings.beta4ActiveTitle(lang)
    }
    val cardBadge = when {
        isStable100 -> AppStrings.stable100ActiveBadge(lang)
        isRc4 -> AppStrings.rc4ActiveBadge(lang)
        isRc3 -> AppStrings.rc3ActiveBadge(lang)
        isRc2 -> AppStrings.rc2ActiveBadge(lang)
        isRc1 -> AppStrings.rc1ActiveBadge(lang)
        isBeta5 -> AppStrings.beta5ActiveBadge(lang)
        else -> AppStrings.beta4ActiveBadge(lang)
    }
    val cardSummary = when {
        isStable100 -> AppStrings.stable100ActiveSummary(lang)
        isRc4 -> AppStrings.rc4ActiveSummary(lang)
        isRc3 -> AppStrings.rc3ActiveSummary(lang)
        isRc2 -> AppStrings.rc2ActiveSummary(lang)
        isRc1 -> AppStrings.rc1ActiveSummary(lang)
        isBeta5 -> AppStrings.beta5ActiveSummary(lang)
        else -> AppStrings.beta4ActiveSummary(lang)
    }
    val cardModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(StudioCard)
        .border(1.dp, SuccessGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
        .let { base ->
            if (onClick != null) {
                base.bounceClickable(
                    pressedScale = 0.98f,
                    onClick = onClick
                )
            } else {
                base
            }
        }
        .padding(12.dp)
        .testTag(cardTag)

    Column(
        modifier = cardModifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = cardTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SuccessGreen.copy(alpha = 0.16f))
                    .border(1.dp, SuccessGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = cardBadge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Text(
            text = cardSummary,
            fontSize = 11.sp,
            color = TextSecondary,
            lineHeight = 15.sp
        )
    }
}
