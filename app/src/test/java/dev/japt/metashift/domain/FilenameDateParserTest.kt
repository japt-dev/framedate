package dev.japt.metashift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class FilenameDateParserTest {

    private val mexicoZone = ZoneId.of("America/Mexico_City")

    @Test
    fun parsesSamsungAndPixelCompactDateTime() {
        val samsung = FilenameDateParser.parse("20251218_143512.jpg", mexicoZone)
        assertNotNull(samsung)
        assertTrue(samsung!!.hasExplicitTime)
        assertEquals("2025:12:18 14:35:12", DateCalculator.formatExifDateTime(samsung.epochMillis, mexicoZone))

        val pixel = FilenameDateParser.parse("PXL_20250615_091245123.MP.jpg", mexicoZone)
        assertNotNull(pixel)
        assertTrue(pixel!!.hasExplicitTime)
        assertEquals("2025:06:15 09:12:45", DateCalculator.formatExifDateTime(pixel.epochMillis, mexicoZone))
    }

    @Test
    fun parsesWhatsAppDateOnly() {
        val wa = FilenameDateParser.parse("IMG-20251105-WA0042.jpg", mexicoZone)
        assertNotNull(wa)
        assertFalse(wa!!.hasExplicitTime)
        assertEquals("2025:11:05 12:00:00", DateCalculator.formatExifDateTime(wa.epochMillis, mexicoZone))
    }

    @Test
    fun parsesIsoSeparatedDateTimeAndDateOnly() {
        val full = FilenameDateParser.parse("Photo 2024-02-29 18.05.33.png", mexicoZone)
        assertNotNull(full)
        assertTrue(full!!.hasExplicitTime)
        assertEquals("2024:02:29 18:05:33", DateCalculator.formatExifDateTime(full.epochMillis, mexicoZone))

        val dateOnly = FilenameDateParser.parse("vacaciones_2025-07-04.mp4", mexicoZone)
        assertNotNull(dateOnly)
        assertFalse(dateOnly!!.hasExplicitTime)
        assertEquals("2025:07:04 12:00:00", DateCalculator.formatExifDateTime(dateOnly.epochMillis, mexicoZone))
    }

    @Test
    fun rejectsInvalidCalendarDatesAndNonDateNames() {
        assertNull(FilenameDateParser.parse("IMG_20250230_120000.jpg", mexicoZone)) // Feb 30 invalid
        assertNull(FilenameDateParser.parse("IMG_1234.jpg", mexicoZone))
        assertNull(FilenameDateParser.parse("foto_familia.png", mexicoZone))
    }
}
