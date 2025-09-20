package rmit.ad.labtest.presentation.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import rmit.ad.labtest.domain.model.Metric
import rmit.ad.labtest.domain.model.MetricType
import rmit.ad.labtest.util.UiEvent
import rmit.ad.labtest.util.UiState
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onEditMetric: (Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterMenu by remember { mutableStateOf(false) }

    // Handle UI events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                else -> {}
            }
        }
    }

    // Delete confirmation dialog
    if (uiState.showDeleteDialog && uiState.metricToDelete != null) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDeleteDialog() },
            title = { Text("Delete Metric") },
            text = { 
                Text("Are you sure you want to delete this ${getMetricDisplayName(uiState.metricToDelete!!.type).lowercase()} metric?") 
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmDelete() }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.hideDeleteDialog() }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Metrics History") },
                actions = {
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter")
                        }
                        
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Metrics") },
                                onClick = {
                                    viewModel.filterByMetricType(null)
                                    showFilterMenu = false
                                }
                            )
                            Divider()
                            MetricType.values().forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(getMetricDisplayName(type)) },
                                    onClick = {
                                        viewModel.filterByMetricType(type)
                                        showFilterMenu = false
                                    }
                                )
                            }
                            Divider()
                            DropdownMenuItem(
                                text = { Text("Clear Filters") },
                                onClick = {
                                    viewModel.clearFilters()
                                    showFilterMenu = false
                                }
                            )
                        }
                    }
                    
                    IconButton(onClick = { viewModel.refreshMetrics() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Active filters display
            if (uiState.selectedMetricType != null || uiState.startDate != null) {
                ActiveFiltersCard(
                    selectedType = uiState.selectedMetricType,
                    startDate = uiState.startDate,
                    endDate = uiState.endDate,
                    onClearFilters = { viewModel.clearFilters() },
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            // Metrics list
            when (val metricsState = uiState.metrics) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            if (uiState.isFiltering) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Filtering metrics...")
                            }
                        }
                    }
                }
                
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                text = "${metricsState.data.size} metrics found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        
                        items(metricsState.data) { metric ->
                            MetricHistoryCard(
                                metric = metric,
                                onEdit = { onEditMetric(metric.id) },
                                onDelete = { viewModel.showDeleteDialog(metric) }
                            )
                        }
                    }
                }
                
                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorCard(
                            message = metricsState.message,
                            onRetry = { viewModel.refreshMetrics() }
                        )
                    }
                }
                
                is UiState.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateCard(
                            message = if (uiState.selectedMetricType != null) {
                                "No ${getMetricDisplayName(uiState.selectedMetricType!!).lowercase()} metrics found"
                            } else {
                                "No metrics recorded yet"
                            },
                            actionText = "Clear Filters",
                            onAction = { viewModel.clearFilters() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveFiltersCard(
    selectedType: MetricType?,
    startDate: java.time.LocalDateTime?,
    endDate: java.time.LocalDateTime?,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Active Filters:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                if (selectedType != null) {
                    Text(
                        text = "Type: ${getMetricDisplayName(selectedType)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (startDate != null && endDate != null) {
                    Text(
                        text = "Date Range: ${startDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${endDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            TextButton(onClick = onClearFilters) {
                Text("Clear")
            }
        }
    }
}

@Composable
fun MetricHistoryCard(
    metric: Metric,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = getMetricDisplayName(metric.type),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatMetricValue(metric),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = metric.timestamp.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit metric",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete metric",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    message: String,
    actionText: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onAction) {
                Text(actionText)
            }
        }
    }
}

private fun getMetricDisplayName(type: MetricType): String {
    return when (type) {
        MetricType.STEPS -> "Steps"
        MetricType.HEART_RATE -> "Heart Rate"
        MetricType.SLEEP -> "Sleep Hours"
    }
}

private fun formatMetricValue(metric: Metric): String {
    return when (metric.type) {
        MetricType.STEPS -> "${metric.value.toInt()}"
        MetricType.HEART_RATE -> "${metric.value.toInt()} bpm"
        MetricType.SLEEP -> String.format("%.1f hrs", metric.value)
    }
}