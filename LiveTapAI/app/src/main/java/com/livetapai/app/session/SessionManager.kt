package com.livetapai.app.session

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SessionStatus { IDLE, RUNNING, PAUSED, FINISHED }

data class SessionState(
    val status: SessionStatus = SessionStatus.IDLE,
    val selectedMinutes: Int = 10,
    val remainingMillis: Long = 10 * 60_000L,
    val actionCount: Int = 0,
    val startedAt: Long = 0L,
) {
    val totalMillis: Long get() = selectedMinutes * 60_000L
    val elapsedMillis: Long get() = totalMillis - remainingMillis
    val progress: Float get() = if (totalMillis == 0L) 0f else remainingMillis / totalMillis.toFloat()
    val isActive: Boolean get() = status == SessionStatus.RUNNING || status == SessionStatus.PAUSED
}

/**
 * Fonte única da verdade da sessão. O contador de ações é puramente MANUAL:
 * só aumenta quando o usuário toca em "+1". O app nunca executa toques ou curtidas.
 */
object SessionManager {
    val DURATIONS = listOf(5, 10, 20, 30)

    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var ticker: Job? = null

    fun selectMinutes(minutes: Int) {
        val m = if (minutes in DURATIONS) minutes else 10
        _state.update {
            if (it.isActive) it
            else SessionState(SessionStatus.IDLE, m, m * 60_000L, 0, 0L)
        }
    }

    fun start() {
        if (_state.value.status == SessionStatus.RUNNING) return
        _state.update {
            val base = if (it.status == SessionStatus.PAUSED) it
            else it.copy(remainingMillis = it.totalMillis, actionCount = 0, startedAt = System.currentTimeMillis())
            base.copy(status = SessionStatus.RUNNING)
        }
        runTicker()
    }

    fun pause() {
        if (_state.value.status != SessionStatus.RUNNING) return
        ticker?.cancel()
        _state.update { it.copy(status = SessionStatus.PAUSED) }
    }

    fun resume() {
        if (_state.value.status != SessionStatus.PAUSED) return
        _state.update { it.copy(status = SessionStatus.RUNNING) }
        runTicker()
    }

    /** Encerra imediatamente e volta ao estado inicial. */
    fun stop() {
        ticker?.cancel()
        _state.update {
            SessionState(SessionStatus.IDLE, it.selectedMinutes, it.selectedMinutes * 60_000L, 0, 0L)
        }
    }

    fun registerAction(delta: Int = 1) {
        _state.update {
            if (it.isActive) it.copy(actionCount = (it.actionCount + delta).coerceAtLeast(0)) else it
        }
    }

    private fun runTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            var last = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(200)
                val now = SystemClock.elapsedRealtime()
                val delta = now - last
                last = now
                _state.update { s ->
                    if (s.status != SessionStatus.RUNNING) s
                    else {
                        val rem = (s.remainingMillis - delta).coerceAtLeast(0L)
                        s.copy(
                            remainingMillis = rem,
                            status = if (rem == 0L) SessionStatus.FINISHED else SessionStatus.RUNNING,
                        )
                    }
                }
                if (_state.value.status != SessionStatus.RUNNING) break
            }
        }
    }
}
