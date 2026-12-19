package dev.japt.framedate.domain

import java.time.ZoneOffset

data class TimezonePreset(
    val label: String,
    val offset: String
)

object TimezoneOffsetCalculator {

    val commonPresets: List<TimezonePreset> = listOf(
        TimezonePreset("CDMX", "-06:00"),
        TimezonePreset("Bogotá / NYC", "-05:00"),
        TimezonePreset("Bs. Aires", "-03:00"),
        TimezonePreset("UTC", "+00:00"),
        TimezonePreset("Madrid", "+01:00"),
        TimezonePreset("París (Verano)", "+02:00"),
        TimezonePreset("Tokio", "+09:00"),
        TimezonePreset("Sídney", "+10:00")
    )

    private val offsetRegex = Regex("""^([+-])(\d{2}):(\d{2})$""")

    /**
     * Parses an EXIF 2.31 OffsetTime string like "+09:00", "-06:00", "+00:00", or "Z".
     * Returns null if invalid or outside valid UTC offset bounds (-12:00..+14:00).
     */
    fun parseOffset(raw: String?): ZoneOffset? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        if (trimmed.equals("Z", ignoreCase = true) || trimmed.equals("UTC", ignoreCase = true)) {
            return ZoneOffset.UTC
        }
        val match = offsetRegex.matchEntire(trimmed) ?: return null
        val sign = if (match.groupValues[1] == "-") -1 else 1
        val hours = match.groupValues[2].toIntOrNull() ?: return null
        val minutes = match.groupValues[3].toIntOrNull() ?: return null
        if (minutes !in 0..59) return null
        val totalSeconds = sign * (hours * 3600 + minutes * 60)
        if (totalSeconds < -12 * 3600 || totalSeconds > 14 * 3600) return null
        return runCatching { ZoneOffset.ofTotalSeconds(totalSeconds) }.getOrNull()
    }

    /**
     * Formats a ZoneOffset into EXIF 2.31 OffsetTime format ("+00:00", "-06:00", "+09:00").
     */
    fun formatExifOffset(offset: ZoneOffset): String {
        val totalSeconds = offset.totalSeconds
        val sign = if (totalSeconds < 0) "-" else "+"
        val absSeconds = kotlin.math.abs(totalSeconds)
        val hours = absSeconds / 3600
        val minutes = (absSeconds % 3600) / 60
        return "%s%02d:%02d".format(sign, hours, minutes)
    }

    /**
     * Normalizes user input into canonical EXIF OffsetTime ("+09:00") or null if invalid.
     */
    fun normalize(raw: String?): String? = parseOffset(raw)?.let { formatExifOffset(it) }
}
