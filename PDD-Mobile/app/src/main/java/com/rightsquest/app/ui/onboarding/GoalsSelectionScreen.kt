package com.rightsquest.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.R
import com.rightsquest.app.ui.components.GoalChip
import com.rightsquest.app.ui.components.OnboardingStepIndicator
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.RightsQuestOutlinedButton
import com.rightsquest.app.ui.components.RightsQuestPrimaryButton
import com.rightsquest.app.ui.theme.MutedBlue
import com.rightsquest.app.ui.theme.RightsQuestTextStyles
import com.rightsquest.app.ui.theme.RqWhite

@Composable
fun GoalsSelectionScreen(
    onBack: () -> Unit,
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val language by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val useTamil = language == "ta"
    var selectedGoals by remember { mutableStateOf(setOf<String>()) }

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
        ) {
            OnboardingStepIndicator(
                activeStep = 2,
                modifier = Modifier
                    .padding(top = 56.dp)
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (useTamil) {
                    stringResource(R.string.onboarding_goals_title_ta)
                } else {
                    stringResource(R.string.onboarding_goals_title_en)
                },
                style = RightsQuestTextStyles.goalsHeading,
                color = RqWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (useTamil) {
                    stringResource(R.string.onboarding_goals_subtitle_ta)
                } else {
                    stringResource(R.string.onboarding_goals_subtitle_en)
                },
                style = RightsQuestTextStyles.subheading,
                color = MutedBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(20.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(onboardingGoals, key = { it.id }) { goal ->
                    val isSelected = goal.id in selectedGoals
                    val chipTitle = when (language) {
                        "ta" -> goal.titleTa
                        "both" -> "${goal.titleEn}\n${goal.titleTa}"
                        else -> goal.titleEn
                    }
                    GoalChip(
                        emoji = goal.emoji,
                        title = chipTitle,
                        description = goal.descriptionEn,
                        selected = isSelected,
                        onClick = {
                            selectedGoals = if (isSelected) {
                                selectedGoals - goal.id
                            } else {
                                selectedGoals + goal.id
                            }
                        },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RightsQuestOutlinedButton(
                    text = if (useTamil) {
                        stringResource(R.string.action_back_ta)
                    } else {
                        stringResource(R.string.action_back)
                    },
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                )
                RightsQuestPrimaryButton(
                    text = if (useTamil) {
                        stringResource(R.string.action_get_started_ta)
                    } else {
                        stringResource(R.string.action_get_started)
                    },
                    onClick = {
                        viewModel.finishGoalsAndNavigate(selectedGoals, onComplete)
                    },
                    enabled = selectedGoals.isNotEmpty(),
                    modifier = Modifier.weight(2f),
                )
            }
        }
    }
}
