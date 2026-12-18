package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.MediaItem
import java.time.ZoneId
import kotlin.math.abs

enum class MetadataHealthIssue(val label: String) {
    FUTURE_DATE("Fecha en el futuro"),
    FILENAME_DATE_MISMATCH("Fecha no coincide con el nombre"),
    MISSING_OR_INVALID_DATE("Sin fecha válida")
}

object MetadataHealthAnalyzer {

    private const val ONE_DAY_MS = 86_400_000L
    // Jan 1, 2000 00:00:00 UTC
    private const val MIN_PLAUSIBLE_EPOCH_MS = 946_684_800_000L

    fun analyze(
        item: MediaItem,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): MetadataHealthIssue? = analyze(item.displayName, item.effectiveDateMillis, nowMillis, zoneId)

    fun analyze(
        displayName: String,
        effectiveDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): MetadataHealthIssue? {
        if (effectiveDateMillis <= 0L || effectiveDateMillis < MIN_PLAUSIBLE_EPOCH_MS) {
            return MetadataHealthIssue.MISSING_OR_INVALID_DATE
        }
        if (effectiveDateMillis > nowMillis + ONE_DAY_MS) {
            return MetadataHealthIssue.FUTURE_DATE
        }
        val parsedFromName = FilenameDateParser.parse(displayName, zoneId)
        if (parsedFromName != null) {
            val diff = abs(effectiveDateMillis - parsedFromName.epochMillis)
            if (diff > ONE_DAY_MS) {
                return MetadataHealthIssue.FILENAME_DATE_MISMATCH
            }
        }
        return null
    }
}
