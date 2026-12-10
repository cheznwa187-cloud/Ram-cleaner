package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DeviceMetrics
import com.example.data.DeviceStatusRepository
import com.example.data.TuningTipId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface DeviceStatusUiState {
    data class Loading(val statusMessage: String) : DeviceStatusUiState
    data class Ready(val metrics: DeviceMetrics) : DeviceStatusUiState
}

sealed interface BoostPhase {
    data object Idle : BoostPhase
    data class CountingDown(
        val secondsRemaining: Int,
        val stepIndex: Int
    ) : BoostPhase

    data class Success(
        val afterMetrics: DeviceMetrics,
        val availableNowText: String,
        val deltaText: String?
    ) : BoostPhase
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DeviceStatusRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<DeviceStatusUiState>(
        DeviceStatusUiState.Loading(
            application.applicationContext.getString(R.string.status_initial)
        )
    )
    val uiState: StateFlow<DeviceStatusUiState> = _uiState.asStateFlow()

    private val _boostPhase = MutableStateFlow<BoostPhase>(BoostPhase.Idle)
    val boostPhase: StateFlow<BoostPhase> = _boostPhase.asStateFlow()

    private val _completedTips = MutableStateFlow(repository.loadCompletedTips())
    val completedTips: StateFlow<Set<TuningTipId>> = _completedTips.asStateFlow()

    private var boostJob: Job? = null

    init {
        refreshStats()
    }

    fun refreshStats() {
        val metrics = repository.readDeviceMetrics()
        _uiState.value = DeviceStatusUiState.Ready(metrics)
    }

    fun startTurboBoost() {
        boostJob?.cancel()
        boostJob = viewModelScope.launch {
            val beforeMetrics = withContext(Dispatchers.IO) {
                repository.readDeviceMetrics()
            }
            val beforeAvailBytes = beforeMetrics.rawAvailMemBytes
            _uiState.value = DeviceStatusUiState.Ready(beforeMetrics)

            // Step 1: 3 seconds remaining
            _boostPhase.value = BoostPhase.CountingDown(secondsRemaining = 3, stepIndex = 0)
            delay(950L)

            // Step 2: 2 seconds remaining — perform real app cache & heap trim
            _boostPhase.value = BoostPhase.CountingDown(secondsRemaining = 2, stepIndex = 1)
            withContext(Dispatchers.IO) {
                repository.trimAppMemoryAndCache()
            }
            delay(950L)

            // Step 3: 1 second remaining — re-sample live telemetry & animation scales
            _boostPhase.value = BoostPhase.CountingDown(secondsRemaining = 1, stepIndex = 2)
            delay(950L)

            val afterMetrics = withContext(Dispatchers.IO) {
                repository.readDeviceMetrics()
            }
            _uiState.value = DeviceStatusUiState.Ready(afterMetrics)

            val deltaBytes = afterMetrics.rawAvailMemBytes - beforeAvailBytes
            val app = getApplication<Application>()
            val availableNowText = app.getString(
                R.string.boost_memory_verified,
                repository.formatBytes(afterMetrics.rawAvailMemBytes)
            )
            val deltaText = if (deltaBytes > MIN_REPORTED_DELTA_BYTES) {
                app.getString(
                    R.string.boost_delta_reclaimed,
                    repository.formatBytes(deltaBytes)
                )
            } else {
                null
            }

            _boostPhase.value = BoostPhase.Success(
                afterMetrics = afterMetrics,
                availableNowText = availableNowText,
                deltaText = deltaText
            )
        }
    }

    fun cancelTurboBoost() {
        boostJob?.cancel()
        boostJob = null
        _boostPhase.value = BoostPhase.Idle
    }

    fun dismissBoostResult() {
        _boostPhase.value = BoostPhase.Idle
    }

    fun toggleTip(tipId: TuningTipId) {
        val updated = _completedTips.value.toMutableSet().apply {
            if (!add(tipId)) {
                remove(tipId)
            }
        }
        _completedTips.value = updated
        repository.saveCompletedTips(updated)
    }

    fun reportSettingsUnavailable(label: String) {
        val message = getApplication<Application>().getString(
            R.string.status_settings_unavailable,
            label
        )
        when (val current = _uiState.value) {
            is DeviceStatusUiState.Ready -> {
                _uiState.value = DeviceStatusUiState.Ready(
                    current.metrics.copy(statusMessage = message)
                )
            }
            is DeviceStatusUiState.Loading -> {
                _uiState.value = DeviceStatusUiState.Loading(statusMessage = message)
            }
        }
    }

    private companion object {
        const val MIN_REPORTED_DELTA_BYTES = 1024L * 1024L // 1 MB
    }
}
