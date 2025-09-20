package rmit.ad.labtest.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import rmit.ad.labtest.domain.model.HealthTip
import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.UserPreferences
import rmit.ad.labtest.domain.usecase.*
import rmit.ad.labtest.util.UiEvent
import rmit.ad.labtest.util.UiState
import javax.inject.Inject

data class DashboardState(
    val latestMetrics: UiState<List<Metric>> = UiState.Loading,
    val healthTip: UiState<HealthTip?> = UiState.Loading,
    val userPreferences: UiState<UserPreferences> = UiState.Loading,
    val thresholdAlerts: List<String> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getLatestMetrics: GetLatestMetrics,
    private val getDailyTip: GetDailyTip,
    private val getUserPreferences: GetUserPreferences,
    private val checkThresholds: CheckThresholds
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        loadLatestMetrics()
        loadHealthTip()
        loadUserPreferences()
        checkForThresholdAlerts()
    }

    private fun loadLatestMetrics() {
        viewModelScope.launch {
            getLatestMetrics()
                .catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        latestMetrics = UiState.Error(
                            message = "Failed to load latest metrics: ${throwable.message}",
                            throwable = throwable
                        )
                    )
                }
                .collect { metrics ->
                    _uiState.value = _uiState.value.copy(
                        latestMetrics = if (metrics.isEmpty()) {
                            UiState.Empty
                        } else {
                            UiState.Success(metrics)
                        }
                    )
                }
        }
    }

    private fun loadHealthTip() {
        viewModelScope.launch {
            // First try to get cached tip
            getDailyTip.getCached()
                .catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        healthTip = UiState.Error(
                            message = "Failed to load health tip: ${throwable.message}",
                            throwable = throwable
                        )
                    )
                }
                .collect { cachedTip ->
                    if (cachedTip != null) {
                        _uiState.value = _uiState.value.copy(
                            healthTip = UiState.Success(cachedTip)
                        )
                    } else {
                        // Try to fetch new tip if no cached tip
                        fetchNewHealthTip()
                    }
                }
        }
    }

    private fun fetchNewHealthTip() {
        viewModelScope.launch {
            try {
                val newTip = getDailyTip.fetchNew()
                _uiState.value = _uiState.value.copy(
                    healthTip = if (newTip != null) {
                        UiState.Success(newTip)
                    } else {
                        UiState.Error("Unable to fetch health tip. Please check your internet connection.")
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    healthTip = UiState.Error(
                        message = "Failed to fetch health tip: ${e.message}",
                        throwable = e
                    )
                )
            }
        }
    }

    private fun loadUserPreferences() {
        viewModelScope.launch {
            getUserPreferences()
                .catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        userPreferences = UiState.Error(
                            message = "Failed to load user preferences: ${throwable.message}",
                            throwable = throwable
                        )
                    )
                }
                .collect { preferences ->
                    _uiState.value = _uiState.value.copy(
                        userPreferences = UiState.Success(preferences)
                    )
                }
        }
    }

    private fun checkForThresholdAlerts() {
        viewModelScope.launch {
            try {
                val thresholdResult = checkThresholds()
                val alerts = thresholdResult.breachedMetrics.map { breachedMetric ->
                    val metricType = breachedMetric.metric.type.name.lowercase().replace("_", " ")
                    val breachType = if (breachedMetric.breachType.name == "ABOVE_THRESHOLD") "above" else "below"
                    "Your $metricType (${breachedMetric.metric.value}) is $breachType the threshold (${breachedMetric.threshold})"
                }
                
                _uiState.value = _uiState.value.copy(thresholdAlerts = alerts)
                
                // Show snackbar for alerts
                alerts.forEach { alert ->
                    _uiEvent.emit(UiEvent.ShowSnackbar(alert))
                }
            } catch (e: Exception) {
                // Silently handle threshold check errors as this is not critical
            }
        }
    }

    fun refreshHealthTip() {
        _uiState.value = _uiState.value.copy(healthTip = UiState.Loading)
        fetchNewHealthTip()
    }

    fun refreshDashboard() {
        loadDashboardData()
    }

    fun dismissAlert(alertIndex: Int) {
        val currentAlerts = _uiState.value.thresholdAlerts.toMutableList()
        if (alertIndex in currentAlerts.indices) {
            currentAlerts.removeAt(alertIndex)
            _uiState.value = _uiState.value.copy(thresholdAlerts = currentAlerts)
        }
    }
}