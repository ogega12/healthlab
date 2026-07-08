package com.deepseek.healthlab361

import android.os.Parcelable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import com.google.android.gms.maps.model.LatLng
import kotlinx.parcelize.Parcelize

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects

enum class EmergencyStatus {
    IDLE,
    REQUESTING,
    DISPATCHED,
    EN_ROUTE,
    ARRIVED,
    COMPLETED
}

@Parcelize
data class EmergencyRequest(
    val id: String = "",
    val patientName: String = "",
    val patientLocationLat: Double = 0.0,
    val patientLocationLng: Double = 0.0,
    val status: EmergencyStatus = EmergencyStatus.REQUESTING,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable {
    val patientLocation: LatLng get() = LatLng(patientLocationLat, patientLocationLng)
}

object EmergencyManager {
    private val db by lazy { Firebase.firestore }
    private val requestsCollection by lazy { db.collection("emergency_requests") }

    var currentRequest by mutableStateOf<EmergencyRequest?>(null)
    val allRequests = mutableStateListOf<EmergencyRequest>()

    private var isListening = false

    fun startListening() {
        if (isListening) return
        isListening = true
        
        try {
            // Real-time listener for all requests
            requestsCollection.addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val requests = snapshot.toObjects(EmergencyRequest::class.java)
                    allRequests.clear()
                    allRequests.addAll(requests)
                    
                    // Update currentRequest if it exists in the new list
                    currentRequest?.let { current ->
                        currentRequest = requests.find { it.id == current.id }
                    }
                }
            }
        } catch (e: Exception) {
            // Fallback for previews or initialization failures
            isListening = false
        }
    }

    fun raiseRequest(location: LatLng) {
        val currentUser = Firebase.auth.currentUser
        val userId = currentUser?.uid ?: "anonymous"
        
        // Fetch user name from Firestore if available
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val name = document.getString("name") ?: "Patient"
                val id = "REQ_${System.currentTimeMillis()}"
                val request = EmergencyRequest(
                    id = id,
                    patientName = name,
                    patientLocationLat = location.latitude,
                    patientLocationLng = location.longitude
                )
                
                requestsCollection.document(id).set(request)
                currentRequest = request
            }
            .addOnFailureListener {
                // Fallback if user profile fetch fails
                val id = "REQ_${System.currentTimeMillis()}"
                val request = EmergencyRequest(
                    id = id,
                    patientName = "Patient",
                    patientLocationLat = location.latitude,
                    patientLocationLng = location.longitude
                )
                requestsCollection.document(id).set(request)
                currentRequest = request
            }
    }

    fun updateStatus(requestId: String, newStatus: EmergencyStatus) {
        requestsCollection.document(requestId).update("status", newStatus)
    }

    fun cancelRequest() {
        currentRequest?.let {
            requestsCollection.document(it.id).delete()
        }
        currentRequest = null
    }

    fun removeRequest(requestId: String) {
        requestsCollection.document(requestId).delete()
    }
}

@Composable
fun EmergencyRequestCard(request: EmergencyRequest, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Emergency Request", style = MaterialTheme.typography.headlineSmall)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Patient: ${request.patientName}")
            Text("Status: ${request.status}", color = MaterialTheme.colorScheme.error)
            Text("Location: ${request.patientLocation.latitude}, ${request.patientLocation.longitude}")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmergencyRequestPreview() {
    HealthLab361Theme {
        EmergencyRequestCard(
            EmergencyRequest(
                id = "1",
                patientName = "Jane Doe",
                patientLocationLat = -1.28,
                patientLocationLng = 36.82
            )
        )
    }
}
