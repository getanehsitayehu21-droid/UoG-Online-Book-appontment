package com.example.uogappointment.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val appointments by viewModel.appointments.collectAsState()
    val loggedInOffice = viewModel.checkLoggedInUser()
    val isSuperAdmin = loggedInOffice == "Super Admin"

    // Sidebar and Menu states
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectingAppointmentId by remember { mutableStateOf<String?>(null) }
    var rejectionReason by remember { mutableStateOf("") }

    var selectedAppointmentForDetail by remember { mutableStateOf<Appointment?>(null) }

    // About Application Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(35.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "About Application",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Developed by Getaneh Sintayehu in collaboration with the Incubation Center",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Text(
                        text = "May 2018 | Gondar, Ethiopia",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )

                    Divider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("email:- getanehsitayehu21@gmail.com", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("telegram:- gecho1g", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VerifiedUser, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(8.dp))
                                Text("License", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "This software is protected by digital property laws. Unauthorized duplication or distribution is prohibited. Developed for UoG Appointment Management System.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject Appointment") },
            text = {
                Column {
                    Text("Please provide a reason for rejection:")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Reason...") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        rejectingAppointmentId?.let { id ->
                            viewModel.updateAppointmentStatus(id, AppointmentStatus.Rejected, rejectionReason)
                        }
                        showRejectDialog = false
                        rejectionReason = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reject")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Detail Info Dialog
    selectedAppointmentForDetail?.let { appointment ->
        AlertDialog(
            onDismissRequest = { selectedAppointmentForDetail = null },
            title = { Text("Full Appointment Details", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailItem("Full Name", appointment.userFullName)
                    DetailItem("ID Number", appointment.studentId)
                    DetailItem("Email", appointment.userEmail)
                    DetailItem("Phone", appointment.phone)
                    DetailItem("Category", appointment.category.ifBlank { "Not Specified" })
                    DetailItem("Reason", appointment.reason)
                    DetailItem("Office", appointment.appointmentType)
                    DetailItem("Date", appointment.date)
                    DetailItem("Time", appointment.time)
                    DetailItem("Current Status", appointment.status.name)
                    if (appointment.adminNote.isNotEmpty()) {
                        DetailItem("Admin Note", appointment.adminNote)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedAppointmentForDetail = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("UoG Admin Panel", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text(loggedInOffice ?: "Admin", fontSize = 14.sp, color = Color.Gray)
                }
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(12.dp))
                NavigationDrawerItem(
                    label = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.Dashboard, null) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.Person, null) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Logout", color = MaterialTheme.colorScheme.error) },
                    selected = false,
                    onClick = { 
                        viewModel.logout()
                        navController.navigate("adminLogin") {
                            popUpTo(0)
                        }
                    },
                    icon = { Icon(Icons.Default.Logout, null, tint = MaterialTheme.colorScheme.error) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Dashboard") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Sidebar")
                            }
                        },
                        actions = {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Setting") },
                                    onClick = { showMenu = false },
                                    leadingIcon = { Icon(Icons.Default.Settings, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Help") },
                                    onClick = { showMenu = false },
                                    leadingIcon = { Icon(Icons.Default.Help, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("About") },
                                    onClick = { 
                                        showMenu = false
                                        showAboutDialog = true 
                                    },
                                    leadingIcon = { Icon(Icons.Default.Info, null) }
                                )
                            }
                        }
                    )
                }
            ) { padding ->
                Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                    
                    if (isSuperAdmin) {
                        Text("Super Admin Controls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardActionCard(
                                    title = "Register Student",
                                    icon = Icons.Default.PersonAdd,
                                    color = Color(0xFF1976D2),
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("registerUser") }
                                )
                                DashboardActionCard(
                                    title = "View Reports",
                                    icon = Icons.Default.Assessment,
                                    color = Color(0xFF388E3C),
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("report") }
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardActionCard(
                                    title = "Manage Passwords",
                                    icon = Icons.Default.Password,
                                    color = Color(0xFFD32F2F),
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("passwordManagement") }
                                )
                                DashboardActionCard(
                                    title = "Manage Availability",
                                    icon = Icons.Default.EditCalendar,
                                    color = Color(0xFFF57C00),
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("manageAvailability") }
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { navController.navigate("manageAvailability") },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.EditCalendar, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Manage Availability")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Recent Appointments", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        items(appointments) { appointment ->
                            AppointmentRow(
                                appointment = appointment,
                                onAction = { id, newStatus ->
                                    viewModel.updateAppointmentStatus(id, newStatus)
                                },
                                onReject = { id ->
                                    rejectingAppointmentId = id
                                    showRejectDialog = true
                                },
                                onReschedule = {
                                    navController.navigate("reschedule/${appointment.id}")
                                },
                                onTransfer = {
                                    navController.navigate("transfer/${appointment.id}")
                                },
                                onDetailClick = {
                                    selectedAppointmentForDetail = appointment
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = value, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        Divider(modifier = Modifier.padding(top = 4.dp), thickness = 0.5.dp, color = Color.LightGray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun AppointmentRow(
    appointment: Appointment,
    onAction: (String, AppointmentStatus) -> Unit,
    onReject: (String) -> Unit,
    onReschedule: () -> Unit,
    onTransfer: () -> Unit,
    onDetailClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = appointment.userFullName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .clickable { onDetailClick() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Detail Info",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(text = "${appointment.date} at ${appointment.time}", fontSize = 14.sp, color = Color.Gray)
                    Text(text = "For: ${appointment.appointmentType}", fontSize = 14.sp, color = Color.Gray)
                    if (appointment.adminNote.isNotEmpty()) {
                        Text(text = "Note: ${appointment.adminNote}", fontSize = 13.sp, color = Color.Red)
                    }
                }
                StatusIndicator(status = appointment.status)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (appointment.status == AppointmentStatus.Pending) {
                    TextButton(onClick = onTransfer) { Text("Transfer") }
                    TextButton(onClick = onReschedule) { Text("Reschedule") }
                    TextButton(
                        onClick = { onReject(appointment.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Reject") }
                    Button(
                        onClick = { onAction(appointment.id, AppointmentStatus.Accepted) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Accept") }
                }
                if (appointment.status == AppointmentStatus.Accepted) {
                    Button(
                        onClick = { onAction(appointment.id, AppointmentStatus.Completed) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Complete")
                    }
                }
            }
        }
    }
}

@Composable
fun StatusIndicator(status: AppointmentStatus) {
    val color = when (status) {
        AppointmentStatus.Pending -> MaterialTheme.colorScheme.error
        AppointmentStatus.Accepted -> Color(0xFF4CAF50)
        AppointmentStatus.Rejected -> Color.Gray
        AppointmentStatus.Completed -> MaterialTheme.colorScheme.primary
    }
    Text(
        text = status.name,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(CircleShape).background(color.copy(alpha = 0.1f)).padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
