package com.deepseek.healthlab361

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DispatcherHomeScreen(onLogout: () -> Unit) {
    val navigator = rememberListDetailPaneScaffoldNavigator<EmergencyRequest>()
    val scope = rememberCoroutineScope()

    // Initialize Firebase listener only when not in preview
    val isInPreview = LocalInspectionMode.current
    LaunchedEffect(Unit) {
        if (!isInPreview) {
            EmergencyManager.startListening()
        } else {
            // Provide mock data for preview purposes
            if (EmergencyManager.allRequests.isEmpty()) {
                EmergencyManager.allRequests.addAll(listOf(
                    EmergencyRequest("1", "John Doe (Mock)", -1.28, 36.82, EmergencyStatus.REQUESTING),
                    EmergencyRequest("2", "Jane Smith (Mock)", -1.29, 36.83, EmergencyStatus.DISPATCHED)
                ))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Lab 361° Dispatch", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        NavigableListDetailPaneScaffold(
            modifier = Modifier.padding(innerPadding),
            navigator = navigator,
            listPane = {
                AnimatedPane {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        tonalElevation = 2.dp
                    ) {
                        RequestList(
                            requests = EmergencyManager.allRequests,
                            onSelect = { request ->
                                scope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, request)
                                }
                            }
                        )
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    val selectedRequest = navigator.currentDestination?.contentKey?.let { key ->
                        EmergencyManager.allRequests.find { it.id == key.id }
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        val cameraPositionState = rememberCameraPositionState()
                        LaunchedEffect(selectedRequest) {
                            selectedRequest?.let {
                                cameraPositionState.position = CameraPosition.fromLatLngZoom(it.patientLocation, 15f)
                            }
                        }

                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState,
                            uiSettings = MapUiSettings(zoomControlsEnabled = false)
                        ) {
                            EmergencyManager.allRequests.forEach { request ->
                                Marker(
                                    state = rememberUpdatedMarkerState(position = request.patientLocation),
                                    title = request.patientName,
                                    snippet = "Status: ${request.status}"
                                )
                            }
                        }

                        selectedRequest?.let { request ->
                            DispatcherActionCard(
                                request = request,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(24.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun RequestList(
    requests: List<EmergencyRequest>,
    onSelect: (EmergencyRequest) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    "Incoming Alerts",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${requests.count { it.status == EmergencyStatus.REQUESTING }} active alerts",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        items(requests) { request ->
            ListItem(
                headlineContent = { 
                    Text(
                        request.patientName, 
                        fontWeight = FontWeight.SemiBold 
                    ) 
                },
                supportingContent = { Text("ID: ${request.id.takeLast(6)}") },
                modifier = Modifier.clickable { onSelect(request) },
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                when (request.status) {
                                    EmergencyStatus.REQUESTING -> MaterialTheme.colorScheme.error
                                    EmergencyStatus.DISPATCHED -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                CircleShape
                            )
                    )
                },
                trailingContent = {
                    Icon(
                        Icons.Default.GpsFixed, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
        }
    }
}

@Composable
fun DispatcherActionCard(request: EmergencyRequest, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(0.9f),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(12.dp)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("SOS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = request.patientName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(text = "Priority 1 Emergency", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val buttonModifier = Modifier.weight(1f).height(56.dp)
                
                when (request.status) {
                    EmergencyStatus.REQUESTING -> {
                        Button(
                            onClick = { EmergencyManager.updateStatus(request.id, EmergencyStatus.DISPATCHED) },
                            modifier = buttonModifier,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("DISPATCH UNIT")
                        }
                    }
                    EmergencyStatus.DISPATCHED -> {
                        Button(
                            onClick = { EmergencyManager.updateStatus(request.id, EmergencyStatus.EN_ROUTE) },
                            modifier = buttonModifier,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("MARK EN ROUTE")
                        }
                    }
                    EmergencyStatus.EN_ROUTE -> {
                        Button(
                            onClick = { EmergencyManager.updateStatus(request.id, EmergencyStatus.ARRIVED) },
                            modifier = buttonModifier,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("MARK ARRIVED")
                        }
                    }
                    else -> {}
                }
                
                OutlinedButton(
                    onClick = { EmergencyManager.removeRequest(request.id) },
                    modifier = Modifier.height(56.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Decline/Remove Request")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DispatcherHomeScreenPreview() {
    HealthLab361Theme {
        DispatcherHomeScreen(onLogout = {})
    }
}

@Preview(showBackground = true)
@Composable
fun RequestListPreview() {
    HealthLab361Theme {
        RequestList(
            requests = listOf(
                EmergencyRequest("1", "John Doe", 0.0, 0.0, EmergencyStatus.REQUESTING),
                EmergencyRequest("2", "Jane Smith", 0.0, 0.0, EmergencyStatus.DISPATCHED)
            ),
            onSelect = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DispatcherActionCardPreview() {
    HealthLab361Theme {
        DispatcherActionCard(
            request = EmergencyRequest("1", "John Doe", 0.0, 0.0, EmergencyStatus.REQUESTING)
        )
    }
}
