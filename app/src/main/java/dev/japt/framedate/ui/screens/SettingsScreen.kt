package dev.japt.framedate.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.japt.framedate.BuildConfig
import dev.japt.framedate.R
import dev.japt.framedate.data.AppSettings
import dev.japt.framedate.data.FolderSortOrder
import dev.japt.framedate.data.ThemeMode
import dev.japt.framedate.domain.FilenameTemplateFormatter
import dev.japt.framedate.domain.FilenameTemplatePreset
import dev.japt.framedate.domain.model.MediaKind
import dev.japt.framedate.ui.FileViewMode
import dev.japt.framedate.ui.theme.JaptMarkIcon
import dev.japt.framedate.ui.theme.JaptPrefixLabel
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onShowOnboarding: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    var showHowToSheet by remember { mutableStateOf(false) }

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
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                title = {
                    Column {
                        Text("Ajustes", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Personalización y flujo de metadatos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Appearance (JAPT Swiss + optional Material You)
            SettingsGroup(title = "01 // APARIENCIA") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tema", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size, baseShape = RoundedCornerShape(JaptTokens.ControlRadius)),
                                icon = {}
                            ) {
                                Text(mode.label, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = "Color dinámico (Material You)",
                        subtitle = "Desactivado usa el tema oficial JAPT Swiss; activado adopta tu fondo de pantalla",
                        checked = settings.useDynamicColor,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(useDynamicColor = v) } }
                    )
                }

                SettingsDivider()
                SettingsSwitchRow(
                    title = "Negro AMOLED puro",
                    subtitle = "Usa #000000 en lugar de Carbon Matte (#0C0C0E)",
                    checked = settings.amoledBlack,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(amoledBlack = v) } }
                )
            }

            // 2. Save & Export Workflow (Lightroom / ExifToolGUI / XnView MP style)
            SettingsGroup(title = "02 // GUARDADO Y EXPORTACIÓN") {
                SettingsSwitchRow(
                    title = "Sobrescribir originales por defecto",
                    subtitle = if (settings.defaultOverwriteOriginals) {
                        "Edita in-place (0% pérdida de calidad en JPG/PNG/MP4)"
                    } else {
                        "Siempre guarda copias seguras sin tocar originales"
                    },
                    checked = settings.defaultOverwriteOriginals,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(defaultOverwriteOriginals = v) } }
                )

                SettingsDivider()
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Carpeta destino para copias", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Se guardarán en Pictures/${settings.copyFolderName.ifBlank { "FrameDate" }} y Movies/${settings.copyFolderName.ifBlank { "FrameDate" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = settings.copyFolderName,
                        onValueChange = { txt -> onUpdateSettings { it.copy(copyFolderName = txt) } },
                        singleLine = true,
                        shape = RoundedCornerShape(JaptTokens.CardRadius),
                        placeholder = { Text("FrameDate") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Prefijo de copias (opcional)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = settings.copyFilePrefix,
                        onValueChange = { txt -> onUpdateSettings { it.copy(copyFilePrefix = txt) } },
                        singleLine = true,
                        shape = RoundedCornerShape(JaptTokens.CardRadius),
                        placeholder = { Text("fixed_ (déjalo vacío para no agregar prefijo)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                SettingsDivider()
                SettingsSwitchRow(
                    title = "Renombrar copias por fecha",
                    subtitle = "Aplica un patrón automático con fecha y secuencia (como Photo Mechanic)",
                    checked = settings.renameCopiesByDate,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(renameCopiesByDate = v) } }
                )

                if (settings.renameCopiesByDate) {
                    SettingsDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Patrón de nombre", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilenameTemplatePreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = settings.renameTemplate == preset,
                                    onClick = { onUpdateSettings { it.copy(renameTemplate = preset) } },
                                    label = { Text(preset.label) },
                                    shape = RoundedCornerShape(JaptTokens.ControlRadius)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val previewName = FilenameTemplateFormatter.format(
                            pattern = settings.renameTemplate.pattern,
                            originalName = "DSC0042.jpg",
                            kind = MediaKind.IMAGE,
                            epochMillis = System.currentTimeMillis(),
                            sequenceIndex = 0,
                            prefix = settings.copyFilePrefix
                        )
                        Text(
                            text = "Vista previa: $previewName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                SettingsDivider()
                SettingsSwitchRow(
                    title = "Convertir HEIC a JPEG automáticamente",
                    subtitle = "Garantiza que Google Photos lea el EXIF de fotos de iPhone",
                    checked = settings.defaultConvertHeicToJpeg,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(defaultConvertHeicToJpeg = v) } }
                )

                if (settings.defaultConvertHeicToJpeg) {
                    SettingsDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Calidad JPEG para conversión HEIC", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(90, 95, 100).forEach { q ->
                                FilterChip(
                                    selected = settings.heicJpegQuality == q,
                                    onClick = { onUpdateSettings { it.copy(heicJpegQuality = q) } },
                                    label = { Text("$q%") },
                                    shape = RoundedCornerShape(JaptTokens.ControlRadius)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Date, Time & Browsing (DigiKam / Bridge style)
            SettingsGroup(title = "03 // FECHAS Y NAVEGACIÓN") {
                SettingsSwitchRow(
                    title = "Formato de 24 horas",
                    subtitle = if (settings.use24HourFormat) "Ejemplo: 18/12/2026 14:30:00" else "Ejemplo: 18/12/2026 02:30:00 PM",
                    checked = settings.use24HourFormat,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(use24HourFormat = v) } }
                )

                SettingsDivider()
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Incremento por archivo (Fecha fija)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Separación entre cada foto para mantener el orden secuencial",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "1 s", 5 to "5 s", 10 to "10 s", 60 to "1 min").forEach { (sec, label) ->
                            FilterChip(
                                selected = settings.fixedDateIncrementSeconds == sec,
                                onClick = { onUpdateSettings { it.copy(fixedDateIncrementSeconds = sec) } },
                                label = { Text(label) },
                                shape = RoundedCornerShape(JaptTokens.ControlRadius)
                            )
                        }
                    }
                }

                SettingsDivider()
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Orden de carpetas", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        FolderSortOrder.entries.forEachIndexed { idx, order ->
                            SegmentedButton(
                                selected = settings.folderSortOrder == order,
                                onClick = { onUpdateSettings { it.copy(folderSortOrder = order) } },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = FolderSortOrder.entries.size, baseShape = RoundedCornerShape(JaptTokens.ControlRadius)),
                                icon = {}
                            ) {
                                Text(order.label, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                SettingsDivider()
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Vista predeterminada de archivos", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val modes = listOf(FileViewMode.LIST to "Lista (rutas)", FileViewMode.GRID to "Cuadrícula")
                        modes.forEachIndexed { idx, (mode, label) ->
                            SegmentedButton(
                                selected = settings.defaultFileViewMode == mode,
                                onClick = { onUpdateSettings { it.copy(defaultFileViewMode = mode) } },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size, baseShape = RoundedCornerShape(JaptTokens.ControlRadius)),
                                icon = {}
                            ) {
                                Text(label, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                SettingsDivider()
                SettingsSwitchRow(
                    title = "Incluir subcarpetas al abrir carpeta",
                    subtitle = "Recorre carpetas anidadas automáticamente (ideal para ZIPs descomprimidos)",
                    checked = settings.includeSubfoldersOnFolderImport,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(includeSubfoldersOnFolderImport = v) } }
                )
            }

            // 4. About & Privacy (Play Store requirement)
            SettingsGroup(title = "04 // ACERCA DE") {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JaptMarkIcon(size = 32.dp)
                    Column {
                        Text(
                            text = "JAPT // FrameDate v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${BuildConfig.APPLICATION_ID} · ${stringResource(R.string.about_offline_badge)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://japt.dev"))
                                )
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "by JAPT. · japt.dev",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Jorge Pulido · @pulido.dev",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/japt-dev/framedate"))
                                )
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Código abierto (GitHub)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "github.com/japt-dev/framedate · MIT",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://japt.dev/framedate/privacy"))
                                )
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.about_privacy_policy),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.about_privacy_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHowToSheet = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cómo usar FrameDate",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Guía rápida de casos comunes y filtro Revisar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onShowOnboarding)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ver guía de inicio",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Repasa cómo funciona FrameDate en 3 pasos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Reset button
            OutlinedButton(
                onClick = onResetDefaults,
                shape = RoundedCornerShape(JaptTokens.ControlRadius),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text("Restablecer valores predeterminados")
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showHowToSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHowToSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = JaptTokens.CardRadius, topEnd = JaptTokens.CardRadius),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Cómo usar FrameDate",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                HowToTipCard(
                    title = "1. Fotos con 1 año o varias horas mal",
                    body = "Abre tu carpeta (o toca Editar en la carpeta), elige '+1 año' / '-1 año' o toca 'Sincronizar con foto de referencia' para calcular el desfase exacto automáticamente."
                )
                HowToTipCard(
                    title = "2. Fotos de WhatsApp o descargas sin fecha",
                    body = "En Fecha y hora elige el modo 'Nombre'. FrameDate extrae la fecha real desde nombres tipo IMG-YYYYMMDD-WA..., Pixel (PXL_) o Samsung."
                )
                HowToTipCard(
                    title = "3. ¿Qué detecta el chip 'Revisar'?",
                    body = "Encuentra automáticamente archivos sin fecha válida (antes del año 2000), fechas en el futuro (+24 h) o archivos cuya fecha real difiere más de 24 h de la fecha en su nombre."
                )
                HowToTipCard(
                    title = "4. Sin pérdida de calidad y reversible",
                    body = "En JPG, PNG, WebP, MP4 y MOV solo se editan las cabeceras de metadatos (0% recompresión). Puedes usar 'Copias seguras' o 'Sobrescribir' y revertir con 'Deshacer'."
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HowToTipCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(JaptTokens.CardRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = japtGridBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val parts = title.split(" // ", limit = 2)
        if (parts.size == 2) {
            JaptPrefixLabel(
                prefix = parts[0],
                label = parts[1],
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(JaptTokens.CardRadius),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = japtGridBorder()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
