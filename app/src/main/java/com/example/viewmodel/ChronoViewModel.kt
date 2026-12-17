package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChronoRepository
import com.example.engine.ChronoEngine
import com.example.export.CsvExporter
import com.example.model.ActiveSessionState
import com.example.model.ArchivedSession
import com.example.model.SessionPreset
import com.example.model.TimerColor
import com.example.model.TimerMode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ChronoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ChronoRepository(application.applicationContext)

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val _sessionState = MutableStateFlow(ActiveSessionState())
    val sessionState: StateFlow<ActiveSessionState> = _sessionState.asStateFlow()

    private val _nowMs = MutableStateFlow(System.currentTimeMillis())
    val nowMs: StateFlow<Long> = _nowMs.asStateFlow()

    val history: StateFlow<List<ArchivedSession>> = repository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val saveChannel = Channel<ActiveSessionState>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            val loaded = repository.loadInitialActiveSession()
            _nowMs.value = System.currentTimeMillis()
            _sessionState.value = loaded
            _isLoaded.value = true
        }

        viewModelScope.launch {
            for (stateToSave in saveChannel) {
                repository.saveActiveSession(stateToSave)
            }
        }

        // High-precision display ticker: only ticks when at least one timer is running
        viewModelScope.launch {
            while (isActive) {
                val hasRunning = _sessionState.value.timers.any { it.isRunning }
                if (hasRunning) {
                    _nowMs.value = System.currentTimeMillis()
                    delay(50L)
                } else {
                    delay(180L)
                }
            }
        }
    }

    private fun updateState(transform: (ActiveSessionState, Long) -> ActiveSessionState) {
        val now = System.currentTimeMillis()
        _nowMs.value = now
        val next = transform(_sessionState.value, now)
        _sessionState.value = next
        saveChannel.trySend(next)
    }

    fun toggleTimer(timerId: String) {
        updateState { state, now ->
            state.copy(timers = ChronoEngine.toggleTimer(state.timers, timerId, now))
        }
    }

    fun setTimerMode(timerId: String, mode: TimerMode) {
        updateState { state, now ->
            state.copy(timers = ChronoEngine.setTimerMode(state.timers, timerId, mode, now))
        }
    }

    fun setAllModes(mode: TimerMode) {
        updateState { state, now ->
            state.copy(timers = ChronoEngine.setAllModes(state.timers, mode, now))
        }
    }

    fun renameTimer(timerId: String, newName: String) {
        val cleaned = newName.trim()
        if (cleaned.isEmpty()) return
        updateState { state, _ ->
            state.copy(
                timers = state.timers.map { item ->
                    if (item.id == timerId) item.copy(name = cleaned) else item
                }
            )
        }
    }

    fun setTimerColor(timerId: String, color: TimerColor) {
        updateState { state, _ ->
            state.copy(
                timers = state.timers.map { item ->
                    if (item.id == timerId) item.copy(color = color) else item
                }
            )
        }
    }

    fun addTimer() {
        updateState { state, _ ->
            state.copy(timers = ChronoEngine.addTimer(state.timers))
        }
    }

    fun removeTimer(timerId: String) {
        updateState { state, _ ->
            state.copy(timers = ChronoEngine.removeTimer(state.timers, timerId))
        }
    }

    fun updateSessionName(newName: String) {
        updateState { state, _ ->
            state.copy(sessionName = newName)
        }
    }

    fun incrementUnits() {
        updateState { state, _ ->
            state.copy(unitCount = state.unitCount + 1)
        }
    }

    fun decrementUnits() {
        updateState { state, _ ->
            state.copy(unitCount = maxOf(0, state.unitCount - 1))
        }
    }

    fun toggleShowExclusiveTotalOnly() {
        updateState { state, _ ->
            state.copy(showExclusiveTotalOnly = !state.showExclusiveTotalOnly)
        }
    }

    fun toggleKeepScreenOn() {
        updateState { state, _ ->
            state.copy(keepScreenOn = !state.keepScreenOn)
        }
    }

    fun toggleFullscreen() {
        updateState { state, _ ->
            state.copy(isFullscreen = !state.isFullscreen)
        }
    }

    fun pauseAll() {
        updateState { state, now ->
            state.copy(timers = ChronoEngine.pauseAll(state.timers, now))
        }
    }

    fun resetActiveSession() {
        updateState { state, _ ->
            state.copy(
                timers = ChronoEngine.resetTimers(state.timers),
                unitCount = 0
            )
        }
    }

    fun applyPreset(preset: SessionPreset) {
        updateState { state, _ ->
            state.copy(
                sessionName = preset.defaultSessionName,
                timers = ChronoEngine.createPresetTimers(preset),
                unitCount = 0
            )
        }
    }

    fun archiveAndResetSession(onArchived: (ArchivedSession) -> Unit = {}) {
        val now = System.currentTimeMillis()
        _nowMs.value = now
        val current = _sessionState.value
        val archived = ChronoEngine.archiveActiveSession(current, now)
        val resetState = current.copy(
            timers = ChronoEngine.resetTimers(current.timers),
            unitCount = 0
        )
        _sessionState.value = resetState
        saveChannel.trySend(resetState)

        viewModelScope.launch {
            repository.addArchivedSession(archived)
            onArchived(archived)
        }
    }

    fun deleteArchivedSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteArchivedSession(sessionId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun buildActiveSessionSnapshotForCsv(): Pair<String, String> {
        val now = System.currentTimeMillis()
        val snapshot = CsvExporter.fromActiveSession(_sessionState.value, now)
        val csv = CsvExporter.buildFrenchExcelCsv(snapshot)
        val fileName = CsvExporter.suggestedFileName(snapshot.sessionName, snapshot.timestampMs)
        return fileName to csv
    }

    fun buildArchivedSessionCsv(session: ArchivedSession): Pair<String, String> {
        val csv = CsvExporter.buildFrenchExcelCsv(session)
        val fileName = CsvExporter.suggestedFileName(session.sessionName, session.timestampMs)
        return fileName to csv
    }
}
