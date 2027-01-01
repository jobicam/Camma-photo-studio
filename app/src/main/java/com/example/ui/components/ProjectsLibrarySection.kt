package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.SavedProject
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSheetSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import java.io.File

private enum class ProjectFilterMode { ALL, SAVED, DRAFTS }

@Composable
fun ProjectsLibrarySection(
    projects: List<SavedProject>,
    lang: AppLanguage,
    onOpenProject: (SavedProject) -> Unit,
    onRenameProject: (String, String) -> Unit,
    onDuplicateProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onCopyRecipe: (SavedProject) -> Unit = {},
    onOpenCamera: (() -> Unit)? = null,
    onImportPhoto: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var renamingProject by remember { mutableStateOf<SavedProject?>(null) }
    var filterMode by remember { mutableStateOf(ProjectFilterMode.ALL) }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val isKhmer = AppStrings.isKhmer(lang)

    val filteredProjects = remember(projects, filterMode, searchQuery) {
        val trimmed = searchQuery.trim().lowercase()
        projects.filter { project ->
            val matchesFilter = when (filterMode) {
                ProjectFilterMode.ALL -> true
                ProjectFilterMode.SAVED -> !project.isAutoDraft
                ProjectFilterMode.DRAFTS -> project.isAutoDraft
            }
            val matchesQuery = trimmed.isEmpty() ||
                project.title.lowercase().contains(trimmed) ||
                project.activeLookLabel.lowercase().contains(trimmed)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("projects_library_section")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.projectsLibraryTitle(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.1.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = AppStrings.projectsLibrarySubtitle(lang),
                    fontSize = 11.sp,
                    color = TextSecondary.copy(alpha = 0.78f),
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (projects.size >= 2) {
                    IconButton(
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) searchQuery = ""
                        },
                        modifier = Modifier.testTag("projects_search_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (searchExpanded) AccentCyan.copy(alpha = 0.16f) else StudioCard)
                                .border(
                                    1.dp,
                                    if (searchExpanded) AccentCyan.copy(alpha = 0.48f) else StudioBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isKhmer) "ស្វែងរកគម្រោង" else "Search projects",
                                tint = if (searchExpanded) AccentCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (projects.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentCyan.copy(alpha = 0.14f))
                            .border(1.dp, AccentCyan.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${projects.size}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                    }
                }
            }
        }

        // Expandable search bar & filter chips when library has multiple items
        AnimatedVisibility(
            visible = projects.size >= 2 && searchExpanded,
            enter = fadeIn(tween(180)) + expandVertically(tween(200)),
            exit = fadeOut(tween(130)) + shrinkVertically(tween(170))
        ) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = AppStrings.cancel(lang),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = if (isKhmer) "ស្វែងរកតាមឈ្មោះ ឬ look..." else "Filter by title or look...",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = StudioCard,
                        unfocusedContainerColor = StudioCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("projects_search_input")
                )
            }
        }

        if (projects.size >= 2) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProjectFilterChip(
                    label = if (isKhmer) "ទាំងអស់" else "All",
                    selected = filterMode == ProjectFilterMode.ALL,
                    onClick = { filterMode = ProjectFilterMode.ALL },
                    testTag = "projects_filter_all"
                )
                ProjectFilterChip(
                    label = if (isKhmer) "បានរក្សាទុក" else "Saved",
                    selected = filterMode == ProjectFilterMode.SAVED,
                    onClick = { filterMode = ProjectFilterMode.SAVED },
                    testTag = "projects_filter_saved"
                )
                ProjectFilterChip(
                    label = if (isKhmer) "សេចក្តីព្រាង" else "Drafts",
                    selected = filterMode == ProjectFilterMode.DRAFTS,
                    onClick = { filterMode = ProjectFilterMode.DRAFTS },
                    accent = AccentAmber,
                    testTag = "projects_filter_drafts"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (projects.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .darkroomSurface(shape = RoundedCornerShape(18.dp))
                    .padding(16.dp)
                    .testTag("projects_empty_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(AccentCyan.copy(alpha = 0.14f))
                            .border(1.dp, AccentCyan.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.projectsEmptyTitle(lang),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = AppStrings.projectsEmptyDesc(lang),
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }

                if (onOpenCamera != null || onImportPhoto != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenCamera != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(AccentCyan.copy(alpha = 0.14f))
                                    .border(1.dp, AccentCyan.copy(alpha = 0.42f), RoundedCornerShape(11.dp))
                                    .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onOpenCamera)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("projects_empty_camera_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.openCameraAction(lang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (onImportPhoto != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(StudioSurfaceVariant)
                                    .border(1.dp, StudioBorder, RoundedCornerShape(11.dp))
                                    .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onImportPhoto)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("projects_empty_import_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.importPhoto(lang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else if (filteredProjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .darkroomSurface(shape = RoundedCornerShape(16.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isKhmer) "មិនមានគម្រោងត្រូវនឹងតម្រងនេះទេ" else "No projects match your current filter",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 6.dp)
            ) {
                items(filteredProjects, key = { it.id }) { project ->
                    SavedProjectCard(
                        project = project,
                        lang = lang,
                        onOpen = { onOpenProject(project) },
                        onRequestRename = { renamingProject = project },
                        onDuplicate = { onDuplicateProject(project.id) },
                        onDelete = { onDeleteProject(project.id) },
                        onCopyRecipe = { onCopyRecipe(project) }
                    )
                }
            }
        }
    }

    renamingProject?.let { target ->
        SaveProjectDialog(
            dialogTitle = AppStrings.renameProjectDialogTitle(lang),
            initialTitle = target.title,
            confirmLabel = AppStrings.done(lang),
            lang = lang,
            onConfirm = { newTitle ->
                onRenameProject(target.id, newTitle)
                renamingProject = null
            },
            onDismiss = { renamingProject = null }
        )
    }
}

@Composable
private fun ProjectFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = AccentCyan,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.16f) else StudioCard,
        animationSpec = tween(160),
        label = "project_chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.56f) else StudioBorder,
        animationSpec = tween(160),
        label = "project_chip_border"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else TextSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SavedProjectCard(
    project: SavedProject,
    lang: AppLanguage,
    onOpen: () -> Unit,
    onRequestRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onCopyRecipe: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }
    val relTime = remember(project.updatedAtMillis, lang) {
        AppStrings.formatRelativeSessionTime(
            editedAtMillis = project.updatedAtMillis,
            nowMillis = System.currentTimeMillis(),
            lang = lang
        )
    }

    Column(
        modifier = Modifier
            .width(194.dp)
            .darkroomSurface(
                shape = RoundedCornerShape(18.dp),
                borderColor = if (project.isAutoDraft) AccentAmber.copy(alpha = 0.48f) else StudioBorder
            )
            .bounceClickable(pressedScale = 0.96f, haptic = true, onClick = onOpen)
            .padding(10.dp)
            .testTag("project_card_${project.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioBackground)
        ) {
            AsyncImage(
                model = File(project.thumbnailPath),
                contentDescription = project.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(
                        0.75.dp,
                        if (project.isAutoDraft) AccentAmber.copy(alpha = 0.65f) else AccentCyan.copy(alpha = 0.55f),
                        RoundedCornerShape(7.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (project.isAutoDraft) AppStrings.autoDraftBadge(lang) else AppStrings.savedProjectBadge(lang),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (project.isAutoDraft) AccentAmber else AccentCyan
                )
            }

            if (relTime.isNotEmpty()) {
                Text(
                    text = relTime,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                )
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("project_menu_${project.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.58f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = AppStrings.moreOptions(lang),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(StudioCardElevated)
                        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text(AppStrings.projectRenameLabel(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onRequestRename()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(17.dp))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.recipeCopyLabel(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onCopyRecipe()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(17.dp))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.projectDuplicateLabel(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onDuplicate()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(17.dp))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.deleteItemLabel(lang), color = ErrorRed, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(17.dp))
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = project.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
        Text(
            text = project.activeLookLabel,
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp
        )
    }
}

@Composable
fun SaveProjectDialog(
    dialogTitle: String,
    initialTitle: String,
    confirmLabel: String,
    lang: AppLanguage,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSheetSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = dialogTitle,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 24.sp
            )
        },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(48) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = AppStrings.saveProjectPlaceholder(lang),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = StudioCard,
                    unfocusedContainerColor = StudioCard
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_project_title_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onConfirm(clean)
                    }
                },
                enabled = title.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_project_confirm_button")
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(lang), color = TextSecondary)
            }
        }
    )
}
