package com.rightsquest.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.R
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.data.repository.Recommendation
import com.rightsquest.app.data.repository.RecommendationType
import com.rightsquest.app.navigation.BottomNavItem
import com.rightsquest.app.ui.components.*
import androidx.compose.ui.text.AnnotatedString
import com.rightsquest.app.util.LanguageEngine

@Composable
fun HomeScreen(
    preferredLanguage: String,
    onNavigateToTab: (BottomNavItem) -> Unit,
    onNavigateToScenario: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val useTamil = preferredLanguage == "ta"
    val haptic = LocalHapticFeedback.current
    var animateEntrance by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateEntrance = true
    }

    val rankTitle = LanguageEngine.getLocalizedText(state.rankTitleEn, state.rankTitleTa, preferredLanguage)
    val welcomeText = LanguageEngine.getLocalizedText("Hi, ${state.userName} 👋", "வணக்கம், ${state.userName} 👋", preferredLanguage)
    val subtitleText = LanguageEngine.getLocalizedText("Ready to explore your legal rights today?", "இன்று உங்கள் சட்ட உரிமைகளை ஆராய தயாரா?", preferredLanguage)

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Max readable width wrapper constraint for clean premium legal layout
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    // 1. Top Greeting Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = welcomeText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = subtitleText,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        RQAvatar(
                            initials = state.userName,
                            size = 44.dp
                        )
                    }
                }
            }

            // 2. Streaks + XP Dashboard Stats
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    RQCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left: Streak
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "🔥 ${state.streak}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFF8C00) // Vibrant Fire Orange
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = LanguageEngine.getLocalizedText("Day Streak", "நாள் தொடர்", preferredLanguage),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFF90A4AE) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Vertical Divider
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .width(1.dp)
                                    .background(if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
                            )

                            // Right: XP & Rank
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "⚡ ${state.totalXP}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = rankTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

        // 3. Adaptive Learning & Personalization
        item {
            val animOffset by animateDpAsState(
                targetValue = if (animateEntrance) 0.dp else 80.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                label = "offsetRecs"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
                    .offset(y = animOffset)
            ) {
                Column {
                    RQSectionTitle(
                        title = LanguageEngine.getLocalizedText("Personalized Recommendations", "தனிப்பயனாக்கப்பட்ட பரிந்துரைகள்", preferredLanguage)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val topRec = state.recommendations.firstOrNull()
                    if (topRec != null) {
                        val glowColor = when (topRec.type) {
                            RecommendationType.RECOVERY -> Color(0xFFFFB300) // Supportive Gold
                            RecommendationType.FOCUS_AREA -> Color(0xFF00E5FF) // Light Blue
                            RecommendationType.SUGGESTED_REVIEW -> Color(0xFF7C4DFF) // Purple
                            else -> Color(0xFF00FF88) // Emerald Green
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pulseGlow(glowColor),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF070F0D) else MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    val icon = when (topRec.type) {
                                        RecommendationType.RECOVERY -> "🛡️"
                                        RecommendationType.FOCUS_AREA -> "🎯"
                                        RecommendationType.SUGGESTED_REVIEW -> "📚"
                                        RecommendationType.STREAK_BOOST -> "🔥"
                                        else -> "⚖️"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .background(glowColor.copy(alpha = 0.08f), CircleShape)
                                            .border(1.dp, glowColor.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = icon, fontSize = 26.sp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = LanguageEngine.getLocalizedText(topRec.titleEn, topRec.titleTa, preferredLanguage),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = LanguageEngine.getLocalizedText(topRec.descriptionEn, topRec.descriptionTa, preferredLanguage),
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                                if (topRec.scenarioId != null) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onNavigateToScenario(topRec.scenarioId)
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(glowColor.copy(alpha = if (isDark) 0.1f else 0.2f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = "Navigate to scenario",
                                            tint = glowColor
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Encourage All completed celebrate card
                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = LanguageEngine.getLocalizedText("You have mastered all scenarios!", "நீங்கள் அனைத்து காட்சிகளையும் முடித்துவிட்டீர்கள்!", preferredLanguage),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = LanguageEngine.getLocalizedText("Congratulations on completing RightsQuest!", "நீதி வழிகாட்டியாக உங்களை வாழ்த்துகிறோம்!", preferredLanguage),
                                    fontSize = 12.sp,
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3.5 Daily Learning Challenge Section (rotating fact + motivation quote)
        item {
            val animOffset by animateDpAsState(
                targetValue = if (animateEntrance) 0.dp else 90.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                label = "offsetChallenge"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
                    .offset(y = animOffset)
            ) {
                Column {
                    RQSectionTitle(
                        title = if (useTamil) "இன்றைய கற்றல் சவால்" else "Daily Learning Challenge"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            // Streak reminder encouragement
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "✨", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (useTamil) state.streakEncouragementTa else state.streakEncouragementEn,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Rotating fact of the day if loaded
                            val fact = state.legalFactOfDay
                            if (fact != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background((if (isDark) Color(0xFF1B2E2A) else Color(0xFFE2EDE5)).copy(alpha = if (isDark) 0.3f else 0.5f), RoundedCornerShape(12.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = if (useTamil) "இன்றைய சட்ட உண்மை" else "LEGAL FACT OF THE DAY",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (useTamil) fact.textTa else fact.textEn,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Module Fills / Law Category cards
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                Column {
                    RQSectionTitle(
                        title = if (useTamil) "பாடப்பிரிவுகளின் முன்னேற்றம்" else "Module Mastery"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CategoryProgressCard(
                            emoji = "🏠",
                            title = if (useTamil) "வாடகை சட்டம்" else "Rent & Tenancy",
                            progress = state.categoryProgresses["rent-law"] ?: 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToTab(BottomNavItem.Learn)
                            }
                        )
                        CategoryProgressCard(
                            emoji = "💼",
                            title = if (useTamil) "ஊதியச் சட்டம்" else "Wage & Salary",
                            progress = state.categoryProgresses["wage-law"] ?: 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToTab(BottomNavItem.Learn)
                            }
                        )
                        CategoryProgressCard(
                            emoji = "🛍️",
                            title = if (useTamil) "நுகர்வோர் பாதுகாப்பு" else "Consumer Protection",
                            progress = state.categoryProgresses["consumer-protection-act"] ?: 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToTab(BottomNavItem.Learn)
                            }
                        )
                        CategoryProgressCard(
                            emoji = "🛡️",
                            title = if (useTamil) "POSH பாதுகாப்பு" else "POSH Act Safety",
                            progress = state.categoryProgresses["posh-act"] ?: 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToTab(BottomNavItem.Learn)
                            }
                        )
                    }
                }
            }
        }
        if (state.recentActivities.isNotEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    Column {
                        RQSectionTitle(
                            title = if (useTamil) "அண்மைச் செயல்பாடுகள்" else "Recent Activity"
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                state.recentActivities.take(3).forEach { act ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        val icon = when (act.activityType) {
                                            "scenario_completed" -> "🎓"
                                            "xp_gained" -> "⚡"
                                            "achievement_unlocked" -> "🏆"
                                            "summary_saved" -> "📚"
                                            "streak_milestone" -> "🔥"
                                            "streak_grace" -> "✨"
                                            else -> "🛡️"
                                        }
                                        Text(text = icon, fontSize = 20.sp)
                                        Text(
                                            text = if (useTamil) act.titleTa else act.titleEn,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Daily Legal Quote Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                RQCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "💬", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (useTamil) "இன்றைய சட்டப் பொன்மொழி" else "LEGAL QUOTE OF THE DAY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (useTamil) {
                                "\"சட்டத்தைப் பற்றிய அறியாமை யாருக்கும் ஒரு சாக்குப்போக்கல்ல. உங்கள் உரிமைகளைப் புரிந்துகொள்வதே உங்கள் முதல் பாதுகாப்பு அரண்.\""
                            } else {
                                "\"Ignorance of the law excuses no one. Understanding your rights is your first line of defense.\""
                            },
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (useTamil) "— சட்டப் பழமொழி" else "— Legal Maxim",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }


    }
}
}

@Composable
private fun CategoryProgressCard(
    emoji: String,
    title: String,
    progress: Int,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Card(
        modifier = Modifier
            .width(145.dp)
            .height(135.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background((if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary).copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 20.sp)
            }
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Column {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                    trackColor = if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$progress% complete",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
