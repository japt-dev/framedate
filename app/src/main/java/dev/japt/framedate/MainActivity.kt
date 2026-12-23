package dev.japt.framedate

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.japt.framedate.data.ThemeMode
import dev.japt.framedate.domain.GalleryBackAction
import dev.japt.framedate.domain.GalleryBackPolicy
import dev.japt.framedate.ui.AppScreen
import dev.japt.framedate.ui.FrameDateViewModel
import dev.japt.framedate.ui.screens.BatchEditorScreen
import dev.japt.framedate.ui.screens.GalleryScreen
import dev.japt.framedate.ui.screens.MetadataDetailScreen
import dev.japt.framedate.ui.screens.OnboardingScreen
import dev.japt.framedate.ui.screens.ResultsScreen
import dev.japt.framedate.ui.screens.SettingsScreen
import dev.japt.framedate.ui.theme.FrameDateTheme

class MainActivity : ComponentActivity() {

    private var pendingSharedUris by mutableStateOf<List<Uri>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        handleIncomingShareIntent(intent)
        enableEdgeToEdge()
        setContent {
            FrameDateRoot(
                sharedUris = pendingSharedUris,
                onSharedUrisConsumed = { pendingSharedUris = emptyList() }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShareIntent(intent)
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent == null) return
        val extracted = when (intent.action) {
            Intent.ACTION_SEND -> {
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                listOfNotNull(uri)
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
                }
            }
            else -> emptyList()
        }
        val safeContentUris = extracted.filter { it.scheme == android.content.ContentResolver.SCHEME_CONTENT }
        if (safeContentUris.isNotEmpty()) {
            pendingSharedUris = safeContentUris
        }
    }
}

@Composable
private fun FrameDateRoot(
    sharedUris: List<Uri>,
    onSharedUrisConsumed: () -> Unit,
    viewModel: FrameDateViewModel = viewModel()
) {
    LaunchedEffect(sharedUris) {
        if (sharedUris.isNotEmpty()) {
            viewModel.importSafUris(sharedUris)
            onSharedUrisConsumed()
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    FrameDateTheme(
        darkTheme = darkTheme,
        dynamicColor = false,
        amoledBlack = settings.amoledBlack
    ) {
        FrameDateApp(viewModel = viewModel)
    }
}

@Composable
private fun FrameDateApp(
    viewModel: FrameDateViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val requiredGalleryPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
                add(Manifest.permission.READ_MEDIA_VIDEO)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                }
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            add(Manifest.permission.ACCESS_MEDIA_LOCATION)
        }.toTypedArray()
    }

    val galleryPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val hasFullMedia = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            grants[Manifest.permission.READ_MEDIA_IMAGES] == true ||
                grants[Manifest.permission.READ_MEDIA_VIDEO] == true
        } else {
            grants[Manifest.permission.READ_EXTERNAL_STORAGE] == true
        }
        val hasPartialMedia = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            grants[Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED] == true
        viewModel.onPermissionResult(granted = hasFullMedia, partial = hasPartialMedia)
    }

    val safImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                }
            }
            viewModel.importSafUris(uris)
        }
    }

    val safFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            viewModel.importSafFolder(treeUri)
        }
    }

    val referencePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.syncWithReferencePhoto(uri)
        }
    }

    val writeRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startBatchApply()
        } else {
            viewModel.showMessage("Permiso de escritura cancelado. Puedes activar 'Guardar copias' si prefieres no sobrescribir.")
        }
    }

    val undoWriteRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startUndoLastBatch()
        } else {
            viewModel.showMessage("Permiso de escritura cancelado para deshacer.")
        }
    }

    val triggerUndo: () -> Unit = {
        val snapshot = uiState.lastUndoSnapshot
        if (snapshot != null) {
            val mediaUris = snapshot.entries.filter { !it.isFromSaf }.map { Uri.parse(it.uriString) }
            if (mediaUris.isNotEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val pendingIntent = MediaStore.createWriteRequest(context.contentResolver, mediaUris)
                undoWriteRequestLauncher.launch(
                    IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                )
            } else {
                viewModel.startUndoLastBatch()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLastKnownLocation(context)?.let { (lat, lon) ->
                viewModel.setLocation(lat, lon)
                viewModel.showMessage("Ubicación actual aplicada")
            } ?: viewModel.showMessage("No se pudo obtener ubicación reciente del GPS")
        } else {
            viewModel.showMessage("Permiso de ubicación denegado")
        }
    }

    LaunchedEffect(uiState.screen) {
        if (uiState.screen != AppScreen.GALLERY) return@LaunchedEffect
        val hasFullMedia = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }
        val hasPartialMedia = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) ==
            PackageManager.PERMISSION_GRANTED

        if (hasFullMedia || hasPartialMedia) {
            if (!uiState.hasGalleryPermission) {
                viewModel.onPermissionResult(granted = hasFullMedia, partial = hasPartialMedia)
            }
        } else {
            galleryPermissionLauncher.launch(requiredGalleryPermissions)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = uiState.screen != AppScreen.GALLERY && uiState.screen != AppScreen.ONBOARDING && !uiState.isApplyingBatch) {
        if (uiState.screen == AppScreen.INSPECTOR) {
            viewModel.closeInspector()
        } else {
            viewModel.navigateBackToGallery(shouldRefresh = uiState.screen == AppScreen.RESULTS)
        }
    }

    val galleryBackAction = GalleryBackPolicy.resolve(
        hasSelection = uiState.selectedIds.isNotEmpty(),
        isSearchOpen = uiState.isSearchOpen,
        searchQuery = uiState.searchQuery,
        openedFolderPath = uiState.openedFolderPath
    )
    BackHandler(enabled = uiState.screen == AppScreen.GALLERY && galleryBackAction != GalleryBackAction.EXIT_APP) {
        when (galleryBackAction) {
            GalleryBackAction.CLEAR_SELECTION -> viewModel.clearSelection()
            GalleryBackAction.CLOSE_SEARCH -> viewModel.closeSearch()
            GalleryBackAction.CLOSE_FOLDER -> viewModel.closeOpenedFolder()
            GalleryBackAction.EXIT_APP -> Unit
        }
    }

    @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        when (uiState.screen) {
            AppScreen.ONBOARDING -> {
                OnboardingScreen(
                    onFinish = viewModel::completeOnboarding
                )
            }

            AppScreen.GALLERY -> {
                GalleryScreen(
                    uiState = uiState,
                    onRequestPermission = { galleryPermissionLauncher.launch(requiredGalleryPermissions) },
                    onRefresh = viewModel::refreshGallery,
                    onTabChange = viewModel::setBrowseTab,
                    onToggleViewMode = viewModel::toggleFileViewMode,
                    onFilterChange = viewModel::setFilter,
                    onToggleSearch = viewModel::toggleSearch,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onOpenFolder = viewModel::openFolder,
                    onCloseFolder = viewModel::closeOpenedFolder,
                    onEditEntireFolder = viewModel::editEntireFolder,
                    onToggleSelect = viewModel::toggleSelection,
                    onInspectFile = viewModel::openInspector,
                    onSelectGroup = viewModel::selectItems,
                    onSelectAllVisible = viewModel::selectAllVisibleFiles,
                    onClearSelection = viewModel::clearSelection,
                    onOpenEditor = viewModel::openEditorForSelected,
                    onImportFiles = {
                        safImportLauncher.launch(arrayOf("image/*", "video/*"))
                    },
                    onImportFolder = {
                        safFolderLauncher.launch(null)
                    },
                    onOpenSettings = viewModel::openSettings,
                    onUndoLastBatch = triggerUndo,
                    onDismissUndo = viewModel::dismissUndoSnapshot
                )
            }

            AppScreen.EDITOR -> {
                BatchEditorScreen(
                    uiState = uiState,
                    onBack = { viewModel.navigateBackToGallery(shouldRefresh = false) },
                    onUpdateConfig = viewModel::updateConfig,
                    onApplyPreset = viewModel::applyPreset,
                    onSavePreset = viewModel::saveCurrentAsPreset,
                    onDeletePreset = viewModel::deletePreset,
                    onAddShiftDelta = viewModel::addShiftDelta,
                    onResetShiftDelta = viewModel::resetShiftDelta,
                    onPasteCoordinates = { raw ->
                        val ok = viewModel.applyCoordinatePaste(raw)
                        if (!ok) {
                            viewModel.showMessage("No se reconocieron coordenadas válidas")
                        }
                        ok
                    },
                    onSearchPlace = viewModel::geocodePlace,
                    onSyncWithReferencePhoto = {
                        referencePhotoLauncher.launch(arrayOf("image/*", "video/*"))
                    },
                    onUseCurrentLocation = {
                        val hasLoc = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasLoc) {
                            fetchLastKnownLocation(context)?.let { (lat, lon) ->
                                viewModel.setLocation(lat, lon)
                                viewModel.showMessage("Ubicación actual aplicada")
                            } ?: viewModel.showMessage("No se encontró ubicación reciente del GPS")
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    },
                    onInspectItem = viewModel::openInspector,
                    onApplyBatch = {
                        val mediaStoreUris = uiState.editorItems
                            .filter { !it.isFromSaf }
                            .map { it.uri }

                        if (uiState.config.overwriteOriginals &&
                            mediaStoreUris.isNotEmpty() &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ) {
                            val pendingIntent = MediaStore.createWriteRequest(
                                context.contentResolver,
                                mediaStoreUris
                            )
                            writeRequestLauncher.launch(
                                IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                            )
                        } else {
                            viewModel.startBatchApply()
                        }
                    }
                )
            }

            AppScreen.INSPECTOR -> {
                val item = uiState.inspectedItem
                if (item != null) {
                    MetadataDetailScreen(
                        item = item,
                        isLoading = uiState.isLoadingInspector,
                        use24h = uiState.settings.use24HourFormat,
                        onBack = viewModel::closeInspector,
                        onEditItem = viewModel::editInspectedItem,
                        onShowMessage = viewModel::showMessage
                    )
                } else {
                    viewModel.closeInspector()
                }
            }

            AppScreen.RESULTS -> {
                ResultsScreen(
                    results = uiState.results,
                    canUndo = uiState.lastUndoSnapshot != null,
                    onUndoLastBatch = triggerUndo,
                    onDone = { viewModel.navigateBackToGallery(shouldRefresh = true) }
                )
            }

            AppScreen.SETTINGS -> {
                SettingsScreen(
                    settings = uiState.settings,
                    onBack = { viewModel.navigateBackToGallery(shouldRefresh = false) },
                    onUpdateSettings = viewModel::updateSettings,
                    onResetDefaults = viewModel::resetSettingsToDefaults,
                    onShowOnboarding = viewModel::openOnboardingGuide
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocation(context: Context): Pair<Double, Double>? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )
    for (provider in providers) {
        val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        if (loc != null) {
            return loc.latitude to loc.longitude
        }
    }
    return null
}
