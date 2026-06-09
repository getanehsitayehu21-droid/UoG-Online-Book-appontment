package com.example.uogappointment.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppointmentStatus { Pending, Accepted, Rejected, Completed }

data class Appointment(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val appointmentType: String = "",
    val date: String = "",
    val time: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val phone: String = "",
    val reason: String = "",
    val category: String = "",
    var status: AppointmentStatus = AppointmentStatus.Pending,
    val adminNote: String = ""
)

data class OfficeReport(
    val officeName: String,
    val pending: Int,
    val completed: Int,
    val rejected: Int,
    val accepted: Int
)

data class LoginCredentials(val username: String, val password: String, val targetOffice: String? = null)

data class StudentUser(
    val fullName: String = "",
    val studentId: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val department: String = "",
    val batch: String = ""
)

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Firebase.firestore
    private val _allAppointments = MutableStateFlow<List<Appointment>>(emptyList())
    val allAppointments = _allAppointments.asStateFlow()
    
    private val _pendingCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val pendingCounts = _pendingCounts.asStateFlow()
    
    private val _reportData = MutableStateFlow<List<OfficeReport>>(emptyList())
    val reportData = _reportData.asStateFlow()

    val appointments = MutableStateFlow<List<Appointment>>(emptyList())
    var office by mutableStateOf<String?>(null)

    var selectedCampus by mutableStateOf<String?>(null)
    var selectedAppointmentType by mutableStateOf<String?>(null)
    var selectedSubOffice by mutableStateOf<String?>(null)
    var selectedDate by mutableStateOf<String?>(null)
    var selectedTime by mutableStateOf<String?>(null)
    var fullName by mutableStateOf("")
    var studentId by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var reason by mutableStateOf("")
    var selectedCategory by mutableStateOf("")
    var queueCount by mutableStateOf(0)
        private set

    val availableTimes = mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<String>>()
    private val customCredentials = mutableStateMapOf<String, LoginCredentials>()

    private val sharedPreferences = application.getSharedPreferences("UoGAppointmentPrefs", Context.MODE_PRIVATE)
    private val notificationService = NotificationService(application)

    // Data Mappings
    val loginCategories = listOf("Head Office", "Atse Tewodros Campus", "Atse Fasil Campus", "GC Campus", "Maraki Campus", "Teda Campus", "Other UoG Office")

    val campusColleges = mapOf(
        "Atse Tewodros Campus" to listOf("Informatics College", "College of Veterinary Medicine", "College of Computational Science", "Biotechnology College"),
        "Atse Fasil Campus" to listOf("Technology Institute", "Architecture Department"),
        "Maraki Campus" to listOf("Social Science College", "Law School", "Business and Economics"),
        "GC Campus" to listOf("Medicine College", "Health Science"),
        "Teda Campus" to listOf("Agriculture College")
    )

    val subOffices = mapOf(
        "President Office" to listOf("Office One", "Office Two"),
        "Administrative Vice President" to listOf("Office One", "Office Two"),
        "Other UoG Office" to listOf("UoG Registrar", "UoG Student Dean", "UoG Protection and Security", "Procurement and Property Director"),
        "Informatics College" to listOf("college of din", "vice college of din", "department of IT", "department of CS", "department of Information system", "department of Information science", "department of SE"),
        "College of Veterinary Medicine" to listOf("college of din", "college of vice din", "department of bmsc", "department of pathobio", "department of clinical", "department of epdimology", "department of vp", "department of as")
    )

    private val headOfficeLogins = mapOf(
        "Super Admin" to LoginCredentials("admin", "admin1221"),
        "President Office" to LoginCredentials("admin", "admin1212"),
        "Administrative Vice President" to LoginCredentials("admin", "admin1616"),
        "Business and Development Vice President" to LoginCredentials("admin", "admin2424"),
        "Academic Vice President" to LoginCredentials("admin", "admin1919"),
        "Research Vice President" to LoginCredentials("admin", "admin2727")
    )

    private val otherUoGLogins = mapOf(
        "UoG Registrar" to LoginCredentials("admin", "reg1111"),
        "UoG Student Dean" to LoginCredentials("admin", "dean1111"),
        "UoG Protection and Security" to LoginCredentials("admin", "sec1111"),
        "Procurement and Property Director" to LoginCredentials("admin", "pro1111")
    )

    private val informaticsDefaultLogins = listOf(
        LoginCredentials("College Din", "info1111", "Informatics College - college of din"),
        LoginCredentials("iCollege vice Din", "info2222", "Informatics College - vice college of din"),
        LoginCredentials("Dpe of IT", "info3333", "Informatics College - department of IT"),
        LoginCredentials("Dpe of CS", "info4444", "Informatics College - department of CS"),
        LoginCredentials("Dpe of IS", "info5555", "Informatics College - department of I System"),
        LoginCredentials("Dpe of ISY", "info6666", "Informatics College - department of I since"),
        LoginCredentials("Dep SE", "info7777", "Informatics College - department of SE")
    )

    val allLogins: Map<String, LoginCredentials>
        get() = headOfficeLogins + otherUoGLogins

    init {
        listenToAllAppointments()
        loadCustomCredentials()
        seedDefaultAvailableTimes()
        checkLoggedInUser()
    }

    private fun seedDefaultAvailableTimes() {
        val defaultTimes = listOf("08:30 AM", "09:30 AM", "10:30 AM", "11:30 AM", "01:30 PM", "02:30 PM", "03:30 PM", "04:30 PM")
        subOffices.forEach { (parent, subs) ->
            subs.forEach { sub ->
                val key = "$parent - $sub"
                if (!availableTimes.containsKey(key)) {
                    val list = mutableStateListOf<String>()
                    list.addAll(defaultTimes)
                    availableTimes[key] = list
                }
            }
        }
    }

    private fun loadCustomCredentials() {
        db.collection("credentials").addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            snapshot?.documents?.forEach { doc ->
                val user = doc.getString("username") ?: ""
                val pass = doc.getString("password") ?: ""
                customCredentials[doc.id] = LoginCredentials(user, pass)
            }
        }
    }

    private fun listenToAllAppointments() {
        db.collection("appointments").addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            snapshot?.let {
                _allAppointments.value = it.toObjects(Appointment::class.java)
                processAllAppointments()
                updateQueueCount()
            }
        }
    }

    private fun processAllAppointments() {
        val allList = _allAppointments.value
        val loggedIn = sharedPreferences.getString("loggedInOffice", null)
        if (office == null && loggedIn == "Super Admin") {
            appointments.value = allList
        } else if (office != null) {
            appointments.value = allList.filter { it.appointmentType.startsWith(office!!) }
        }
    }

    fun login(roleName: String, user: String, pass: String, onResult: (Boolean) -> Unit) {
        val u = user.trim()
        val p = pass.trim()
        Log.d("LoginProcess", "Attempting login for Role: $roleName, User: $u")

        if (u == "admin" && p == "admin1221") {
            loginSuccess("Super Admin")
            onResult(true)
            return
        }

        db.collection("credentials").get(Source.SERVER).addOnSuccessListener { snapshot ->
            val match = snapshot.documents.find { doc ->
                val dbUser = doc.getString("username")?.trim()
                val dbPass = doc.getString("password")?.trim()
                
                val isRoleMatch = doc.id == roleName || 
                                doc.id.startsWith("$roleName - ") || 
                                (roleName == "Informatics College" && doc.id.contains("Informatics")) ||
                                (roleName == "College of Veterinary Medicine" && doc.id.contains("Veterinary"))

                isRoleMatch && dbUser == u && dbPass == p
            }

            if (match != null) {
                loginSuccess(match.id)
                onResult(true)
            } else {
                onResult(checkHardcodedDefaults(roleName, u, p))
            }
        }.addOnFailureListener {
            onResult(checkHardcodedDefaults(roleName, u, p))
        }
    }

    private fun checkHardcodedDefaults(roleName: String, u: String, p: String): Boolean {
        if (roleName == "Informatics College") {
            val match = informaticsDefaultLogins.find { it.username.trim() == u && it.password.trim() == p }
            if (match != null) {
                loginSuccess(match.targetOffice ?: roleName)
                return true
            }
        }
        val hardcoded = headOfficeLogins[roleName] ?: otherUoGLogins[roleName]
        if (hardcoded != null && hardcoded.username.trim() == u && hardcoded.password.trim() == p) {
            loginSuccess(roleName)
            return true
        }
        return false
    }

    private fun loginSuccess(officeName: String) {
        office = if (officeName == "Super Admin") null else officeName
        sharedPreferences.edit().putString("loggedInOffice", officeName).apply()
        processAllAppointments()
    }

    fun logout() {
        sharedPreferences.edit().remove("loggedInOffice").apply()
        office = null
        appointments.value = emptyList()
    }

    fun checkLoggedInUser(): String? {
        val loggedIn = sharedPreferences.getString("loggedInOffice", null)
        loggedIn?.let {
            office = if (it == "Super Admin") null else it
            processAllAppointments()
        }
        return loggedIn
    }

    fun updateCredentials(role: String, user: String, p: String) {
        val data = hashMapOf("username" to user.trim(), "password" to p.trim())
        db.collection("credentials").document(role).set(data)
            .addOnSuccessListener { 
                Log.d("Firestore", "Credentials updated for $role")
                customCredentials[role] = LoginCredentials(user.trim(), p.trim())
            }
    }

    fun onCampusSelected(campus: String) {
        selectedCampus = campus
        selectedAppointmentType = null
        selectedSubOffice = null
    }

    fun onAppointmentTypeSelected(type: String) {
        selectedAppointmentType = type
        selectedSubOffice = null
    }

    fun onSubOfficeSelected(sub: String) {
        selectedSubOffice = sub
    }

    fun addAvailableTime(off: String, t: String) { availableTimes.getOrPut(off) { mutableStateListOf() }.add(t) }
    fun removeAvailableTime(off: String, t: String) { availableTimes[off]?.remove(t) }
    fun transferAppointment(id: String, newOffice: String) { db.collection("appointments").document(id).update("appointmentType", newOffice) }
    
    fun rescheduleAppointment(id: String, d: String, t: String, adminNote: String = "") { 
        db.collection("appointments").document(id).update(mapOf(
            "date" to d, 
            "time" to t, 
            "status" to AppointmentStatus.Accepted,
            "adminNote" to adminNote
        )) 
    }

    fun updateQueueCount() {
        val selectedType = if (selectedSubOffice != null) "$selectedAppointmentType - $selectedSubOffice" else selectedAppointmentType
        if (selectedType != null && selectedDate != null) {
            queueCount = _allAppointments.value.count { it.appointmentType == selectedType && it.date == selectedDate && it.status == AppointmentStatus.Pending }
        } else { queueCount = 0 }
    }

    fun getMostAvailabilityInfo(): String {
        val selectedType = if (selectedSubOffice != null) "$selectedAppointmentType - $selectedSubOffice" else selectedAppointmentType
        if (selectedType == null) return "Please select an office first."

        val apps = _allAppointments.value.filter { it.appointmentType == selectedType }
        val timeSlots = availableTimes[selectedType] ?: listOf("08:30 AM", "09:30 AM", "10:30 AM", "11:30 AM", "01:30 PM", "02:30 PM", "03:30 PM", "04:30 PM")
        
        // Simulating AI/Learning: Find the slot with minimum historical appointments
        val slotCounts = timeSlots.associateWith { slot ->
            apps.count { it.time == slot }
        }
        
        val bestSlot = slotCounts.minByOrNull { it.value }?.key ?: "any time"
        
        // Find least busy day based on general trends in data
        val dayCounts = apps.groupBy { it.date }.mapValues { it.value.size }
        val bestDate = if (dayCounts.isEmpty()) "next available day" else dayCounts.minByOrNull { it.value }?.key ?: "next available day"

        return "Office of $selectedType AI Analysis:\nHistorical data shows most availability at $bestSlot.\nLeast busy date detected: $bestDate."
    }

    fun getRolesForPage(pageTitle: String): List<String> {
        return when (pageTitle) {
            "Head Office" -> headOfficeLogins.keys.toList()
            "Other UoG Office" -> otherUoGLogins.keys.toList()
            "Atse Tewodros Campus" -> campusColleges["Atse Tewodros Campus"] ?: emptyList()
            "Atse Fasil Campus" -> campusColleges["Atse Fasil Campus"] ?: emptyList()
            "Maraki Campus" -> campusColleges["Maraki Campus"] ?: emptyList()
            "GC Campus" -> campusColleges["GC Campus"] ?: emptyList()
            "Teda Campus" -> campusColleges["Teda Campus"] ?: emptyList()
            else -> emptyList()
        }
    }

    fun addAppointment() {
        val finalType = if (selectedSubOffice != null) "$selectedAppointmentType - $selectedSubOffice" else selectedAppointmentType ?: ""
        val app = Appointment(
            studentId=studentId, 
            appointmentType=finalType, 
            date=selectedDate?:"", 
            time=selectedTime?:"", 
            userFullName=fullName, 
            userEmail=email, 
            phone=phone, 
            reason=reason,
            category=selectedCategory
        )
        db.collection("appointments").add(app).addOnSuccessListener {
            notificationService.showAppointmentPendingNotification()
        }
    }

    fun updateAppointmentStatus(id: String, status: AppointmentStatus, adminNote: String = "") {
        db.collection("appointments").document(id).update(mapOf(
            "status" to status,
            "adminNote" to adminNote
        ))
    }

    fun registerStudent(student: StudentUser, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val safeId = student.studentId.replace("/", "-")
        db.collection("students").document(safeId).set(student).addOnSuccessListener { onSuccess() }.addOnFailureListener { onFailure(it) }
    }

    fun bulkRegisterStudents(students: List<StudentUser>, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val batch = db.batch()
        students.forEach { student ->
            val safeId = student.studentId.replace("/", "-")
            val docRef = db.collection("students").document(safeId)
            batch.set(docRef, student)
        }
        batch.commit().addOnSuccessListener { onSuccess() }.addOnFailureListener { onFailure(it) }
    }

    fun fetchStudentInfo(id: String) {
        if (id.isBlank()) return
        val safeId = id.replace("/", "-")
        db.collection("students").get().addOnSuccessListener { snapshot ->
            val doc = snapshot.documents.find { it.id == safeId }
            if (doc != null) {
                val s = doc.toObject(StudentUser::class.java)
                fullName = s?.fullName ?: ""
                email = s?.email ?: ""
                phone = s?.phone ?: ""
            } else {
                fullName = ""; email = ""; phone = ""
            }
        }
    }

    fun getCampusReport(campusName: String): List<OfficeReport> {
        val roles = getRolesForPage(campusName)
        return roles.map { role ->
            val branch = _allAppointments.value.filter { it.appointmentType.startsWith(role) }
            OfficeReport(role, branch.count { it.status == AppointmentStatus.Pending }, branch.count { it.status == AppointmentStatus.Completed }, branch.count { it.status == AppointmentStatus.Rejected }, branch.count { it.status == AppointmentStatus.Accepted })
        }
    }
}
