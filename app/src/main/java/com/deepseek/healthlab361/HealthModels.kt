package com.deepseek.healthlab361

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme

@Entity(tableName = "hydration_logs")
data class HydrationLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = 0, // Epoch millis
    val amountMl: Int = 0
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val weightKg: Float = 70f,
    val activityLevel: String = "Moderate", // Low, Moderate, High
    val climate: String = "Hot", // Moderate, Hot
    val dailyTargetMl: Int = 2500
)

data class InjuryGuide(
    val id: String,
    val title: String,
    val category: String, // "First Aid" or "Sports Injury"
    val description: String,
    val steps: List<String>,
    val redFlags: List<String>,
    val disclaimer: String = "Disclaimer: This guide is for informational purposes only. In case of serious injury, seek immediate professional medical assistance."
)

@Composable
fun UserProfileCard(profile: UserProfile, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("User Profile", style = MaterialTheme.typography.headlineSmall)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Weight: ${profile.weightKg} kg")
            Text("Activity: ${profile.activityLevel}")
            Text("Climate: ${profile.climate}")
            Text("Target: ${profile.dailyTargetMl} ml", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserProfilePreview() {
    HealthLab361Theme {
        UserProfileCard(UserProfile())
    }
}
