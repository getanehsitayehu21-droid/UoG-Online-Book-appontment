package com.example.uogappointment.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterUserScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val context = LocalContext.current
    var studentId by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val genders = listOf("Male", "Female")
    var genderExpanded by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                if (inputStream != null) {
                    val workbook = WorkbookFactory.create(inputStream)
                    val sheet = workbook.getSheetAt(0)
                    val studentsToRegister = mutableListOf<StudentUser>()
                    
                    // Basic validation: Check if it has at least some rows and columns
                    val headerRow = sheet.getRow(0)
                    if (headerRow == null || headerRow.physicalNumberOfCells < 2) {
                        Toast.makeText(context, "invalid file! please check attributes", Toast.LENGTH_LONG).show()
                        return@let
                    }

                    for (i in 1..sheet.lastRowNum) {
                        val row = sheet.getRow(i) ?: continue
                        val id = row.getCell(0)?.toString()?.trim() ?: ""
                        val name = row.getCell(1)?.toString()?.trim() ?: ""
                        val gen = row.getCell(2)?.toString()?.trim() ?: ""
                        val dept = row.getCell(3)?.toString()?.trim() ?: ""
                        val bat = row.getCell(4)?.toString()?.trim() ?: ""
                        val mail = row.getCell(5)?.toString()?.trim() ?: ""
                        val ph = row.getCell(6)?.toString()?.trim() ?: ""

                        if (id.isNotEmpty() && name.isNotEmpty()) {
                            studentsToRegister.add(StudentUser(name, id, mail, ph, gen, dept, bat))
                        }
                    }

                    if (studentsToRegister.isNotEmpty()) {
                        viewModel.bulkRegisterStudents(studentsToRegister,
                            onSuccess = {
                                Toast.makeText(context, "Bulk Upload Successful! ${studentsToRegister.size} students added.", Toast.LENGTH_LONG).show()
                            },
                            onFailure = { e ->
                                Toast.makeText(context, "Upload Failed: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        )
                    } else {
                        Toast.makeText(context, "No valid data found in file.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error reading file. Please use correct Excel format.", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Student & Staff") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { filePickerLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Upload XL File")
                }
            }

            Text(
                "Manual Registration Form",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            OutlinedTextField(
                value = studentId,
                onValueChange = { studentId = it },
                label = { Text("ID (Student/Staff ID)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Gender Selection
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = !genderExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = gender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = genderExpanded,
                    onDismissRequest = { genderExpanded = false }
                ) {
                    genders.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                gender = option
                                genderExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = department,
                onValueChange = { department = it },
                label = { Text("Department / Office") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = batch,
                onValueChange = { batch = it },
                label = { Text("Batch / Position") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (studentId.isNotBlank() && fullName.isNotBlank()) {
                        val newUser = StudentUser(
                            studentId = studentId,
                            fullName = fullName,
                            gender = gender,
                            department = department,
                            batch = batch,
                            email = email,
                            phone = phone
                        )
                        viewModel.registerStudent(newUser, 
                            onSuccess = {
                                Toast.makeText(context, "Registered Successfully!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            },
                            onFailure = {
                                Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                        )
                    } else {
                        Toast.makeText(context, "Please fill ID and Name", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Register & Save to Database", fontSize = 18.sp)
            }
        }
    }
}
