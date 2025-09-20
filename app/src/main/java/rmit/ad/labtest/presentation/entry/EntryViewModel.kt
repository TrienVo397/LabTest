package rmit.ad.labtest.presentation.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.domain.usecase.*
import rmit.ad.labtest.util.UiEvent
import rmit.ad.labtest.util.UiState
import rmit.ad.labtest.util.ValidationResult
import rmit.ad.labtest.util.validateNotEmpty
import rmit.ad.labtest.util.validateNumeric
import java.time.LocalDateTime
import javax.inject.Inject

data class EntryState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val metricType: MetricType = MetricType.STEPS,
    val value: String = "",
    val valueError: String? = null,
    val dateTime: LocalDateTime = LocalDateTime.now(),
    val isFormValid: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class EntryViewModel @Inject constructor(
    private val addOrUpdateMetric: AddOrUpdateMetric,
    private val validateMetric: ValidateMetric,
    private val getLatestMetrics: GetLatestMetrics
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryState())
    val uiState: StateFlow<EntryState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    private var editingMetricId: Long? = null

    fun initializeForEdit(metricId: Long?) {
        if (metricId != null && metricId != 0L) {
            editingMetricId = metricId
            _uiState.value = _uiState.value.copy(
                isEditing = true,
                isLoading = true
            )
            loadMetricForEdit(metricId)
        }
    }

    private fun loadMetricForEdit(metricId: Long) {
        viewModelScope.launch {
            try {
                // Get all metrics and find the one to edit
                getLatestMetrics().collect { metrics ->
                    val metricToEdit = metrics.find { it.id == metricId }
                    if (metricToEdit != null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            metricType = metricToEdit.type,
                            value = metricToEdit.value.toString(),
                            dateTime = metricToEdit.timestamp,
                            isFormValid = true
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        _uiEvent.emit(UiEvent.ShowSnackbar("Metric not found"))
                        _uiEvent.emit(UiEvent.NavigateUp)
                    }
                    return@collect
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed to load metric: ${e.message}"))
                _uiEvent.emit(UiEvent.NavigateUp)
            }
        }
    }

    fun updateMetricType(type: MetricType) {
        _uiState.value = _uiState.value.copy(
            metricType = type,
            value = "", // Clear value when changing type
            valueError = null
        )
        validateForm()
    }

    fun updateValue(value: String) {
        _uiState.value = _uiState.value.copy(
            value = value,
            valueError = null
        )
        validateForm()
    }

    fun updateDateTime(dateTime: LocalDateTime) {
        _uiState.value = _uiState.value.copy(dateTime = dateTime)
        validateForm()
    }

    private fun validateForm() {
        val currentState = _uiState.value
        val valueValidation = validateValue(currentState.value, currentState.metricType)
        
        _uiState.value = currentState.copy(
            valueError = valueValidation.errorMessage,
            isFormValid = valueValidation.isValid
        )
    }

    private fun validateValue(value: String, type: MetricType): ValidationResult {
        // First check if not empty
        val emptyValidation = value.validateNotEmpty("Value")
        if (!emptyValidation.isValid) {
            return emptyValidation
        }

        // Then check if numeric
        val numericValidation = value.validateNumeric("Value")
        if (!numericValidation.isValid) {
            return numericValidation
        }

        // Type-specific validation
        val numericValue = value.toDoubleOrNull() ?: return ValidationResult(false, "Invalid number")
        
        return when (type) {
            MetricType.STEPS -> {
                when {
                    numericValue < 0 -> ValidationResult(false, "Steps cannot be negative")
                    numericValue > 100000 -> ValidationResult(false, "Steps value seems unrealistic (max: 100,000)")
                    else -> ValidationResult(true)
                }
            }
            MetricType.HEART_RATE -> {
                when {
                    numericValue < 30 -> ValidationResult(false, "Heart rate too low (min: 30 bpm)")
                    numericValue > 220 -> ValidationResult(false, "Heart rate too high (max: 220 bpm)")
                    else -> ValidationResult(true)
                }
            }
            MetricType.SLEEP -> {
                when {
                    numericValue < 0 -> ValidationResult(false, "Sleep hours cannot be negative")
                    numericValue > 24 -> ValidationResult(false, "Sleep hours cannot exceed 24 hours")
                    else -> ValidationResult(true)
                }
            }
        }
    }

    fun saveMetric() {
        val currentState = _uiState.value
        
        if (!currentState.isFormValid) {
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowSnackbar("Please fix the errors before saving"))
            }
            return
        }

        val value = currentState.value.toDoubleOrNull()
        if (value == null) {
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowSnackbar("Invalid value"))
            }
            return
        }

        _uiState.value = currentState.copy(isSaving = true)

        val metric = Metric(
            id = editingMetricId ?: 0L,
            type = currentState.metricType,
            value = value,
            timestamp = currentState.dateTime
        )

        viewModelScope.launch {
            try {
                // Validate with domain logic
                when (val validationResult = validateMetric(metric)) {
                    is rmit.ad.labtest.domain.usecase.ValidationResult.Valid -> {
                        addOrUpdateMetric(metric)
                        _uiEvent.emit(
                            UiEvent.ShowSnackbar(
                                if (currentState.isEditing) "Metric updated successfully" 
                                else "Metric saved successfully"
                            )
                        )
                        _uiEvent.emit(UiEvent.NavigateUp)
                    }
                    is rmit.ad.labtest.domain.usecase.ValidationResult.Invalid -> {
                        _uiState.value = currentState.copy(isSaving = false)
                        _uiEvent.emit(UiEvent.ShowSnackbar(validationResult.errors.first()))
                    }
                }
            } catch (e: Exception) {
                _uiState.value = currentState.copy(isSaving = false)
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed to save metric: ${e.message}"))
            }
        }
    }

    fun clearForm() {
        _uiState.value = EntryState()
        editingMetricId = null
    }
}