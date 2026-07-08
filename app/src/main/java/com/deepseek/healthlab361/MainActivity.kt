package com.deepseek.healthlab361

import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Diagnostic: Check if API Key is visible
        try {
            val ai = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            val bundle = ai.metaData
            val key = bundle.getString("com.google.android.geo.API_KEY")
            if (key.isNullOrEmpty()) {
                Log.e("HealthLab361", "CRITICAL: Google Maps API Key is EMPTY in Manifest!")
            } else {
                Log.i("HealthLab361", "API Key found: ${key.take(5)}...${key.takeLast(3)}")
            }
        } catch (e: Exception) {
            Log.e("HealthLab361", "Error reading metadata: ${e.message}")
        }

        enableEdgeToEdge()
        setContent {
            HealthLab361Theme {
                val authViewModel: AuthViewModel = viewModel()
                val auth = Firebase.auth
                var startRoute by remember { mutableStateOf<Any?>(null) }
                
                LaunchedEffect(Unit) {
                    authViewModel.checkAuthStatus { role ->
                        startRoute = when (role) {
                            "dispatcher" -> Route.DispatcherHome
                            "patient" -> Route.PatientHome
                            else -> Route.RoleSelection
                        }
                    }
                }

                val backStack = remember { mutableStateListOf<Any>() }
                
                LaunchedEffect(startRoute) {
                    if (startRoute != null && backStack.isEmpty()) {
                        backStack.add(startRoute!!)
                    }
                }

                if (backStack.isNotEmpty()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = { key ->
                            when (key) {
                                is Route.RoleSelection -> NavEntry(key) {
                                    RoleSelectionScreen(
                                        onPatientSelected = { backStack.add(Route.Login(isPatient = true)) },
                                        onDispatcherSelected = { backStack.add(Route.Login(isPatient = false)) }
                                    )
                                }
                                is Route.Login -> NavEntry(key) {
                                    LoginScreen(
                                        isPatient = key.isPatient,
                                        onLoginSuccess = { isPatient ->
                                            if (isPatient) backStack.add(Route.PatientHome) 
                                            else backStack.add(Route.DispatcherHome)
                                        },
                                        onNavigateToSignup = { backStack.add(Route.Signup(key.isPatient)) },
                                        onBack = { backStack.removeLastOrNull() }
                                    )
                                }
                                is Route.Signup -> NavEntry(key) {
                                    SignupScreen(
                                        isPatient = key.isPatient,
                                        onSignupSuccess = { isPatient ->
                                            if (isPatient) backStack.add(Route.PatientHome) 
                                            else backStack.add(Route.DispatcherHome)
                                        },
                                        onNavigateToLogin = { backStack.removeLastOrNull() },
                                        onBack = { 
                                            backStack.removeLastOrNull() // Back to Login
                                            backStack.removeLastOrNull() // Back to Role Selection
                                        }
                                    )
                                }
                                is Route.PatientHome -> NavEntry(key) {
                                    PatientHomeScreen(
                                        onNavigateToInjuries = { backStack.add(Route.InjuryGuides) },
                                        onNavigateToHydration = { backStack.add(Route.HydrateSmart) },
                                        onLogout = { 
                                            auth.signOut()
                                            backStack.clear()
                                            backStack.add(Route.RoleSelection)
                                        }
                                    )
                                }
                                is Route.DispatcherHome -> NavEntry(key) {
                                    DispatcherHomeScreen(
                                        onLogout = { 
                                            auth.signOut()
                                            backStack.clear()
                                            backStack.add(Route.RoleSelection)
                                        }
                                    )
                                }
                                is Route.InjuryGuides -> NavEntry(key) {
                                    InjuryGuidesScreen(onBack = { backStack.removeLastOrNull() })
                                }
                                is Route.HydrateSmart -> NavEntry(key) {
                                    HydrateSmartScreen(onBack = { backStack.removeLastOrNull() })
                                }
                                else -> NavEntry(Unit) { Text("Unknown route") }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Serializable
sealed interface Route {
    @Serializable
    data object RoleSelection : Route
    @Serializable
    data class Login(val isPatient: Boolean) : Route
    @Serializable
    data class Signup(val isPatient: Boolean) : Route
    @Serializable
    data object PatientHome : Route
    @Serializable
    data object DispatcherHome : Route
    @Serializable
    data object InjuryGuides : Route
    @Serializable
    data object HydrateSmart : Route
}

@Composable
fun RoleSelectionScreen(
    onPatientSelected: () -> Unit,
    onDispatcherSelected: () -> Unit
) {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Emergency,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "Health Lab 361°",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    text = "Kenyan Emergency & Wellness Platform",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(64.dp))
                
                Button(
                    onClick = onPatientSelected,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Default.Emergency, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("I AM A PATIENT", fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                androidx.compose.material3.OutlinedButton(
                    onClick = onDispatcherSelected,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("DISPATCHER LOGIN", fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "24/7 Rapid Medical Response",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "DISCLAIMER: This app is not a medical emergency service and does not replace professional medical advice.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoleSelectionPreview() {
    HealthLab361Theme {
        RoleSelectionScreen(onPatientSelected = {}, onDispatcherSelected = {})
    }
}
