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
import coil.imageLoader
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
    val imageLoader = context.imageLoader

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
                            dev.japt.framedate.ui.theme.JaptGallerySkeleton()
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
