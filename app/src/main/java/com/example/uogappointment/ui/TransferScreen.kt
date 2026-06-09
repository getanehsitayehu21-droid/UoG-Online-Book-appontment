package com.example.uogappointment.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(navController: NavController, viewModel: AppointmentViewModel, appointmentId: String) {
    // Get all available office roles from the categories defined in ViewModel
    val offices = listOf(
        "President Office",
        "Administrative Vice President",
        "Business and Development Vice President",
        "Academic Vice President",
        "Research Vice President",
        "UoG Registrar",
        "UoG Student Dean",
        "UoG Protection and Security",
        "Procurement and Property Director",
        "Informatics College",
        "College of Veterinary Medicine"
    ).filter { it != viewModel.office }

    val context = LocalContext.current

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Transfer Appointment") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(offices) { officeName ->
                TransferCard(office = officeName) {
                    viewModel.transferAppointment(appointmentId, officeName)
                    Toast.makeText(context, "Appointment transferred to $officeName successfully", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
fun TransferCard(office: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = office,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}
