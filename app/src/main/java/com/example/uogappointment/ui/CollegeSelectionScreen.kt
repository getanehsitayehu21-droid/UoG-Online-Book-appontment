package com.example.uogappointment.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollegeSelectionScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val selectedCampus = viewModel.selectedCampus ?: ""
    val colleges = viewModel.campusColleges[selectedCampus] ?: emptyList()
    var selectedCollege by remember { mutableStateOf<String?>(null) }
    var expandedSubOffice by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedCampus, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(
                "Select a College or Office",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(colleges) { college ->
                    CollegeCard(college = college) {
                        selectedCollege = college
                        viewModel.onAppointmentTypeSelected(college)
                        expandedSubOffice = true
                    }
                }
            }

            if (expandedSubOffice && selectedCollege != null) {
                val subOffices = viewModel.subOffices[selectedCollege!!] ?: emptyList()
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("Select Office/Department", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                subOffices.forEach { subOffice ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.selectedSubOffice = subOffice
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (viewModel.selectedSubOffice == subOffice) 
                                MaterialTheme.colorScheme.secondaryContainer 
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(subOffice, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.navigate("calendar") },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = viewModel.selectedSubOffice != null || (viewModel.subOffices[selectedCollege!!] == null)
                ) {
                    Text("Next to Calendar")
                }
            }
        }
    }
}

@Composable
fun CollegeCard(college: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(college, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}
