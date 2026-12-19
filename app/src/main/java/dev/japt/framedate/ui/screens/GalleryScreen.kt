package dev.japt.framedate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import dev.japt.framedate.R
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.MetadataHealthAnalyzer
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.domain.model.MediaKind
import dev.japt.framedate.ui.BrowseTab
import dev.japt.framedate.ui.FileViewMode
import dev.japt.framedate.ui.FolderSummary
import dev.japt.framedate.ui.MediaFilter
import dev.japt.framedate.ui.FrameDateUiState
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JaptWordmark
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder
import java.util.Locale

private val OneUiGroupRadius = JaptTokens.CardRadius

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    uiState: FrameDateUiState,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onTabChange: (BrowseTab) -> Unit,
    onToggleViewMode: () -> Unit,
    onFilterChange: (MediaFilter) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenFolder: (String) -> Unit,
    onCloseFolder: () -> Unit,
    onEditEntireFolder: (String) -> Unit,
    onToggleSelect: (Long) -> Unit,
    onInspectFile: (MediaItem) -> Unit,
    onSelectGroup: (Collection<Long>) -> Unit,
    onSelectAllVisible: () -> Unit,
    onClearSelection: () -> Unit,
    onOpenEditor: () -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    onUndoLastBatch: () -> Unit,
    onDismissUndo: () -> Unit
) {
    val context = LocalContext.current
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }

    val openedFolder = uiState.openedFolderPath
    val isInsideFolder = openedFolder != null
    val hasSelection = uiState.selectedIds.isNotEmpty()
    var showImportSheet by remember { mutableStateOf(false) }
    val searchExpanded = uiState.isSearchOpen
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (hasSelection) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    navigationIcon = {
                        IconButton(onClick = onClearSelection) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar selección")
                        }
                    },
                    title = {
                        Text(
                            text = if (uiState.selectedIds.size == 1) "1 seleccionado" else "${uiState.selectedIds.size} seleccionados",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        IconButton(onClick = onSelectAllVisible) {
                            Icon(Icons.Default.SelectAll, contentDescription = "Seleccionar todo")
                        }
                    }
                )
            } else {
                // One UI signature collapsing LargeTopAppBar (brings content into one-handed reach)
                LargeTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        if (isInsideFolder) {
                            IconButton(onClick = onCloseFolder) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver a carpetas"
                                )
                            }
                        }
                    },
                    title = {
                        Column {
                            if (!isInsideFolder && uiState.browseTab == BrowseTab.FOLDERS) {
                                JaptWordmark(text = "FRAMEDATE", fontSizeSp = 26f)
                            } else {
                                Text(
                                    text = if (isInsideFolder) openedFolder.substringAfterLast('/') else "Archivos",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val subtitle = when {
                                isInsideFolder -> "/$openedFolder"
                                uiState.hasGalleryPermission && uiState.browseTab == BrowseTab.FOLDERS ->
                                    "${uiState.folders.size} carpetas · ${uiState.kindFilteredMedia.size} archivos"
                                uiState.hasGalleryPermission ->
                                    "${uiState.visibleFiles.size} archivos multimedia"
                                else -> "JAPT // BATCH METADATA"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (uiState.hasGalleryPermission) {
                            IconButton(onClick = onToggleSearch) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = if (searchExpanded) "Cerrar búsqueda" else "Buscar"
                                )
                            }
                            if (uiState.browseTab == BrowseTab.FILES || isInsideFolder) {
                                IconButton(onClick = onSelectAllVisible) {
                                    Icon(Icons.Default.SelectAll, contentDescription = "Seleccionar todo")
                                }
                                IconButton(onClick = onToggleViewMode) {
                                    Icon(
                                        imageVector = if (uiState.fileViewMode == FileViewMode.LIST) {
                                            Icons.Default.GridView
                                        } else {
                                            Icons.AutoMirrored.Filled.ViewList
                                        },
                                        contentDescription = "Cambiar vista"
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Expandable One UI Pill Search Bar
                AnimatedVisibility(visible = searchExpanded && uiState.hasGalleryPermission) {
                    OneUiSearchPill(
                        query = uiState.searchQuery,
                        placeholder = if (uiState.browseTab == BrowseTab.FOLDERS && !isInsideFolder) {
                            "Buscar carpetas o rutas..."
                        } else {
                            "Buscar archivos o rutas..."
                        },
                        onQueryChange = onSearchQueryChange
                    )
                }

                if (!uiState.hasGalleryPermission) {
                    PermissionPlaceholder(
                        onRequestPermission = onRequestPermission,
                        onImportFolder = onImportFolder,
                        onImportFiles = onImportFiles
                    )
                } else {
                    // Android 14+ partial gallery access notice with 1-tap Manage button
                    if (uiState.hasPartialGalleryAccess && !isInsideFolder) {
                        Surface(
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.partial_access_notice),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onRequestPermission) {
                                    Text(stringResource(R.string.partial_access_manage), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Undo last batch banner (when an overwrite snapshot is available)
                    val undoSnap = uiState.lastUndoSnapshot
                    if (undoSnap != null && !isInsideFolder) {
                        Surface(
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Último lote (${undoSnap.summaryLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onUndoLastBatch,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("Deshacer", fontWeight = FontWeight.SemiBold)
                                }
                                IconButton(onClick = onDismissUndo, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Descartar historial",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Compact filter row + 1-tap Edit Folder pill when inside a folder
                    val issueCount = remember(uiState.allMedia) {
                        uiState.allMedia.count { MetadataHealthAnalyzer.analyze(it) != null }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaFilter.entries.forEach { filter ->
                            val chipLabel = if (filter == MediaFilter.ISSUES && issueCount > 0) {
                                "${filter.label} ($issueCount)"
                            } else {
                                filter.label
                            }
                            FilterChip(
                                selected = uiState.filter == filter,
                                onClick = { onFilterChange(filter) },
                                label = { Text(chipLabel, maxLines = 1, softWrap = false) },
                                shape = RoundedCornerShape(JaptTokens.ControlRadius)
                            )
                        }
                        if (isInsideFolder && uiState.visibleFiles.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            FilledTonalButton(
                                onClick = { onEditEntireFolder(openedFolder) },
                                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditCalendar,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Editar los ${uiState.visibleFiles.size}")
                            }
                        }
                    }

                    // Contextual explanation when "Revisar" health filter is active
                    if (uiState.filter == MediaFilter.ISSUES) {
                        Surface(
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (issueCount > 0) {
                                        "Detectamos fechas futuras, sin fecha válida o que no coinciden con el nombre del archivo."
                                    } else {
                                        "¡Todo en orden! Todas tus fotos y videos tienen fechas consistentes."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    when {
                        uiState.isLoadingGallery -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }

                        uiState.browseTab == BrowseTab.FOLDERS && !isInsideFolder -> {
                            OneUiFoldersGroupedList(
                                folders = uiState.folders,
                                imageLoader = imageLoader,
                                onOpenFolder = onOpenFolder,
                                onEditEntireFolder = onEditEntireFolder
                            )
                        }

                        uiState.visibleFiles.isEmpty() -> {
                            EmptyMediaState(
                                hasSearch = uiState.searchQuery.isNotBlank(),
                                onClearSearch = { onSearchQueryChange("") },
                                onImportFolder = onImportFolder
                            )
                        }

                        uiState.fileViewMode == FileViewMode.LIST -> {
                            OneUiFilesGroupedList(
                                items = uiState.visibleFiles,
                                selectedIds = uiState.selectedIds,
                                imageLoader = imageLoader,
                                showIssueReason = uiState.filter == MediaFilter.ISSUES,
                                onToggleSelect = onToggleSelect,
                                onInspectFile = onInspectFile
                            )
                        }

                        else -> {
                            FilesGridView(
                                items = uiState.visibleFiles,
                                selectedIds = uiState.selectedIds,
                                imageLoader = imageLoader,
                                onToggleSelect = onToggleSelect,
                                onSelectGroup = onSelectGroup
                            )
                        }
                    }
                }
            }

            // One UI Floating Bottom Dock (always in thumb reach, never overlaps awkwardly)
            if (hasSelection) {
                OneUiSelectionFloatingBar(
                    selectedCount = uiState.selectedIds.size,
                    onEditBatch = onOpenEditor,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            } else if (uiState.hasGalleryPermission) {
                OneUiFloatingNavDock(
                    activeTab = uiState.browseTab,
                    onTabChange = { tab ->
                        if (isInsideFolder && tab == BrowseTab.FOLDERS) {
                            onCloseFolder()
                        } else {
                            onTabChange(tab)
                        }
                    },
                    onImportClick = { showImportSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    }

    if (showImportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showImportSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = JaptTokens.CardRadius, topEnd = JaptTokens.CardRadius),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Importar desde almacenamiento",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                Text(
                    text = "Abre cualquier carpeta o archivo del sistema (Descargas, SD, USB).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                Spacer(Modifier.height(2.dp))

                Surface(
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column {
                        ListItem(
                            modifier = Modifier.clickable {
                                showImportSheet = false
                                onImportFolder()
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                Surface(
                                    shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.CreateNewFolder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            },
                            headlineContent = { Text("Abrir carpeta completa", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Edita todas las fotos y videos de una carpeta") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        ListItem(
                            modifier = Modifier.clickable {
                                showImportSheet = false
                                onImportFiles()
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                Surface(
                                    shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.FileOpen,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            },
                            headlineContent = { Text("Elegir archivos específicos", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Selecciona uno o varios archivos manualmente") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OneUiFloatingNavDock(
    activeTab: BrowseTab,
    onTabChange: (BrowseTab) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(JaptTokens.CardRadius),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = japtGridBorder(),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockPillItem(
                label = "Carpetas",
                icon = if (activeTab == BrowseTab.FOLDERS) Icons.Filled.Folder else Icons.Outlined.Folder,
                selected = activeTab == BrowseTab.FOLDERS,
                onClick = { onTabChange(BrowseTab.FOLDERS) }
            )
            DockPillItem(
                label = "Archivos",
                icon = if (activeTab == BrowseTab.FILES) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary,
                selected = activeTab == BrowseTab.FILES,
                onClick = { onTabChange(BrowseTab.FILES) }
            )
            Surface(
                onClick = onImportClick,
                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Importar", modifier = Modifier.size(18.dp))
                    Text(
                        text = "Abrir",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun DockPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(JaptTokens.ControlRadius),
        color = bg,
        contentColor = fg,
        modifier = Modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun OneUiSelectionFloatingBar(
    selectedCount: Int,
    onEditBatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(JaptTokens.CardRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedCount == 1) "1 archivo" else "$selectedCount archivos",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Listos para cambiar metadatos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onEditBatch,
                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Editar lote")
            }
        }
    }
}

@Composable
private fun OneUiSearchPill(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(JaptTokens.ControlRadius),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Borrar búsqueda",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun OneUiFoldersGroupedList(
    folders: List<FolderSummary>,
    imageLoader: ImageLoader,
    onOpenFolder: (String) -> Unit,
    onEditEntireFolder: (String) -> Unit
) {
    if (folders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No se encontraron carpetas con ese filtro.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    // One UI grouped rounded container (26dp top/bottom corners with subtle internal dividers)
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(folders, key = { _, f -> f.folderPath }) { index, folder ->
            val shape = when {
                folders.size == 1 -> RoundedCornerShape(OneUiGroupRadius)
                index == 0 -> RoundedCornerShape(topStart = OneUiGroupRadius, topEnd = OneUiGroupRadius)
                index == folders.lastIndex -> RoundedCornerShape(bottomStart = OneUiGroupRadius, bottomEnd = OneUiGroupRadius)
                else -> RoundedCornerShape(0.dp)
            }

            Surface(
                onClick = { onOpenFolder(folder.folderPath) },
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = shape
            ) {
                Column {
                    FolderRowContent(
                        folder = folder,
                        imageLoader = imageLoader,
                        onEditAll = { onEditEntireFolder(folder.folderPath) }
                    )
                    if (index < folders.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 88.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderRowContent(
    folder: FolderSummary,
    imageLoader: ImageLoader,
    onEditAll: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(JaptTokens.CardRadius))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(folder.coverUri)
                    .crossfade(true)
                    .size(200)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = folder.folderName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.folderName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "/${folder.folderPath}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            val countText = if (folder.items.size == 1) "1 archivo" else "${folder.items.size} archivos"
            Text(
                text = "$countText · ${folder.dateRangeLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        FilledTonalButton(
            onClick = onEditAll,
            shape = RoundedCornerShape(JaptTokens.ControlRadius),
            modifier = Modifier.heightIn(min = 40.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Editar",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun OneUiFilesGroupedList(
    items: List<MediaItem>,
    selectedIds: Set<Long>,
    imageLoader: ImageLoader,
    showIssueReason: Boolean = false,
    onToggleSelect: (Long) -> Unit,
    onInspectFile: (MediaItem) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
            val selected = item.id in selectedIds
            val shape = when {
                items.size == 1 -> RoundedCornerShape(OneUiGroupRadius)
                index == 0 -> RoundedCornerShape(topStart = OneUiGroupRadius, topEnd = OneUiGroupRadius)
                index == items.lastIndex -> RoundedCornerShape(bottomStart = OneUiGroupRadius, bottomEnd = OneUiGroupRadius)
                else -> RoundedCornerShape(0.dp)
            }

            Surface(
                onClick = { onToggleSelect(item.id) },
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                shape = shape
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(JaptTokens.CardRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(item.uri)
                                    .crossfade(true)
                                    .size(180)
                                    .build(),
                                imageLoader = imageLoader,
                                contentDescription = item.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = RoundedCornerShape(JaptTokens.BadgeRadius),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(3.dp)
                            ) {
                                Text(
                                    text = item.format.badge,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "/${item.fullDisplayPath}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = DateCalculator.formatDisplayDate(item.effectiveDateMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (showIssueReason) {
                                val issue = MetadataHealthAnalyzer.analyze(item)
                                if (issue != null) {
                                    Text(
                                        text = issue.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { onInspectFile(item) }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Ver metadatos de ${item.displayName}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Checkbox(
                            checked = selected,
                            onCheckedChange = { onToggleSelect(item.id) }
                        )
                    }
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 80.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilesGridView(
    items: List<MediaItem>,
    selectedIds: Set<Long>,
    imageLoader: ImageLoader,
    onToggleSelect: (Long) -> Unit,
    onSelectGroup: (Collection<Long>) -> Unit
) {
    val groupedByDay = remember(items) {
        items.groupBy { DateCalculator.formatDayHeader(it.effectiveDateMillis) }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 112.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        groupedByDay.forEach { (dayLabel, dayItems) ->
            val dayIds = dayItems.map { it.id }
            val allDaySelected = dayIds.all { it in selectedIds }

            item(span = { GridItemSpan(maxLineSpan) }, key = "header_$dayLabel") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$dayLabel (${dayItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(
                        onClick = { onSelectGroup(dayIds) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(if (allDaySelected) "Quitar día" else "Seleccionar día")
                    }
                }
            }

            items(dayItems, key = { it.id }) { item ->
                MediaGridTile(
                    item = item,
                    selected = item.id in selectedIds,
                    imageLoader = imageLoader,
                    onClick = { onToggleSelect(item.id) }
                )
            }
        }
    }
}

@Composable
private fun MediaGridTile(
    item: MediaItem,
    selected: Boolean,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(JaptTokens.CardRadius))
            .border(
                border = BorderStroke(if (selected) 3.dp else 0.dp, borderColor),
                shape = RoundedCornerShape(JaptTokens.CardRadius)
            )
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.uri)
                .crossfade(true)
                .size(280)
                .build(),
            imageLoader = imageLoader,
            contentDescription = item.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
            )
        }

        Surface(
            color = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(JaptTokens.BadgeRadius),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
        ) {
            Text(
                text = item.format.badge,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(JaptTokens.ControlRadius))
                .background(
                    if (selected) MaterialTheme.colorScheme.primary
                    else Color.Black.copy(alpha = 0.38f)
                )
                .border(1.5.dp, Color.White, RoundedCornerShape(JaptTokens.ControlRadius)),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Seleccionado",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        if (item.kind == MediaKind.VIDEO) {
            Surface(
                color = Color.Black.copy(alpha = 0.68f),
                shape = RoundedCornerShape(JaptTokens.BadgeRadius),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = formatDuration(item.durationMs ?: 0L),
                        color = Color.White,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyMediaState(
    hasSearch: Boolean,
    onClearSearch: () -> Unit,
    onImportFolder: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (hasSearch) "Sin resultados para tu búsqueda" else "No se encontraron archivos aquí",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            if (hasSearch) {
                FilledTonalButton(onClick = onClearSearch, shape = RoundedCornerShape(JaptTokens.ControlRadius)) {
                    Text("Limpiar búsqueda")
                }
            } else {
                FilledTonalButton(onClick = onImportFolder, shape = RoundedCornerShape(JaptTokens.ControlRadius)) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Abrir carpeta del sistema")
                }
            }
        }
    }
}

@Composable
private fun PermissionPlaceholder(
    onRequestPermission: () -> Unit,
    onImportFolder: () -> Unit,
    onImportFiles: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(JaptTokens.ControlRadius),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Conecta tu galería",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Concede permiso para ver tus carpetas y rutas automáticamente, o importa cualquier carpeta directamente.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(JaptTokens.ControlRadius),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text("Permitir acceso a galería")
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onImportFolder,
                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Abrir carpeta")
            }
            OutlinedButton(
                onClick = onImportFiles,
                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Elegir archivos")
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}
