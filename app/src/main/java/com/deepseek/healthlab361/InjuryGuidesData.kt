package com.deepseek.healthlab361

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme

object InjuryGuidesData {
    val guides = listOf(
        // First Aid
        InjuryGuide(
            id = "cpr",
            title = "CPR (Cardiopulmonary Resuscitation)",
            category = "First Aid",
            description = "Emergency procedure to restore blood circulation and breathing.",
            steps = listOf(
                "Check the scene for safety.",
                "Check for responsiveness.",
                "Call for help (Health Lab 361° Emergency).",
                "Give 30 chest compressions at a rate of 100-120 per minute.",
                "Give 2 rescue breaths.",
                "Continue until help arrives or the person recovers."
            ),
            redFlags = listOf("No breathing", "No pulse", "Unconscious")
        ),
        InjuryGuide(
            id = "bleeding",
            title = "Severe Bleeding",
            category = "First Aid",
            description = "Immediate action to stop blood loss from a wound.",
            steps = listOf(
                "Apply direct pressure with a clean cloth.",
                "Elevate the injured limb if possible.",
                "Do not remove the cloth if it becomes soaked; add more on top.",
                "Seek medical help if bleeding doesn't stop."
            ),
            redFlags = listOf("Squirting blood", "Blood doesn't stop with pressure", "Signs of shock")
        ),
        InjuryGuide(
            id = "heart_attack",
            title = "Heart Attack",
            category = "First Aid",
            description = "Signs of a heart attack and immediate steps.",
            steps = listOf(
                "Have the person sit down and stay calm.",
                "Loosen tight clothing.",
                "Call emergency services immediately.",
                "If conscious, give aspirin (if they aren't allergic)."
            ),
            redFlags = listOf("Chest pain/pressure", "Shortness of breath", "Pain in arm/jaw/neck")
        ),
        // Sports Injuries (Football)
        InjuryGuide(
            id = "acl",
            title = "ACL Injury",
            category = "Sports Injury",
            description = "Common football injury involving the Anterior Cruciate Ligament.",
            steps = listOf(
                "Stop playing immediately.",
                "Apply R.I.C.E (Rest, Ice, Compression, Elevation).",
                "Avoid weight-bearing on the knee.",
                "Consult an orthopedic specialist."
            ),
            redFlags = listOf("Loud 'pop' sound", "Severe pain", "Rapid swelling", "Instability")
        ),
        InjuryGuide(
            id = "concussion",
            title = "Concussion",
            category = "Sports Injury",
            description = "Brain injury caused by a blow to the head.",
            steps = listOf(
                "Remove the player from the field immediately.",
                "Monitor for symptoms.",
                "Do not allow the player to return to the game.",
                "Seek medical evaluation."
            ),
            redFlags = listOf("Loss of consciousness", "Persistent headache", "Vomiting", "Confusion")
        ),
        InjuryGuide(
            id = "cramp",
            title = "Muscle Cramps",
            category = "Sports Injury",
            description = "Involuntary muscle contractions often due to dehydration or fatigue.",
            steps = listOf(
                "Stop activity and stretch the muscle gently.",
                "Massage the area.",
                "Rehydrate with water and electrolytes.",
                "Apply warmth if the muscle is still tight."
            ),
            redFlags = listOf("Severe pain that prevents movement", "Swelling or redness in the area")
        )
    )
}

@Composable
fun InjuryGuideListPreview(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.padding(16.dp)) {
        items(InjuryGuidesData.guides) { guide ->
            Card(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Text(guide.category, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InjuryGuidesDataPreview() {
    HealthLab361Theme {
        InjuryGuideListPreview()
    }
}
