package dev.japt.framedate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import dev.japt.framedate.domain.BatchPreset
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.FilenameDateParser
import dev.japt.framedate.domain.model.BatchEditConfig
import dev.japt.framedate.domain.model.DateEditMode
import dev.japt.framedate.domain.model.DateShiftDelta
import dev.japt.framedate.domain.model.GpsEditMode
import dev.japt.framedate.domain.model.MediaFormat
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.ui.FrameDateUiState
import dev.japt.framedate.ui.theme.JaptPrefixLabel
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatchEditorScreen(
    uiState: FrameDateUiState,
    onBack: () -> Unit,
    onUpdateConfig: ((BatchEditConfig) -> BatchEditConfig) -> Unit,
    onApplyPreset: (BatchPreset) -> Unit,
    onSavePreset: (String) -> Unit,
    onDeletePreset: (String) -> Unit,
    onAddShiftDelta: (Int, Int, Int, Int, Int, Int) -> Unit,
    onResetShiftDelta: () -> Unit,
    onPasteCoordinates: (String) -> Boolean,
    onSearchPlace: (String) -> Unit,
    onSyncWithReferencePhoto: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    onInspectItem: (MediaItem) -> Unit,
    onApplyBatch: () -> Unit
) {
    val config = uiState.config
    val use24h = uiState.settings.use24HourFormat
    val items = uiState.editorItems
    val isSingleItem = items.size == 1
    val context = LocalContext.current
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }
    val hasHeic = remember(items) { items.any { it.format == MediaFormat.HEIC } }
    val copyOnlyFormats = remember(items) {
        items.map { it.format }
            .filter {
                it in listOf(
                    MediaFormat.GIF, MediaFormat.AVIF, MediaFormat.BMP, MediaFormat.TIFF,
                    MediaFormat.MKV, MediaFormat.WEBM, MediaFormat.AVI
                )
            }
            .distinct()
    }

    var showDetailedFiles by remember { mutableStateOf(false) }
    var showFineTimeSteppers by remember {
        mutableStateOf(
            config.shiftDelta.hours != 0 || config.shiftDelta.minutes != 0 || config.shiftDelta.seconds != 0
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var newPresetName by remember { mutableStateOf("") }
    var pasteInput by remember { mutableStateOf("") }
    var placeSearchInput by remember { mutableStateOf("") }
    var latText by remember { mutableStateOf(config.latitude?.toString().orEmpty()) }
    var lonText by remember { mutableStateOf(config.longitude?.toString().orEmpty()) }
    var inspectedItem by remember { mutableStateOf<MediaItem?>(null) }
    var gpsExpanded by remember { mutableStateOf(config.gpsMode != GpsEditMode.UNCHANGED) }
    var timezoneExpanded by remember { mutableStateOf(config.customTimezoneOffset != null) }
    var descExpanded by remember { mutableStateOf(config.editDescription || config.editAuthor) }
    var privacyExpanded by remember { mutableStateOf(config.stripPrivacyMetadata) }
    var saveExpanded by remember { mutableStateOf(hasHeic) }

    LaunchedEffect(config.latitude, config.longitude) {
        val cfgLat = config.latitude
        val cfgLon = config.longitude
        if (cfgLat != null && latText.toDoubleOrNull() != cfgLat) latText = cfgLat.toString()
        if (cfgLon != null && lonText.toDoubleOrNull() != cfgLon) lonText = cfgLon.toString()
        if (cfgLat == null && latText.toDoubleOrNull() != null) latText = ""
        if (cfgLon == null && lonText.toDoubleOrNull() != null) lonText = ""
    }

    val filenameMatchCount = remember(items, config.zoneId) {
        items.count { FilenameDateParser.parse(it.displayName, config.zoneId) != null }
    }

    val firstItem = items.firstOrNull()
    val firstTargetDate = firstItem?.let {
        DateCalculator.computeTargetDate(it.effectiveDateMillis, 0, config, it.displayName)
    }

    val activeChangeBadges = remember(config) {
        buildList {
            when (config.dateMode) {
                DateEditMode.SHIFT -> if (!config.shiftDelta.isZero) add(formatShiftBadge(config.shiftDelta))
                DateEditMode.FIXED -> add("Fecha fija")
                DateEditMode.FROM_FILENAME -> add("Del nombre")
                DateEditMode.NONE -> Unit
            }
            config.customTimezoneOffset?.let { add("UTC$it") }
            when (config.gpsMode) {
                GpsEditMode.SET -> if (config.latitude != null && config.longitude != null) add("GPS")
                GpsEditMode.CLEAR -> add("Sin GPS")
                GpsEditMode.UNCHANGED -> Unit
            }
            if (config.editDescription) add("Descripción")
            if (config.editAuthor) add("Autor")
            if (config.stripPrivacyMetadata) add("Privacidad")
        }
    }

    val ctaLabel = remember(activeChangeBadges, items.size) {
        val countLabel = if (items.size == 1) "1 archivo" else "${items.size} archivos"
        val primary = activeChangeBadges.firstOrNull() ?: "cambios"
        val extraCount = (activeChangeBadges.size - 1).coerceAtLeast(0)
        val summary = if (extraCount > 0) "$primary (+$extraCount)" else primary
        "Aplicar $summary a $countLabel"
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = if (items.size == 1) "Editar 1 archivo" else "Editar ${items.size} archivos",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hora local: ${config.zoneId.id}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !uiState.isApplyingBatch) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = japtGridBorder()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick visibility of save mode right above the CTA so users never overwrite by surprise
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val copyFolder = config.copyFolderName.ifBlank { "FrameDate" }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (config.overwriteOriginals) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = if (config.overwriteOriginals) {
                                    "Sobrescribir originales (reversible)"
                                } else {
                                    "Copias seguras en $copyFolder"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (config.overwriteOriginals) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                onUpdateConfig { it.copy(overwriteOriginals = !it.overwriteOriginals) }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(if (config.overwriteOriginals) "Usar copias" else "Sobrescribir")
                        }
                    }

                    Button(
                        onClick = onApplyBatch,
                        enabled = config.hasAnyChange && !uiState.isApplyingBatch && !uiState.isEnrichingMetadata,
                        shape = RoundedCornerShape(JaptTokens.ControlRadius),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(ctaLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.isEnrichingMetadata) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    text = "Leyendo fechas EXIF / MP4 embebidas...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (copyOnlyFormats.isNotEmpty() && config.overwriteOriginals) {
                val formatList = copyOnlyFormats.joinToString(", ") { it.badge }
                Card(
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$formatList requiere modo copias",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Android no permite cambiar su fecha in-place porque no tiene bloque EXIF/MP4.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(
                            onClick = { onUpdateConfig { it.copy(overwriteOriginals = false) } },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Usar copias",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // 1. Hero Before -> After Summary Card (JAPT Swiss 4dp + 1dp border + JetBrains Mono dates)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = japtGridBorder(),
                shape = RoundedCornerShape(JaptTokens.CardRadius)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSingleItem && firstItem != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(firstItem.uri)
                                        .crossfade(true)
                                        .size(168)
                                        .build(),
                                    imageLoader = imageLoader,
                                    contentDescription = firstItem.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(JaptTokens.CardRadius))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = firstItem.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${firstItem.format.badge} · /${firstItem.folderDisplayPath}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            JaptPrefixLabel(prefix = "01", label = "VISTA PREVIA DEL LOTE")
                        }
                        if (config.dateMode == DateEditMode.SHIFT && !config.shiftDelta.isZero) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(JaptTokens.BadgeRadius),
                                color = JaptTokens.Crimson
                            ) {
                                Text(
                                    text = formatShiftBadge(config.shiftDelta),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = JaptTokens.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (firstItem != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ANTES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = DateCalculator.formatDisplayDate(firstItem.effectiveDateMillis, config.zoneId, use24h),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (firstTargetDate != null) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = JaptTokens.Crimson
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "DESPUÉS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = DateCalculator.formatDisplayDate(firstTargetDate, config.zoneId, use24h),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (!isSingleItem) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "/${firstItem.folderDisplayPath}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val showManifestPills = activeChangeBadges.size > 1 ||
                        (activeChangeBadges.size == 1 && (config.dateMode != DateEditMode.SHIFT || config.shiftDelta.isZero))
                    if (showManifestPills) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeChangeBadges.forEach { badge ->
                                Surface(
                                    shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    if (isSingleItem && firstItem != null) {
                        TextButton(
                            onClick = { onInspectItem(firstItem) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Ver todos los metadatos",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { showDetailedFiles = !showDetailedFiles },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = if (showDetailedFiles) {
                                    "Ocultar lista de archivos"
                                } else {
                                    "Ver detalle de los ${items.size} archivos y rutas"
                                },
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showDetailedFiles) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = !isSingleItem && showDetailedFiles) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp)
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(items, key = { _, item -> item.id }) { idx, item ->
                                val targetDate = DateCalculator.computeTargetDate(
                                    originalMillis = item.effectiveDateMillis,
                                    indexInBatch = idx,
                                    config = config,
                                    displayName = item.displayName
                                )
                                Surface(
                                    onClick = { onInspectItem(item) },
                                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = item.format.badge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.Info,
                                                    contentDescription = "Ver metadatos completos",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "/${item.fullDisplayPath}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        val beforeStr = DateCalculator.formatDisplayDate(item.effectiveDateMillis, config.zoneId, use24h)
                                        val afterStr = targetDate?.let { DateCalculator.formatDisplayDate(it, config.zoneId, use24h) }
                                        Text(
                                            text = if (afterStr != null) "$beforeStr → $afterStr" else beforeStr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1.5 Quick Presets Strip (built-in + user saved)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Presets rápidos",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.presets.forEach { preset ->
                        val isSelected = config.dateMode == preset.dateMode &&
                            (preset.dateMode != DateEditMode.SHIFT || config.shiftDelta == preset.shiftDelta) &&
                            config.gpsMode == preset.gpsMode &&
                            config.stripPrivacyMetadata == preset.stripPrivacyMetadata
                        FilterChip(
                            selected = isSelected,
                            onClick = { onApplyPreset(preset) },
                            label = { Text(preset.name, maxLines = 1, softWrap = false) },
                            trailingIcon = if (!preset.isBuiltIn) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Borrar preset",
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onDeletePreset(preset.id) }
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(JaptTokens.ControlRadius)
                        )
                    }
                    AssistChip(
                        onClick = {
                            newPresetName = ""
                            showSavePresetDialog = true
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Guardar", maxLines = 1, softWrap = false) },
                        shape = RoundedCornerShape(JaptTokens.ControlRadius)
                    )
                }
            }

            // 2. Date & Time Section (Primary workflow, generous 48dp touch targets)
            SectionCard(
                title = "Fecha y hora",
                icon = Icons.Default.Schedule
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        DateEditMode.SHIFT to "Mover",
                        DateEditMode.FIXED to "Fija",
                        DateEditMode.FROM_FILENAME to "Nombre",
                        DateEditMode.NONE to "No"
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = config.dateMode == mode,
                            onClick = { onUpdateConfig { it.copy(dateMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size, baseShape = RoundedCornerShape(JaptTokens.ControlRadius)),
                            icon = {}
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                when (config.dateMode) {
                    DateEditMode.SHIFT -> {
                        val d = config.shiftDelta
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TouchFriendlyStepperRow("Años", d.years) { delta -> onAddShiftDelta(delta, 0, 0, 0, 0, 0) }
                            TouchFriendlyStepperRow("Meses", d.months) { delta -> onAddShiftDelta(0, delta, 0, 0, 0, 0) }
                            TouchFriendlyStepperRow("Días", d.days) { delta -> onAddShiftDelta(0, 0, delta, 0, 0, 0) }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showFineTimeSteppers = !showFineTimeSteppers },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text(if (showFineTimeSteppers) "Ocultar h / min / seg" else "Horas, minutos o segundos")
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (showFineTimeSteppers) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (!d.isZero) {
                                TextButton(
                                    onClick = onResetShiftDelta,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Cero")
                                }
                            }
                        }

                        AnimatedVisibility(visible = showFineTimeSteppers) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TouchFriendlyStepperRow("Horas", d.hours) { delta -> onAddShiftDelta(0, 0, 0, delta, 0, 0) }
                                TouchFriendlyStepperRow("Minutos", d.minutes) { delta -> onAddShiftDelta(0, 0, 0, 0, delta, 0) }
                                TouchFriendlyStepperRow("Segundos", d.seconds) { delta -> onAddShiftDelta(0, 0, 0, 0, 0, delta) }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSyncWithReferencePhoto,
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sincronizar con foto de referencia")
                        }
                    }

                    DateEditMode.FIXED -> {
                        val zdt = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("%02d/%02d/%04d".format(zdt.dayOfMonth, zdt.monthValue, zdt.year))
                            }
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("%02d:%02d".format(zdt.hour, zdt.minute))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Incrementar +${config.incrementStepSeconds} seg por archivo",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Mantiene el orden secuencial en Google Photos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = config.incrementSecondsPerItem,
                                onCheckedChange = { checked ->
                                    onUpdateConfig { it.copy(incrementSecondsPerItem = checked) }
                                }
                            )
                        }
                    }

                    DateEditMode.FROM_FILENAME -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Detectados $filenameMatchCount de ${items.size} archivos con fecha en su nombre (WhatsApp, Pixel, Samsung, ISO).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (filenameMatchCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                            Text(
                                text = "Si un archivo solo tiene fecha sin hora (ej. IMG-20251218-WA0001.jpg), se asigna mediodía con incremento secuencial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    DateEditMode.NONE -> {
                        Text(
                            text = "Las fechas originales no se modificarán.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 2.5 Timezone EXIF Offset (Collapsible)
            CollapsibleSectionCard(
                title = "Zona horaria (EXIF)",
                subtitle = config.customTimezoneOffset?.let { "Asignar UTC$it en OffsetTimeOriginal" }
                    ?: "Opcional · Usa la zona del teléfono",
                icon = Icons.Default.Public,
                expanded = timezoneExpanded,
                onToggle = { timezoneExpanded = !timezoneExpanded }
            ) {
                Text(
                    text = "Útil si tomaste fotos de viaje con cámara DSLR/mirrorless sin ajustar el huso horario y Google Photos las ordena desfasadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = config.customTimezoneOffset == null,
                        onClick = { onUpdateConfig { it.copy(customTimezoneOffset = null) } },
                        label = { Text("Sin cambio", maxLines = 1, softWrap = false) },
                        shape = RoundedCornerShape(JaptTokens.ControlRadius)
                    )
                    dev.japt.framedate.domain.TimezoneOffsetCalculator.commonPresets.forEach { preset ->
                        FilterChip(
                            selected = config.customTimezoneOffset == preset.offset,
                            onClick = { onUpdateConfig { it.copy(customTimezoneOffset = preset.offset) } },
                            label = { Text("${preset.label} (${preset.offset})", maxLines = 1, softWrap = false) },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius)
                        )
                    }
                }
            }

            // 3. GPS Location Section (Collapsible)
            CollapsibleSectionCard(
                title = "Ubicación GPS",
                subtitle = when (config.gpsMode) {
                    GpsEditMode.UNCHANGED -> "Opcional · Sin cambios"
                    GpsEditMode.SET -> config.latitude?.let { lat ->
                        config.longitude?.let { lon -> "Asignar: %.4f, %.4f".format(lat, lon) }
                    } ?: "Asignar coordenadas"
                    GpsEditMode.CLEAR -> "Se borrará el GPS"
                },
                icon = Icons.Default.LocationOn,
                expanded = gpsExpanded,
                onToggle = { gpsExpanded = !gpsExpanded }
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        GpsEditMode.UNCHANGED to "Sin cambio",
                        GpsEditMode.SET to "Asignar",
                        GpsEditMode.CLEAR to "Borrar"
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = config.gpsMode == mode,
                            onClick = { onUpdateConfig { it.copy(gpsMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size, baseShape = RoundedCornerShape(JaptTokens.ControlRadius)),
                            icon = {}
                        ) {
                            Text(label, maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (config.gpsMode == GpsEditMode.SET) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = placeSearchInput,
                            onValueChange = { placeSearchInput = it },
                            label = { Text("Buscar lugar por nombre") },
                            placeholder = { Text("Ej. Ciudad de México") },
                            singleLine = true,
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { onSearchPlace(placeSearchInput) },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar lugar", modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pasteInput,
                            onValueChange = { pasteInput = it },
                            label = { Text("Pegar coords o link Maps") },
                            placeholder = { Text("19.4326, -99.1332") },
                            singleLine = true,
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (onPasteCoordinates(pasteInput)) {
                                    pasteInput = ""
                                }
                            },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Usar")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    val latInvalid = latText.isNotBlank() && (latText.toDoubleOrNull()?.let { it !in -90.0..90.0 } ?: true)
                    val lonInvalid = lonText.isNotBlank() && (lonText.toDoubleOrNull()?.let { it !in -180.0..180.0 } ?: true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { txt ->
                                latText = txt
                                val parsed = txt.toDoubleOrNull()?.takeIf { it in -90.0..90.0 }
                                onUpdateConfig { it.copy(latitude = parsed) }
                            },
                            label = { Text("Latitud") },
                            isError = latInvalid,
                            supportingText = if (latInvalid) {
                                { Text("Rango -90 a 90") }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lonText,
                            onValueChange = { txt ->
                                lonText = txt
                                val parsed = txt.toDoubleOrNull()?.takeIf { it in -180.0..180.0 }
                                onUpdateConfig { it.copy(longitude = parsed) }
                            },
                            label = { Text("Longitud") },
                            isError = lonInvalid,
                            supportingText = if (lonInvalid) {
                                { Text("Rango -180 a 180") }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(JaptTokens.CardRadius),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onUseCurrentLocation,
                        shape = RoundedCornerShape(JaptTokens.ControlRadius),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Usar mi ubicación actual")
                    }
                } else if (config.gpsMode == GpsEditMode.CLEAR) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Se eliminarán las coordenadas GPS embebidas en todo el lote.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. Description, Artist & Copyright Section (Collapsible)
            CollapsibleSectionCard(
                title = "Descripción y Autor",
                subtitle = when {
                    config.editDescription && config.editAuthor -> "Editando descripción y autor"
                    config.editDescription -> config.description.ifBlank { "Borrará descripción" }
                    config.editAuthor -> config.artist.ifBlank { "Editando autor / copyright" }
                    else -> "Opcional · Sin cambios"
                },
                icon = Icons.Default.Description,
                expanded = descExpanded,
                onToggle = { descExpanded = !descExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Editar descripción en el lote", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = config.editDescription,
                        onCheckedChange = { enabled ->
                            onUpdateConfig { it.copy(editDescription = enabled) }
                        }
                    )
                }
                if (config.editDescription) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = config.description,
                        onValueChange = { txt -> onUpdateConfig { it.copy(description = txt) } },
                        label = { Text("Descripción o título") },
                        placeholder = { Text("Ej. Sesión de fotos familia 2026") },
                        shape = RoundedCornerShape(JaptTokens.CardRadius),
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Editar Autor / Copyright (EXIF)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = config.editAuthor,
                        onCheckedChange = { enabled ->
                            onUpdateConfig { it.copy(editAuthor = enabled) }
                        }
                    )
                }
                if (config.editAuthor) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = config.artist,
                        onValueChange = { txt -> onUpdateConfig { it.copy(artist = txt) } },
                        label = { Text("Autor / Fotógrafo (Artist)") },
                        placeholder = { Text("Ej. Estudio Fotográfico") },
                        singleLine = true,
                        shape = RoundedCornerShape(JaptTokens.CardRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = config.copyright,
                        onValueChange = { txt -> onUpdateConfig { it.copy(copyright = txt) } },
                        label = { Text("Copyright") },
                        placeholder = { Text("Ej. © 2026 Todos los derechos reservados") },
                        singleLine = true,
                        shape = RoundedCornerShape(JaptTokens.CardRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 5. Privacy Metadata Stripper (Collapsible)
            CollapsibleSectionCard(
                title = "Privacidad (Limpiar metadatos)",
                subtitle = if (config.stripPrivacyMetadata) {
                    "Activo · Borrará GPS, cámara, lente y software"
                } else {
                    "Opcional · Conservar metadatos de cámara"
                },
                icon = Icons.Default.Security,
                expanded = privacyExpanded,
                onToggle = { privacyExpanded = !privacyExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Limpiar datos sensibles al guardar", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Elimina modelo de cámara, lente, número de serie, software, autor y GPS (conserva la fecha que elijas arriba).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.stripPrivacyMetadata,
                        onCheckedChange = { enabled ->
                            onUpdateConfig { it.copy(stripPrivacyMetadata = enabled) }
                        }
                    )
                }
            }

            // 6. HEIC Compatibility Options (only shown when batch contains HEIC; save mode lives in bottom bar)
            if (hasHeic) {
                CollapsibleSectionCard(
                    title = "Compatibilidad HEIC",
                    subtitle = if (config.convertHeicToJpeg) {
                        "Convertir a JPEG (${config.heicJpegQuality}%) en ${config.copyFolderName.ifBlank { "FrameDate" }}"
                    } else {
                        "Solo actualizar fecha en MediaStore"
                    },
                    icon = Icons.Default.Save,
                    expanded = saveExpanded,
                    onToggle = { saveExpanded = !saveExpanded }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Convertir HEIC a JPEG (${config.heicJpegQuality}%)", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Android no escribe EXIF directo en HEIC. Convertir a JPEG garantiza que Google Photos lea la fecha exacta.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.convertHeicToJpeg,
                            onCheckedChange = { checked ->
                                onUpdateConfig { it.copy(convertHeicToJpeg = checked) }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val currentZdt = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
        val initialUtcMillis = currentZdt.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtc ->
                            val pickedDate = Instant.ofEpochMilli(selectedUtc).atZone(ZoneOffset.UTC).toLocalDate()
                            val combined = ZonedDateTime.of(pickedDate, currentZdt.toLocalTime(), config.zoneId)
                            onUpdateConfig { it.copy(fixedDateTimeMillis = combined.toInstant().toEpochMilli()) }
                        }
                        showDatePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val currentZdt = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
        val timePickerState = rememberTimePickerState(
            initialHour = currentZdt.hour,
            initialMinute = currentZdt.minute,
            is24Hour = use24h
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Seleccionar hora") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedTime = LocalTime.of(timePickerState.hour, timePickerState.minute, 0)
                        val combined = ZonedDateTime.of(currentZdt.toLocalDate(), pickedTime, config.zoneId)
                        onUpdateConfig { it.copy(fixedDateTimeMillis = combined.toInstant().toEpochMilli()) }
                        showTimePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            }
        )
    }

    if (inspectedItem != null) {
        val meta = inspectedItem!!
        ModalBottomSheet(
            onDismissRequest = { inspectedItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = JaptTokens.CardRadius, topEnd = JaptTokens.CardRadius),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Inspector de metadatos",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = meta.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                InspectorRow("Ruta", "/${meta.fullDisplayPath}")
                InspectorRow("Formato", "${meta.format.badge} (${meta.mimeType})")
                InspectorRow("Fecha actual", DateCalculator.formatDisplayDate(meta.effectiveDateMillis, config.zoneId, use24h))
                meta.exifOffsetTime?.let { InspectorRow("Zona EXIF", "UTC$it") }
                meta.resolution?.let { InspectorRow("Resolución", it) }
                val camera = listOfNotNull(meta.cameraMake, meta.cameraModel).joinToString(" ")
                if (camera.isNotBlank()) InspectorRow("Cámara", camera)
                meta.lensModel?.let { InspectorRow("Lente", it) }
                meta.exposureSummary?.let { InspectorRow("Exposición", it) }
                if (meta.latitude != null && meta.longitude != null) {
                    InspectorRow("GPS", "%.5f, %.5f".format(meta.latitude, meta.longitude))
                }
                meta.artist?.let { InspectorRow("Autor", it) }
                meta.copyright?.let { InspectorRow("Copyright", it) }
                meta.description?.let { InspectorRow("Descripción", it) }
            }
        }
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Guardar preset") },
            text = {
                OutlinedTextField(
                    value = newPresetName,
                    onValueChange = { newPresetName = it },
                    label = { Text("Nombre del preset") },
                    placeholder = { Text("Ej. Cámara vieja +1 año") },
                    singleLine = true,
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPresetName.isNotBlank()) {
                            onSavePreset(newPresetName)
                            showSavePresetDialog = false
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (uiState.isApplyingBatch && uiState.progress != null) {
        val prog = uiState.progress
        val fraction = if (prog.total > 0) prog.processed.toFloat() / prog.total.toFloat() else 0f
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Actualizando metadatos...") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${prog.processed} de ${prog.total} archivos",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (prog.currentFileName.isNotBlank()) {
                        Text(
                            text = prog.currentFileName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun TouchFriendlyStepperRow(
    label: String,
    value: Int,
    onDelta: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(JaptTokens.ControlRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = japtGridBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onDelta(-1) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar $label")
                }
                Text(
                    text = if (value > 0) "+$value" else value.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(42.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                FilledTonalIconButton(
                    onClick = { onDelta(1) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar $label")
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = japtGridBorder(),
        shape = RoundedCornerShape(JaptTokens.CardRadius)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CollapsibleSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = japtGridBorder(),
        shape = RoundedCornerShape(JaptTokens.CardRadius)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun InspectorRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun formatShiftBadge(delta: DateShiftDelta): String {
    val parts = buildList {
        if (delta.years != 0) add("${if (delta.years > 0) "+" else ""}${delta.years}a")
        if (delta.months != 0) add("${if (delta.months > 0) "+" else ""}${delta.months}m")
        if (delta.days != 0) add("${if (delta.days > 0) "+" else ""}${delta.days}d")
        if (delta.hours != 0) add("${if (delta.hours > 0) "+" else ""}${delta.hours}h")
        if (delta.minutes != 0) add("${if (delta.minutes > 0) "+" else ""}${delta.minutes}min")
        if (delta.seconds != 0) add("${if (delta.seconds > 0) "+" else ""}${delta.seconds}s")
    }
    return parts.joinToString(" ")
}
