
package com.example.uogappointment.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@Composable
fun AuthCheckScreen(navController: NavController, viewModel: AppointmentViewModel) {
    LaunchedEffect(key1 = true) {
        val loggedInOffice = viewModel.checkLoggedInUser()
        if (loggedInOffice != null) {
            navController.navigate("adminDashboard") { 
                popUpTo("authCheck") { inclusive = true }
            }
        } else {
            navController.navigate("categorySelection") { 
                popUpTo("authCheck") { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}