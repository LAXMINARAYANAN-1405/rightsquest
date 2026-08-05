package com.rightsquest.app.ui.module

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.ui.components.LockedScenarioCard
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.UnlockedScenarioCard
import com.rightsquest.app.util.LanguageEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawDetailScreen(
    onBack: () -> Unit,
    onNavigateToScenario: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LawDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.category) {
        uiState.category?.let {
            Log.d("NAVIGATION", "LawDetailScreen: Loaded category ${it.id}")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    title = {
                        val titleText = if (uiState.isLoading) {
                            AnnotatedString("Loading...")
                        } else {
                            LanguageEngine.getLocalizedText(
                                uiState.category?.titleEn,
                                uiState.category?.titleTa,
                                preferredLanguage
                            )
                        }
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "An error occurred:",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.error ?: "Unknown error",
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBack) {
                            Text("Go Back")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header Description
                    item {
                        val descText = LanguageEngine.getLocalizedText(
                            uiState.category?.descriptionEn,
                            uiState.category?.descriptionTa,
                            preferredLanguage
                        )
                        Text(
                            text = descText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            lineHeight = 24.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    // Progress section
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "LAW LITERACY PROGRESS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "${uiState.completionPercentage}% Done",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { uiState.completionPercentage.toFloat() / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                val completedCount = uiState.scenarios.count { it.id in uiState.completedScenarioIds }
                                Text(
                                    text = "Completed $completedCount of ${uiState.scenarios.size} scenarios",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    // Scenarios Title
                    item {
                        Text(
                            text = "Interactive Scenarios",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }

                    // Progressive locked/unlocked scenario list
                    if (uiState.scenarios.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No scenarios seeded for this law yet.",
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        itemsIndexed(uiState.scenarios, key = { _, s -> s.id }) { index, scenario ->
                            val isCompleted = uiState.completedScenarioIds.contains(scenario.id)
                            
                            // Progressive Unlocking Logic:
                            // Unlocked if:
                            // 1. It is the first scenario (index == 0)
                            // 2. OR the previous scenario in the list is completed
                            val isUnlocked = index == 0 || uiState.completedScenarioIds.contains(uiState.scenarios[index - 1].id)

                            if (isUnlocked) {
                                UnlockedScenarioCard(
                                    scenario = scenario,
                                    isCompleted = isCompleted,
                                    preferredLanguage = preferredLanguage,
                                    onClick = { onNavigateToScenario(scenario.id) }
                                )
                            } else {
                                LockedScenarioCard(
                                    scenario = scenario,
                                    preferredLanguage = preferredLanguage
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
