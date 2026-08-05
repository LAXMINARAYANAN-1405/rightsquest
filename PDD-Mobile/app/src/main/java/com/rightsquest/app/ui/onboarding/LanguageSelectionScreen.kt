package com.rightsquest.app.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.rightsquest.app.R
import com.rightsquest.app.ui.components.LanguageSelectionCard
import com.rightsquest.app.ui.components.OnboardingStepIndicator
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.RightsQuestPrimaryButton
import com.rightsquest.app.ui.theme.MutedBlue
import com.rightsquest.app.ui.theme.RightsQuestTextStyles
import com.rightsquest.app.ui.theme.RqWhite

@Composable
fun LanguageSelectionScreen(
    onContinue: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    var selectedLanguage by remember { mutableStateOf<String?>("both") }

    LaunchedEffect(Unit) {
        val saved = viewModel.loadSavedLanguage()
        if (saved == "en" || saved == "ta" || saved == "both") {
            selectedLanguage = saved
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnboardingStepIndicator(
                activeStep = 1,
                modifier = Modifier
                    .padding(top = 56.dp)
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.onboarding_language_title),
                style = RightsQuestTextStyles.onboardingHeading,
                color = RqWhite,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.onboarding_language_title_ta),
                style = RightsQuestTextStyles.subheading,
                color = MutedBlue,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            LanguageSelectionCard(
                flagEmoji = "🇬🇧",
                title = stringResource(R.string.language_english_title),
                subtitle = stringResource(R.string.language_english_sub),
                selected = selectedLanguage == "en",
                onClick = { selectedLanguage = "en" },
            )

            Spacer(modifier = Modifier.height(12.dp))

            LanguageSelectionCard(
                flagEmoji = "🇮🇳",
                title = stringResource(R.string.language_tamil_title),
                subtitle = stringResource(R.string.language_tamil_sub),
                selected = selectedLanguage == "ta",
                onClick = { selectedLanguage = "ta" },
            )

            Spacer(modifier = Modifier.height(12.dp))

            LanguageSelectionCard(
                flagEmoji = "🌐",
                title = "English + தமிழ்",
                subtitle = "Both",
                selected = selectedLanguage == "both",
                onClick = { selectedLanguage = "both" },
            )

            Spacer(modifier = Modifier.weight(1f))

            RightsQuestPrimaryButton(
                text = stringResource(R.string.action_continue),
                onClick = {
                    selectedLanguage?.let { code ->
                        viewModel.saveLanguage(code, onContinue)
                    }
                },
                enabled = selectedLanguage != null,
                modifier = Modifier.padding(bottom = 32.dp),
            )
        }
    }
}

