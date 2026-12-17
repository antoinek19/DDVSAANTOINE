package com.example.export

import com.example.engine.ChronoEngine
import com.example.model.ActiveSessionState
import com.example.model.ArchivedSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    private const val UTF8_BOM = "\uFEFF"
    private const val SEPARATOR = ";"

    fun fromActiveSession(state: ActiveSessionState, nowMs: Long): ArchivedSession {
        return ChronoEngine.archiveActiveSession(state, nowMs)
    }

    fun buildFrenchExcelCsv(session: ArchivedSession): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.FRANCE)
        val formattedDate = dateFormat.format(Date(session.timestampMs))
        val totalCumulative = session.totalCumulativeMs
        val avgUnitMs = session.avgUnitTimeMs

        val avgUnitSecondsStr = avgUnitMs?.let {
            String.format(Locale.FRANCE, "%.1f", it / 1000.0)
        } ?: ""
        val avgUnitFormattedStr = avgUnitMs?.let {
            ChronoEngine.formatDuration(it)
        } ?: ""

        val sb = StringBuilder()
        sb.append(UTF8_BOM)
        sb.append(
            listOf(
                "Date / Heure",
                "Nom de la session",
                "Nombre d'unités",
                "Nom du chrono",
                "Mode",
                "Durée (s)",
                "Durée (MM:SS.d)",
                "Part (%)",
                "Temps moyen / unité (s)",
                "Temps moyen / unité (MM:SS.d)"
            ).joinToString(SEPARATOR)
        )
        sb.append("\r\n")

        session.timers.forEach { timer ->
            val durationSec = String.format(Locale.FRANCE, "%.1f", timer.durationMs / 1000.0)
            val durationFmt = ChronoEngine.formatDuration(timer.durationMs)
            val sharePct = if (totalCumulative > 0L) {
                String.format(
                    Locale.FRANCE,
                    "%.1f %%",
                    (timer.durationMs.toDouble() / totalCumulative.toDouble()) * 100.0
                )
            } else {
                "0,0 %"
            }

            val row = listOf(
                escapeCsv(formattedDate),
                escapeCsv(session.sessionName),
                session.unitCount.toString(),
                escapeCsv(timer.name),
                escapeCsv(timer.mode.labelFr),
                durationSec,
                durationFmt,
                sharePct,
                avgUnitSecondsStr,
                avgUnitFormattedStr
            )
            sb.append(row.joinToString(SEPARATOR))
            sb.append("\r\n")
        }

        return sb.toString()
    }

    fun suggestedFileName(sessionName: String, timestampMs: Long): String {
        val dateStamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.FRANCE).format(Date(timestampMs))
        val slug = sessionName
            .lowercase(Locale.FRANCE)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(32)
            .ifBlank { "session_ddvsa" }
        return "ddvsa_${slug}_$dateStamp.csv"
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(SEPARATOR) || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
