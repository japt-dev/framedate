package com.japt.metashift.domain

import com.japt.metashift.domain.model.MediaFormat
import com.japt.metashift.domain.model.MediaKind

data class UndoEntry(
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val kind: MediaKind,
    val format: MediaFormat,
    val isFromSaf: Boolean,
    val originalDateMillis: Long,
    val originalLatitude: Double?,
    val originalLongitude: Double?,
    val originalDescription: String?
)

data class BatchUndoSnapshot(
    val timestampMillis: Long,
    val summaryLabel: String,
    val entries: List<UndoEntry>
)

/**
 * Dependency-free deterministic serializer for the last batch Undo snapshot (JVM unit-testable).
 */
object UndoSnapshotSerializer {
    private const val FIELD_SEP = "\t"
    private const val LINE_SEP = "\n"

    fun serialize(snapshot: BatchUndoSnapshot): String {
        val header = listOf(
            snapshot.timestampMillis.toString(),
            sanitize(snapshot.summaryLabel)
        ).joinToString(FIELD_SEP)

        val rows = snapshot.entries.map { e ->
            listOf(
                sanitize(e.uriString),
                sanitize(e.displayName),
                sanitize(e.mimeType),
                e.kind.name,
                e.format.name,
                e.isFromSaf.toString(),
                e.originalDateMillis.toString(),
                e.originalLatitude?.toString().orEmpty(),
                e.originalLongitude?.toString().orEmpty(),
                sanitize(e.originalDescription.orEmpty())
            ).joinToString(FIELD_SEP)
        }
        return (listOf(header) + rows).joinToString(LINE_SEP)
    }

    fun deserialize(raw: String): BatchUndoSnapshot? {
        if (raw.isBlank()) return null
        val lines = raw.split(LINE_SEP).filter { it.isNotBlank() }
        if (lines.size < 2) return null

        val headerParts = lines.first().split(FIELD_SEP)
        if (headerParts.size < 2) return null
        val timestamp = headerParts[0].toLongOrNull() ?: return null
        val summary = headerParts[1]

        val entries = lines.drop(1).mapNotNull { line ->
            val p = line.split(FIELD_SEP)
            if (p.size < 10) return@mapNotNull null
            runCatching {
                UndoEntry(
                    uriString = p[0],
                    displayName = p[1],
                    mimeType = p[2],
                    kind = MediaKind.valueOf(p[3]),
                    format = MediaFormat.valueOf(p[4]),
                    isFromSaf = p[5].toBoolean(),
                    originalDateMillis = p[6].toLong(),
                    originalLatitude = p[7].toDoubleOrNull(),
                    originalLongitude = p[8].toDoubleOrNull(),
                    originalDescription = p[9].ifBlank { null }
                )
            }.getOrNull()
        }
        if (entries.isEmpty()) return null
        return BatchUndoSnapshot(timestamp, summary, entries)
    }

    private fun sanitize(value: String): String {
        return value.replace(FIELD_SEP, " ").replace(LINE_SEP, " ")
    }
}
