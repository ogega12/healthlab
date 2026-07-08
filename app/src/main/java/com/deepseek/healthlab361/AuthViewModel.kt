package com.deepseek.healthlab361

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.firestore

class AuthViewModel : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var name by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    private val auth by lazy { Firebase.auth }
    private val db by lazy { Firebase.firestore }
    private val rtdb by lazy { FirebaseDatabase.getInstance() }

    fun login(isPatient: Boolean, onLoginSuccess: (Boolean) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter both email and password"
            return
        }

        isLoading = true
        errorMessage = null

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        verifyRole(userId, isPatient, onLoginSuccess)
                    } else {
                        isLoading = false
                        errorMessage = "Authentication failed: User ID is null"
                    }
                } else {
                    isLoading = false
                    errorMessage = task.exception?.message ?: "Login failed"
                }
            }
    }

    private fun verifyRole(userId: String, targetIsPatient: Boolean, onLoginSuccess: (Boolean) -> Unit) {
        // Try Firestore first
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val role = document.getString("role")
                if (role != null) {
                    handleRoleMatch(role, targetIsPatient, onLoginSuccess)
                } else {
                    // Role not in Firestore, try Realtime Database
                    fallbackToRTDB(userId, targetIsPatient, onLoginSuccess, "Role missing in Firestore")
                }
            }
            .addOnFailureListener { firestoreException ->
                // Firestore failed (e.g. Permission Denied), try RTDB as fallback
                val error = if (firestoreException.message?.contains("permission-denied", true) == true)
                    "Firestore Permission Denied (Check rules)" else firestoreException.message
                fallbackToRTDB(userId, targetIsPatient, onLoginSuccess, error)
            }
    }

    private fun fallbackToRTDB(
        userId: String, 
        targetIsPatient: Boolean, 
        onLoginSuccess: (Boolean) -> Unit, 
        firestoreError: String?
    ) {
        rtdb.getReference("users").child(userId).get()
            .addOnSuccessListener { snapshot ->
                isLoading = false
                val role = snapshot.child("role").getValue(String::class.java)
                if (role != null) {
                    handleRoleMatch(role, targetIsPatient, onLoginSuccess)
                } else {
                    errorMessage = "Account Found but Profile Incomplete.\nFirestore: $firestoreError\nRTDB: Role missing"
                }
            }
            .addOnFailureListener { rtdbException ->
                isLoading = false
                val error = if (rtdbException.message?.contains("permission_denied", true) == true)
                    "Permission Denied" else rtdbException.message
                errorMessage = "Firebase Access Denied!\n\nTo fix this:\n1. Go to Firebase Console\n2. Open 'Build' > 'Firestore Database' > 'Rules'\n3. Set rules to allow authenticated users.\n\nDetails:\nFirestore: $firestoreError\nRTDB: $error"
            }
    }

    private fun handleRoleMatch(role: String, targetIsPatient: Boolean, onLoginSuccess: (Boolean) -> Unit) {
        val isActuallyPatient = role == "patient"
        if (isActuallyPatient == targetIsPatient) {
            isLoading = false
            onLoginSuccess(isActuallyPatient)
        } else {
            auth.signOut()
            isLoading = false
            errorMessage = "Login Error: You are trying to log in as a ${if (targetIsPatient) "Patient" else "Dispatcher"}, but your account is registered as a ${role.replaceFirstChar { it.uppercase() }}."
        }
    }

    fun signup(isPatient: Boolean, onSignupSuccess: (Boolean) -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }

        isLoading = true
        errorMessage = null

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        saveProfile(userId, isPatient, onSignupSuccess)
                    } else {
                        isLoading = false
                        onSignupSuccess(isPatient)
                    }
                } else {
                    isLoading = false
                    errorMessage = task.exception?.message ?: "Signup failed"
                }
            }
    }

    private fun saveProfile(userId: String, isPatient: Boolean, onSignupSuccess: (Boolean) -> Unit) {
        val userProfile = hashMapOf(
            "name" to name,
            "email" to email,
            "role" to if (isPatient) "patient" else "dispatcher",
            "createdAt" to System.currentTimeMillis()
        )

        // Attempt dual-sync
        db.collection("users").document(userId).set(userProfile)
            .addOnSuccessListener {
                // Firestore OK, sync RTDB silently
                rtdb.getReference("users").child(userId).setValue(userProfile)
                isLoading = false
                onSignupSuccess(isPatient)
            }
            .addOnFailureListener { firestoreException ->
                // Firestore failed, try RTDB as primary
                rtdb.getReference("users").child(userId).setValue(userProfile)
                    .addOnSuccessListener {
                        isLoading = false
                        onSignupSuccess(isPatient)
                    }
                    .addOnFailureListener { rtdbException ->
                        isLoading = false
                        val fsError = if (firestoreException.message?.contains("permission-denied", true) == true)
                            "Permission Denied" else firestoreException.message
                        val rtError = if (rtdbException.message?.contains("permission_denied", true) == true)
                            "Permission Denied" else rtdbException.message
                        
                        errorMessage = "Signup Success, but Profile Failed!\n\nYour account was created, but your profile couldn't be saved due to Firebase Permissions.\n\nGo to Firebase Console > Firestore > Rules and set them to allow writes for authenticated users.\n\nFirestore: $fsError\nRTDB: $rtError"
                    }
            }
    }
    
    fun clearError() {
        errorMessage = null
    }

    fun checkAuthStatus(onResult: (String?) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onResult(null)
            return
        }

        val userId = currentUser.uid
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val role = document.getString("role")
                role?.let { onResult(it) } ?: rtdb.getReference("users").child(userId).get()
                    .addOnSuccessListener { snapshot ->
                        onResult(snapshot.child("role").getValue(String::class.java))
                    }
                    .addOnFailureListener { onResult(null) }
            }
            .addOnFailureListener {
                rtdb.getReference("users").child(userId).get()
                    .addOnSuccessListener { snapshot ->
                        onResult(snapshot.child("role").getValue(String::class.java))
                    }
                    .addOnFailureListener { onResult(null) }
            }
    }
}
