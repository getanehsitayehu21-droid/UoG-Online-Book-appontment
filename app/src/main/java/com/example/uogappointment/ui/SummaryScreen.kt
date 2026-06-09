
package com.example.uogappointment.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.uogappointment.ui.theme.UoGAppointmentTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val context = LocalContext.current

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Summary") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Appointment Details Section
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Event, contentDescription = "Appointment Details", tint = MaterialTheme.colorScheme.primary)
                            Text("Appointment Details", modifier = Modifier.padding(start = 8.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Divider()
                        SummaryDetailRow("Type", viewModel.selectedAppointmentType)
                        SummaryDetailRow("Date", viewModel.selectedDate)
                        SummaryDetailRow("Time", viewModel.selectedTime)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Your Information Section
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = "Your Information", tint = MaterialTheme.colorScheme.primary)
                            Text("Your Information", modifier = Modifier.padding(start = 8.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Divider()
                        SummaryDetailRow("Full Name", viewModel.fullName)
                        SummaryDetailRow("Student/Staff ID", viewModel.studentId)
                        SummaryDetailRow("Email Address", viewModel.email)
                        SummaryDetailRow("Phone Number", viewModel.phone)
                        SummaryDetailRow("Reason", viewModel.reason)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.navigate("appointmentForm") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Edit")
                    }
                    Button(
                        onClick = {
                            viewModel.addAppointment()
                            // Navigate back to the home screen after booking
                            navController.navigate("categorySelection") {
                                popUpTo("categorySelection") { inclusive = true }
                            }
                        },
                        enabled = viewModel.selectedAppointmentType != null && viewModel.selectedDate != null && viewModel.selectedTime != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Confirm Booking")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryDetailRow(label: String, value: String?) {
    if (!value.isNullOrBlank()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("$label: ", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.4f))
            Text(value, modifier = Modifier.weight(0.6f))
        }
    }
}


@Preview(showBackground = true)
@Composable
fun SummaryScreenPreview() {
    UoGAppointmentTheme {
        SummaryScreen(navController = rememberNavController(), viewModel = viewModel())
    }
}
