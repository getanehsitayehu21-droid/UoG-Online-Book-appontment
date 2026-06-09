package com.example.uogappointment.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ManageAvailabilityScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val loggedInOffice = viewModel.office
    var selectedCampus by remember { mutableStateOf<String?>(null) }

    if (loggedInOffice != null) {
        // Regular admin sees only their office
        OfficeAvailabilityContent(officeName = loggedInOffice, viewModel = viewModel, onBack = { navController.popBackStack() })
    } else {
        // Super admin sees campus selector first
        if (selectedCampus == null) {
            AvailabilityCampusSelector(
                onCampusSelected = { selectedCampus = it },
                onBack = { navController.popBackStack() }
            )
        } else {
            CampusAvailabilityContent(
                campusName = selectedCampus!!,
                viewModel = viewModel,
                onBack = { selectedCampus = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvailabilityCampusSelector(onCampusSelected: (String) -> Unit, onBack: () -> Unit) {
    val campuses = listOf(
        CampusItem("Head Office", Icons.Default.School, Color(0xFF1565C0)),
        CampusItem("Atse Tewodros Campus", Icons.Default.Business, Color(0xFFC62828)),
        CampusItem("Atse Fasil Campus", Icons.Default.Apartment, Color(0xFF2E7D32)),
        CampusItem("GC Campus", Icons.Default.School, Color(0xFFEF6C00)),
        CampusItem("Maraki Campus", Icons.Default.LocationCity, Color(0xFFD81B60)),
        CampusItem("Teda Campus", Icons.Default.LocationCity, Color(0xFF6A1B9A)),
        CampusItem("Other UoG Office", Icons.Default.AccountBalance, Color(0xFF455A64))
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select Campus for Availability") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(campuses) { campus ->
                CampusCard(campus, onClick = { onCampusSelected(campus.name) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusAvailabilityContent(campusName: String, viewModel: AppointmentViewModel, onBack: () -> Unit) {
    val roles = viewModel.getRolesForPage(campusName)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Availability: $campusName") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(roles) { role ->
                if (role != "Super Admin") {
                    OfficeAvailabilityCard(
                        office = role,
                        times = viewModel.availableTimes[role] ?: listOf(),
                        onAddTime = { viewModel.addAvailableTime(role, it) },
                        onRemoveTime = { viewModel.removeAvailableTime(role, it) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeAvailabilityContent(officeName: String, viewModel: AppointmentViewModel, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Manage My Availability") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OfficeAvailabilityCard(
                office = officeName,
                times = viewModel.availableTimes[officeName] ?: listOf(),
                onAddTime = { viewModel.addAvailableTime(officeName, it) },
                onRemoveTime = { viewModel.removeAvailableTime(officeName, it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeAvailabilityCard(office: String, times: List<String>, onAddTime: (String) -> Unit, onRemoveTime: (String) -> Unit) {
    var newTime by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = office, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            if (times.isEmpty()) {
                Text("No available times set.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            } else {
                times.forEach { time ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(time, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { onRemoveTime(time) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Time", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTime,
                    onValueChange = { newTime = it },
                    label = { Text("New Time (e.g., 04:00 PM)") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (newTime.isNotBlank()) {
                        onAddTime(newTime)
                        newTime = ""
                    }
                }) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Time", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
