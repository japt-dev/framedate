package dev.japt.metashift.domain

import dev.japt.metashift.domain.model.BatchEditConfig
import dev.japt.metashift.domain.model.DateEditMode
import dev.japt.metashift.domain.model.DateShiftDelta
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object DateCalculator {

    private val exifFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")
    private val display24hFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
    private val display12hFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm:ss a")
    private val filenameTimestampFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    private val shortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    private val compactDayMonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")
    private val compactShortYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yy")
    private val gpsDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy:MM:dd")
    private val gpsTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun applyShift(originalMillis: Long, delta: DateShiftDelta, zoneId: ZoneId): Long {
        val original = Instant.ofEpochMilli(originalMillis).atZone(zoneId)
        val shifted = original
            .plusYears(delta.years.toLong())
            .plusMonths(delta.months.toLong())
            .plusDays(delta.days.toLong())
            .plusHours(delta.hours.toLong())
            .plusMinutes(delta.minutes.toLong())
            .plusSeconds(delta.seconds.toLong())
        return shifted.toInstant().toEpochMilli()
    }

    /**
     * Computes the exact DateShiftDelta needed to align [sourceMillis] with [referenceMillis].
     * Used by "Sync with reference photo" to automatically fix clock/year drift from another camera.
     */
    fun computeDeltaBetween(
        sourceMillis: Long,
        referenceMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DateShiftDelta {
        if (sourceMillis == referenceMillis) return DateShiftDelta()
        val sign = if (referenceMillis >= sourceMillis) 1 else -1
        val start = Instant.ofEpochMilli(minOf(sourceMillis, referenceMillis)).atZone(zoneId)
        val end = Instant.ofEpochMilli(maxOf(sourceMillis, referenceMillis)).atZone(zoneId)

        var cursor = start
        val period = Period.between(cursor.toLocalDate(), end.toLocalDate())
        var years = period.years
        var months = period.months
        var days = period.days

        cursor = cursor.plusYears(years.toLong()).plusMonths(months.toLong()).plusDays(days.toLong())
        if (cursor.isAfter(end)) {
            cursor = cursor.minusDays(1)
            days -= 1
            if (days < 0) {
                val recalculated = Period.between(start.toLocalDate(), cursor.toLocalDate())
                years = recalculated.years
                months = recalculated.months
                days = recalculated.days
            }
        }

        val rem = Duration.between(cursor, end)
        val totalSecs = rem.seconds
        val hours = (totalSecs / 3600L).toInt()
        val minutes = ((totalSecs % 3600L) / 60L).toInt()
        val seconds = (totalSecs % 60L).toInt()

        return DateShiftDelta(
            years = years * sign,
            months = months * sign,
            days = days * sign,
            hours = hours * sign,
            minutes = minutes * sign,
            seconds = seconds * sign
        )
    }

    fun computeTargetDate(
        originalMillis: Long,
        indexInBatch: Int,
        config: BatchEditConfig,
        displayName: String = ""
    ): Long? {
        return when (config.dateMode) {
            DateEditMode.NONE -> null
            DateEditMode.SHIFT -> {
                if (config.shiftDelta.isZero) null
                else applyShift(originalMillis, config.shiftDelta, config.zoneId)
            }
            DateEditMode.FIXED -> {
                val base = Instant.ofEpochMilli(config.fixedDateTimeMillis).atZone(config.zoneId)
                val adjusted = if (config.incrementSecondsPerItem) {
                    base.plusSeconds(indexInBatch.toLong() * config.incrementStepSeconds.toLong())
                } else {
                    base
                }
                adjusted.toInstant().toEpochMilli()
            }
            DateEditMode.FROM_FILENAME -> {
                val parsed = FilenameDateParser.parse(displayName, config.zoneId) ?: return null
                if (!parsed.hasExplicitTime && config.incrementSecondsPerItem) {
                    parsed.epochMillis + (indexInBatch.toLong() * config.incrementStepSeconds.toLong() * 1000L)
                } else {
                    parsed.epochMillis
                }
            }
        }
    }

    fun formatExifDateTime(epochMillis: Long, zoneId: ZoneId): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        return exifFormatter.format(zdt)
    }

    fun formatExifOffset(epochMillis: Long, zoneId: ZoneId): String {
        val offset = zoneId.rules.getOffset(Instant.ofEpochMilli(epochMillis))
        val id = offset.id
        return if (id == "Z") "+00:00" else id
    }

    fun formatGpsDateStamp(epochMillis: Long): String {
        val utc = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)
        return gpsDateFormatter.format(utc)
    }

    fun formatGpsTimeStamp(epochMillis: Long): String {
        val utc = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)
        return gpsTimeFormatter.format(utc)
    }

    fun parseExifDateTime(
        dateTimeStr: String?,
        offsetStr: String?,
        fallbackZone: ZoneId = ZoneId.systemDefault()
    ): Long? {
        if (dateTimeStr.isNullOrBlank()) return null
        val cleaned = dateTimeStr.trim().take(19)
        return runCatching {
            val ldt = LocalDateTime.parse(cleaned, exifFormatter)
            val zone = if (!offsetStr.isNullOrBlank()) {
                runCatching { ZoneOffset.of(offsetStr.trim()) }.getOrElse { fallbackZone }
            } else {
                fallbackZone
            }
            ZonedDateTime.of(ldt, zone).toInstant().toEpochMilli()
        }.getOrNull()
    }

    fun formatDisplayDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
        use24Hour: Boolean = true
    ): String {
        if (epochMillis <= 0L) return "Sin fecha"
        val formatter = if (use24Hour) display24hFormatter else display12hFormatter
        return formatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))
    }

    fun formatFilenameTimestamp(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return filenameTimestampFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))
    }

    fun formatDayHeader(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (epochMillis <= 0L) return "Sin fecha"
        return shortDateFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))
    }

    fun formatCompactDateRange(
        oldestMillis: Long,
        newestMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        if (oldestMillis <= 0L || newestMillis <= 0L) return "Sin fecha"
        val oldest = Instant.ofEpochMilli(oldestMillis).atZone(zoneId)
        val newest = Instant.ofEpochMilli(newestMillis).atZone(zoneId)
        return when {
            oldest.toLocalDate() == newest.toLocalDate() -> shortDateFormatter.format(newest)
            oldest.year == newest.year && oldest.month == newest.month ->
                "${oldest.dayOfMonth}–${shortDateFormatter.format(newest)}"
            oldest.year == newest.year ->
                "${compactDayMonthFormatter.format(oldest)} – ${shortDateFormatter.format(newest)}"
            else ->
                "${compactShortYearFormatter.format(oldest)}–${compactShortYearFormatter.format(newest)}"
        }
    }
}
