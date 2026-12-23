package dev.japt.framedate.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.japt.framedate.domain.BatchReportFormatter
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.model.BatchItemResult
import dev.japt.framedate.ui.theme.JaptPrefixLabel
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    results: List<BatchItemResult>,
    canUndo: Boolean = false,
    onUndoLastBatch: () -> Unit = {},
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val successCount = results.count { it.success }
    val failureCount = results.size - successCount

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text("Resumen del lote", style = MaterialTheme.typography.titleLarge) }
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (canUndo) {
                        OutlinedButton(
                            onClick = onUndoLastBatch,
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Deshacer cambios de este lote")
                        }
                    }
                    if (results.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                val csv = BatchReportFormatter.toCsv(results)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_SUBJECT, "FrameDate — Reporte de lote (${results.size} archivos)")
                                    putExtra(Intent.EXTRA_TEXT, csv)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir reporte CSV"))
                            },
                            shape = RoundedCornerShape(JaptTokens.ControlRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Compartir reporte CSV")
                        }
                    }
                    Button(
                        onClick = onDone,
                        shape = RoundedCornerShape(JaptTokens.ControlRadius),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    ) {
                        Text("Volver a mis carpetas")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    border = if (failureCount == 0) japtGridBorder() else dev.japt.framedate.ui.theme.japtDangerBorder(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (failureCount == 0) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = if (failureCount == 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                JaptTokens.Crimson
                            }
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            JaptPrefixLabel(
                                prefix = if (failureCount == 0) "OK" else "ERR",
                                label = if (failureCount == 0) "BATCH COMPLETADO" else "REVISAR ERRORES",
                                isError = failureCount > 0
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (failureCount == 0) {
                                    "¡Listo! $successCount de ${results.size} actualizados"
                                } else {
                                    "$successCount exitosos, $failureCount con error"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ya puedes subir estos archivos a Google Photos con sus fechas corregidas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(results, key = { it.item.id }) { res ->
                Card(
                    shape = RoundedCornerShape(JaptTokens.CardRadius),
                    border = if (res.success) japtGridBorder() else dev.japt.framedate.ui.theme.japtDangerBorder(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (res.success) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (res.success) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                JaptTokens.Crimson
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.item.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "/${res.item.fullDisplayPath}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            res.newDateMillis?.let { newDate ->
                                Text(
                                    text = "Nueva fecha: ${DateCalculator.formatDisplayDate(newDate)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = res.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (res.success) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    dev.japt.framedate.ui.theme.japtDangerTextColor()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
