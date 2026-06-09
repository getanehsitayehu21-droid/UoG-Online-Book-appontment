
package com.example.uogappointment.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollegeListScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val campus = viewModel.selectedCampus ?: return
    val colleges = when (campus) {
        "Atse Tewodros" -> listOf("Informatics College", "College of Veterinary Medicine", "College of Computational Science", "College of Biotechnology")
        else -> emptyList()
    }
    var selectedCollege by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("$campus Campus") }) }
    ) {
        Column(modifier = Modifier.padding(it).padding(16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(colleges) { college ->
                    CollegeCard(college = college, isSelected = selectedCollege == college) {
                        selectedCollege = college
                        viewModel.onAppointmentTypeSelected(college)
                        if (viewModel.subOffices[college] == null) {
                            navController.navigate("calendar")
                        }
                    }
                }
            }

            selectedCollege?.let { college ->
                viewModel.subOffices[college]?.let { subOffices ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Select Department", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    subOffices.forEach { subOffice ->
                        SubOfficeCard(subOffice = subOffice, isSelected = viewModel.selectedSubOffice == subOffice) {
                            viewModel.selectedSubOffice = subOffice
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate("calendar") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = viewModel.selectedSubOffice != null
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@Composable
fun CollegeCard(college: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = college,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}