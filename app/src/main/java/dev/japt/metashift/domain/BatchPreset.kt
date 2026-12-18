package dev.japt.metashift.domain

import dev.japt.metashift.domain.model.BatchEditConfig
import dev.japt.metashift.domain.model.DateEditMode
import dev.japt.metashift.domain.model.DateShiftDelta
import dev.japt.metashift.domain.model.GpsEditMode

data class BatchPreset(
    val id: String,
    val name: String,
    val dateMode: DateEditMode,
    val shiftDelta: DateShiftDelta = DateShiftDelta(),
    val gpsMode: GpsEditMode = GpsEditMode.UNCHANGED,
    val stripPrivacyMetadata: Boolean = false,
    val isBuiltIn: Boolean = false
) {
    fun applyTo(base: BatchEditConfig): BatchEditConfig {
        return base.copy(
            dateMode = dateMode,
            shiftDelta = shiftDelta,
            gpsMode = gpsMode,
            stripPrivacyMetadata = stripPrivacyMetadata
        )
    }

    companion object {
        val builtInPresets: List<BatchPreset> = listOf(
            BatchPreset(
                id = "builtin_plus_1y",
                name = "+1 año",
                dateMode = DateEditMode.SHIFT,
                shiftDelta = DateShiftDelta(years = 1),
                isBuiltIn = true
            ),
            BatchPreset(
                id = "builtin_minus_1y",
                name = "-1 año",
                dateMode = DateEditMode.SHIFT,
                shiftDelta = DateShiftDelta(years = -1),
                isBuiltIn = true
            ),
            BatchPreset(
                id = "builtin_from_name",
                name = "Fecha del nombre",
                dateMode = DateEditMode.FROM_FILENAME,
                isBuiltIn = true
            ),
            BatchPreset(
                id = "builtin_privacy",
                name = "Limpiar privacidad",
                dateMode = DateEditMode.NONE,
                gpsMode = GpsEditMode.CLEAR,
                stripPrivacyMetadata = true,
                isBuiltIn = true
            )
        )
    }
}

/**
 * Dependency-free deterministic serializer for custom BatchPresets (JVM unit-testable).
 */
object PresetSerializer {
    private const val FIELD_SEP = "\t"
    private const val LINE_SEP = "\n"

    fun serialize(presets: List<BatchPreset>): String {
        return presets.filter { !it.isBuiltIn }.joinToString(LINE_SEP) { p ->
            val safeName = p.name.replace(FIELD_SEP, " ").replace(LINE_SEP, " ").trim()
            val d = p.shiftDelta
            listOf(
                p.id,
                safeName,
                p.dateMode.name,
                d.years.toString(),
                d.months.toString(),
                d.days.toString(),
                d.hours.toString(),
                d.minutes.toString(),
                d.seconds.toString(),
                p.gpsMode.name,
                p.stripPrivacyMetadata.toString()
            ).joinToString(FIELD_SEP)
        }
    }

    fun deserialize(raw: String): List<BatchPreset> {
        if (raw.isBlank()) return emptyList()
        return raw.split(LINE_SEP).mapNotNull { line ->
            val parts = line.split(FIELD_SEP)
            if (parts.size < 11) return@mapNotNull null
            runCatching {
                BatchPreset(
                    id = parts[0],
                    name = parts[1],
                    dateMode = DateEditMode.valueOf(parts[2]),
                    shiftDelta = DateShiftDelta(
                        years = parts[3].toInt(),
                        months = parts[4].toInt(),
                        days = parts[5].toInt(),
                        hours = parts[6].toInt(),
                        minutes = parts[7].toInt(),
                        seconds = parts[8].toInt()
                    ),
                    gpsMode = GpsEditMode.valueOf(parts[9]),
                    stripPrivacyMetadata = parts[10].toBoolean(),
                    isBuiltIn = false
                )
            }.getOrNull()
        }
    }
}
