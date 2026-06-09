package com.example.uogappointment.ui

import android.app.DatePickerDialog
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescheduleScreen(navController: NavController, viewModel: AppointmentViewModel, appointmentId: String) {
    val appointments by viewModel.allAppointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId }

    if (appointment == null) {
        navController.popBackStack()
        return
    }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var newDate by remember { mutableStateOf(appointment.date) }
    var newTime by remember { mutableStateOf(appointment.time) }
    var adminNote by remember { mutableStateOf("") }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            newDate = "$dayOfMonth/${month + 1}/$year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val availableTimes = listOf(
        "08:30 AM", "09:30 AM", "10:30 AM", "11:30 AM", "01:30 PM", "02:30 PM", "03:30 PM", "04:30 PM"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reschedule Appointment") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Rescheduling for: ${appointment.userFullName}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = adminNote,
                onValueChange = { adminNote = it },
                label = { Text("Reason for Rescheduling") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter reason here...") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { datePickerDialog.show() }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.DateRange, contentDescription = "Select Date", modifier = Modifier.padding(end = 8.dp))
                Text(text = "Date: $newDate")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Select New Time", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(150.dp)
            ) {
                items(availableTimes) { time ->
                    TimeSlot(time = time, isSelected = newTime == time) {
                        newTime = time
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    viewModel.rescheduleAppointment(appointment.id, newDate, newTime, adminNote)

                    val subject = "Your Appointment Has Been Rescheduled"
                    val body = "Hello ${appointment.userFullName},\n\nYour appointment has been rescheduled to $newDate at $newTime.\nReason: $adminNote"

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "message/rfc822"
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(appointment.userEmail))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    context.startActivity(intent)

                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = adminNote.isNotBlank()
            ) {
                Text("Confirm Reschedule")
            }
        }
    }
}
