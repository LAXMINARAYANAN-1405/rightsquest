package com.rightsquest.app.ui.library

import androidx.compose.animation.*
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.data.local.entity.LegalFactEntity
import com.rightsquest.app.ui.components.RQCard
import com.rightsquest.app.ui.components.RQSectionTitle
import com.rightsquest.app.ui.components.RQEmptyState
import com.rightsquest.app.ui.components.RightsQuestGradientBackground
import com.rightsquest.app.ui.components.SavedSummaryDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val useTamil = state.preferredLanguage == "ta"
    val haptic = LocalHapticFeedback.current
    var selectedSummaryScenarioId by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "all" to (if (useTamil) "அனைத்தும்" else "All"),
        "rent-law" to (if (useTamil) "வாடகை" else "Rent Law"),
        "wage-law" to (if (useTamil) "ஊதியம்" else "Wage Law"),
        "consumer-protection-act" to (if (useTamil) "நுகர்வோர்" else "Consumer Law"),
        "posh-act" to (if (useTamil) "POSH பாதுகாப்பு" else "POSH Act")
    )

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)

    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground(showGlow = true)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Max readable width wrapper constraint for clean premium legal layout
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (useTamil) "சட்ட நூலகம்" else "Legal Library",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (useTamil) "104 சட்ட உண்மைகள் மற்றும் சேமிக்கப்பட்ட சுருக்கங்களின் தொகுப்பு." else "A repository of 104 core legal facts and saved scenario summaries.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // 1. Full-Width Premium Search Bar
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = if (useTamil) "சட்டங்களை தேடுங்கள்..." else "Search laws, acts, and clauses...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

        // 2. Horizontal Category Filter Chips
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (id, name) ->
                        val isSelected = state.selectedCategory == id
                        val primaryColor = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary
                        val chipBg = if (isSelected) primaryColor.copy(alpha = 0.12f) else (if (isDark) Color(0xFF0A1412) else MaterialTheme.colorScheme.surfaceVariant)
                        val chipBorder = if (isSelected) primaryColor else (if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
                        val chipText = if (isSelected) primaryColor else (if (isDark) Color(0xFF90A4AE) else MaterialTheme.colorScheme.onSurfaceVariant)

                        Box(
                            modifier = Modifier
                                .background(chipBg, RoundedCornerShape(50))
                                .border(1.dp, chipBorder, RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.updateSelectedCategory(id)
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = name,
                                color = chipText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Saved Legal Summaries Bookmark Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                Column {
                    RQSectionTitle(
                        title = if (useTamil) "சேமிக்கப்பட்ட சட்டக் குறிப்புகள்" else "Bookmarked Summaries"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.savedSummaries.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            state.savedSummaries.forEach { summary ->
                                SavedSummaryChip(
                                    scenarioId = summary.scenarioId,
                                    useTamil = useTamil,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedSummaryScenarioId = summary.scenarioId
                                    },
                                    onDelete = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.deleteSummary(summary.scenarioId)
                                    }
                                )
                            }
                        }
                    } else {
                        RQEmptyState(
                            emoji = "📚",
                            title = if (useTamil) "விவரங்கள் எதுவும் சேமிக்கப்படவில்லை" else "No bookmarked summaries",
                            description = if (useTamil) {
                                "வெற்றிகரமான காட்சிகளின் சட்டச் சுருக்கங்களைச் சேமித்து, உங்கள் குறிப்பு நூலகத்தை உருவாக்குங்கள்."
                            } else {
                                "Bookmark scenario summaries to build your custom legal reference library."
                            }
                        )
                    }
                }
            }
        }

        // 4. List of Seeded Legal Facts
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 650.dp)
            ) {
                val resultsText = if (useTamil) {
                    "கண்டறியப்பட்ட சட்டக் குறிப்புகள் (${state.filteredFacts.size})"
                } else {
                    "Legal Facts Found (${state.filteredFacts.size})"
                }
                RQSectionTitle(title = resultsText)
            }
        }

        if (state.filteredFacts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    RQCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🔍", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (useTamil) "தேடலுக்குரிய சட்டங்கள் ஏதும் இல்லை" else "No matching laws found",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (useTamil) "விதிமுறைகளை மாற்றியமைக்க முயற்சிக்கவும்." else "Try typing a different keyword or category.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else {
            items(state.filteredFacts) { fact ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 650.dp)
                ) {
                    ExpandableFactCard(
                        fact = fact,
                        useTamil = useTamil
                    )
                }
            }
        }
        }

        val selectedId = selectedSummaryScenarioId
        if (selectedId != null) {
            val summaryData by viewModel.getSummaryData(selectedId).collectAsStateWithLifecycle(initialValue = null)
            val title = selectedId.replace("-", " ").replaceFirstChar { it.uppercase() }
            SavedSummaryDialog(
                summary = summaryData,
                scenarioTitle = title,
                preferredLanguage = state.preferredLanguage,
                onDismiss = { selectedSummaryScenarioId = null }
            )
        }
    }
}

@Composable
private fun SavedSummaryChip(
    scenarioId: String,
    useTamil: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val title = scenarioId.replace("-", " ").replaceFirstChar { it.uppercase() }
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    
    Card(
        modifier = Modifier
            .width(180.dp)
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF0C1D18) else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            1.dp,
            if (isDark) Color(0xFF00FF88).copy(alpha = 0.2f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Bookmark",
                    tint = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandableFactCard(
    fact: LegalFactEntity,
    useTamil: Boolean
) {
    var expanded by remember { mutableStateOf(false) }
    val title = if (useTamil) fact.textTa else fact.textEn
    val source = if (useTamil) fact.sourceTa else fact.sourceEn
    
    // Derived category name
    val categoryLabel = when (fact.categoryId) {
        "rent-law" -> if (useTamil) "வாடகை மற்றும் குத்தகை" else "Rent & Tenancy"
        "wage-law" -> if (useTamil) "ஊதியம் மற்றும் சம்பளம்" else "Wage & Salary"
        "consumer-protection-act" -> if (useTamil) "நுகர்வோர் பாதுகாப்பு" else "Consumer Law"
        "posh-act" -> if (useTamil) "POSH பாதுகாப்பு சட்டம்" else "POSH Safety Act"
        else -> "General Law"
    }

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0B0F0C)
    val cardBg = if (isDark) {
        if (expanded) Color(0xFF0B1917) else Color(0xFF070F0D)
    } else {
        if (expanded) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = if (isDark) {
        if (expanded) Color(0xFF00FF88).copy(alpha = 0.25f) else Color(0xFF1B2E2A)
    } else {
        if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isDark) Color(0xFF00FF88).copy(alpha = 0.08f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = categoryLabel.uppercase(),
                        color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(if (isDark) Color(0xFF1B2E2A) else MaterialTheme.colorScheme.outline)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (useTamil) "விளக்கம் / விரிவான வழிகாட்டுதல்:" else "EXPLANATION & ACTIONS:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF00FF88) else MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = source ?: (if (useTamil) "விவரங்கள் எதுவும் கிடைக்கவில்லை." else "No supplementary source information loaded."),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
