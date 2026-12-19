package dev.japt.framedate.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

class BatchReportFormatterTest {

    @Test
    fun `escapes commas and double quotes per RFC 4180`() {
        assertEquals("simple.jpg", BatchReportFormatter.escapeCsv("simple.jpg"))
        assertEquals("\"foto, 1.jpg\"", BatchReportFormatter.escapeCsv("foto, 1.jpg"))
        assertEquals("\"nota \"\"especial\"\"\"", BatchReportFormatter.escapeCsv("nota \"especial\""))
    }

    @Test
    fun `generates CSV header and rows with before and after dates`() {
        val before = ZonedDateTime.of(2025, 6, 15, 10, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()
        val after = ZonedDateTime.of(2026, 6, 15, 10, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()
        val csv = BatchReportFormatter.rowsToCsv(
            rows = listOf(
                BatchReportRow(
                    displayName = "IMG_001.jpg",
                    fullPath = "/Pictures/Boda/IMG_001.jpg",
                    success = true,
                    beforeMillis = before,
                    afterMillis = after,
                    message = "Copia en Pictures/FrameDate"
                )
            ),
            zoneId = ZoneOffset.UTC
        )
        val lines = csv.trim().lines()
        assertEquals(2, lines.size)
        assertEquals("archivo,ruta,estado,fecha_anterior,fecha_nueva,detalle", lines[0])
        assertTrue(lines[1].startsWith("IMG_001.jpg,/Pictures/Boda/IMG_001.jpg,OK,"))
        assertTrue(lines[1].contains("2025"))
        assertTrue(lines[1].contains("2026"))
    }
}
