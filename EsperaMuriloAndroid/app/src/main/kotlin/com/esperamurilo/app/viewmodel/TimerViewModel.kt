package com.esperamurilo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.max

data class TimerUiState(
    val total: Double,
    val remaining: Double,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
) {
    val progress: Double
        get() = if (total > 0) 1.0 - (remaining / total) else 0.0

    val formattedRemaining: String
        get() {
            val seconds = max(0, ceil(remaining).toInt())
            val minutes = seconds / 60
            val secs = seconds % 60
            return if (minutes > 0) {
                "%d:%02d".format(minutes, secs)
            } else {
                "$secs"
            }
        }
}

class TimerViewModel(total: Double) : ViewModel() {

    private val _state = MutableStateFlow(TimerUiState(total = total, remaining = total))
    val state: StateFlow<TimerUiState> = _state.asStateFlow()

    private var tickJob: Job? = null

    fun start() {
        val current = _state.value
        if (current.isRunning || current.isFinished) return

        _state.value = current.copy(isRunning = true)
        val tick = 0.05
        val tickMillis = (tick * 1000).toLong()
        tickJob = viewModelScope.launch {
            while (true) {
                delay(tickMillis)
                val s = _state.value
                if (!s.isRunning) return@launch
                val nextRemaining = max(0.0, s.remaining - tick)
                if (nextRemaining <= 0.0) {
                    _state.value = s.copy(remaining = 0.0, isRunning = false, isFinished = true)
                    return@launch
                }
                _state.value = s.copy(remaining = nextRemaining)
            }
        }
    }

    fun pause() {
        tickJob?.cancel()
        tickJob = null
        val s = _state.value
        if (s.isRunning) {
            _state.value = s.copy(isRunning = false)
        }
    }

    fun reset() {
        pause()
        val s = _state.value
        _state.value = s.copy(remaining = s.total, isFinished = false)
    }

    override fun onCleared() {
        tickJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun factory(total: Double) = viewModelFactory {
            initializer { TimerViewModel(total) }
        }
    }
}
