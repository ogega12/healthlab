package com.deepseek.healthlab361

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientHomeScreen(
    onNavigateToInjuries: () -> Unit,
    onNavigateToHydration: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    userLocation = latLng
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
                }
            }
        }
    }

    val isInspectionMode = LocalInspectionMode.current
    LaunchedEffect(Unit) {
        if (!isInspectionMode) {
            EmergencyManager.startListening()
        }
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val scope = rememberCoroutineScope()

    PatientHomeScreenContent(
        currentRequest = EmergencyManager.currentRequest,
        userLocation = userLocation,
        cameraPositionState = cameraPositionState,
        onNavigateToInjuries = onNavigateToInjuries,
        onNavigateToHydration = onNavigateToHydration,
        onLogout = onLogout,
        onEmergencyClick = {
            userLocation?.let { EmergencyManager.raiseRequest(it) }
        },
        onCancelEmergency = { EmergencyManager.cancelRequest() },
        onMoveToMyLocation = {
            userLocation?.let {
                scope.launch {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it, 15f))
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientHomeScreenContent(
    currentRequest: EmergencyRequest?,
    userLocation: LatLng?,
    cameraPositionState: CameraPositionState,
    onNavigateToInjuries: () -> Unit,
    onNavigateToHydration: () -> Unit,
    onLogout: () -> Unit,
    onEmergencyClick: () -> Unit,
    onCancelEmergency: () -> Unit,
    onMoveToMyLocation: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Lab 361°", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onMoveToMyLocation,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                }
                SmallFloatingActionButton(
                    onClick = onNavigateToHydration,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.WaterDrop, contentDescription = "HydrateSmart 361°")
                }
                SmallFloatingActionButton(
                    onClick = onNavigateToInjuries,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Injury Guides")
                }
                if (currentRequest == null) {
                    ExtendedFloatingActionButton(
                        onClick = onEmergencyClick,
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                        text = { Text("EMERGENCY") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = userLocation != null),
                uiSettings = MapUiSettings(zoomControlsEnabled = false)
            ) {
                userLocation?.let {
                    Marker(
                        state = rememberUpdatedMarkerState(position = it),
                        title = "You are here"
                    )
                }
            }

            AnimatedVisibility(
                visible = currentRequest != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                currentRequest?.let { request ->
                    EmergencyStatusCard(
                        request = request,
                        onCancelRequest = onCancelEmergency,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmergencyStatusCard(
    request: EmergencyRequest,
    onCancelRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Ambulance Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = when (request.status) {
                            EmergencyStatus.REQUESTING -> "Requesting Dispatch..."
                            EmergencyStatus.DISPATCHED -> "Unit Assigned"
                            EmergencyStatus.EN_ROUTE -> "En Route to You"
                            EmergencyStatus.ARRIVED -> "Unit Arrived"
                            else -> "Emergency Active"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledIconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:+254700361361") // Specific Lab 361 Hotline
                        }
                        context.startActivity(intent)
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call Hotline")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LinearProgressIndicator(
                progress = {
                    when (request.status) {
                        EmergencyStatus.REQUESTING -> 0.15f
                        EmergencyStatus.DISPATCHED -> 0.45f
                        EmergencyStatus.EN_ROUTE -> 0.85f
                        EmergencyStatus.ARRIVED -> 1.0f
                        else -> 0f
                    }
                },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = when (request.status) {
                    EmergencyStatus.REQUESTING -> "Please stay calm. Finding the nearest available medical unit."
                    EmergencyStatus.DISPATCHED -> "Nairobi General Ambulance (KAA 361) has been assigned."
                    EmergencyStatus.EN_ROUTE -> "Medical team is 1.2km away. Estimated arrival: 4 mins."
                    EmergencyStatus.ARRIVED -> "The medical team is outside your location. Look for the lights."
                    else -> ""
                },
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedButton(
                onClick = onCancelRequest,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Text("CANCEL REQUEST")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PatientHomeScreenPreview() {
    HealthLab361Theme {
        PatientHomeScreenContent(
            currentRequest = null,
            userLocation = LatLng(-1.286389, 36.817223),
            cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(-1.286389, 36.817223), 15f)
            },
            onNavigateToInjuries = {},
            onNavigateToHydration = {},
            onLogout = {},
            onEmergencyClick = {},
            onCancelEmergency = {},
            onMoveToMyLocation = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PatientHomeScreenEmergencyPreview() {
    HealthLab361Theme {
        PatientHomeScreenContent(
            currentRequest = EmergencyRequest(
                id = "sample_id",
                patientName = "John Doe",
                patientLocationLat = -1.286389,
                patientLocationLng = 36.817223,
                status = EmergencyStatus.EN_ROUTE
            ),
            userLocation = LatLng(-1.286389, 36.817223),
            cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(-1.286389, 36.817223), 15f)
            },
            onNavigateToInjuries = {},
            onNavigateToHydration = {},
            onLogout = {},
            onEmergencyClick = {},
            onCancelEmergency = {},
            onMoveToMyLocation = {}
        )
    }
}

