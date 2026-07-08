package com.deepseek.healthlab361

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InjuryGuidesScreen(onBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGuide by remember { mutableStateOf<InjuryGuide?>(null) }

    val filteredGuides = remember(searchQuery) {
        InjuryGuidesData.guides.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedGuide?.title ?: "Injury Guides") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedGuide != null) selectedGuide = null else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (selectedGuide == null) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Search guides...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = MaterialTheme.shapes.medium
                )

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredGuides) { guide ->
                        ListItem(
                            headlineContent = { Text(guide.title) },
                            supportingContent = { Text(guide.category) },
                            modifier = Modifier.clickable { selectedGuide = guide }
                        )
                        HorizontalDivider()
                    }
                }
            } else {
                GuideDetail(selectedGuide!!)
            }
        }
    }
}

@Composable
fun GuideDetail(guide: InjuryGuide) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(guide.description, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            guide.steps.forEachIndexed { index, step ->
                Text("${index + 1}. $step", modifier = Modifier.padding(vertical = 4.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Red Flags", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            guide.redFlags.forEach { flag ->
                Text("• $flag", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 2.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = guide.disclaimer,
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InjuryGuidesPreview() {
    HealthLab361Theme {
        InjuryGuidesScreen(onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun GuideDetailPreview() {
    HealthLab361Theme {
        GuideDetail(
            guide = InjuryGuide(
                id = "1",
                title = "Bleeding",
                category = "First Aid",
                description = "Severe bleeding can be life-threatening.",
                steps = listOf("Apply pressure", "Elevate"),
                redFlags = listOf("Uncontrolled bleeding", "Shock symptoms")
            )
        )
    }
}
