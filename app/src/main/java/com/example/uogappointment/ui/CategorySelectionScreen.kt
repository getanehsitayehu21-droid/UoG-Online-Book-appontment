@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.uogappointment.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.uogappointment.R

data class CategoryItem(val key: String, val resId: Int, val icon: ImageVector, val color: Color)

@Composable
fun CategorySelectionScreen(navController: NavController, viewModel: AppointmentViewModel) {
    val categories = listOf(
        CategoryItem("President Office", R.string.president_office, Icons.Default.Apartment, Color(0xFFD0E6FF)),
        CategoryItem("Administrative Vice President", R.string.admin_vp, Icons.Default.SupervisorAccount, Color(0xFFD7F9E9)),
        CategoryItem("Business and Development Vice President", R.string.business_vp, Icons.Default.Business, Color(0xFFFFE0B2)),
        CategoryItem("Academic Vice President", R.string.academic_vp, Icons.Default.CorporateFare, Color(0xFFE1D5E7)),
        CategoryItem("Research Vice President", R.string.research_vp, Icons.Default.Science, Color(0xFFD1F2EB)),
        CategoryItem("Other UoG Office", R.string.other_uog_office, Icons.Default.AccountBalance, Color(0xFFF5E6CC)),
        CategoryItem("all_campus", R.string.all_campus, Icons.Default.LocationCity, Color(0xFFE8DAEF))
    )

    var selectedCategoryKey by remember { mutableStateOf<String?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "Options")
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "University Logo",
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)) {
                            append("U")
                        }
                        withStyle(style = SpanStyle(color = Color(0xFFFFC107), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)) {
                            append("O")
                        }
                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)) {
                            append("G")
                        }
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(stringResource(R.string.university_of), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.gondar), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(R.string.book_appointment),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(categories) { item ->
                    val title = stringResource(item.resId)
                    CategoryCard(category = title, icon = item.icon, color = item.color, isSelected = selectedCategoryKey == item.key) {
                        if (item.key == "all_campus") {
                            navController.navigate("allCampus")
                        } else {
                            selectedCategoryKey = item.key
                            viewModel.onAppointmentTypeSelected(item.key)
                            if (viewModel.subOffices[item.key] == null) {
                                navController.navigate("calendar")
                            }
                        }
                    }
                }
            }

            selectedCategoryKey?.let { key ->
                viewModel.subOffices[key]?.let { subOffices ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.select_sub_office), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    subOffices.forEach { subOffice ->
                        SubOfficeCard(subOffice = subOffice, isSelected = viewModel.selectedSubOffice == subOffice) {
                            viewModel.selectedSubOffice = subOffice
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { navController.navigate("calendar") },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        enabled = viewModel.selectedSubOffice != null
                    ) {
                        Text(stringResource(R.string.next))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { navController.navigate("adminLogin") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(R.string.admin_view), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CategoryCard(category: String, icon: ImageVector, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else color)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.size(12.dp))
            Text(text = category, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun SubOfficeCard(subOffice: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(text = subOffice, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
