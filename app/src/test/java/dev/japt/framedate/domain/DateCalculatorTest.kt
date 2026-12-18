package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.BatchEditConfig
import dev.japt.framedate.domain.model.DateEditMode
import dev.japt.framedate.domain.model.DateShiftDelta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DateCalculatorTest {

    private val mexicoZone = ZoneId.of("America/Mexico_City")

    @Test
    fun shiftByOneYearPreservesExactTimeOfDay() {
        val original = ZonedDateTime.of(2025, 12, 18, 14, 35, 12, 0, mexicoZone)
            .toInstant().toEpochMilli()

        val config = BatchEditConfig(
            dateMode = DateEditMode.SHIFT,
            shiftDelta = DateShiftDelta(years = 1),
            zoneId = mexicoZone
        )

        val target = DateCalculator.computeTargetDate(original, 0, config)!!
        assertEquals("2026:12:18 14:35:12", DateCalculator.formatExifDateTime(target, mexicoZone))
        assertEquals("-06:00", DateCalculator.formatExifOffset(target, mexicoZone))
    }

    @Test
    fun fixedDateWithIncrementAddsOneSecondPerPhoto() {
        val fixed = ZonedDateTime.of(2026, 6, 10, 18, 0, 0, 0, mexicoZone)
            .toInstant().toEpochMilli()

        val config = BatchEditConfig(
            dateMode = DateEditMode.FIXED,
            fixedDateTimeMillis = fixed,
            incrementSecondsPerItem = true,
            zoneId = mexicoZone
        )

        val first = DateCalculator.computeTargetDate(0L, 0, config)!!
        val fourth = DateCalculator.computeTargetDate(0L, 3, config)!!
        assertEquals("2026:06:10 18:00:00", DateCalculator.formatExifDateTime(first, mexicoZone))
        assertEquals("2026:06:10 18:00:03", DateCalculator.formatExifDateTime(fourth, mexicoZone))
    }

    @Test
    fun parseExifDateTimeRespectsOffset() {
        val millis = DateCalculator.parseExifDateTime("2025:11:05 09:15:30", "-06:00", mexicoZone)!!
        assertEquals("2025:11:05 09:15:30", DateCalculator.formatExifDateTime(millis, mexicoZone))
    }

    @Test
    fun zeroShiftReturnsNull() {
        val config = BatchEditConfig(
            dateMode = DateEditMode.SHIFT,
            shiftDelta = DateShiftDelta(),
            zoneId = mexicoZone
        )
        assertNull(DateCalculator.computeTargetDate(1_700_000_000_000L, 0, config))
    }

    @Test
    fun customIncrementStepAndFilenameTimestampWorkCorrectly() {
        val fixed = ZonedDateTime.of(2026, 12, 18, 14, 30, 0, 0, mexicoZone)
            .toInstant().toEpochMilli()
        val config = BatchEditConfig(
            dateMode = DateEditMode.FIXED,
            fixedDateTimeMillis = fixed,
            incrementSecondsPerItem = true,
            incrementStepSeconds = 5,
            zoneId = mexicoZone
        )
        val third = DateCalculator.computeTargetDate(0L, 2, config)!!
        assertEquals("20261218_143010", DateCalculator.formatFilenameTimestamp(third, mexicoZone))
    }

    @Test
    fun fromFilenameModeExtractsAndIncrementsDateOnlyFiles() {
        val config = BatchEditConfig(
            dateMode = DateEditMode.FROM_FILENAME,
            incrementSecondsPerItem = true,
            incrementStepSeconds = 5,
            zoneId = mexicoZone
        )
        val first = DateCalculator.computeTargetDate(0L, 0, config, "IMG-20251218-WA0001.jpg")!!
        val second = DateCalculator.computeTargetDate(0L, 1, config, "IMG-20251218-WA0002.jpg")!!
        assertEquals("2025:12:18 12:00:00", DateCalculator.formatExifDateTime(first, mexicoZone))
        assertEquals("2025:12:18 12:00:05", DateCalculator.formatExifDateTime(second, mexicoZone))
    }

    @Test
    fun computeDeltaBetweenAlignsSourceWithReferencePhoto() {
        val wrongCamera = ZonedDateTime.of(2025, 12, 18, 10, 0, 0, 0, mexicoZone).toInstant().toEpochMilli()
        val phoneRef = ZonedDateTime.of(2026, 12, 18, 12, 15, 30, 0, mexicoZone).toInstant().toEpochMilli()

        val delta = DateCalculator.computeDeltaBetween(wrongCamera, phoneRef, mexicoZone)
        assertEquals(1, delta.years)
        assertEquals(0, delta.months)
        assertEquals(0, delta.days)
        assertEquals(2, delta.hours)
        assertEquals(15, delta.minutes)
        assertEquals(30, delta.seconds)

        val aligned = DateCalculator.applyShift(wrongCamera, delta, mexicoZone)
        assertEquals(phoneRef, aligned)
    }
}
