package dev.japt.framedate.ui

import android.app.Application
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.japt.framedate.data.AppSettings
import dev.japt.framedate.data.FolderSortOrder
import dev.japt.framedate.data.MediaRepository
import dev.japt.framedate.data.PresetRepository
import dev.japt.framedate.data.SettingsRepository
import dev.japt.framedate.data.UndoHistoryRepository
import dev.japt.framedate.domain.BatchPreset
import dev.japt.framedate.domain.BatchUndoSnapshot
import dev.japt.framedate.domain.CoordinateParser
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.MetadataHealthAnalyzer
import dev.japt.framedate.domain.UndoEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import dev.japt.framedate.domain.model.BatchEditConfig
import dev.japt.framedate.domain.model.BatchItemResult
import dev.japt.framedate.domain.model.BatchProgress
import dev.japt.framedate.domain.model.DateEditMode
import dev.japt.framedate.domain.model.DateShiftDelta
import dev.japt.framedate.domain.model.GpsEditMode
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.domain.model.MediaKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    ONBOARDING,
    GALLERY,
    EDITOR,
    INSPECTOR,
    RESULTS,
    SETTINGS
}

enum class BrowseTab(val label: String) {
    FOLDERS("Carpetas"),
    FILES("Archivos")
}

enum class FileViewMode {
    GRID,
    LIST
}

enum class MediaFilter(val label: String) {
    ALL("Todos"),
    IMAGES("Fotos"),
    VIDEOS("Videos"),
    ISSUES("Revisar")
}

@Immutable
data class FolderSummary(
    val folderPath: String,
    val folderName: String,
    val items: List<MediaItem>,
    val imageCount: Int,
    val videoCount: Int,
    val coverUri: Uri,
    val dateRangeLabel: String
)

@Immutable
data class FrameDateUiState(
    val screen: AppScreen = AppScreen.GALLERY,
    val hasGalleryPermission: Boolean = false,
    val hasPartialGalleryAccess: Boolean = false,
    val isLoadingGallery: Boolean = false,
    val isEnrichingMetadata: Boolean = false,
    val isApplyingBatch: Boolean = false,
    val allMedia: List<MediaItem> = emptyList(),
    val browseTab: BrowseTab = BrowseTab.FOLDERS,
    val fileViewMode: FileViewMode = FileViewMode.LIST,
    val filter: MediaFilter = MediaFilter.ALL,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val openedFolderPath: String? = null,
    val selectedIds: Set<Long> = emptySet(),
    val editorItems: List<MediaItem> = emptyList(),
    val inspectedItem: MediaItem? = null,
    val isLoadingInspector: Boolean = false,
    val inspectorReturnScreen: AppScreen = AppScreen.GALLERY,
    val config: BatchEditConfig = BatchEditConfig(),
    val progress: BatchProgress? = null,
    val results: List<BatchItemResult> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val presets: List<BatchPreset> = BatchPreset.builtInPresets,
    val lastUndoSnapshot: BatchUndoSnapshot? = null,
    val snackbarMessage: String? = null
) {
    val kindFilteredMedia: List<MediaItem>
        get() = allMedia.filter { item ->
            when (filter) {
                MediaFilter.ALL -> true
                MediaFilter.IMAGES -> item.kind == MediaKind.IMAGE
                MediaFilter.VIDEOS -> item.kind == MediaKind.VIDEO
                MediaFilter.ISSUES -> MetadataHealthAnalyzer.analyze(item) != null
            }
        }

    val folders: List<FolderSummary>
        get() {
            val q = searchQuery.trim().lowercase()
            return kindFilteredMedia
                .groupBy { it.folderDisplayPath }
                .map { (path, items) ->
                    val newest = items.maxOf { it.effectiveDateMillis }
                    val oldest = items.minOf { it.effectiveDateMillis }
                    val range = DateCalculator.formatCompactDateRange(oldest, newest)
                    FolderSummary(
                        folderPath = path,
                        folderName = path.substringAfterLast('/').ifBlank { path },
                        items = items,
                        imageCount = items.count { it.kind == MediaKind.IMAGE },
                        videoCount = items.count { it.kind == MediaKind.VIDEO },
                        coverUri = items.first().uri,
                        dateRangeLabel = range
                    )
                }
                .filter { folder ->
                    q.isEmpty() ||
                        folder.folderName.lowercase().contains(q) ||
                        folder.folderPath.lowercase().contains(q)
                }
                .let { list ->
                    when (settings.folderSortOrder) {
                        FolderSortOrder.RECENT -> list.sortedByDescending { it.items.first().effectiveDateMillis }
                        FolderSortOrder.NAME_ASC -> list.sortedBy { it.folderName.lowercase() }
                        FolderSortOrder.COUNT_DESC -> list.sortedByDescending { it.items.size }
                    }
                }
        }

    val visibleFiles: List<MediaItem>
        get() {
            val q = searchQuery.trim().lowercase()
            val base = if (openedFolderPath != null) {
                kindFilteredMedia.filter { it.folderDisplayPath == openedFolderPath }
            } else {
                kindFilteredMedia
            }
            return if (q.isEmpty()) {
                base
            } else {
                base.filter {
                    it.displayName.lowercase().contains(q) ||
                        it.fullDisplayPath.lowercase().contains(q)
                }
            }
        }

    val selectedItems: List<MediaItem>
        get() = allMedia.filter { it.id in selectedIds }
}

class FrameDateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaRepository(application.applicationContext)
    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val presetRepository = PresetRepository(application.applicationContext)
    private val undoHistoryRepository = UndoHistoryRepository(application.applicationContext)

    private val initialSettings = settingsRepository.load()
    private val _uiState = MutableStateFlow(
        FrameDateUiState(
            screen = if (initialSettings.hasCompletedOnboarding) AppScreen.GALLERY else AppScreen.ONBOARDING,
            fileViewMode = initialSettings.defaultFileViewMode,
            settings = initialSettings,
            presets = presetRepository.loadAll(),
            lastUndoSnapshot = undoHistoryRepository.loadLast(),
            config = buildConfigFromSettings(initialSettings)
        )
    )
    val uiState: StateFlow<FrameDateUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null
    private var enrichJob: Job? = null
    private var inspectorJob: Job? = null

    fun completeOnboarding() {
        val next = _uiState.value.settings.copy(hasCompletedOnboarding = true)
        settingsRepository.save(next)
        _uiState.update { it.copy(settings = next, screen = AppScreen.GALLERY) }
    }

    fun openOnboardingGuide() {
        _uiState.update { it.copy(screen = AppScreen.ONBOARDING) }
    }

    fun applyPreset(preset: BatchPreset) {
        _uiState.update { state ->
            state.copy(
                config = preset.applyTo(state.config),
                snackbarMessage = "Preset '${preset.name}' aplicado"
            )
        }
    }

    fun saveCurrentAsPreset(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val cfg = _uiState.value.config
        val newPreset = BatchPreset(
            id = "custom_${System.currentTimeMillis()}",
            name = clean,
            dateMode = cfg.dateMode,
            shiftDelta = cfg.shiftDelta,
            gpsMode = cfg.gpsMode,
            stripPrivacyMetadata = cfg.stripPrivacyMetadata,
            isBuiltIn = false
        )
        val updated = presetRepository.saveCustomPreset(newPreset)
        _uiState.update {
            it.copy(
                presets = updated,
                snackbarMessage = "Preset '$clean' guardado"
            )
        }
    }

    fun deletePreset(presetId: String) {
        val updated = presetRepository.deleteCustomPreset(presetId)
        _uiState.update { it.copy(presets = updated) }
    }

    fun dismissUndoSnapshot() {
        undoHistoryRepository.clear()
        _uiState.update { it.copy(lastUndoSnapshot = null) }
    }

    fun startUndoLastBatch() {
        val snapshot = _uiState.value.lastUndoSnapshot ?: return
        if (_uiState.value.isApplyingBatch) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isApplyingBatch = true,
                    progress = BatchProgress(0, snapshot.entries.size, "")
                )
            }
            val results = repository.restoreFromUndoSnapshot(
                snapshot = snapshot,
                onProgress = { prog -> _uiState.update { it.copy(progress = prog) } }
            )
            undoHistoryRepository.clear()
            _uiState.update {
                it.copy(
                    isApplyingBatch = false,
                    progress = null,
                    lastUndoSnapshot = null,
                    results = results,
                    screen = AppScreen.RESULTS,
                    snackbarMessage = "Último lote revertido"
                )
            }
        }
    }

    private fun buildConfigFromSettings(s: AppSettings): BatchEditConfig {
        return BatchEditConfig(
            overwriteOriginals = s.defaultOverwriteOriginals,
            convertHeicToJpeg = s.defaultConvertHeicToJpeg,
            heicJpegQuality = s.heicJpegQuality,
            copyFolderName = s.copyFolderName,
            copyFilePrefix = s.copyFilePrefix,
            renameCopiesByDate = s.renameCopiesByDate,
            renameTemplate = s.renameTemplate,
            incrementStepSeconds = s.fixedDateIncrementSeconds
        )
    }

    fun openSettings() {
        _uiState.update { it.copy(screen = AppScreen.SETTINGS) }
    }

    fun openInspector(item: MediaItem) {
        val returnTo = _uiState.value.screen.takeIf { it == AppScreen.GALLERY || it == AppScreen.EDITOR }
            ?: AppScreen.GALLERY
        _uiState.update {
            it.copy(
                screen = AppScreen.INSPECTOR,
                inspectedItem = item,
                isLoadingInspector = true,
                inspectorReturnScreen = returnTo
            )
        }
        inspectorJob?.cancel()
        inspectorJob = viewModelScope.launch {
            val enriched = repository.enrichItemsWithEmbeddedMetadata(listOf(item)).firstOrNull() ?: item
            _uiState.update { state ->
                if (state.inspectedItem?.id == item.id) {
                    state.copy(inspectedItem = enriched, isLoadingInspector = false)
                } else {
                    state.copy(isLoadingInspector = false)
                }
            }
        }
    }

    fun closeInspector() {
        _uiState.update { state ->
            state.copy(screen = state.inspectorReturnScreen)
        }
    }

    fun editInspectedItem() {
        val item = _uiState.value.inspectedItem ?: return
        openEditorWithItems(listOf(item))
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_uiState.value.settings)
        settingsRepository.save(next)
        _uiState.update { state ->
            state.copy(
                settings = next,
                fileViewMode = next.defaultFileViewMode,
                config = state.config.copy(
                    overwriteOriginals = next.defaultOverwriteOriginals,
                    convertHeicToJpeg = next.defaultConvertHeicToJpeg,
                    heicJpegQuality = next.heicJpegQuality,
                    copyFolderName = next.copyFolderName,
                    copyFilePrefix = next.copyFilePrefix,
                    renameCopiesByDate = next.renameCopiesByDate,
                    renameTemplate = next.renameTemplate,
                    incrementStepSeconds = next.fixedDateIncrementSeconds
                )
            )
        }
    }

    fun resetSettingsToDefaults() {
        val defaults = AppSettings()
        settingsRepository.save(defaults)
        _uiState.update { state ->
            state.copy(
                settings = defaults,
                fileViewMode = defaults.defaultFileViewMode,
                config = buildConfigFromSettings(defaults),
                snackbarMessage = "Ajustes restablecidos"
            )
        }
    }

    fun onPermissionResult(granted: Boolean, partial: Boolean = false) {
        _uiState.update {
            it.copy(
                hasGalleryPermission = granted || partial,
                hasPartialGalleryAccess = partial && !granted
            )
        }
        if (granted || partial) {
            refreshGallery()
        }
    }

    fun refreshGallery() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGallery = true) }
            try {
                val media = repository.loadGalleryMedia()
                _uiState.update { state ->
                    val validIds = media.map { it.id }.toSet()
                    val folderStillExists = state.openedFolderPath?.let { path ->
                        media.any { it.folderDisplayPath == path }
                    } ?: false
                    state.copy(
                        isLoadingGallery = false,
                        allMedia = media,
                        selectedIds = state.selectedIds.intersect(validIds),
                        openedFolderPath = if (folderStillExists) state.openedFolderPath else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingGallery = false,
                        snackbarMessage = "Error cargando galería: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    fun setBrowseTab(tab: BrowseTab) {
        _uiState.update {
            it.copy(
                browseTab = tab,
                openedFolderPath = if (tab == BrowseTab.FOLDERS) null else it.openedFolderPath,
                selectedIds = if (tab == BrowseTab.FOLDERS) emptySet() else it.selectedIds
            )
        }
    }

    fun toggleFileViewMode() {
        _uiState.update {
            it.copy(
                fileViewMode = if (it.fileViewMode == FileViewMode.LIST) {
                    FileViewMode.GRID
                } else {
                    FileViewMode.LIST
                }
            )
        }
    }

    fun setFilter(filter: MediaFilter) {
        _uiState.update { state ->
            val nextState = state.copy(filter = filter)
            val validFilteredIds = nextState.kindFilteredMedia.map { it.id }.toSet()
            nextState.copy(selectedIds = state.selectedIds.intersect(validFilteredIds))
        }
    }

    fun toggleSearch() {
        _uiState.update { state ->
            val nextOpen = !state.isSearchOpen
            state.copy(
                isSearchOpen = nextOpen,
                searchQuery = if (nextOpen) state.searchQuery else ""
            )
        }
    }

    fun closeSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = false,
                searchQuery = ""
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                isSearchOpen = if (query.isNotEmpty()) true else it.isSearchOpen,
                searchQuery = query
            )
        }
    }

    fun openFolder(folderPath: String) {
        _uiState.update {
            it.copy(
                browseTab = BrowseTab.FILES,
                openedFolderPath = folderPath,
                isSearchOpen = false,
                searchQuery = "",
                selectedIds = emptySet()
            )
        }
    }

    fun closeOpenedFolder() {
        _uiState.update {
            it.copy(
                openedFolderPath = null,
                browseTab = BrowseTab.FOLDERS,
                selectedIds = emptySet()
            )
        }
    }

    fun editEntireFolder(folderPath: String) {
        val folderItems = _uiState.value.kindFilteredMedia.filter { it.folderDisplayPath == folderPath }
        if (folderItems.isEmpty()) return
        openEditorWithItems(folderItems)
    }

    fun toggleSelection(itemId: Long) {
        _uiState.update { state ->
            val next = if (itemId in state.selectedIds) {
                state.selectedIds - itemId
            } else {
                state.selectedIds + itemId
            }
            state.copy(selectedIds = next)
        }
    }

    fun selectItems(ids: Collection<Long>) {
        _uiState.update { state ->
            val allAlreadySelected = ids.all { it in state.selectedIds }
            val next = if (allAlreadySelected) {
                state.selectedIds - ids.toSet()
            } else {
                state.selectedIds + ids
            }
            state.copy(selectedIds = next)
        }
    }

    fun selectAllVisibleFiles() {
        val visibleIds = _uiState.value.visibleFiles.map { it.id }
        if (visibleIds.isNotEmpty()) {
            selectItems(visibleIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }

    fun openEditorForSelected() {
        val selected = _uiState.value.selectedItems
        if (selected.isEmpty()) return
        openEditorWithItems(selected)
    }

    fun importSafUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isEnrichingMetadata = true) }
            val imported = repository.resolveSafUris(uris)
            if (imported.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isEnrichingMetadata = false,
                        snackbarMessage = "No se pudieron leer los archivos seleccionados"
                    )
                }
                return@launch
            }
            openEditorWithItems(imported)
        }
    }

    fun importSafFolder(treeUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isEnrichingMetadata = true) }
            val recursive = _uiState.value.settings.includeSubfoldersOnFolderImport
            val imported = repository.resolveSafTreeUri(treeUri, recursive = recursive)
            if (imported.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isEnrichingMetadata = false,
                        snackbarMessage = "No se encontraron fotos o videos compatibles en esa carpeta"
                    )
                }
                return@launch
            }
            openEditorWithItems(imported)
        }
    }

    fun syncWithReferencePhoto(referenceUri: Uri) {
        val firstBatchItem = _uiState.value.editorItems.firstOrNull() ?: return
        viewModelScope.launch {
            val refMillis = repository.readReferenceTimestamp(referenceUri)
            if (refMillis == null) {
                showMessage("No se pudo leer la fecha de la foto de referencia")
                return@launch
            }
            val zone = _uiState.value.config.zoneId
            val delta = DateCalculator.computeDeltaBetween(
                sourceMillis = firstBatchItem.effectiveDateMillis,
                referenceMillis = refMillis,
                zoneId = zone
            )
            updateConfig {
                it.copy(
                    dateMode = DateEditMode.SHIFT,
                    shiftDelta = delta
                )
            }
            showMessage("Desfase calculado automáticamente con tu foto de referencia")
        }
    }

    fun geocodePlace(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val result = resolveGeocodeAddress(clean)
            if (result != null) {
                setLocation(result.latitude, result.longitude)
                val label = result.featureName ?: result.locality ?: clean
                showMessage("Ubicación encontrada: $label")
            } else {
                showMessage("No se encontró '$clean'. Intenta con ciudad y país.")
            }
        }
    }

    private suspend fun resolveGeocodeAddress(query: String): Address? {
        val geocoder = Geocoder(getApplication(), Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocationName(query, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(query, 1)?.firstOrNull()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    private fun openEditorWithItems(items: List<MediaItem>) {
        enrichJob?.cancel()
        enrichJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    screen = AppScreen.EDITOR,
                    editorItems = items.sortedBy { m -> m.effectiveDateMillis },
                    isEnrichingMetadata = true
                )
            }
            val enriched = repository.enrichItemsWithEmbeddedMetadata(items)
                .sortedBy { it.effectiveDateMillis }
            val firstDate = enriched.firstOrNull()?.effectiveDateMillis ?: System.currentTimeMillis()
            _uiState.update { state ->
                state.copy(
                    editorItems = enriched,
                    isEnrichingMetadata = false,
                    config = state.config.copy(fixedDateTimeMillis = firstDate)
                )
            }
        }
    }

    fun updateConfig(transform: (BatchEditConfig) -> BatchEditConfig) {
        _uiState.update { it.copy(config = transform(it.config)) }
    }

    fun addShiftDelta(
        years: Int = 0,
        months: Int = 0,
        days: Int = 0,
        hours: Int = 0,
        minutes: Int = 0,
        seconds: Int = 0
    ) {
        updateConfig { cfg ->
            val d = cfg.shiftDelta
            cfg.copy(
                dateMode = DateEditMode.SHIFT,
                shiftDelta = DateShiftDelta(
                    years = d.years + years,
                    months = d.months + months,
                    days = d.days + days,
                    hours = d.hours + hours,
                    minutes = d.minutes + minutes,
                    seconds = d.seconds + seconds
                )
            )
        }
    }

    fun resetShiftDelta() {
        updateConfig { it.copy(shiftDelta = DateShiftDelta()) }
    }

    fun applyCoordinatePaste(raw: String): Boolean {
        val point = CoordinateParser.parse(raw) ?: return false
        updateConfig {
            it.copy(
                gpsMode = GpsEditMode.SET,
                latitude = point.latitude,
                longitude = point.longitude
            )
        }
        return true
    }

    fun setLocation(latitude: Double, longitude: Double) {
        updateConfig {
            it.copy(
                gpsMode = GpsEditMode.SET,
                latitude = latitude,
                longitude = longitude
            )
        }
    }

    fun startBatchApply() {
        val current = _uiState.value
        if (current.editorItems.isEmpty() || current.isApplyingBatch) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isApplyingBatch = true,
                    progress = BatchProgress(0, current.editorItems.size, "")
                )
            }
            val results = repository.applyBatchEdit(
                items = current.editorItems,
                config = current.config,
                onProgress = { prog ->
                    _uiState.update { it.copy(progress = prog) }
                }
            )
            val savedSnapshot = if (current.config.overwriteOriginals) {
                val reversible = results
                    .filter { it.success && !it.convertedToJpeg }
                    .map { res ->
                        val item = res.item
                        UndoEntry(
                            uriString = item.uri.toString(),
                            displayName = item.displayName,
                            mimeType = item.mimeType,
                            kind = item.kind,
                            format = item.format,
                            isFromSaf = item.isFromSaf,
                            originalDateMillis = item.effectiveDateMillis,
                            originalLatitude = item.latitude,
                            originalLongitude = item.longitude,
                            originalDescription = item.description
                        )
                    }
                if (reversible.isNotEmpty()) {
                    val countLabel = if (reversible.size == 1) "1 archivo" else "${reversible.size} archivos"
                    BatchUndoSnapshot(
                        timestampMillis = System.currentTimeMillis(),
                        summaryLabel = countLabel,
                        entries = reversible
                    ).also { undoHistoryRepository.saveLast(it) }
                } else {
                    _uiState.value.lastUndoSnapshot
                }
            } else {
                _uiState.value.lastUndoSnapshot
            }
            _uiState.update {
                it.copy(
                    isApplyingBatch = false,
                    progress = null,
                    lastUndoSnapshot = savedSnapshot,
                    results = results,
                    screen = AppScreen.RESULTS
                )
            }
        }
    }

    fun navigateBackToGallery(shouldRefresh: Boolean = false) {
        _uiState.update { state ->
            if (shouldRefresh) {
                state.copy(
                    screen = AppScreen.GALLERY,
                    browseTab = BrowseTab.FOLDERS,
                    openedFolderPath = null,
                    isSearchOpen = false,
                    searchQuery = "",
                    selectedIds = emptySet(),
                    config = buildConfigFromSettings(state.settings)
                )
            } else {
                state.copy(screen = AppScreen.GALLERY)
            }
        }
        if (shouldRefresh && _uiState.value.hasGalleryPermission) {
            refreshGallery()
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
