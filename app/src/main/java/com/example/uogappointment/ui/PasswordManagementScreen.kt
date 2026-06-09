@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.uogappointment.ui

import android.widget.Toast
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun PasswordManagementScreen(navController: NavController, viewModel: AppointmentViewModel) {
    var selectedCampus by remember { mutableStateOf<String?>(null) }
    var selectedOffice by remember { mutableStateOf<String?>(null) }

    if (selectedCampus == null) {
        ManagementCampusSelectorView(
            onCampusSelected = { selectedCampus = it },
            onBack = { navController.popBackStack() }
        )
    } else if (selectedOffice == null) {
        val offices = viewModel.getRolesForPage(selectedCampus!!)
        ManagementOfficeSelectorView(
            campusName = selectedCampus!!,
            offices = offices,
            onOfficeSelected = { selectedOffice = it },
            onBack = { selectedCampus = null }
        )
    } else {
        CredentialsEditorView(
            parentOffice = selectedOffice!!,
            viewModel = viewModel,
            onBack = { selectedOffice = null }
        )
    }
}

@Composable
fun ManagementCampusSelectorView(onCampusSelected: (String) -> Unit, onBack: () -> Unit) {
    val campuses = listOf(
        ManagementCampusItem("Head Office", Icons.Default.School, Color(0xFF1565C0)),
        ManagementCampusItem("Atse Tewodros Campus", Icons.Default.Business, Color(0xFFC62828)),
        ManagementCampusItem("Atse Fasil Campus", Icons.Default.Apartment, Color(0xFF00796B)),
        ManagementCampusItem("GC Campus", Icons.Default.School, Color(0xFFEF6C00)),
        ManagementCampusItem("Maraki Campus", Icons.Default.LocationCity, Color(0xFFD81B60)),
        ManagementCampusItem("Teda Campus", Icons.Default.LocationCity, Color(0xFF6A1B9A)),
        ManagementCampusItem("Other UoG Office", Icons.Default.AccountBalance, Color(0xFF455A64))
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select Campus") },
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
                ManagementCampusCard(campus, onClick = { onCampusSelected(campus.name) })
            }
        }
    }
}

@Composable
fun ManagementOfficeSelectorView(campusName: String, offices: List<String>, onOfficeSelected: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(campusName) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(offices) { office ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOfficeSelected(office) },
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(office, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CredentialsEditorView(parentOffice: String, viewModel: AppointmentViewModel, onBack: () -> Unit) {
    val subOffices = viewModel.subOffices[parentOffice] ?: listOf(parentOffice)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Manage: $parentOffice") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(subOffices) { subOffice ->
                // Create the full office name for database (e.g., "Informatics College - college of din")
                val fullOfficeName = if (subOffice == parentOffice) parentOffice else "$parentOffice - $subOffice"
                
                CredentialCard(
                    role = fullOfficeName, 
                    displayName = subOffice, 
                    onUpdate = { user, pass ->
                        viewModel.updateCredentials(fullOfficeName, user, pass)
                        Toast.makeText(context, "Credentials saved for $subOffice", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun CredentialCard(role: String, displayName: String, onUpdate: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(text = displayName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("New Username") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("New Password") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle Password")
                    }
                }
            )
            Button(
                onClick = { onUpdate(username, password); username = ""; password = "" },
                modifier = Modifier.align(Alignment.End).fillMaxWidth(),
                enabled = username.isNotBlank() || password.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Credentials")
            }
        }
    }
}

@Composable
fun ManagementCampusCard(campus: ManagementCampusItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = campus.color),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(campus.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(8.dp))
            Text(campus.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

data class ManagementCampusItem(val name: String, val icon: ImageVector, val color: Color)
