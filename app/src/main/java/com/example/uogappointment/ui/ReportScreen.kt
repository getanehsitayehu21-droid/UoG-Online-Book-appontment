@file:OptIn(ExperimentalMaterial3Api::class)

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
fun ReportScreen(navController: NavController, viewModel: AppointmentViewModel) {
    var selectedCampus by remember { mutableStateOf<String?>(null) }
    var selectedCollege by remember { mutableStateOf<String?>(null) }

    if (selectedCampus == null) {
        ReportCampusSelector(
            onCampusSelected = { selectedCampus = it },
            onBack = { navController.popBackStack() }
        )
    } else if (selectedCollege == null) {
        val colleges = viewModel.getRolesForPage(selectedCampus!!)
        ReportCollegeSelector(
            campusName = selectedCampus!!,
            colleges = colleges,
            onCollegeSelected = { selectedCollege = it },
            onBack = { selectedCampus = null }
        )
    } else {
        CampusReportDetailView(
            targetName = selectedCollege!!,
            viewModel = viewModel,
            onBack = { selectedCollege = null }
        )
    }
}

@Composable
fun ReportCampusSelector(onCampusSelected: (String) -> Unit, onBack: () -> Unit) {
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
            TopAppBar(title = { Text("Reports - Select Campus") },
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

@Composable
fun ReportCollegeSelector(campusName: String, colleges: List<String>, onCollegeSelected: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(campusName) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Select College/Office for Report", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
            }
            items(colleges) { college ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onCollegeSelected(college) },
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(college, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CampusReportDetailView(targetName: String, viewModel: AppointmentViewModel, onBack: () -> Unit) {
    val allAppointments by viewModel.allAppointments.collectAsState()
    val subOffices = viewModel.subOffices[targetName] ?: listOf(targetName)
    
    val reportData = subOffices.map { office ->
        val officeApps = allAppointments.filter { it.appointmentType.startsWith(office) }
        OfficeReport(
            officeName = office,
            pending = officeApps.count { it.status == AppointmentStatus.Pending },
            completed = officeApps.count { it.status == AppointmentStatus.Completed },
            rejected = officeApps.count { it.status == AppointmentStatus.Rejected },
            accepted = officeApps.count { it.status == AppointmentStatus.Accepted }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Report: $targetName") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(reportData) { report ->
                OfficeReportCard(report = report)
            }
        }
    }
}

@Composable
fun OfficeReportCard(report: OfficeReport) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(text = report.officeName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ReportStatItem("Pending", report.pending, MaterialTheme.colorScheme.error)
                ReportStatItem("Accepted", report.accepted, Color(0xFF4CAF50))
                ReportStatItem("Completed", report.completed, MaterialTheme.colorScheme.primary)
                ReportStatItem("Rejected", report.rejected, Color.Gray)
            }
        }
    }
}

@Composable
fun ReportStatItem(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = count.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = color)
    }
}
