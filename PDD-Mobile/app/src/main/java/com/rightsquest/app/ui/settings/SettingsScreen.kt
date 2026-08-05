package com.rightsquest.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.ui.components.RQAvatar
import com.rightsquest.app.ui.components.RQCard
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.util.LanguageEngine

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val preferredLanguage = state.preferredLanguage
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
                    .padding(vertical = 12.dp)
            ) {
                val titleText = LanguageEngine.getLocalizedText(
                    "Settings",
                    "அமைப்புகள்",
                    preferredLanguage
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Profile Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                RQCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RQAvatar(
                            initials = if (state.userName.isNotBlank()) state.userName else "G",
                            size = 56.dp,
                            backgroundColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                            contentColor = if (isDark) Color(0xFF070F0D) else MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (state.userName.isNotBlank()) state.userName else (if (preferredLanguage == "ta") "விருந்தினர் பயனர்" else "Guest User"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (preferredLanguage == "ta") "சுயவிவரம்" else "Free Account",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Language Selection Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                RQCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (preferredLanguage == "ta") "பயன்பாட்டு மொழி" else "App Language",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val options = listOf(
                            "en" to "English",
                            "ta" to "தமிழ்",
                            "both" to "தமிழ் + English"
                        )

                        options.forEach { (code, label) ->
                            val isSelected = state.preferredLanguage == code
                            val primaryColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) primaryColor.copy(alpha = 0.08f) else Color.Transparent)
                                    .clickable { viewModel.setLanguage(code) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Text(
                                        text = "✓",
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Dark Mode Theme Switching Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                RQCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (preferredLanguage == "ta") "இருண்ட பயன்முறை" else "Dark Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (preferredLanguage == "ta") "பயன்பாட்டின் தோற்றத்தை மாற்று" else "Switch application theme",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = {
                                onDarkThemeChange(it)
                                viewModel.setDarkMode(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDark) Color(0xFF070F0D) else Color.White,
                                checkedTrackColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Sign Out Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                Button(
                    onClick = { viewModel.signOut(onSignedOut) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text(
                        text = if (preferredLanguage == "ta") "வெளியேறு" else "Sign Out",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
