package com.example.uogappointment.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentFormScreen(
    navController: NavController,
    viewModel: AppointmentViewModel = viewModel()
) {
    var userType by remember { mutableStateOf<String?>(null) } // "Student/Staff" or "Guest"
    var studentId by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    // Category Dropdown State
    val categories = listOf("Transfer", "Item Loan", "Other")
    var selectedCategory by remember { mutableStateOf("") }
    var otherCategoryText by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }

    // Update local state when ViewModel data changes (after fetching info for Student/Staff)
    LaunchedEffect(viewModel.fullName, viewModel.email, viewModel.phone) {
        if (userType == "Student/Staff") {
            fullName = viewModel.fullName
            email = viewModel.email
            phone = viewModel.phone
        }
    }

    var studentIdError by remember { mutableStateOf<String?>(null) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        var isValid = true
        if (userType == "Student/Staff") {
            studentIdError = if (studentId.isBlank()) { isValid = false; "ID is required" } else null
            fullNameError = if (fullName.isBlank()) { isValid = false; "ID not found or Name empty" } else null
        } else {
            fullNameError = if (fullName.isBlank()) { isValid = false; "Full name is required" } else null
            emailError = if (email.isBlank()) { isValid = false; "Email is required" } else null
            phoneError = if (phone.isBlank()) { isValid = false; "Phone is required" } else null
        }
        
        categoryError = if (selectedCategory.isBlank()) {
            isValid = false
            "Category is required"
        } else if (selectedCategory == "Other" && otherCategoryText.isBlank()) {
            isValid = false
            "Please specify other category"
        } else null
        
        return isValid
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Appointment Form") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Step 1: User Type Selection
                Text("Are you a Student/Staff or a Guest?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { userType = "Student/Staff"; viewModel.fullName = ""; viewModel.email = ""; viewModel.phone = "" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (userType == "Student/Staff") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (userType == "Student/Staff") Color.White else Color.Black
                        )
                    ) {
                        Text("Student/Staff")
                    }
                    Button(
                        onClick = { userType = "Guest"; fullName = ""; email = ""; phone = ""; studentId = "" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (userType == "Guest") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (userType == "Guest") Color.White else Color.Black
                        )
                    ) {
                        Text("Guest")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Step 2: Conditional Form based on userType
                if (userType == "Student/Staff") {
                    OutlinedTextField(
                        value = studentId,
                        onValueChange = { 
                            studentId = it
                            if (it.length >= 4) {
                                viewModel.fetchStudentInfo(it)
                            }
                        },
                        label = { Text("Enter Your Student/Staff ID") },
                        isError = studentIdError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (studentIdError != null) Text(studentIdError!!, color = Color.Red, fontSize = 12.sp)

                    if (fullName.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Verified Information:", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                Text("Name: $fullName")
                                Text("Email: $email")
                                Text("Phone: $phone")
                            }
                        }
                    } else if (studentId.length >= 4) {
                        Text("Searching for ID...", color = Color.Gray, fontSize = 12.sp)
                    }
                } else if (userType == "Guest") {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        isError = fullNameError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phoneError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (userType != null) {
                    // Category Selection (Drop list)
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            isError = categoryError != null,
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedCategory = option
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    if (categoryError != null) Text(categoryError!!, color = Color.Red, fontSize = 12.sp)

                    // Other Category Text Field
                    if (selectedCategory == "Other") {
                        OutlinedTextField(
                            value = otherCategoryText,
                            onValueChange = { otherCategoryText = it },
                            label = { Text("Please specify") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for Appointment") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (validate()) {
                                viewModel.fullName = fullName
                                viewModel.studentId = if (userType == "Student/Staff") studentId else "GUEST"
                                viewModel.email = email
                                viewModel.phone = phone
                                viewModel.reason = reason
                                viewModel.selectedCategory = if (selectedCategory == "Other") otherCategoryText else selectedCategory
                                // Note: addAppointment will use these values from viewModel
                                navController.navigate("summary")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Confirm & Continue", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
