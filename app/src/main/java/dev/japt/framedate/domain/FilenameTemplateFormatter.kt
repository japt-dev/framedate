package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.MediaKind
import java.time.Instant
import java.time.ZoneId

enum class FilenameTemplatePreset(
    val label: String,
    val pattern: String
) {
    STANDARD("Estándar", "{KIND}_{YYYY}{MM}{DD}_{HH}{mm}{ss}"),
    ISO_CLEAN("ISO limpio", "{YYYY}-{MM}-{DD}_{HH}-{mm}-{ss}_{SEQ}"),
    SEQUENTIAL("Secuencial", "{YYYY}-{MM}-{DD}_{SEQ}"),
    KEEP_NAME("Fecha + nombre", "{YYYY}{MM}{DD}_{HH}{mm}{ss}_{NAME}")
}

object FilenameTemplateFormatter {

    private val unsafeChars = Regex("""[/\\:*?"<>|]""")

    /**
     * Formats a destination filename using tokens:
     * {YYYY}, {MM}, {DD}, {HH}, {mm}, {ss}, {NAME}, {SEQ}, {KIND}
     * Preserves the original extension and sanitizes filesystem-unsafe characters.
     */
    fun format(
        pattern: String,
        originalName: String,
        kind: MediaKind,
        epochMillis: Long,
        sequenceIndex: Int = 0,
        zoneId: ZoneId = ZoneId.systemDefault(),
        prefix: String = ""
    ): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        val dotIndex = originalName.lastIndexOf('.')
        val baseName = if (dotIndex > 0) originalName.substring(0, dotIndex) else originalName
        val ext = if (dotIndex > 0) originalName.substring(dotIndex) else ""
        val kindTag = if (kind == MediaKind.VIDEO) "VID" else "IMG"
        val seq = "%03d".format((sequenceIndex + 1).coerceAtLeast(1))

        val replaced = pattern
            .replace("{YYYY}", "%04d".format(zdt.year))
            .replace("{MM}", "%02d".format(zdt.monthValue))
            .replace("{DD}", "%02d".format(zdt.dayOfMonth))
            .replace("{HH}", "%02d".format(zdt.hour))
            .replace("{mm}", "%02d".format(zdt.minute))
            .replace("{ss}", "%02d".format(zdt.second))
            .replace("{NAME}", baseName)
            .replace("{SEQ}", seq)
            .replace("{KIND}", kindTag)

        val safePrefix = prefix.replace(unsafeChars, "")
        val safeStem = replaced.replace(unsafeChars, "").trim().ifBlank { baseName.ifBlank { "media" } }
        return "$safePrefix$safeStem$ext"
    }
}
