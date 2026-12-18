package dev.japt.metashift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CoordinateParserTest {

    @Test
    fun parsesDecimalCommaPair() {
        val point = CoordinateParser.parse("19.4326, -99.1332")
        assertNotNull(point)
        assertEquals(19.4326, point!!.latitude, 0.0001)
        assertEquals(-99.1332, point.longitude, 0.0001)
    }

    @Test
    fun parsesGoogleMapsUrl() {
        val point = CoordinateParser.parse("https://www.google.com/maps/@20.659698,-103.349609,15z")
        assertNotNull(point)
        assertEquals(20.659698, point!!.latitude, 0.0001)
        assertEquals(-103.349609, point.longitude, 0.0001)
    }

    @Test
    fun formatsAndParsesIso6709() {
        val iso = CoordinateParser.toIso6709(19.4326, -99.1332)
        assertEquals("+19.4326-099.1332/", iso)
        val parsed = CoordinateParser.parse(iso)
        assertNotNull(parsed)
        assertEquals(19.4326, parsed!!.latitude, 0.0001)
        assertEquals(-99.1332, parsed.longitude, 0.0001)
    }

    @Test
    fun rejectsOutOfRangeCoordinates() {
        assertNull(CoordinateParser.parse("95.0, -99.0"))
        assertNull(CoordinateParser.parse("not coordinates"))
    }
}
