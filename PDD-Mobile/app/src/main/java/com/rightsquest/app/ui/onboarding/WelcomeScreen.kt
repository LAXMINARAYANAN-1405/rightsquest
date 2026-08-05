package com.rightsquest.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rightsquest.app.R
import com.rightsquest.app.ui.components.FeaturePill
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.RightsQuestLogo
import com.rightsquest.app.ui.components.RightsQuestOutlinedButton
import com.rightsquest.app.ui.components.RightsQuestPrimaryButton
import com.rightsquest.app.ui.components.RightsQuestTextButton
import com.rightsquest.app.ui.theme.MutedBlue
import com.rightsquest.app.ui.theme.RightsQuestTextStyles
import com.rightsquest.app.ui.theme.RqWhite
import com.rightsquest.app.ui.theme.WhiteDim25

@Composable
fun WelcomeScreen(
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit,
    onContinueAsGuest: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            RightsQuestLogo(size = 90.dp, emojiSize = 44, cornerRadius = 18.dp)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.welcome_headline),
                style = RightsQuestTextStyles.welcomeHeadline,
                color = RqWhite,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.welcome_subheadline),
                style = RightsQuestTextStyles.welcomeSubheading,
                color = MutedBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FeaturePill(
                    emoji = "📚",
                    label = stringResource(R.string.welcome_pill_modules),
                    modifier = Modifier.weight(1f),
                )
                FeaturePill(
                    emoji = "🌐",
                    label = stringResource(R.string.welcome_pill_bilingual),
                    modifier = Modifier.weight(1f),
                )
                FeaturePill(
                    emoji = "📶",
                    label = stringResource(R.string.welcome_pill_offline),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            RightsQuestPrimaryButton(
                text = stringResource(R.string.welcome_create_account),
                onClick = onCreateAccount,
            )

            Spacer(modifier = Modifier.height(12.dp))

            RightsQuestOutlinedButton(
                text = stringResource(R.string.welcome_log_in),
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))

            RightsQuestTextButton(
                text = stringResource(R.string.welcome_continue_guest),
                onClick = { viewModel.continueAsGuest(onContinueAsGuest) },
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.welcome_terms),
                style = RightsQuestTextStyles.termsNote,
                color = WhiteDim25,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp),
            )
        }
    }
}
