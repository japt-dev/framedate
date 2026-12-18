package dev.japt.metashift.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Extracts capture timestamps from common camera, screenshot, WhatsApp, Telegram and ISO filenames.
 */
object FilenameDateParser {

    // 1) Compact date + time (with optional 3-digit millis as in Pixel PXL_YYYYMMDD_HHMMSSmmm)
    private val compactDateTimeRegex = Regex(
        """(?<!\d)((?:19|20)\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])[_\-\sT]([01]\d|2[0-3])([0-5]\d)([0-5]\d)(?:\d{3})?(?!\d)"""
    )

    // 2) Separated date + time: 2025-12-18_14-30-22, 2025-12-18 14.30.22, 2025_12_18_14_30_22
    private val separatedDateTimeRegex = Regex(
        """(?<!\d)((?:19|20)\d{2})[-_.](0[1-9]|1[0-2])[-_.](0[1-9]|[12]\d|3[01])[_\-\sT]([01]\d|2[0-3])[:._-]([0-5]\d)[:._-]([0-5]\d)(?!\d)"""
    )

    // 3) Separated date only: 2025-12-18, 2025_12_18
    private val separatedDateOnlyRegex = Regex(
        """(?<!\d)((?:19|20)\d{2})[-_.](0[1-9]|1[0-2])[-_.](0[1-9]|[12]\d|3[01])(?!\d)"""
    )

    // 4) Compact date only (WhatsApp IMG-20251218-WA0001.jpg, VID-20251218-WA0002.mp4, etc.)
    private val compactDateOnlyRegex = Regex(
        """(?<!\d)((?:19|20)\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])(?!\d)"""
    )

    data class ParsedFilenameDate(
        val epochMillis: Long,
        val hasExplicitTime: Boolean
    )

    fun parse(
        fileName: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
        defaultHour: Int = 12
    ): ParsedFilenameDate? {
        val baseName = fileName.substringAfterLast('/').substringBeforeLast('.')

        compactDateTimeRegex.find(baseName)?.let { m ->
            buildDateTime(
                year = m.groupValues[1].toInt(),
                month = m.groupValues[2].toInt(),
                day = m.groupValues[3].toInt(),
                hour = m.groupValues[4].toInt(),
                minute = m.groupValues[5].toInt(),
                second = m.groupValues[6].toInt(),
                zoneId = zoneId
            )?.let { return ParsedFilenameDate(it, hasExplicitTime = true) }
        }

        separatedDateTimeRegex.find(baseName)?.let { m ->
            buildDateTime(
                year = m.groupValues[1].toInt(),
                month = m.groupValues[2].toInt(),
                day = m.groupValues[3].toInt(),
                hour = m.groupValues[4].toInt(),
                minute = m.groupValues[5].toInt(),
                second = m.groupValues[6].toInt(),
                zoneId = zoneId
            )?.let { return ParsedFilenameDate(it, hasExplicitTime = true) }
        }

        separatedDateOnlyRegex.find(baseName)?.let { m ->
            buildDateTime(
                year = m.groupValues[1].toInt(),
                month = m.groupValues[2].toInt(),
                day = m.groupValues[3].toInt(),
                hour = defaultHour.coerceIn(0, 23),
                minute = 0,
                second = 0,
                zoneId = zoneId
            )?.let { return ParsedFilenameDate(it, hasExplicitTime = false) }
        }

        compactDateOnlyRegex.find(baseName)?.let { m ->
            buildDateTime(
                year = m.groupValues[1].toInt(),
                month = m.groupValues[2].toInt(),
                day = m.groupValues[3].toInt(),
                hour = defaultHour.coerceIn(0, 23),
                minute = 0,
                second = 0,
                zoneId = zoneId
            )?.let { return ParsedFilenameDate(it, hasExplicitTime = false) }
        }

        return null
    }

    private fun buildDateTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        zoneId: ZoneId
    ): Long? {
        if (year !in 1970..2100) return null
        return runCatching {
            val date = LocalDate.of(year, month, day) // validates leap years & days in month
            val ldt = LocalDateTime.of(date.year, date.monthValue, date.dayOfMonth, hour, minute, second)
            ZonedDateTime.of(ldt, zoneId).toInstant().toEpochMilli()
        }.getOrNull()
    }
}
