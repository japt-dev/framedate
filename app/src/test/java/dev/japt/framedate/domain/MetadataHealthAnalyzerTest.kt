package dev.japt.framedate.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class MetadataHealthAnalyzerTest {

    private val mexicoZone = ZoneId.of("America/Mexico_City")
    private val now = ZonedDateTime.of(2026, 12, 18, 12, 0, 0, 0, mexicoZone).toInstant().toEpochMilli()

    @Test
    fun flagsFutureDates() {
        val future = ZonedDateTime.of(2027, 1, 15, 10, 0, 0, 0, mexicoZone).toInstant().toEpochMilli()
        assertEquals(
            MetadataHealthIssue.FUTURE_DATE,
            MetadataHealthAnalyzer.analyze("IMG_001.jpg", future, now, mexicoZone)
        )
    }

    @Test
    fun flagsFilenameDateMismatch() {
        val fileDate = ZonedDateTime.of(2026, 12, 18, 10, 0, 0, 0, mexicoZone).toInstant().toEpochMilli()
        assertEquals(
            MetadataHealthIssue.FILENAME_DATE_MISMATCH,
            MetadataHealthAnalyzer.analyze("IMG-20251218-WA0001.jpg", fileDate, now, mexicoZone)
        )
    }

    @Test
    fun flagsMissingOrPre2000Dates() {
        assertEquals(
            MetadataHealthIssue.MISSING_OR_INVALID_DATE,
            MetadataHealthAnalyzer.analyze("IMG_001.jpg", 0L, now, mexicoZone)
        )
    }

    @Test
    fun returnsNullForHealthyFile() {
        val validDate = ZonedDateTime.of(2026, 12, 18, 10, 0, 0, 0, mexicoZone).toInstant().toEpochMilli()
        assertNull(
            MetadataHealthAnalyzer.analyze("20261218_100000.jpg", validDate, now, mexicoZone)
        )
    }
}
