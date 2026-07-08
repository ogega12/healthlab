package com.deepseek.healthlab361

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrateSmartScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = Firebase.auth
    val db = Firebase.firestore
    val userId = auth.currentUser?.uid ?: "anonymous"

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var logs by remember { mutableStateOf<List<HydrationLog>>(emptyList()) }

    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
    }

    LaunchedEffect(userId) {
        // Listen for profile
        db.collection("users").document(userId).addSnapshotListener { snapshot, _ ->
            userProfile = snapshot?.toObject(UserProfile::class.java)
        }
        // Listen for logs
        db.collection("users").document(userId).collection("hydration_logs")
            .whereGreaterThanOrEqualTo("date", todayStart)
            .addSnapshotListener { snapshot, _ ->
                logs = snapshot?.toObjects(HydrationLog::class.java) ?: emptyList()
            }
    }

    val totalHydration = logs.sumOf { it.amountMl }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HydrateSmart 361°") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (userProfile == null) {
            OnboardingScreen { weight, activity, climate ->
                scope.launch {
                    val target = calculateTarget(weight, activity, climate)
                    val profile = UserProfile(weightKg = weight, activityLevel = activity, climate = climate, dailyTargetMl = target)
                    db.collection("users").document(userId).set(profile)
                    HydrationWorker.scheduleReminders(context)
                }
            }
        } else {
            HydrationDashboard(
                profile = userProfile!!,
                currentMl = totalHydration,
                logs = logs,
                onAddWater = { amount ->
                    scope.launch {
                        val log = HydrationLog(date = System.currentTimeMillis(), amountMl = amount)
                        db.collection("users").document(userId).collection("hydration_logs").add(log)
                    }
                }
            )
        }
    }
}

@Composable
fun OnboardingScreen(onComplete: (Float, String, String) -> Unit) {
    var weight by remember { mutableStateOf("70") }
    var activityLevel by remember { mutableStateOf("Moderate") }
    var climate by remember { mutableStateOf("Hot") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
        Text("Welcome to HydrateSmart 361°", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Let's calculate your daily water goal.")
        
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Activity Level")
        Row {
            listOf("Low", "Moderate", "High").forEach { level ->
                FilterChip(
                    selected = activityLevel == level,
                    onClick = { activityLevel = level },
                    label = { Text(level) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Climate")
        Row {
            listOf("Moderate", "Hot").forEach { c ->
                FilterChip(
                    selected = climate == c,
                    onClick = { climate = c },
                    label = { Text(c) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onComplete(weight.toFloatOrNull() ?: 70f, activityLevel, climate) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Tracking")
        }
    }
}

@Composable
fun HydrationDashboard(
    profile: UserProfile,
    currentMl: Int,
    logs: List<HydrationLog>,
    onAddWater: (Int) -> Unit
) {
    val progress = (currentMl.toFloat() / profile.dailyTargetMl).coerceIn(0f, 1f)

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Daily Progress", style = MaterialTheme.typography.titleMedium)
                    Text("$currentMl / ${profile.dailyTargetMl} ml", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(12.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Log Water", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf(150, 250, 500).forEach { amount ->
                    Button(onClick = { onAddWater(amount) }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("${amount}ml")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Today's Logs", style = MaterialTheme.typography.titleMedium)
        }
        
        items(logs.reversed()) { log ->
            ListItem(
                headlineContent = { Text("${log.amountMl} ml") },
                supportingContent = { Text(java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.date))) }
            )
            HorizontalDivider()
        }
    }
}

fun calculateTarget(weight: Float, activity: String, climate: String): Int {
    var target = weight * 35 // 35ml per kg
    if (activity == "Moderate") target += 500
    if (activity == "High") target += 1000
    if (climate == "Hot") target += 500
    return target.toInt()
}

@Preview(showBackground = true)
@Composable
fun OnboardingPreview() {
    HealthLab361Theme {
        OnboardingScreen(onComplete = { _, _, _ -> })
    }
}

@Preview(showBackground = true)
@Composable
fun HydrationDashboardPreview() {
    HealthLab361Theme {
        HydrationDashboard(
            profile = UserProfile(dailyTargetMl = 2500),
            currentMl = 1250,
            logs = listOf(
                HydrationLog(date = System.currentTimeMillis(), amountMl = 250),
                HydrationLog(date = System.currentTimeMillis() - 3600000, amountMl = 500)
            ),
            onAddWater = {}
        )
    }
}
