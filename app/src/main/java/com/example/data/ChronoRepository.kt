package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.ChronoEngine
import com.example.model.ActiveSessionState
import com.example.model.ArchivedSession
import com.example.model.ArchivedTimerEntry
import com.example.model.SessionPreset
import com.example.model.TimerColor
import com.example.model.TimerItem
import com.example.model.TimerMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.chronoDataStore: DataStore<Preferences> by preferencesDataStore(name = "chrono_ddvsa_store")

class ChronoRepository(private val context: Context) {
    private val activeSessionKey = stringPreferencesKey("active_session_json")
    private val historyKey = stringPreferencesKey("history_json")

    suspend fun loadInitialActiveSession(): ActiveSessionState {
        val prefs = context.chronoDataStore.data.first()
        val raw = prefs[activeSessionKey]
        if (raw.isNullOrBlank()) {
            val defaultPreset = SessionPreset.VA_NNVA_NVA
            return ActiveSessionState(
                sessionName = defaultPreset.defaultSessionName,
                timers = ChronoEngine.createPresetTimers(defaultPreset),
                unitCount = 0,
                showExclusiveTotalOnly = false,
                keepScreenOn = true,
                isFullscreen = false
            )
        }
        return runCatching { decodeActiveSession(raw) }.getOrElse {
            val defaultPreset = SessionPreset.VA_NNVA_NVA
            ActiveSessionState(
                sessionName = defaultPreset.defaultSessionName,
                timers = ChronoEngine.createPresetTimers(defaultPreset)
            )
        }
    }

    suspend fun saveActiveSession(state: ActiveSessionState) {
        val encoded = encodeActiveSession(state)
        context.chronoDataStore.edit { prefs ->
            prefs[activeSessionKey] = encoded
        }
    }

    fun observeHistory(): Flow<List<ArchivedSession>> {
        return context.chronoDataStore.data.map { prefs ->
            val raw = prefs[historyKey] ?: return@map emptyList()
            runCatching { decodeHistory(raw) }.getOrDefault(emptyList())
        }
    }

    suspend fun addArchivedSession(session: ArchivedSession) {
        context.chronoDataStore.edit { prefs ->
            val current = prefs[historyKey]?.let {
                runCatching { decodeHistory(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            val updated = listOf(session) + current
            prefs[historyKey] = encodeHistory(updated)
        }
    }

    suspend fun deleteArchivedSession(sessionId: String) {
        context.chronoDataStore.edit { prefs ->
            val current = prefs[historyKey]?.let {
                runCatching { decodeHistory(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            val updated = current.filterNot { it.id == sessionId }
            prefs[historyKey] = encodeHistory(updated)
        }
    }

    suspend fun clearHistory() {
        context.chronoDataStore.edit { prefs ->
            prefs[historyKey] = "[]"
        }
    }

    private fun encodeActiveSession(state: ActiveSessionState): String {
        val root = JSONObject()
        root.put("sessionName", state.sessionName)
        root.put("unitCount", state.unitCount)
        root.put("showExclusiveTotalOnly", state.showExclusiveTotalOnly)
        root.put("keepScreenOn", state.keepScreenOn)
        root.put("isFullscreen", state.isFullscreen)

        val timersArray = JSONArray()
        state.timers.forEach { timer ->
            val obj = JSONObject()
            obj.put("id", timer.id)
            obj.put("name", timer.name)
            obj.put("color", timer.color.name)
            obj.put("mode", timer.mode.name)
            obj.put("accumulatedMs", timer.accumulatedMs)
            if (timer.startedAtMs != null) {
                obj.put("startedAtMs", timer.startedAtMs)
            } else {
                obj.put("startedAtMs", JSONObject.NULL)
            }
            timersArray.put(obj)
        }
        root.put("timers", timersArray)
        return root.toString()
    }

    private fun decodeActiveSession(raw: String): ActiveSessionState {
        val root = JSONObject(raw)
        val timersArray = root.getJSONArray("timers")
        val timers = buildList {
            for (i in 0 until timersArray.length()) {
                val obj = timersArray.getJSONObject(i)
                val startedAt = if (obj.isNull("startedAtMs")) null else obj.getLong("startedAtMs")
                add(
                    TimerItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        color = runCatching { TimerColor.valueOf(obj.getString("color")) }
                            .getOrDefault(TimerColor.GREEN),
                        mode = runCatching { TimerMode.valueOf(obj.getString("mode")) }
                            .getOrDefault(TimerMode.EXCLUSIVE),
                        accumulatedMs = obj.optLong("accumulatedMs", 0L),
                        startedAtMs = startedAt
                    )
                )
            }
        }
        val safeTimers = timers.ifEmpty {
            ChronoEngine.createPresetTimers(SessionPreset.VA_NNVA_NVA)
        }
        return ActiveSessionState(
            sessionName = root.optString("sessionName", "Poste Emballage 01 - Ligne A"),
            timers = safeTimers,
            unitCount = root.optInt("unitCount", 0),
            showExclusiveTotalOnly = root.optBoolean("showExclusiveTotalOnly", false),
            keepScreenOn = root.optBoolean("keepScreenOn", true),
            isFullscreen = root.optBoolean("isFullscreen", false)
        )
    }

    private fun encodeHistory(sessions: List<ArchivedSession>): String {
        val array = JSONArray()
        sessions.forEach { session ->
            val obj = JSONObject()
            obj.put("id", session.id)
            obj.put("timestampMs", session.timestampMs)
            obj.put("sessionName", session.sessionName)
            obj.put("unitCount", session.unitCount)
            val timersArr = JSONArray()
            session.timers.forEach { t ->
                val tObj = JSONObject()
                tObj.put("name", t.name)
                tObj.put("color", t.color.name)
                tObj.put("mode", t.mode.name)
                tObj.put("durationMs", t.durationMs)
                timersArr.put(tObj)
            }
            obj.put("timers", timersArr)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(raw: String): List<ArchivedSession> {
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val timersArr = obj.getJSONArray("timers")
                val entries = buildList {
                    for (j in 0 until timersArr.length()) {
                        val tObj = timersArr.getJSONObject(j)
                        add(
                            ArchivedTimerEntry(
                                name = tObj.getString("name"),
                                color = runCatching { TimerColor.valueOf(tObj.getString("color")) }
                                    .getOrDefault(TimerColor.GREEN),
                                mode = runCatching { TimerMode.valueOf(tObj.getString("mode")) }
                                    .getOrDefault(TimerMode.EXCLUSIVE),
                                durationMs = tObj.optLong("durationMs", 0L)
                            )
                        )
                    }
                }
                add(
                    ArchivedSession(
                        id = obj.getString("id"),
                        timestampMs = obj.getLong("timestampMs"),
                        sessionName = obj.getString("sessionName"),
                        unitCount = obj.optInt("unitCount", 0),
                        timers = entries
                    )
                )
            }
        }
    }
}
