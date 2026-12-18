package com.japt.metashift.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.japt.metashift.domain.DateCalculator
import com.japt.metashift.domain.model.BatchEditConfig
import com.japt.metashift.domain.model.DateEditMode
import com.japt.metashift.domain.model.GpsEditMode
import com.japt.metashift.domain.model.MediaFormat
import com.japt.metashift.ui.MetaShiftUiState
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatchEditorScreen(
    uiState: MetaShiftUiState,
    onBack: () -> Unit,
    onUpdateConfig: ((BatchEditConfig) -> BatchEditConfig) -> Unit,
    onAddShiftDelta: (Int, Int, Int, Int, Int, Int) -> Unit,
    onResetShiftDelta: () -> Unit,
    onPasteCoordinates: (String) -> Boolean,
    onUseCurrentLocation: () -> Unit,
    onApplyBatch: () -> Unit
) {
    val config = uiState.config
    val items = uiState.editorItems
    val hasHeic = remember(items) { items.any { it.format == MediaFormat.HEIC } }

    var showAllPreview by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pasteInput by remember { mutableStateOf("") }
    var gpsExpanded by remember { mutableStateOf(config.gpsMode != GpsEditMode.UNCHANGED) }
    var descExpanded by remember { mutableStateOf(config.editDescription) }
    var saveExpanded by remember { mutableStateOf(hasHeic) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Editar ${items.size} archivo(s)",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Zona horaria: ${config.zoneId.id}",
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
            Surface(tonalElevation = 6.dp, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onApplyBatch,
                        enabled = config.hasAnyChange && !uiState.isApplyingBatch && !uiState.isEnrichingMetadata,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Aplicar cambios a ${items.size} archivo(s)")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.isEnrichingMetadata) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    text = "Leyendo metadatos EXIF / MP4 embebidos...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Live Before -> After Preview Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vista previa (Antes → Después)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (items.size > 3) {
                            TextButton(onClick = { showAllPreview = !showAllPreview }) {
                                Text(if (showAllPreview) "Ver menos" else "Ver todos (${items.size})")
                            }
                        }
                    }

                    val previewItems = if (showAllPreview) items else items.take(3)
                    previewItems.forEachIndexed { idx, item ->
                        val targetDate = DateCalculator.computeTargetDate(
                            originalMillis = item.effectiveDateMillis,
                            indexInBatch = idx,
                            config = config
                        )
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = item.format.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "/${item.fullDisplayPath}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Antes: ${DateCalculator.formatDisplayDate(item.effectiveDateMillis, config.zoneId)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (targetDate != null) {
                            Text(
                                text = "Después: ${DateCalculator.formatDisplayDate(targetDate, config.zoneId)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // 2. Date & Time Section
            SectionCard(
                title = "Fecha y hora",
                icon = Icons.Default.Schedule
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        DateEditMode.SHIFT to "Desplazar",
                        DateEditMode.FIXED to "Fecha fija",
                        DateEditMode.NONE to "Sin cambio"
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = config.dateMode == mode,
                            onClick = { onUpdateConfig { it.copy(dateMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(index, modes.size)
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                when (config.dateMode) {
                    DateEditMode.SHIFT -> {
                        Text(
                            text = "Atajos rápidos",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AssistChip(onClick = { onAddShiftDelta(1, 0, 0, 0, 0, 0) }, label = { Text("+1 año") })
                            AssistChip(onClick = { onAddShiftDelta(-1, 0, 0, 0, 0, 0) }, label = { Text("-1 año") })
                            AssistChip(onClick = { onAddShiftDelta(0, 1, 0, 0, 0, 0) }, label = { Text("+1 mes") })
                            AssistChip(onClick = { onAddShiftDelta(0, -1, 0, 0, 0, 0) }, label = { Text("-1 mes") })
                            AssistChip(onClick = { onAddShiftDelta(0, 0, 1, 0, 0, 0) }, label = { Text("+1 día") })
                            AssistChip(onClick = { onAddShiftDelta(0, 0, -1, 0, 0, 0) }, label = { Text("-1 día") })
                            AssistChip(onClick = { onAddShiftDelta(0, 0, 0, 1, 0, 0) }, label = { Text("+1 h") })
                            AssistChip(onClick = { onAddShiftDelta(0, 0, 0, -1, 0, 0) }, label = { Text("-1 h") })
                            AssistChip(onClick = onResetShiftDelta, label = { Text("Reset") })
                        }

                        Spacer(Modifier.height(12.dp))
                        val d = config.shiftDelta
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeltaStepper("Años", d.years, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(delta, 0, 0, 0, 0, 0)
                            }
                            DeltaStepper("Meses", d.months, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(0, delta, 0, 0, 0, 0)
                            }
                            DeltaStepper("Días", d.days, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(0, 0, delta, 0, 0, 0)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeltaStepper("Horas", d.hours, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(0, 0, 0, delta, 0, 0)
                            }
                            DeltaStepper("Min", d.minutes, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(0, 0, 0, 0, delta, 0)
                            }
                            DeltaStepper("Seg", d.seconds, Modifier.weight(1f)) { delta ->
                                onAddShiftDelta(0, 0, 0, 0, 0, delta)
                            }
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
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("%02d/%02d/%04d".format(zdt.dayOfMonth, zdt.monthValue, zdt.year))
                            }
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("%02d:%02d".format(zdt.hour, zdt.minute))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Incrementar +1 seg por archivo", style = MaterialTheme.typography.bodyMedium)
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

                    DateEditMode.NONE -> {
                        Text(
                            text = "Las fechas originales no se modificarán.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        GpsEditMode.CLEAR to "Borrar GPS"
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = config.gpsMode == mode,
                            onClick = { onUpdateConfig { it.copy(gpsMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(index, modes.size)
                        ) {
                            Text(label, maxLines = 1)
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
                            value = pasteInput,
                            onValueChange = { pasteInput = it },
                            label = { Text("Pegar coords o link Google Maps") },
                            placeholder = { Text("19.4326, -99.1332") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (onPasteCoordinates(pasteInput)) {
                                    pasteInput = ""
                                }
                            }
                        ) {
                            Text("Usar")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = config.latitude?.toString().orEmpty(),
                            onValueChange = { txt ->
                                onUpdateConfig { it.copy(latitude = txt.toDoubleOrNull()) }
                            },
                            label = { Text("Latitud") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = config.longitude?.toString().orEmpty(),
                            onValueChange = { txt ->
                                onUpdateConfig { it.copy(longitude = txt.toDoubleOrNull()) }
                            },
                            label = { Text("Longitud") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onUseCurrentLocation,
                        modifier = Modifier.fillMaxWidth()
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

            // 4. Description / Title Section (Collapsible)
            CollapsibleSectionCard(
                title = "Descripción / Título",
                subtitle = if (config.editDescription) {
                    config.description.ifBlank { "Vacío (borrará descripción)" }
                } else {
                    "Opcional · Sin cambios"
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
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 5. Save Options (Collapsible)
            CollapsibleSectionCard(
                title = "Opciones de guardado",
                subtitle = if (config.overwriteOriginals) "Sobrescribir originales" else "Guardar copias en MetaShift",
                icon = Icons.Default.Save,
                expanded = saveExpanded,
                onToggle = { saveExpanded = !saveExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sobrescribir originales", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (config.overwriteOriginals) {
                                    "Edita los archivos en su carpeta original (pedirá 1 confirmación del sistema)"
                                } else {
                                    "Guarda copias en Pictures/MetaShift y Movies/MetaShift sin tocar los originales"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.overwriteOriginals,
                            onCheckedChange = { checked ->
                                onUpdateConfig { it.copy(overwriteOriginals = checked) }
                            }
                        )
                    }

                    if (hasHeic) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Convertir HEIC a JPEG (95%)", style = MaterialTheme.typography.bodyMedium)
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
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // DatePicker Dialog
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

    // TimePicker Dialog
    if (showTimePicker) {
        val currentZdt = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
        val timePickerState = rememberTimePickerState(
            initialHour = currentZdt.hour,
            initialMinute = currentZdt.minute,
            is24Hour = true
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

    // Batch Processing Progress Dialog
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
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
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
                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun DeltaStepper(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    onDelta: (Int) -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { onDelta(-1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar $label", modifier = Modifier.size(16.dp))
                }
                Text(
                    text = if (value > 0) "+$value" else value.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = { onDelta(1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar $label", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
