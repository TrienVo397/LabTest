package rmit.ad.labtest.presentation.entry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.util.UiEvent
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    metricId: Long? = null,
    onNavigateBack: () -> Unit,
    onMetricSaved: () -> Unit,
    viewModel: EntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Initialize for editing if metricId is provided
    LaunchedEffect(metricId) {
        if (metricId != null) {
            viewModel.initializeForEdit(metricId)
        }
    }

    // Handle UI events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.NavigateUp -> {
                    onMetricSaved()
                }
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(if (uiState.isEditing) "Edit Metric" else "Add Metric") 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Metric Type Selection
                MetricTypeSelector(
                    selectedType = uiState.metricType,
                    onTypeSelected = viewModel::updateMetricType,
                    enabled = !uiState.isSaving
                )
                
                // Value Input
                ValueInputField(
                    value = uiState.value,
                    onValueChange = viewModel::updateValue,
                    metricType = uiState.metricType,
                    error = uiState.valueError,
                    enabled = !uiState.isSaving
                )
                
                // Date Time Picker
                DateTimePickerField(
                    dateTime = uiState.dateTime,
                    onDateTimeChange = viewModel::updateDateTime,
                    enabled = !uiState.isSaving
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isSaving
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = viewModel::saveMetric,
                        modifier = Modifier.weight(1f),
                        enabled = uiState.isFormValid && !uiState.isSaving
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(if (uiState.isEditing) "Update" else "Save")
                        }
                    }
                }
                
                if (!uiState.isEditing) {
                    OutlinedButton(
                        onClick = viewModel::clearForm,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving
                    ) {
                        Text("Clear Form")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricTypeSelector(
    selectedType: MetricType,
    onTypeSelected: (MetricType) -> Unit,
    enabled: Boolean = true
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Metric Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            MetricType.values().forEach { type ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedType == type,
                        onClick = { onTypeSelected(type) },
                        enabled = enabled
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = getMetricDisplayName(type),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = getMetricDescription(type),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ValueInputField(
    value: String,
    onValueChange: (String) -> Unit,
    metricType: MetricType,
    error: String?,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Value") },
        placeholder = { Text(getValuePlaceholder(metricType)) },
        suffix = { Text(getValueUnit(metricType)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            { Text(getValueHint(metricType)) }
        },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerField(
    dateTime: LocalDateTime,
    onDateTimeChange: (LocalDateTime) -> Unit,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
        onValueChange = { /* Read-only */ },
        label = { Text("Date & Time") },
        trailingIcon = {
            IconButton(
                onClick = { /* TODO: Implement date/time picker */ },
                enabled = enabled
            ) {
                Icon(Icons.Default.DateRange, contentDescription = "Select date and time")
            }
        },
        readOnly = true,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    )
}

private fun getMetricDisplayName(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "Steps"
        MetricType.HEART_RATE -> "Heart Rate"
        MetricType.SLEEP -> "Sleep Hours"
    }
}

private fun getMetricDescription(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "Daily step count"
        MetricType.HEART_RATE -> "Beats per minute"
        MetricType.SLEEP -> "Hours of sleep"
    }
}

private fun getValuePlaceholder(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "e.g., 8500"
        MetricType.HEART_RATE -> "e.g., 75"
        MetricType.SLEEP -> "e.g., 7.5"
    }
}

private fun getValueUnit(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "steps"
        MetricType.HEART_RATE -> "bpm"
        MetricType.SLEEP -> "hours"
    }
}

private fun getValueHint(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "Range: 0 - 100,000 steps"
        MetricType.HEART_RATE -> "Range: 30 - 220 bpm"
        MetricType.SLEEP -> "Range: 0 - 24 hours"
    }
}