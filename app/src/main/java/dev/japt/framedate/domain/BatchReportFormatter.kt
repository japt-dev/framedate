package dev.japt.framedate.domain

import dev.japt.framedate.domain.model.BatchItemResult
import java.time.ZoneId

data class BatchReportRow(
    val displayName: String,
    val fullPath: String,
    val success: Boolean,
    val beforeMillis: Long,
    val afterMillis: Long?,
    val message: String
)

object BatchReportFormatter {

    fun toCsv(
        results: List<BatchItemResult>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        use24Hour: Boolean = true
    ): String {
        val rows = results.map { res ->
            BatchReportRow(
                displayName = res.item.displayName,
                fullPath = "/${res.item.fullDisplayPath}",
                success = res.success,
                beforeMillis = res.item.effectiveDateMillis,
                afterMillis = res.newDateMillis,
                message = res.message
            )
        }
        return rowsToCsv(rows, zoneId, use24Hour)
    }

    /**
     * Generates an RFC-4180 compliant CSV report of a completed batch operation.
     */
    fun rowsToCsv(
        rows: List<BatchReportRow>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        use24Hour: Boolean = true
    ): String {
        val sb = StringBuilder()
        sb.appendLine("archivo,ruta,estado,fecha_anterior,fecha_nueva,detalle")
        rows.forEach { row ->
            val before = DateCalculator.formatDisplayDate(row.beforeMillis, zoneId, use24Hour)
            val after = row.afterMillis?.let {
                DateCalculator.formatDisplayDate(it, zoneId, use24Hour)
            } ?: ""
            val status = if (row.success) "OK" else "ERROR"
            sb.append(escapeCsv(row.displayName)).append(',')
            sb.append(escapeCsv(row.fullPath)).append(',')
            sb.append(status).append(',')
            sb.append(escapeCsv(before)).append(',')
            sb.append(escapeCsv(after)).append(',')
            sb.appendLine(escapeCsv(row.message))
        }
        return sb.toString()
    }

    internal fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
