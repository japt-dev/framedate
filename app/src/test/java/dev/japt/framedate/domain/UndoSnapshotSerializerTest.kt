package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.MediaFormat
import dev.japt.framedate.domain.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UndoSnapshotSerializerTest {

    @Test
    fun roundTripPreservesAllUndoEntryFields() {
        val snapshot = BatchUndoSnapshot(
            timestampMillis = 1_797_620_000_000L,
            summaryLabel = "+1a · 2 archivos",
            entries = listOf(
                UndoEntry(
                    uriString = "content://media/external/images/media/42",
                    displayName = "IMG_001.jpg",
                    mimeType = "image/jpeg",
                    kind = MediaKind.IMAGE,
                    format = MediaFormat.JPEG,
                    isFromSaf = false,
                    originalDateMillis = 1_766_000_000_000L,
                    originalLatitude = 19.4326,
                    originalLongitude = -99.1332,
                    originalDescription = "Navidad"
                ),
                UndoEntry(
                    uriString = "content://media/external/video/media/99",
                    displayName = "VID_002.mp4",
                    mimeType = "video/mp4",
                    kind = MediaKind.VIDEO,
                    format = MediaFormat.MP4,
                    isFromSaf = false,
                    originalDateMillis = 1_766_000_060_000L,
                    originalLatitude = null,
                    originalLongitude = null,
                    originalDescription = null
                )
            )
        )

        val encoded = UndoSnapshotSerializer.serialize(snapshot)
        val decoded = UndoSnapshotSerializer.deserialize(encoded)

        assertNotNull(decoded)
        assertEquals(snapshot.timestampMillis, decoded!!.timestampMillis)
        assertEquals(snapshot.summaryLabel, decoded.summaryLabel)
        assertEquals(2, decoded.entries.size)
        assertEquals(snapshot.entries[0], decoded.entries[0])
        assertEquals(snapshot.entries[1], decoded.entries[1])
    }

    @Test
    fun blankInputReturnsNull() {
        assertNull(UndoSnapshotSerializer.deserialize(""))
    }
}
