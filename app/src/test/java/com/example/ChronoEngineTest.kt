package com.example

import com.example.engine.ChronoEngine
import com.example.export.CsvExporter
import com.example.model.ArchivedSession
import com.example.model.ArchivedTimerEntry
import com.example.model.SessionPreset
import com.example.model.TimerColor
import com.example.model.TimerMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChronoEngineTest {

    @Test
    fun exclusiveRelayPausesOtherExclusiveButNotFree() {
        var timers = ChronoEngine.createPresetTimers(SessionPreset.VA_NNVA_NVA)
        val vaId = timers[0].id
        val nnvaId = timers[1].id
        val freeId = timers[3].id

        // Start VA (Exclusive) and Free timer
        timers = ChronoEngine.toggleTimer(timers, vaId, 1_000L)
        timers = ChronoEngine.toggleTimer(timers, freeId, 1_500L)

        assertTrue(timers[0].isRunning)
        assertTrue(timers[3].isRunning)

        // Start NNVA (Exclusive) at t=5000 -> VA must pause with 4000ms, Free keeps running
        timers = ChronoEngine.toggleTimer(timers, nnvaId, 5_000L)

        assertFalse(timers[0].isRunning)
        assertEquals(4_000L, timers[0].elapsedMs(5_000L))
        assertTrue(timers[1].isRunning)
        assertTrue(timers[3].isRunning)
        assertEquals(4_500L, timers[3].elapsedMs(6_000L))
    }

    @Test
    fun minAndMaxTimerBoundsAreEnforced() {
        var timers = ChronoEngine.createPresetTimers(SessionPreset.PACKING_STATION)
        assertEquals(6, timers.size)

        // Adding beyond 6 does nothing
        timers = ChronoEngine.addTimer(timers)
        assertEquals(6, timers.size)

        // Removing down to 1 works, removing last 1 does nothing
        repeat(10) {
            timers = ChronoEngine.removeTimer(timers, timers.last().id)
        }
        assertEquals(1, timers.size)
    }

    @Test
    fun durationFormattingHandlesTenthsAndHours() {
        assertEquals("00:00.0", ChronoEngine.formatDuration(0L))
        assertEquals("01:05.3", ChronoEngine.formatDuration(65_340L))
        assertEquals("1:02:03.7", ChronoEngine.formatDuration(3_723_700L))
    }

    @Test
    fun frenchExcelCsvContainsBomSemicolonsAndAvgUnitTime() {
        val session = ArchivedSession(
            id = "s1",
            timestampMs = 1_765_950_000_000L,
            sessionName = "Poste 04; Ligne A",
            unitCount = 2,
            timers = listOf(
                ArchivedTimerEntry("VA", TimerColor.GREEN, TimerMode.EXCLUSIVE, 20_000L),
                ArchivedTimerEntry("Aléa", TimerColor.PURPLE, TimerMode.FREE, 5_000L)
            )
        )
        val csv = CsvExporter.buildFrenchExcelCsv(session)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("Date / Heure;Nom de la session;Nombre d'unités"))
        assertTrue(csv.contains("\"Poste 04; Ligne A\";2;VA;Exclusif;20,0;00:20.0;80,0 %;10,0;00:10.0"))
        assertTrue(csv.contains("\"Poste 04; Ligne A\";2;Aléa;Libre;5,0;00:05.0;20,0 %;10,0;00:10.0"))
    }
}
