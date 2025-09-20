package rmit.ad.labtest.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.domain.usecase.DeleteMetric
import rmit.ad.labtest.domain.usecase.GetAllMetrics
import rmit.ad.labtest.domain.usecase.GetMetricsByType
import rmit.ad.labtest.domain.usecase.GetMetricsForRange
import rmit.ad.labtest.util.UiEvent
import rmit.ad.labtest.util.UiState
import java.time.LocalDateTime
import javax.inject.Inject

data class HistoryState(
    val metrics: UiState<List<Metric>> = UiState.Loading,
    val selectedMetricType: MetricType? = null,
    val startDate: LocalDateTime? = null,
    val endDate: LocalDateTime? = null,
    val isFiltering: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val metricToDelete: Metric? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getAllMetrics: GetAllMetrics,
    private val getMetricsByType: GetMetricsByType,
    private val getMetricsForRange: GetMetricsForRange,
    private val deleteMetric: DeleteMetric
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryState())
    val uiState: StateFlow<HistoryState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    init {
        loadAllMetrics()
    }

    private fun loadAllMetrics() {
        viewModelScope.launch {
            getAllMetrics()
                .catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        metrics = UiState.Error(
                            message = "Failed to load metrics: ${throwable.message}",
                            throwable = throwable
                        )
                    )
                }
                .collect { metricList ->
                    _uiState.value = _uiState.value.copy(
                        metrics = if (metricList.isEmpty()) {
                            UiState.Empty
                        } else {
                            UiState.Success(metricList)
                        }
                    )
                }
        }
    }

    fun filterByMetricType(type: MetricType?) {
        _uiState.value = _uiState.value.copy(
            selectedMetricType = type,
            isFiltering = true,
            metrics = UiState.Loading
        )

        viewModelScope.launch {
            try {
                val flow = if (type != null) {
                    getMetricsByType(type)
                } else {
                    getAllMetrics()
                }

                flow.catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        metrics = UiState.Error(
                            message = "Failed to filter metrics: ${throwable.message}",
                            throwable = throwable
                        ),
                        isFiltering = false
                    )
                }.collect { metricList ->
                    _uiState.value = _uiState.value.copy(
                        metrics = if (metricList.isEmpty()) {
                            UiState.Empty
                        } else {
                            UiState.Success(metricList)
                        },
                        isFiltering = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    metrics = UiState.Error(
                        message = "Failed to filter metrics: ${e.message}",
                        throwable = e
                    ),
                    isFiltering = false
                )
            }
        }
    }

    fun filterByDateRange(startDate: LocalDateTime?, endDate: LocalDateTime?) {
        if (startDate == null || endDate == null) {
            loadAllMetrics()
            return
        }

        _uiState.value = _uiState.value.copy(
            startDate = startDate,
            endDate = endDate,
            isFiltering = true,
            metrics = UiState.Loading
        )

        viewModelScope.launch {
            getMetricsForRange(startDate, endDate)
                .catch { throwable ->
                    _uiState.value = _uiState.value.copy(
                        metrics = UiState.Error(
                            message = "Failed to filter metrics by date: ${throwable.message}",
                            throwable = throwable
                        ),
                        isFiltering = false
                    )
                }
                .collect { metricList ->
                    _uiState.value = _uiState.value.copy(
                        metrics = if (metricList.isEmpty()) {
                            UiState.Empty
                        } else {
                            UiState.Success(metricList)
                        },
                        isFiltering = false
                    )
                }
        }
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedMetricType = null,
            startDate = null,
            endDate = null
        )
        loadAllMetrics()
    }

    fun showDeleteDialog(metric: Metric) {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = true,
            metricToDelete = metric
        )
    }

    fun hideDeleteDialog() {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = false,
            metricToDelete = null
        )
    }

    fun confirmDelete() {
        val metricToDelete = _uiState.value.metricToDelete
        if (metricToDelete != null) {
            viewModelScope.launch {
                try {
                    deleteMetric(metricToDelete.id)
                    _uiEvent.emit(UiEvent.ShowSnackbar("Metric deleted successfully"))
                    hideDeleteDialog()
                    // Reload metrics after deletion
                    refreshMetrics()
                } catch (e: Exception) {
                    _uiEvent.emit(UiEvent.ShowSnackbar("Failed to delete metric: ${e.message}"))
                    hideDeleteDialog()
                }
            }
        }
    }

    fun refreshMetrics() {
        val currentState = _uiState.value
        when {
            currentState.selectedMetricType != null -> {
                filterByMetricType(currentState.selectedMetricType)
            }
            currentState.startDate != null && currentState.endDate != null -> {
                filterByDateRange(currentState.startDate, currentState.endDate)
            }
            else -> {
                loadAllMetrics()
            }
        }
    }
}