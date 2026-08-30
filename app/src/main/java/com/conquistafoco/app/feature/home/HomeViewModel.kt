package com.conquistafoco.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.conquistafoco.app.core.database.FocusSessionDao
import com.conquistafoco.app.core.database.FocusSessionEntity
import com.conquistafoco.app.feature.focus.FocusSessionService
import com.conquistafoco.app.feature.focus.FocusStatus
import com.conquistafoco.app.feature.collection.ProgressionService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

enum class HomeMode { SETUP, ACTIVE, COMPLETED, CANCELLED }

data class HomeUiState(
    val mode: HomeMode = HomeMode.SETUP,
    val selectedMinutes: Int = 25,
    val customMinutes: String = "",
    val useCustomDuration: Boolean = false,
    val taskLabel: String = "",
    val session: FocusSessionEntity? = null,
    val elapsedSeconds: Long = 0,
    val paused: Boolean = false,
    val showCancelConfirmation: Boolean = false,
    val focusTodaySeconds: Long = 0,
    val error: String? = null,
) {
    val plannedSeconds: Long get() = session?.plannedDurationSeconds ?: 0
    val remainingSeconds: Long get() = (plannedSeconds - elapsedSeconds).coerceAtLeast(0)
}

class HomeViewModel(
    private val service: FocusSessionService,
    dao: FocusSessionDao,
    private val progressionService: ProgressionService? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private var ticker: Job? = null

    init {
        val dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        viewModelScope.launch {
            dao.completedSecondsSince(dayStart).collect { seconds ->
                _state.update { it.copy(focusTodaySeconds = seconds) }
            }
        }
        viewModelScope.launch {
            service.activeSession()?.let { session ->
                val paused = session.status == FocusStatus.PAUSED.storedValue
                _state.update {
                    it.copy(
                        mode = HomeMode.ACTIVE,
                        session = session,
                        elapsedSeconds = session.actualDurationSeconds,
                        paused = paused,
                    )
                }
                if (!paused) startTicker()
            }
        }
    }

    fun selectPreset(minutes: Int) = _state.update {
        it.copy(selectedMinutes = minutes, useCustomDuration = false, error = null)
    }

    fun setCustomMinutes(value: String) = _state.update {
        it.copy(customMinutes = value.filter(Char::isDigit), useCustomDuration = true, error = null)
    }

    fun setTaskLabel(value: String) = _state.update { it.copy(taskLabel = value) }

    fun startSession() {
        val current = state.value
        val minutes = if (current.useCustomDuration) current.customMinutes.toIntOrNull() else current.selectedMinutes
        if (minutes == null || minutes !in 1..480) {
            _state.update { it.copy(error = "Escolha uma duração entre 1 e 480 minutos.") }
            return
        }
        viewModelScope.launch {
            val session = service.start(current.taskLabel, minutes * 60L)
            _state.update {
                it.copy(
                    mode = HomeMode.ACTIVE,
                    session = session,
                    elapsedSeconds = 0,
                    paused = false,
                    error = null,
                )
            }
            startTicker()
        }
    }

    fun togglePause() {
        val current = state.value
        val session = current.session ?: return
        viewModelScope.launch {
            if (current.paused) {
                service.setProgress(session, current.elapsedSeconds, FocusStatus.ACTIVE)
                _state.update { it.copy(paused = false) }
                startTicker()
            } else {
                ticker?.cancel()
                val updated = service.setProgress(session, current.elapsedSeconds, FocusStatus.PAUSED)
                _state.update { it.copy(paused = true, session = updated) }
            }
        }
    }

    fun requestCancel() = _state.update { it.copy(showCancelConfirmation = true) }
    fun dismissCancel() = _state.update { it.copy(showCancelConfirmation = false) }

    fun confirmCancel() {
        val current = state.value
        val session = current.session ?: return
        ticker?.cancel()
        viewModelScope.launch {
            service.setProgress(session, current.elapsedSeconds, FocusStatus.CANCELLED)
            _state.update { it.copy(mode = HomeMode.CANCELLED, showCancelConfirmation = false, paused = false) }
        }
    }

    fun continueAfterResult() {
        ticker?.cancel()
        _state.update {
            HomeUiState(
                focusTodaySeconds = it.focusTodaySeconds,
                selectedMinutes = it.selectedMinutes,
            )
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                delay(1_000)
                val current = state.value
                val session = current.session ?: break
                if (current.paused || current.mode != HomeMode.ACTIVE) break
                val elapsed = current.elapsedSeconds + 1
                if (elapsed >= session.plannedDurationSeconds) {
                    val completed = service.setProgress(session, session.plannedDurationSeconds, FocusStatus.COMPLETED)
                    progressionService?.processCompletedFocus()
                    _state.update {
                        it.copy(mode = HomeMode.COMPLETED, session = completed, elapsedSeconds = completed.plannedDurationSeconds)
                    }
                    break
                }
                _state.update { it.copy(elapsedSeconds = elapsed) }
                if (elapsed % 10L == 0L) {
                    val updated = service.setProgress(session, elapsed, FocusStatus.ACTIVE)
                    _state.update { it.copy(session = updated) }
                }
            }
        }
    }

    companion object {
        fun factory(service: FocusSessionService, dao: FocusSessionDao, progressionService: ProgressionService? = null) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(service, dao, progressionService) as T
        }
    }
}
