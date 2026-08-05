package com.rightsquest.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rightsquest.app.data.local.entity.ChoiceEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.local.entity.SummaryDataEntity
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.ui.theme.*
import com.rightsquest.app.util.LanguageEngine

enum class ChoiceVisualState {
    NORMAL,
    SELECTED,
    EXPLORED,
    CORRECT,
    FAILED
}

@Composable
fun ScenarioChoiceCard(
    choice: ChoiceEntity,
    visualState: ChoiceVisualState,
    preferredLanguage: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        label = "ChoiceCardScale"
    )

    val enText = choice.textEn
    val taText = choice.textTa
    val localizedText = LanguageEngine.getLocalizedText(enText, taText, preferredLanguage)

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    val (bgColor, borderColor, textColor, borderSize, glowColor) = when (visualState) {
        ChoiceVisualState.NORMAL -> ChoiceTheme(
            bgColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surface,
            borderColor = if (isDark) CardBorder else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            textColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface,
            borderSize = 1.dp,
            glowColor = Color.Transparent
        )
        ChoiceVisualState.SELECTED -> ChoiceTheme(
            bgColor = PrimaryGreen.copy(alpha = if (isDark) 0.12f else 0.08f),
            borderColor = PrimaryGreen,
            textColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface,
            borderSize = 2.dp,
            glowColor = PrimaryGreen.copy(alpha = if (isDark) 0.3f else 0.1f)
        )
        ChoiceVisualState.EXPLORED -> ChoiceTheme(
            bgColor = if (isDark) CardSurface.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
            borderColor = if (isDark) CardBorder.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
            textColor = if (isDark) MutedBlue.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            borderSize = 1.dp,
            glowColor = Color.Transparent
        )
        ChoiceVisualState.CORRECT -> ChoiceTheme(
            bgColor = SuccessGreen.copy(alpha = if (isDark) 0.15f else 0.1f),
            borderColor = SuccessGreen,
            textColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface,
            borderSize = 2.dp,
            glowColor = SuccessGreen.copy(alpha = if (isDark) 0.4f else 0.15f)
        )
        ChoiceVisualState.FAILED -> ChoiceTheme(
            bgColor = ErrorRed.copy(alpha = if (isDark) 0.15f else 0.1f),
            borderColor = ErrorRed,
            textColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface,
            borderSize = 2.dp,
            glowColor = ErrorRed.copy(alpha = if (isDark) 0.4f else 0.15f)
        )
    }

    val isClickable = visualState == ChoiceVisualState.NORMAL || visualState == ChoiceVisualState.SELECTED

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .padding(vertical = 6.dp)
            .let { cardModifier ->
                if (isClickable) {
                    cardModifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClick()
                        }
                    )
                } else cardModifier
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(borderSize, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (preferredLanguage.lowercase() == "both") {
                    Text(
                        text = enText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        lineHeight = 22.sp,
                        fontWeight = if (visualState == ChoiceVisualState.SELECTED) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (taText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = taText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            lineHeight = 22.sp,
                            fontWeight = if (visualState == ChoiceVisualState.SELECTED) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                } else {
                    Text(
                        text = localizedText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        lineHeight = 22.sp,
                        fontWeight = if (visualState == ChoiceVisualState.SELECTED) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            when (visualState) {
                ChoiceVisualState.SELECTED -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                ChoiceVisualState.CORRECT -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Correct",
                        tint = SuccessGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                ChoiceVisualState.FAILED -> {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Failed Option",
                        tint = ErrorRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
                else -> {}
            }
        }
    }
}

private data class ChoiceTheme(
    val bgColor: Color,
    val borderColor: Color,
    val textColor: Color,
    val borderSize: androidx.compose.ui.unit.Dp,
    val glowColor: Color
)

@Composable
fun OutcomeCard(
    outcomeType: OutcomeType,
    titleEn: String,
    titleTa: String,
    textEn: String,
    textTa: String,
    preferredLanguage: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(outcomeType) {
        when (outcomeType) {
            OutcomeType.SUCCESS -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                kotlinx.coroutines.delay(80)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            OutcomeType.WARNING -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            OutcomeType.LOSS -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                kotlinx.coroutines.delay(120)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    val (bgColor, borderColor, accentColor, iconText, iconSymbol, badgeLabel) = when (outcomeType) {
        OutcomeType.SUCCESS -> OutcomeTheme(
            bgColor = SuccessGreen.copy(alpha = if (isDark) 0.08f else 0.06f),
            borderColor = SuccessGreen.copy(alpha = if (isDark) 0.4f else 0.3f),
            accentColor = SuccessGreen,
            icon = "✓ SUCCESS",
            symbol = "🏆",
            label = "SUCCESSFUL RESOLUTION"
        )
        OutcomeType.WARNING -> OutcomeTheme(
            bgColor = WarningAmber.copy(alpha = if (isDark) 0.08f else 0.06f),
            borderColor = WarningAmber.copy(alpha = if (isDark) 0.4f else 0.3f),
            accentColor = WarningAmber,
            icon = "⚠️ WARNING",
            symbol = "🚨",
            label = "COMPROMISED RESOLUTION"
        )
        OutcomeType.LOSS -> OutcomeTheme(
            bgColor = ErrorRed.copy(alpha = if (isDark) 0.08f else 0.06f),
            borderColor = ErrorRed.copy(alpha = if (isDark) 0.4f else 0.3f),
            accentColor = ErrorRed,
            icon = "✗ CRITICAL PATH FAILURE",
            symbol = "⚖️",
            label = "CRITICAL LEGAL DAMAGE"
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 650.dp)
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = iconText,
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = iconSymbol,
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = badgeLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) MutedBlue.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            val titleText = LanguageEngine.getLocalizedText(titleEn, titleTa, preferredLanguage)
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            val bodyText = LanguageEngine.getLocalizedText(textEn, textTa, preferredLanguage)
            Text(
                text = bodyText,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDark) RqWhite.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 24.sp
            )
        }
    }
}

private data class OutcomeTheme(
    val bgColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val icon: String,
    val symbol: String,
    val label: String
)

@Composable
fun SummaryCard(
    summary: SummaryDataEntity,
    preferredLanguage: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val cardBgColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isDark) CardBorder else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val bodyColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface
    val meaningColor = if (isDark) MutedBlue else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 650.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Situation recap card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            border = BorderStroke(1.dp, cardBorderColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "THE LEGAL CASE / வழக்கு சுருக்கம்",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                val situationText = LanguageEngine.getLocalizedText(summary.situationEn, summary.situationTa, preferredLanguage)
                Text(
                    text = situationText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = bodyColor,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 24.sp
                )
            }
        }

        // 2. Meaning card
        if (summary.meaningEn?.isNotBlank() == true || summary.meaningTa?.isNotBlank() == true) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "⚖️ LEGAL EXPLANATION / சட்ட விளக்கம்",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val meaningText = LanguageEngine.getLocalizedText(summary.meaningEn, summary.meaningTa, preferredLanguage)
                    Text(
                        text = meaningText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = meaningColor,
                        lineHeight = 24.sp
                    )
                }
            }
        }

        // 3. Recommended Actions Card
        val actions = LanguageEngine.getLocalizedTextList(summary.actionsEn, summary.actionsTa, preferredLanguage)
        if (actions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "💡 RECOMMENDED ACTIONS / பரிந்துரைக்கப்படும் செயல்கள்",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    actions.forEach { action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "✓", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = action,
                                style = MaterialTheme.typography.bodyLarge,
                                color = bodyColor,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. Required Documents Card
        val documents = LanguageEngine.getLocalizedTextList(summary.documentsEn, summary.documentsTa, preferredLanguage)
        if (documents.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "📋 REQUIRED DOCUMENTS / தேவையான ஆவணங்கள்",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarningAmber,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    documents.forEach { doc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(WarningAmber.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "☑", color = WarningAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = doc,
                                style = MaterialTheme.typography.bodyLarge,
                                color = bodyColor,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompletionBanner(
    xpEarned: Int,
    newTotalXp: Int,
    literacyLevel: String,
    isNewRankUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        kotlinx.coroutines.delay(100)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        kotlinx.coroutines.delay(100)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val cardBgColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isDark) PrimaryGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val bodyColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isDark) MutedBlue else MaterialTheme.colorScheme.onSurfaceVariant
    val badgeBgColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surfaceVariant
    val badgeBorderColor = if (isDark) CardBorder else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 650.dp)
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryGreen.copy(alpha = if (isDark) 0.15f else 0.1f), Color.Transparent)
                    )
                )
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.1f))
                        .border(2.dp, PrimaryGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🏆", fontSize = 56.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "SCENARIO COMPLETE!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "+$xpEarned XP",
                    style = MaterialTheme.typography.headlineLarge,
                    color = bodyColor,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your legal literacy is expanding!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(badgeBgColor)
                        .border(1.dp, badgeBorderColor, RoundedCornerShape(50.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🏅", fontSize = 16.sp)
                    Text(
                        text = "Rank: $literacyLevel",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = bodyColor
                    )
                }

                if (isNewRankUnlocked) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessGreen.copy(alpha = 0.2f))
                            .border(1.dp, SuccessGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🎉 NEW LITERACY LEVEL UNLOCKED!",
                            color = SuccessGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LockedScenarioCard(
    scenario: ScenarioEntity,
    preferredLanguage: String,
    modifier: Modifier = Modifier
) {
    val useTamil = preferredLanguage == "ta"
    val title = if (useTamil) scenario.titleTa else scenario.titleEn

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val cardBgColor = if (isDark) CardSurface.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    val cardBorderColor = if (isDark) CardBorder.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val titleColor = if (isDark) RqWhite.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    val subtitleColor = if (isDark) MutedBlue.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    val iconContainerBg = if (isDark) CardSurface.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    val iconTint = if (isDark) MutedBlue.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        ListItem(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = {
                Text(
                    text = title,
                    color = titleColor,
                    fontWeight = FontWeight.Medium
                )
            },
            supportingContent = {
                Text(
                    text = "Complete previous scenario to unlock",
                    fontSize = 12.sp,
                    color = subtitleColor
                )
            },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconContainerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked Scenario",
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )
    }
}

@Composable
fun UnlockedScenarioCard(
    scenario: ScenarioEntity,
    isCompleted: Boolean,
    preferredLanguage: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useTamil = preferredLanguage == "ta"
    val title = if (useTamil) scenario.titleTa else scenario.titleEn

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val cardBgColor = if (isDark) CardSurface else MaterialTheme.colorScheme.surfaceVariant
    val cardBorderColor = if (isCompleted) SuccessGreen.copy(alpha = if (isDark) 0.4f else 0.3f) else (if (isDark) CardBorder else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    val titleColor = if (isDark) RqWhite else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isCompleted) SuccessGreen else (if (isDark) MutedBlue else MaterialTheme.colorScheme.onSurfaceVariant)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        ListItem(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = {
                Text(
                    text = title,
                    color = titleColor,
                    fontWeight = FontWeight.Bold
                )
            },
            supportingContent = {
                Text(
                    text = if (isCompleted) "Completed ✓" else "Not started · Tap to play",
                    fontSize = 12.sp,
                    color = subtitleColor,
                    fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) SuccessGreen.copy(alpha = 0.2f) else PrimaryGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed Scenario",
                            tint = SuccessGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start Scenario",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun ProgressIndicatorCard(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    val targetRatio = if (totalSteps > 0) currentStep.toFloat() / totalSteps else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = spring(stiffness = 500f),
        label = "ProgressAnimation"
    )

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val labelColor = if (isDark) MutedBlue else MaterialTheme.colorScheme.onSurfaceVariant
    val trackColor = if (isDark) CardSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SCENARIO PROGRESS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                letterSpacing = 1.sp
            )
            Text(
                text = "Step $currentStep of $totalSteps",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = PrimaryGreen,
            trackColor = trackColor
        )
    }
}
