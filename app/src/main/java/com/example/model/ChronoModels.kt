package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LeanBlue
import com.example.ui.theme.LeanGray
import com.example.ui.theme.LeanGreen
import com.example.ui.theme.LeanOrange
import com.example.ui.theme.LeanPurple
import com.example.ui.theme.LeanRed

enum class TimerMode(val labelFr: String) {
    EXCLUSIVE("Exclusif"),
    FREE("Libre")
}

enum class TimerColor(val labelFr: String, val color: Color) {
    GREEN("Vert (VA)", LeanGreen),
    ORANGE("Orange (NNVA)", LeanOrange),
    RED("Rouge (NVA)", LeanRed),
    BLUE("Bleu", LeanBlue),
    PURPLE("Violet", LeanPurple),
    GRAY("Gris", LeanGray)
}

data class TimerItem(
    val id: String,
    val name: String,
    val color: TimerColor,
    val mode: TimerMode,
    val accumulatedMs: Long = 0L,
    val startedAtMs: Long? = null
) {
    val isRunning: Boolean
        get() = startedAtMs != null

    fun elapsedMs(nowMs: Long): Long {
        val runningDelta = startedAtMs?.let { maxOf(0L, nowMs - it) } ?: 0L
        return accumulatedMs + runningDelta
    }
}

enum class SessionPreset(
    val id: String,
    val titleFr: String,
    val subtitleFr: String,
    val defaultSessionName: String
) {
    VA_NNVA_NVA(
        id = "va_nnva_nva",
        titleFr = "Analyse VA / NNVA / NVA",
        subtitleFr = "3 chronos Exclusifs (VA, NNVA, NVA) + 1 chrono Libre (Aléa)",
        defaultSessionName = "Observation DDVSA - Terrain"
    ),
    PACKING_STATION(
        id = "packing_station",
        titleFr = "Poste emballage / prépa",
        subtitleFr = "6 chronos Exclusifs (Carton, Articles, Scan, Fermeture, Déplacement, Aléa)",
        defaultSessionName = "Poste Emballage 01 - Ligne A"
    )
}

data class ArchivedTimerEntry(
    val name: String,
    val color: TimerColor,
    val mode: TimerMode,
    val durationMs: Long
)

data class ArchivedSession(
    val id: String,
    val timestampMs: Long,
    val sessionName: String,
    val unitCount: Int,
    val timers: List<ArchivedTimerEntry>
) {
    val totalCumulativeMs: Long
        get() = timers.sumOf { it.durationMs }

    val totalExclusiveMs: Long
        get() = timers.filter { it.mode == TimerMode.EXCLUSIVE }.sumOf { it.durationMs }

    val avgUnitTimeMs: Long?
        get() = if (unitCount > 0) totalExclusiveMs / unitCount else null
}

data class ActiveSessionState(
    val sessionName: String = "Poste Emballage 01 - Ligne A",
    val timers: List<TimerItem> = emptyList(),
    val unitCount: Int = 0,
    val showExclusiveTotalOnly: Boolean = false,
    val keepScreenOn: Boolean = true,
    val isFullscreen: Boolean = false
)
