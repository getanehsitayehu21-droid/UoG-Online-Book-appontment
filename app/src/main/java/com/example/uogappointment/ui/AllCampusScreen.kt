package com.example.uogappointment.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCampusScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val campuses = listOf(
        ManagementCampusItem("Atse Tewodros Campus", Icons.Default.Business, Color(0xFFC62828)),
        ManagementCampusItem("Atse Fasil Campus", Icons.Default.Apartment, Color(0xFF00796B)),
        ManagementCampusItem("GC Campus", Icons.Default.School, Color(0xFFEF6C00)),
        ManagementCampusItem("Maraki Campus", Icons.Default.LocationCity, Color(0xFFD81B60)),
        ManagementCampusItem("Teda Campus", Icons.Default.LocationCity, Color(0xFF6A1B9A))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UoG Campuses", fontWeight = FontWeight.Bold) },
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
                "Select a Campus to Book an Appointment",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(campuses) { campus ->
                    ManagementCampusCard(campus, onClick = {
                        viewModel.onCampusSelected(campus.name)
                        navController.navigate("collegeList")
                    })
                }
            }
        }
    }
}
