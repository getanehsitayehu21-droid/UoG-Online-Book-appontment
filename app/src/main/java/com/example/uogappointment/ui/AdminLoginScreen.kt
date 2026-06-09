package com.example.uogappointment.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
fun AdminLoginScreen(navController: NavController, viewModel: AppointmentViewModel) {
    var showLoginForm by remember { mutableStateOf(false) }
    var selectedCampusName by remember { mutableStateOf("") }

    if (!showLoginForm) {
        CampusSelectionView(
            onCampusSelected = { campus ->
                selectedCampusName = campus
                showLoginForm = true
            },
            onBack = { navController.popBackStack() }
        )
    } else {
        AdminLoginForm(
            campusName = selectedCampusName,
            viewModel = viewModel,
            onBack = { showLoginForm = false },
            onLoginSuccess = { navController.navigate("adminDashboard") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusSelectionView(onCampusSelected: (String) -> Unit, onBack: () -> Unit) {
    val campuses = listOf(
        CampusItem("Head Office", Icons.Default.School, Color(0xFF1565C0)),
        CampusItem("Maraki Campus", Icons.Default.LocationCity, Color(0xFF2E7D32)),
        CampusItem("Atse Tewodros Campus", Icons.Default.Business, Color(0xFFC62828)),
        CampusItem("GC Campus", Icons.Default.School, Color(0xFFEF6C00)),
        CampusItem("Teda Campus", Icons.Default.LocationCity, Color(0xFF6A1B9A)),
        CampusItem("Other UoG Office", Icons.Default.AccountBalance, Color(0xFF455A64)),
        CampusItem("Atse Fasil Campus", Icons.Default.Apartment, Color(0xFF00796B))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Your Campus", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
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
fun CampusCard(campus: CampusItem, onClick: () -> Unit) {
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
            Text(campus.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginForm(campusName: String, viewModel: AppointmentViewModel, onBack: () -> Unit, onLoginSuccess: () -> Unit) {
    var selectedRole by remember { mutableStateOf("") }
    var expandedRole by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val roles = viewModel.getRolesForPage(campusName)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$campusName Login") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Please login to continue", style = MaterialTheme.typography.bodyLarge)

            // Role Selection
            ExposedDropdownMenuBox(
                expanded = expandedRole,
                onExpandedChange = { expandedRole = !expandedRole },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedRole,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Role") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRole) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedRole,
                    onDismissRequest = { expandedRole = false }
                ) {
                    roles.forEach { role ->
                        DropdownMenuItem(
                            text = { Text(role) },
                            onClick = {
                                selectedRole = role
                                expandedRole = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                enabled = !isLoading,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    val description = if (passwordVisible) "Hide password" else "Show password"

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (selectedRole.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                        isLoading = true
                        viewModel.login(selectedRole, username, password) { success ->
                            isLoading = false
                            if (success) {
                                onLoginSuccess()
                            } else {
                                Toast.makeText(context, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Login")
                }
            }
        }
    }
}

data class CampusItem(val name: String, val icon: ImageVector, val color: Color)
