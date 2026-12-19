package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

class FilenameTemplateFormatterTest {

    private val sampleMillis = ZonedDateTime.of(2025, 6, 15, 10, 5, 30, 0, ZoneOffset.UTC)
        .toInstant().toEpochMilli()

    @Test
    fun `formats STANDARD pattern for image and video`() {
        val imgName = FilenameTemplateFormatter.format(
            pattern = FilenameTemplatePreset.STANDARD.pattern,
            originalName = "DSC0012.jpg",
            kind = MediaKind.IMAGE,
            epochMillis = sampleMillis,
            zoneId = ZoneOffset.UTC
        )
        assertEquals("IMG_20250615_100530.jpg", imgName)

        val vidName = FilenameTemplateFormatter.format(
            pattern = FilenameTemplatePreset.STANDARD.pattern,
            originalName = "clip.mp4",
            kind = MediaKind.VIDEO,
            epochMillis = sampleMillis,
            zoneId = ZoneOffset.UTC
        )
        assertEquals("VID_20250615_100530.mp4", vidName)
    }

    @Test
    fun `formats ISO_CLEAN with zero-padded sequence index`() {
        val first = FilenameTemplateFormatter.format(
            pattern = FilenameTemplatePreset.ISO_CLEAN.pattern,
            originalName = "foto.jpg",
            kind = MediaKind.IMAGE,
            epochMillis = sampleMillis,
            sequenceIndex = 0,
            zoneId = ZoneOffset.UTC
        )
        val twelfth = FilenameTemplateFormatter.format(
            pattern = FilenameTemplatePreset.ISO_CLEAN.pattern,
            originalName = "foto.jpg",
            kind = MediaKind.IMAGE,
            epochMillis = sampleMillis,
            sequenceIndex = 11,
            zoneId = ZoneOffset.UTC
        )
        assertEquals("2025-06-15_10-05-30_001.jpg", first)
        assertEquals("2025-06-15_10-05-30_012.jpg", twelfth)
    }

    @Test
    fun `sanitizes unsafe characters in prefix and original name`() {
        val name = FilenameTemplateFormatter.format(
            pattern = FilenameTemplatePreset.KEEP_NAME.pattern,
            originalName = "boda:2025/01.jpg",
            kind = MediaKind.IMAGE,
            epochMillis = sampleMillis,
            zoneId = ZoneOffset.UTC,
            prefix = "fix*_"
        )
        assertEquals("fix_20250615_100530_boda202501.jpg", name)
    }
}
