package com.example.engine

import com.example.model.ActiveSessionState
import com.example.model.ArchivedSession
import com.example.model.ArchivedTimerEntry
import com.example.model.SessionPreset
import com.example.model.TimerColor
import com.example.model.TimerItem
import com.example.model.TimerMode
import java.util.Locale
import java.util.UUID

object ChronoEngine {
    const val MIN_TIMERS = 1
    const val MAX_TIMERS = 6

    fun createPresetTimers(preset: SessionPreset): List<TimerItem> {
        return when (preset) {
            SessionPreset.VA_NNVA_NVA -> listOf(
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "VA",
                    color = TimerColor.GREEN,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "NNVA",
                    color = TimerColor.ORANGE,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "NVA",
                    color = TimerColor.RED,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Tâche parallèle / Aléa",
                    color = TimerColor.PURPLE,
                    mode = TimerMode.FREE
                )
            )
            SessionPreset.PACKING_STATION -> listOf(
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Formation carton",
                    color = TimerColor.GREEN,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Dépose articles",
                    color = TimerColor.BLUE,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Scan / Contrôle",
                    color = TimerColor.ORANGE,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Étiquetage / Fermeture",
                    color = TimerColor.PURPLE,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Déplacement",
                    color = TimerColor.GRAY,
                    mode = TimerMode.EXCLUSIVE
                ),
                TimerItem(
                    id = UUID.randomUUID().toString(),
                    name = "Attente / Aléa",
                    color = TimerColor.RED,
                    mode = TimerMode.EXCLUSIVE
                )
            )
        }
    }

    fun toggleTimer(timers: List<TimerItem>, targetId: String, nowMs: Long): List<TimerItem> {
        val target = timers.find { it.id == targetId } ?: return timers
        val startingTarget = !target.isRunning

        return timers.map { item ->
            when {
                item.id == targetId -> {
                    if (startingTarget) {
                        item.copy(startedAtMs = nowMs)
                    } else {
                        item.copy(
                            accumulatedMs = item.elapsedMs(nowMs),
                            startedAtMs = null
                        )
                    }
                }
                startingTarget &&
                    target.mode == TimerMode.EXCLUSIVE &&
                    item.mode == TimerMode.EXCLUSIVE &&
                    item.isRunning -> {
                    // Relay rule: starting an Exclusive timer pauses all other running Exclusive timers
                    item.copy(
                        accumulatedMs = item.elapsedMs(nowMs),
                        startedAtMs = null
                    )
                }
                else -> item
            }
        }
    }

    fun setTimerMode(
        timers: List<TimerItem>,
        targetId: String,
        newMode: TimerMode,
        nowMs: Long
    ): List<TimerItem> {
        val target = timers.find { it.id == targetId } ?: return timers
        if (target.mode == newMode) return timers

        val shouldPauseOtherExclusive = newMode == TimerMode.EXCLUSIVE && target.isRunning
        return timers.map { item ->
            when {
                item.id == targetId -> item.copy(mode = newMode)
                shouldPauseOtherExclusive && item.mode == TimerMode.EXCLUSIVE && item.isRunning -> {
                    item.copy(
                        accumulatedMs = item.elapsedMs(nowMs),
                        startedAtMs = null
                    )
                }
                else -> item
            }
        }
    }

    fun setAllModes(
        timers: List<TimerItem>,
        newMode: TimerMode,
        nowMs: Long
    ): List<TimerItem> {
        if (newMode == TimerMode.FREE) {
            return timers.map { it.copy(mode = TimerMode.FREE) }
        }
        // When switching all to Exclusive, keep at most the most recently started running timer active
        val mostRecentRunningId = timers
            .filter { it.isRunning }
            .maxByOrNull { it.startedAtMs ?: 0L }
            ?.id

        return timers.map { item ->
            if (item.isRunning && item.id != mostRecentRunningId) {
                item.copy(
                    mode = TimerMode.EXCLUSIVE,
                    accumulatedMs = item.elapsedMs(nowMs),
                    startedAtMs = null
                )
            } else {
                item.copy(mode = TimerMode.EXCLUSIVE)
            }
        }
    }

    fun pauseAll(timers: List<TimerItem>, nowMs: Long): List<TimerItem> {
        return timers.map { item ->
            if (item.isRunning) {
                item.copy(
                    accumulatedMs = item.elapsedMs(nowMs),
                    startedAtMs = null
                )
            } else {
                item
            }
        }
    }

    fun resetTimers(timers: List<TimerItem>): List<TimerItem> {
        return timers.map { item ->
            item.copy(accumulatedMs = 0L, startedAtMs = null)
        }
    }

    fun addTimer(timers: List<TimerItem>): List<TimerItem> {
        if (timers.size >= MAX_TIMERS) return timers
        val usedColors = timers.map { it.color }.toSet()
        val nextColor = TimerColor.entries.firstOrNull { it !in usedColors }
            ?: TimerColor.entries[timers.size % TimerColor.entries.size]
        val newTimer = TimerItem(
            id = UUID.randomUUID().toString(),
            name = "Tâche ${timers.size + 1}",
            color = nextColor,
            mode = TimerMode.EXCLUSIVE
        )
        return timers + newTimer
    }

    fun removeTimer(timers: List<TimerItem>, targetId: String): List<TimerItem> {
        if (timers.size <= MIN_TIMERS) return timers
        return timers.filterNot { it.id == targetId }
    }

    fun archiveActiveSession(state: ActiveSessionState, nowMs: Long): ArchivedSession {
        return ArchivedSession(
            id = UUID.randomUUID().toString(),
            timestampMs = nowMs,
            sessionName = state.sessionName.ifBlank { "Session sans nom" },
            unitCount = state.unitCount,
            timers = state.timers.map { item ->
                ArchivedTimerEntry(
                    name = item.name,
                    color = item.color,
                    mode = item.mode,
                    durationMs = item.elapsedMs(nowMs)
                )
            }
        )
    }

    fun formatDuration(ms: Long): String {
        val safeMs = maxOf(0L, ms)
        val tenths = (safeMs / 100L) % 10L
        val totalSeconds = safeMs / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d.%d", hours, minutes, seconds, tenths)
        } else {
            String.format(Locale.US, "%02d:%02d.%d", minutes, seconds, tenths)
        }
    }

    fun formatPercent(partMs: Long, totalMs: Long): String {
        if (totalMs <= 0L || partMs <= 0L) return "0,0 %"
        val pct = (partMs.toDouble() / totalMs.toDouble()) * 100.0
        return String.format(Locale.FRANCE, "%.1f %%", pct)
    }
}
