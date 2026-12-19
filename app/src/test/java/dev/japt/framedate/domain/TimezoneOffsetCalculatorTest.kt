package dev.japt.framedate.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneOffset

class TimezoneOffsetCalculatorTest {

    @Test
    fun `parses standard positive and negative EXIF offsets`() {
        assertEquals(ZoneOffset.ofHours(-6), TimezoneOffsetCalculator.parseOffset("-06:00"))
        assertEquals(ZoneOffset.ofHours(9), TimezoneOffsetCalculator.parseOffset("+09:00"))
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), TimezoneOffsetCalculator.parseOffset("+05:30"))
        assertEquals(ZoneOffset.UTC, TimezoneOffsetCalculator.parseOffset("+00:00"))
        assertEquals(ZoneOffset.UTC, TimezoneOffsetCalculator.parseOffset("Z"))
    }

    @Test
    fun `rejects invalid or out-of-range offsets`() {
        assertNull(TimezoneOffsetCalculator.parseOffset(""))
        assertNull(TimezoneOffsetCalculator.parseOffset("09:00")) // missing sign
        assertNull(TimezoneOffsetCalculator.parseOffset("+15:00")) // > +14:00
        assertNull(TimezoneOffsetCalculator.parseOffset("-13:00")) // < -12:00
        assertNull(TimezoneOffsetCalculator.parseOffset("+05:75")) // invalid minutes
    }

    @Test
    fun `formats ZoneOffset into canonical EXIF OffsetTime`() {
        assertEquals("+00:00", TimezoneOffsetCalculator.formatExifOffset(ZoneOffset.UTC))
        assertEquals("-06:00", TimezoneOffsetCalculator.formatExifOffset(ZoneOffset.ofHours(-6)))
        assertEquals("+09:00", TimezoneOffsetCalculator.formatExifOffset(ZoneOffset.ofHours(9)))
        assertEquals("+05:30", TimezoneOffsetCalculator.formatExifOffset(ZoneOffset.ofHoursMinutes(5, 30)))
    }

    @Test
    fun `all common presets are valid EXIF offsets`() {
        TimezoneOffsetCalculator.commonPresets.forEach { preset ->
            assertNotNull("Invalid preset ${preset.label}", TimezoneOffsetCalculator.normalize(preset.offset))
        }
    }
}
