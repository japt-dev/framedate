package dev.japt.framedate.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.FilenameDateParser
import dev.japt.framedate.domain.MetadataHealthAnalyzer
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.domain.model.MediaKind
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetadataDetailScreen(
    item: MediaItem,
    isLoading: Boolean,
    use24h: Boolean,
    onBack: () -> Unit,
    onEditItem: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val zoneId = remember { ZoneId.systemDefault() }
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }
    val healthIssue = remember(item) { MetadataHealthAnalyzer.analyze(item) }
    val filenameDate = remember(item.displayName, zoneId) {
        FilenameDateParser.parse(item.displayName, zoneId)
    }
    val sizeLabel = remember(item.sizeBytes) {
        if (item.sizeBytes > 0L) Formatter.formatShortFileSize(context, item.sizeBytes) else "Desconocido"
    }
    val cameraName = remember(item.cameraMake, item.cameraModel) {
        listOfNotNull(item.cameraMake, item.cameraModel)
            .distinct()
            .joinToString(" ")
            .trim()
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
                            text = item.displayName,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = listOfNotNull(
                            item.format.badge,
                            sizeLabel,
                            item.resolution
                        ).joinToString(" · ")
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val summary = buildMetadataClipboardText(item, zoneId, use24h, sizeLabel, cameraName)
                            copyToClipboard(context, "FrameDate Metadatos", summary)
                            onShowMessage("Metadatos copiados al portapapeles")
                        },
                        shape = RoundedCornerShape(JaptTokens.ControlRadius),
                        modifier = Modifier.heightIn(min = 52.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copiar", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onEditItem,
                        shape = RoundedCornerShape(JaptTokens.ControlRadius),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Editar este archivo", maxLines = 1, softWrap = false)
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
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // 1. Visual Preview Card (Swiss 4dp + 1dp border)
            Surface(
                shape = RoundedCornerShape(JaptTokens.CardRadius),
                border = japtGridBorder(),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(item.uri)
                            .crossfade(true)
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = item.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(JaptTokens.BadgeRadius),
                        border = japtGridBorder(),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (item.kind == MediaKind.VIDEO) "VIDEO · ${item.format.badge}" else item.format.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 2. Health Issue Alert (when applicable)
            if (healthIssue != null) {
                Card(
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    border = japtGridBorder(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = healthIssue.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Google Photos podría ordenar este archivo en la fecha equivocada.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // 3. Dates & Timezone Card
            DetailGroupCard(title = "Fechas y zona horaria", icon = Icons.Default.Schedule) {
                DetailKeyValueRow(
                    label = if (item.kind == MediaKind.VIDEO) "Fecha MP4/MOV" else "Fecha EXIF",
                    value = item.exifDateMillis?.let {
                        DateCalculator.formatDisplayDate(it, zoneId, use24h)
                    } ?: "Sin fecha embebida"
                )
                DetailRowDivider()
                DetailKeyValueRow(
                    label = "Zona EXIF",
                    value = item.exifOffsetTime?.let { "UTC$it" } ?: "Sin zona horaria embebida"
                )
                DetailRowDivider()
                DetailKeyValueRow(
                    label = "MediaStore",
                    value = DateCalculator.formatDisplayDate(item.dateTakenMillis, zoneId, use24h)
                )
                if (filenameDate != null) {
                    DetailRowDivider()
                    DetailKeyValueRow(
                        label = "En el nombre",
                        value = DateCalculator.formatDisplayDate(filenameDate.epochMillis, zoneId, use24h)
                    )
                }
            }

            // 4. Camera & Capture Card (when any camera info exists)
            val hasCameraInfo = cameraName.isNotBlank() || item.lensModel != null ||
                item.exposureSummary != null || item.resolution != null
            if (hasCameraInfo) {
                DetailGroupCard(title = "Cámara y captura", icon = Icons.Default.CameraAlt) {
                    var first = true
                    if (cameraName.isNotBlank()) {
                        DetailKeyValueRow("Cámara", cameraName)
                        first = false
                    }
                    item.lensModel?.let { lens ->
                        if (!first) DetailRowDivider()
                        DetailKeyValueRow("Lente", lens)
                        first = false
                    }
                    item.exposureSummary?.let { exp ->
                        if (!first) DetailRowDivider()
                        DetailKeyValueRow("Exposición", exp)
                        first = false
                    }
                    item.resolution?.let { res ->
                        if (!first) DetailRowDivider()
                        DetailKeyValueRow("Resolución", res)
                    }
                }
            }

            // 5. GPS Location Card
            DetailGroupCard(title = "Ubicación GPS", icon = Icons.Default.LocationOn) {
                if (item.latitude != null && item.longitude != null) {
                    val coords = "%.5f, %.5f".format(item.latitude, item.longitude)
                    DetailKeyValueRow("Coordenadas", coords)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "Coordenadas GPS", coords)
                                onShowMessage("Coordenadas copiadas")
                            },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copiar", maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                val geoUri = Uri.parse("geo:${item.latitude},${item.longitude}?q=${item.latitude},${item.longitude}(${Uri.encode(item.displayName)})")
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }
                                    .onFailure { onShowMessage("No se encontró una app de mapas") }
                            },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ver en Maps", maxLines = 1, softWrap = false)
                        }
                    }
                } else {
                    Text(
                        text = "Sin coordenadas GPS embebidas en este archivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. File & Authorship Card
            DetailGroupCard(title = "Archivo y autoría", icon = Icons.Default.Description) {
                DetailKeyValueRow("Ruta", "/${item.fullDisplayPath}")
                DetailRowDivider()
                DetailKeyValueRow("Formato", "${item.format.badge} (${item.mimeType})")
                DetailRowDivider()
                DetailKeyValueRow("Tamaño", sizeLabel)
                item.artist?.let { artist ->
                    DetailRowDivider()
                    DetailKeyValueRow("Autor", artist)
                }
                item.copyright?.let { copy ->
                    DetailRowDivider()
                    DetailKeyValueRow("Copyright", copy)
                }
                item.description?.let { desc ->
                    DetailRowDivider()
                    DetailKeyValueRow("Descripción", desc)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailGroupCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(JaptTokens.CardRadius),
        border = japtGridBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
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
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(104.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DetailRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun buildMetadataClipboardText(
    item: MediaItem,
    zoneId: ZoneId,
    use24h: Boolean,
    sizeLabel: String,
    cameraName: String
): String {
    return buildString {
        appendLine("Archivo: ${item.displayName}")
        appendLine("Ruta: /${item.fullDisplayPath}")
        appendLine("Formato: ${item.format.badge} (${item.mimeType}) · $sizeLabel")
        appendLine("Fecha: ${DateCalculator.formatDisplayDate(item.effectiveDateMillis, zoneId, use24h)}")
        item.exifOffsetTime?.let { appendLine("Zona EXIF: UTC$it") }
        if (cameraName.isNotBlank()) appendLine("Cámara: $cameraName")
        item.lensModel?.let { appendLine("Lente: $it") }
        item.exposureSummary?.let { appendLine("Exposición: $it") }
        item.resolution?.let { appendLine("Resolución: $it") }
        if (item.latitude != null && item.longitude != null) {
            appendLine("GPS: %.5f, %.5f".format(item.latitude, item.longitude))
        }
        item.artist?.let { appendLine("Autor: $it") }
        item.copyright?.let { appendLine("Copyright: $it") }
        item.description?.let { appendLine("Descripción: $it") }
    }.trim()
}
