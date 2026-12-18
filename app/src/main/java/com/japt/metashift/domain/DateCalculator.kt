package com.japt.metashift.domain

import com.japt.metashift.domain.model.BatchEditConfig
import com.japt.metashift.domain.model.DateEditMode
import com.japt.metashift.domain.model.DateShiftDelta
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object DateCalculator {

    private val exifFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")
    private val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
    private val shortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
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

    fun computeTargetDate(
        originalMillis: Long,
        indexInBatch: Int,
        config: BatchEditConfig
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
                    base.plusSeconds(indexInBatch.toLong())
                } else {
                    base
                }
                adjusted.toInstant().toEpochMilli()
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

    fun formatDisplayDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (epochMillis <= 0L) return "Sin fecha"
        return displayFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))
    }

    fun formatDayHeader(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (epochMillis <= 0L) return "Sin fecha"
        return shortDateFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))
    }
}
