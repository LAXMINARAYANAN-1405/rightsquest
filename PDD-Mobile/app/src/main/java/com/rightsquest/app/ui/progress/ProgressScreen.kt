package com.rightsquest.app.ui.progress

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.R
import com.rightsquest.app.data.local.entity.AchievementEntity
import com.rightsquest.app.data.local.entity.RecentActivityEntity
import com.rightsquest.app.ui.components.RQCard
import com.rightsquest.app.ui.components.RQSectionTitle
import com.rightsquest.app.ui.components.RQEmptyState
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.pulseGlow

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var animateEntrance by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateEntrance = true
    }

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title block
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Your Progress Dashboard",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Track your legal literacy growth, streaks, and badge rewards.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            // 1. Dynamic Progress Rings & XP Counter
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 60.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetRing"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    RQCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left: Progress Ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(110.dp)
                            ) {
                                val animatedProgress by animateFloatAsState(
                                    targetValue = state.literacyScore / 100f,
                                    animationSpec = tween(durationMillis = 1000),
                                    label = "progress"
                                )
                                val ringBgColor = if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
                                val ringActiveColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary

                                Canvas(modifier = Modifier.size(100.dp)) {
                                    // Background Arc
                                    drawArc(
                                        color = ringBgColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    // Active Arc
                                    drawArc(
                                        color = ringActiveColor,
                                        startAngle = -90f,
                                        sweepAngle = animatedProgress * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${state.literacyScore}%",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "LITERACY",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            // Right: Stat summaries
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.rankTitleEn,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Level ${state.rankLevel} legal expert",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { state.literacyScore / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                    trackColor = if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Encouraging Domain Mastery Cards (Glowing)
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 70.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetDomains"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val peak = state.insights?.peakDomain
                        val peakGlowColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .pulseGlow(peakGlowColor),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "PEAK UNDERSTANDING 🌟",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = peak?.titleEn ?: "Not Started Yet",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (peak != null) "Doing fantastic here!" else "Complete a scenario to find your peak domain.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val focus = state.insights?.focusArea
                        val focusGlowColor = if (isDark) Color(0xFFFFB300) else Color(0xFFD48A00)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .pulseGlow(focusGlowColor),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "FOCUS OPPORTUNITY 🎯",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = focusGlowColor,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = focus?.titleEn ?: "No focus areas yet",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (focus != null) "Great chance to grow!" else "Keep practicing to refine your profile.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 3. High-Fidelity Stats Grid (2x2 Grid)
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 80.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetStats"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                emoji = "⚡",
                                label = "Total XP",
                                value = "${state.totalXP} XP",
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                emoji = "🔥",
                                label = "Active Streak",
                                value = "${state.streak} Days",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                emoji = "🎓",
                                label = "Completions",
                                value = "${state.totalCompletedScenarios} / 20",
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                emoji = "🏆",
                                label = "Mastered Modules",
                                value = "${state.completedModulesCount} / 4",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. Persistence Heatmap (Encouraging attempts mapping)
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 90.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetHeatmap"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    Column {
                        RQSectionTitle(title = "Persistence & Progress Heatmap")
                        Spacer(modifier = Modifier.height(6.dp))
                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Every effort helps lock in legal literacy! Here is your recent activity mapping:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                PersistenceHeatmapRow(
                                    heatmapData = state.insights?.persistenceHeatmap ?: emptyMap()
                                )
                            }
                        }
                    }
                }
            }

            // 5. Learning Journey Accuracy Trend
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 100.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetTrend"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    Column {
                        RQSectionTitle(title = "Learning Journey Trend")
                        Spacer(modifier = Modifier.height(6.dp))
                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Your decision accuracy growth across completed scenarios:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                JourneyTrendChart(
                                    trendData = state.insights?.learningJourneyAccuracy ?: emptyList()
                                )
                            }
                        }
                    }
                }
            }

            // 6. Session Insights Card
            item {
                val animOffset by animateDpAsState(
                    targetValue = if (animateEntrance) 0.dp else 110.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                    label = "offsetInsights"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                        .offset(y = animOffset)
                ) {
                    Column {
                        RQSectionTitle(title = "Session Performance Insights")
                        Spacer(modifier = Modifier.height(6.dp))
                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val ins = state.insights
                                val timeSec = (ins?.totalTimeSpentMs ?: 0L) / 1000L
                                val timeStr = if (timeSec < 60) "${timeSec}s" else "${timeSec / 60}m ${timeSec % 60}s"
                                
                                SessionPerformanceRow(label = "Total Learning Time", value = timeStr)
                                SessionPerformanceRow(label = "Decisions Made", value = "${ins?.decisionsCount ?: 0}")
                                SessionPerformanceRow(label = "Decision Accuracy", value = ins?.accuracyLabelEn ?: "Active Learner 📚")
                                SessionPerformanceRow(label = "Scenario Mastery Rate", value = "${ins?.masteryPercentage ?: 0}% perfect run")
                            }
                        }
                    }
                }
            }

            // 7. Module Breakdown
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    Column {
                        RQSectionTitle(title = "Module Breakdown")
                        Spacer(modifier = Modifier.height(8.dp))

                        RQCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                ModuleProgressRow(
                                    name = "Rent & Tenancy Law",
                                    progress = state.categoryProgresses["rent-law"] ?: 0
                                )
                                ModuleProgressRow(
                                    name = "Wage & Salary Law",
                                    progress = state.categoryProgresses["wage-law"] ?: 0
                                )
                                ModuleProgressRow(
                                    name = "Consumer Protection Law",
                                    progress = state.categoryProgresses["consumer-protection-act"] ?: 0
                                )
                                ModuleProgressRow(
                                    name = "POSH Act Safety",
                                    progress = state.categoryProgresses["posh-act"] ?: 0
                                )
                            }
                        }
                    }
                }
            }

            // 8. Achievement Badges List
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    Column {
                        RQSectionTitle(title = "Achievements & Badges")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            val userAchievements = state.achievements
            if (userAchievements.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 650.dp)
                    ) {
                        RQEmptyState(
                            emoji = "🏆",
                            title = "Your Achievement Road Begins",
                            description = "Complete scenarios to seed and unlock your first set of achievements!"
                        )
                    }
                }
            } else {
                items(userAchievements, key = { it.achievementId }) { ach ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 650.dp)
                    ) {
                        AchievementBadgeRow(achievement = ach)
                    }
                }
            }

            // 9. Recent Activity Timeline
            if (state.recentActivities.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 650.dp)
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            RQSectionTitle(title = "Activity Timeline")
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                items(state.recentActivities, key = { it.id }) { act ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 650.dp)
                    ) {
                        TimelineActivityRow(activity = act)
                    }
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 650.dp)
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            RQSectionTitle(title = "Activity Timeline")
                            Spacer(modifier = Modifier.height(8.dp))
                            RQEmptyState(
                                emoji = "🕒",
                                title = "No activity recorded yet",
                                description = "Your recent scenario runs and accomplishments will populate here."
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Modifier.pulseGlow(color: Color): Modifier = this.composed {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = if (isDark) 0.2f else 0.05f,
        targetValue = if (isDark) 0.65f else 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    this.border(
        BorderStroke(if (isDark) 1.2.dp else 1.0.dp, color.copy(alpha = alpha)),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun PersistenceHeatmapRow(heatmapData: Map<String, Int>) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { day ->
            val count = heatmapData[day] ?: 0
            val color = when {
                count == 0 -> if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
                count <= 2 -> if (isDark) Color(0xFF00AA66) else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                else -> if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(color, RoundedCornerShape(6.dp))
                )
                Text(
                    text = day,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun JourneyTrendChart(trendData: List<Double>) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    if (trendData.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Complete scenarios to draw your accuracy path! 📈",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val gridColor = if (isDark) Color(0xFF112521) else Color(0xFFD1DCD5)
    val pathColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
    val dotOuterColor = if (isDark) Color.White else MaterialTheme.colorScheme.surface

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        val w = size.width
        val h = size.height

        // Draw horizontal grid lines
        drawLine(gridColor, Offset(0f, 0f), Offset(w, 0f), strokeWidth = 1.dp.toPx())
        drawLine(gridColor, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1.dp.toPx())
        drawLine(gridColor, Offset(0f, h), Offset(w, h), strokeWidth = 1.dp.toPx())

        // Calculate points
        val step = if (trendData.size <= 1) w else w / (trendData.size - 1)
        val path = Path()

        trendData.forEachIndexed { i, valAccuracy ->
            // Invert Y coordinate since 0 is top
            val py = h - (valAccuracy.toFloat() * h)
            val px = i * step
            if (i == 0) {
                path.moveTo(px, py)
            } else {
                path.lineTo(px, py)
            }
        }

        // Draw Line Path
        drawPath(
            path = path,
            color = pathColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw Point Dots
        trendData.forEachIndexed { i, valAccuracy ->
            val py = h - (valAccuracy.toFloat() * h)
            val px = i * step
            drawCircle(
                color = dotOuterColor,
                radius = 4.dp.toPx(),
                center = Offset(px, py)
            )
            drawCircle(
                color = pathColor,
                radius = 2.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

@Composable
private fun SessionPerformanceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StatCard(
    emoji: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF070F0D) else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isDark) Color(0xFF00FF88).copy(alpha = 0.08f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ModuleProgressRow(
    name: String,
    progress: Int
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$progress%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
            trackColor = if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
        )
    }
}

@Composable
private fun AchievementBadgeRow(
    achievement: AchievementEntity
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val opacity = if (achievement.isUnlocked) 1.0f else 0.55f
    val cardColor = if (isDark) {
        if (achievement.isUnlocked) Color(0xFF0B1B17) else Color(0xFF080F0D)
    } else {
        if (achievement.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val borderColor = if (isDark) {
        if (achievement.isUnlocked) Color(0xFF00FF88).copy(alpha = 0.3f) else Color(0xFF1B2E2A)
    } else {
        if (achievement.isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        if (achievement.isUnlocked) {
                            if (isDark) Color(0xFF00FF88).copy(alpha = 0.1f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        } else {
                            if (isDark) Color(0xFF1B2E2A) else Color(0xFFE2EDE5)
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = achievement.badgeIcon,
                    fontSize = 26.sp,
                    modifier = Modifier.background(Color.Transparent)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Texts
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = achievement.titleEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (achievement.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    if (achievement.isUnlocked) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isDark) Color(0xFF00FF88).copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "UNLOCKED",
                                color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "${achievement.progress} / ${achievement.maxProgress}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = achievement.descriptionEn,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!achievement.isUnlocked) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { achievement.progress.toFloat() / achievement.maxProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.outline,
                        trackColor = if (isDark) Color(0xFF112521) else Color(0xFFE2EDE5)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineActivityRow(
    activity: RecentActivityEntity
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Vertical Timeline line and circle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary, CircleShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .background(if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
            )
        }
        // Text Card
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp)
        ) {
            val simpleDate = SimpleDateFormat("MMM dd, hh:mm a", Locale.US)
            val dateString = simpleDate.format(Date(activity.timestamp))

            Text(
                text = activity.titleEn,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dateString,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

