package com.example.ecotrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ecotrack.viewmodel.EcoTrackViewModel
import com.example.ecotrack.viewmodel.LogActivityUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogActivityScreen(
    viewModel: EcoTrackViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.logActivityState.collectFlow()

    // Activity types list
    val activityTypes = listOf("Transport", "Diet", "Energy")
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(activityTypes[0]) }

    // Input state
    var inputValue by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    // Dynamic unit / helper text based on selected category
    val unitLabel = when (selectedType) {
        "Transport" -> "Distance in Miles"
        "Diet" -> "Meat-Heavy Servings"
        "Energy" -> "Power in kWh"
        else -> "Value"
    }
    
    val helperDescription = when (selectedType) {
        "Transport" -> "Enter the total distance driven. We calculate carbon footprint assuming ~0.4 kg CO₂ per mile."
        "Diet" -> "Enter the number of meat-heavy meals consumed. We estimate ~1.2 kg CO₂ per serving."
        "Energy" -> "Enter electricity consumed. We estimate ~0.8 kg CO₂ per kWh of electricity."
        else -> ""
    }

    // Reset state when logging succeeds
    LaunchedEffect(uiState) {
        if (uiState is LogActivityUiState.Success) {
            inputValue = ""
            viewModel.resetLoggingState()
            onNavigateBack() // Return to dashboard upon successful log
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Log Activity",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Dropdown Selector Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Activity Type",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedType,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                shape = OutlinedTextFieldDefaults.shape
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                activityTypes.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(text = selectionOption) },
                                        onClick = {
                                            selectedType = selectionOption
                                            expanded = false
                                            inputValue = ""
                                            inputError = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Numeric Input Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Log Consumption",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = helperDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = {
                                inputValue = it
                                inputError = null
                            },
                            label = { Text(unitLabel) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            isError = inputError != null,
                            supportingText = {
                                if (inputError != null) {
                                    Text(text = inputError!!, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Submit Button & Loading State Indicator
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState is LogActivityUiState.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Button(
                            onClick = {
                                val doubleVal = inputValue.toDoubleOrNull()
                                if (doubleVal == null || doubleVal <= 0.0) {
                                    inputError = "Please enter a valid positive number"
                                } else {
                                    viewModel.logActivity(selectedType, doubleVal)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Calculate & Save",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (uiState is LogActivityUiState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = (uiState as LogActivityUiState.Error).errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
