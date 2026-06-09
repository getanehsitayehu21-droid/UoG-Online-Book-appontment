package com.example.uogappointment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uogappointment.ui.*
import com.example.uogappointment.ui.theme.UoGAppointmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UoGAppointmentTheme {
                val navController = rememberNavController()
                val viewModel: AppointmentViewModel = viewModel()
                NavHost(navController = navController, startDestination = "categorySelection") {
                    composable("categorySelection") { 
                        CategorySelectionScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("allCampus") { 
                        AllCampusScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("collegeList") { 
                        CollegeSelectionScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("calendar") { 
                        CalendarScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("appointmentForm") { 
                        AppointmentFormScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("summary") { 
                        SummaryScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("adminLogin") { 
                        AdminLoginScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("adminDashboard") { 
                        AdminDashboardScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("report") { 
                        ReportScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("registerUser") { 
                        RegisterUserScreen(navController = navController, viewModel = viewModel)
                    }
                    composable("passwordManagement") { 
                        PasswordManagementScreen(navController = navController, viewModel = viewModel)
                    }
                    composable(
                        "reschedule/{appointmentId}", 
                        arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                        RescheduleScreen(navController = navController, viewModel = viewModel, appointmentId = appointmentId)
                    }
                    composable(
                        "transfer/{appointmentId}",
                        arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
                        TransferScreen(navController = navController, viewModel = viewModel, appointmentId = appointmentId)
                    }
                    composable("manageAvailability") { 
                        ManageAvailabilityScreen(navController = navController, viewModel = viewModel)
                    }
                }
            }
        }
    }
}
