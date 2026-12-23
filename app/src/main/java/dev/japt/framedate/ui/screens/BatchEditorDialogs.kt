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
import coil.compose.AsyncImage
import coil.imageLoader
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BatchEditorModals(
    uiState: FrameDateUiState,
    config: BatchEditConfig,
    use24h: Boolean,
    showDatePicker: Boolean,
    onDismissDatePicker: () -> Unit,
    showTimePicker: Boolean,
    onDismissTimePicker: () -> Unit,
    inspectedItem: MediaItem?,
    onDismissInspectedItem: () -> Unit,
    showSavePresetDialog: Boolean,
    newPresetName: String,
    onNewPresetNameChange: (String) -> Unit,
    onDismissSavePresetDialog: () -> Unit,
    onUpdateConfig: ((BatchEditConfig) -> BatchEditConfig) -> Unit,
    onSavePreset: (String) -> Unit
) {
    if (showDatePicker) {
        val currentZdt = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
        val initialUtcMillis = currentZdt.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { onDismissDatePicker() },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtc ->
                            val pickedDate = Instant.ofEpochMilli(selectedUtc).atZone(ZoneOffset.UTC).toLocalDate()
                            val combined = ZonedDateTime.of(pickedDate, currentZdt.toLocalTime(), config.zoneId)
                            onUpdateConfig { it.copy(fixedDateTimeMillis = combined.toInstant().toEpochMilli()) }
                        }
                        onDismissDatePicker()
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { onDismissDatePicker() }) { Text("Cancelar") }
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
            onDismissRequest = { onDismissTimePicker() },
            title = { Text("Seleccionar hora") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedTime = LocalTime.of(timePickerState.hour, timePickerState.minute, 0)
                        val combined = ZonedDateTime.of(currentZdt.toLocalDate(), pickedTime, config.zoneId)
                        onUpdateConfig { it.copy(fixedDateTimeMillis = combined.toInstant().toEpochMilli()) }
                        onDismissTimePicker()
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { onDismissTimePicker() }) { Text("Cancelar") }
            }
        )
    }

    inspectedItem?.let { meta ->
        ModalBottomSheet(
            onDismissRequest = { onDismissInspectedItem() },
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
            onDismissRequest = { onDismissSavePresetDialog() },
            title = { Text("Guardar preset") },
            text = {
                OutlinedTextField(
                    value = newPresetName,
                    onValueChange = onNewPresetNameChange,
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
                            onDismissSavePresetDialog()
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { onDismissSavePresetDialog() }) { Text("Cancelar") }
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
                    dev.japt.framedate.ui.theme.JaptHairlineProgress(
                        progress = { fraction }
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
