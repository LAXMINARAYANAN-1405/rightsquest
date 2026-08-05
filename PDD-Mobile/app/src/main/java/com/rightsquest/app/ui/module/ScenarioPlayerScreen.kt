package com.rightsquest.app.ui.module

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.data.local.entity.ChoiceEntity
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.navigation.ScenarioNavigationEvent
import com.rightsquest.app.ui.components.*
import com.rightsquest.app.ui.theme.*
import com.rightsquest.app.util.LanguageEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenarioPlayerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToScenario: (String) -> Unit,
    onReturnToLawDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScenarioPlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val scenarioId by viewModel.scenarioId.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val scrollState = rememberScrollState()

    LaunchedEffect(uiState) {
        Log.d("SCENARIO_UI", "ScenarioPlayerScreen: id=$scenarioId, type=${uiState::class.simpleName}")
        // Auto-Scroll Preservation: Cleanly reset scroll state to top when stage changes
        scrollState.scrollTo(0)
    }

    LaunchedEffect(viewModel.navigationEvents) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is ScenarioNavigationEvent.RetryScenario -> {
                    Toast.makeText(context, "Try another choice!", Toast.LENGTH_SHORT).show()
                }
                is ScenarioNavigationEvent.RestartScenario -> {
                    Toast.makeText(context, "Scenario restarted!", Toast.LENGTH_SHORT).show()
                }
                is ScenarioNavigationEvent.OpenSummary -> {
                    // Handled inside flow state mapping
                }
                is ScenarioNavigationEvent.FinishScenario -> {
                    // Handled inside flow state mapping
                }
                is ScenarioNavigationEvent.OpenNextScenario -> {
                    onNavigateToScenario(event.nextScenarioId)
                }
                is ScenarioNavigationEvent.ReturnToLawDetail -> {
                    onReturnToLawDetail(event.categoryId)
                }
                is ScenarioNavigationEvent.SaveSummary -> {
                    Toast.makeText(context, "Summary Recaps saved to Library!", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Box(modifier = modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    title = {
                        val titleText = when (val state = uiState) {
                            is ScenarioUiState.ContextStage -> LanguageEngine.getLocalizedText(state.scenario.titleEn, state.scenario.titleTa, preferredLanguage)
                            is ScenarioUiState.OutcomeStage -> LanguageEngine.getLocalizedText(state.scenario.titleEn, state.scenario.titleTa, preferredLanguage)
                            is ScenarioUiState.SummaryStage -> LanguageEngine.getLocalizedText(state.scenario.titleEn, state.scenario.titleTa, preferredLanguage)
                            is ScenarioUiState.Completed -> LanguageEngine.getLocalizedText(state.scenario.titleEn, state.scenario.titleTa, preferredLanguage)
                            else -> AnnotatedString("Scenario Player")
                        }
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    actions = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Exit Scenario",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
            ) {
                // Immersive horizontal sliding transitions between player stages
                AnimatedContent(
                    targetState = uiState,
                    transitionSpec = {
                        (slideInHorizontally { width -> width } + fadeIn())
                            .togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                            .using(SizeTransform(clip = false))
                    },
                    label = "StageTransition"
                ) { state ->
                    when (state) {
                        is ScenarioUiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is ScenarioUiState.ContextStage -> {
                            RenderContextStage(
                                state = state,
                                scrollState = scrollState,
                                preferredLanguage = preferredLanguage,
                                onSelectChoice = { viewModel.selectChoice(it) },
                                onSubmit = { viewModel.submitChoice() }
                            )
                        }
                        is ScenarioUiState.OutcomeStage -> {
                            RenderOutcomeStage(
                                state = state,
                                scrollState = scrollState,
                                preferredLanguage = preferredLanguage,
                                onContinue = { viewModel.continueFromOutcome() },
                                onRestart = { viewModel.restart() }
                            )
                        }
                        is ScenarioUiState.SummaryStage -> {
                            RenderSummaryStage(
                                state = state,
                                scrollState = scrollState,
                                preferredLanguage = preferredLanguage,
                                onSave = { viewModel.saveSummary() },
                                onFinish = { viewModel.completeScenario() }
                            )
                        }
                        is ScenarioUiState.Completed -> {
                            RenderCompletedStage(
                                state = state,
                                scrollState = scrollState,
                                preferredLanguage = preferredLanguage,
                                onContinueLearning = {
                                    val next = state.nextRecommendedScenario
                                    if (next != null) {
                                        onNavigateToScenario(next.id)
                                    } else {
                                        viewModel.finishScenario()
                                    }
                                },
                                onBackToLearn = { viewModel.finishScenario() }
                            )
                        }
                        is ScenarioUiState.Error -> {
                            RenderErrorStage(
                                errorMsg = state.message,
                                onRetry = { viewModel.restart() },
                                onBack = onNavigateBack
                            )
                        }
                    }
                }
            }
        }

        val completedState = uiState as? ScenarioUiState.Completed
        if (completedState != null) {
            CelebrationLayer(
                xpAmount = completedState.xpEarned,
                triggerKey = completedState.scenario.id
            )
        }
    }
}

@Composable
private fun RenderContextStage(
    state: ScenarioUiState.ContextStage,
    scrollState: ScrollState,
    preferredLanguage: String,
    onSelectChoice: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 650.dp)
        ) {
            ProgressIndicatorCard(
                currentStep = state.currentStep,
                totalSteps = state.totalSteps
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, if (isDark) CardBorder else MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "THE SITUATION / சூழல்",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Text(text = "📖", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    val contextText = LanguageEngine.getLocalizedText(state.stage.textEn, state.stage.textTa, preferredLanguage)
                    Text(
                        text = contextText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 28.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "What would you do? / நீங்கள் என்ன செய்வீர்கள்?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            state.choices.forEach { choice ->
                val isSelected = state.selectedChoiceId == choice.choiceId
                val isExplored = state.exploredChoices.contains(choice.choiceId)

                val visualState = when {
                    isSelected -> ChoiceVisualState.SELECTED
                    isExplored -> ChoiceVisualState.EXPLORED
                    else -> ChoiceVisualState.NORMAL
                }

                ScenarioChoiceCard(
                    choice = choice,
                    visualState = visualState,
                    preferredLanguage = preferredLanguage,
                    onClick = { onSelectChoice(choice.choiceId) }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary
                ),
                enabled = state.selectedChoiceId != null
            ) {
                Text(
                    text = "Submit Decision",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RqWhite
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RenderOutcomeStage(
    state: ScenarioUiState.OutcomeStage,
    scrollState: ScrollState,
    preferredLanguage: String,
    onContinue: () -> Unit,
    onRestart: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 650.dp)
        ) {
            ProgressIndicatorCard(
                currentStep = state.currentStep,
                totalSteps = state.totalSteps
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutcomeCard(
                outcomeType = state.outcomeType,
                titleEn = state.stage.titleEn,
                titleTa = state.stage.titleTa,
                textEn = state.stage.textEn,
                textTa = state.stage.textTa,
                preferredLanguage = preferredLanguage
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (state.outcomeType == OutcomeType.SUCCESS) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onContinue()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text(
                        text = "Continue to Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RqWhite
                    )
                }
            } else {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onContinue()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Try Another Choice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RqWhite
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRestart()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isDark) RqWhite.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Text(
                        text = "Restart Scenario",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RenderSummaryStage(
    state: ScenarioUiState.SummaryStage,
    scrollState: ScrollState,
    preferredLanguage: String,
    onSave: () -> Unit,
    onFinish: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 650.dp)
        ) {
            Text(
                text = "Scenario Complete!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = state.scoreText,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDark) MutedBlue else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
            )

            SummaryCard(
                summary = state.summary,
                preferredLanguage = preferredLanguage
            )

            Spacer(modifier = Modifier.height(28.dp))

            val buttonColor = if (state.isSaved) SuccessGreen else (if (isDark) RqWhite else MaterialTheme.colorScheme.onBackground)
            val borderStrokeColor = if (state.isSaved) SuccessGreen else (if (isDark) RqWhite.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline)

            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, borderStrokeColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = buttonColor)
            ) {
                Text(
                    text = if (state.isSaved) "Saved to Library ✓" else "Save Summary to Library",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onFinish()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Complete & Earn XP",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RqWhite
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RenderCompletedStage(
    state: ScenarioUiState.Completed,
    scrollState: ScrollState,
    preferredLanguage: String,
    onContinueLearning: () -> Unit,
    onBackToLearn: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 650.dp)
        ) {
            CompletionBanner(
                xpEarned = state.xpEarned,
                newTotalXp = state.newTotalXp,
                literacyLevel = state.newRankTitle ?: "Rights Explorer",
                isNewRankUnlocked = state.isNewRankUnlocked
            )

            Spacer(modifier = Modifier.height(24.dp))

            val nextScenario = state.nextRecommendedScenario
            if (nextScenario != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.dp, if (isDark) CardBorder else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECOMMENDED NEXT COURSE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.5.sp
                            )
                            Text(text = "🎓", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val localizedTitle = LanguageEngine.getLocalizedText(nextScenario.titleEn, nextScenario.titleTa, preferredLanguage)
                        Text(
                            text = localizedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onContinueLearning()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (nextScenario != null) {
                        if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary
                    } else SuccessGreen
                )
            ) {
                Text(
                    text = if (nextScenario != null) "Start Recommended Next" else "Finish Learning",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RqWhite
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onBackToLearn()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.5.dp,
                    if (isDark) RqWhite.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onBackground
                )
            ) {
                Text(
                    text = "Back to Module List",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RenderErrorStage(
    errorMsg: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color(0xFF0B0F0C)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "⚠️ Graph Configuration Issue",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMsg,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) PrimaryGreen else MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Restart Session", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (isDark) RqWhite.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onBackground
                )
            ) {
                Text("Exit Player")
            }
        }
    }
}
