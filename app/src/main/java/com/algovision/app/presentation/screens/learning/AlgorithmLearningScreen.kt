package com.algovision.app.presentation.screens.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.CodePanel
import com.algovision.app.presentation.components.ComplexityTable
import com.algovision.app.presentation.components.EmptyStateView
import com.algovision.app.presentation.components.SectionHeader
import com.algovision.app.presentation.components.StatusPill
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.LearningUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlgorithmLearningScreen(
    state: LearningUiState,
    onBack: () -> Unit,
    onLaunchVisualizer: (String) -> Unit,
    onOpenRelated: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val def = state.definition
    if (def == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgPrimary)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            EmptyStateView("Algorithm Not Found", "Return to Explore to pick another topic.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        StatusPill(def.category.title, AccentPurple, AccentPurpleDim)
                        Spacer(Modifier.height(4.dp))
                        Text(def.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    }
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (state.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (state.isBookmarked) AccentCyan else TextSecondary
                    )
                }
            }
        }

        // Action row: Launch Interactive Visualization + Mark Completed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onLaunchVisualizer(def.id) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Interactive Visualizer")
                }
                OutlinedButton(
                    onClick = onToggleCompleted,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (state.isCompleted) StatusSuccess else BorderSubtle)
                ) {
                    Icon(
                        imageVector = if (state.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (state.isCompleted) StatusSuccess else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isCompleted) "Completed" else "Complete",
                        color = if (state.isCompleted) StatusSuccess else TextPrimary
                    )
                }
            }
        }

        // 1. Introduction
        item {
            SectionHeader("Introduction")
            Spacer(Modifier.height(6.dp))
            Text(def.introduction, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // 2. What Problem It Solves
        item {
            SectionHeader("What Problem It Solves")
            Spacer(Modifier.height(6.dp))
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Text(def.problemSolved, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }

        // 3. How It Works & Step-by-Step Summary
        item {
            SectionHeader("How It Works")
            Spacer(Modifier.height(6.dp))
            Text(def.howItWorks, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // 4. C++ Implementation
        item {
            SectionHeader("C++ Implementation", subtitle = "Synchronized with the Kotlin execution engine")
            Spacer(Modifier.height(6.dp))
            CodePanel(codeLines = def.cppCode, activeLine = -1)
        }

        // 5. Time & Space Complexity (Best, Average, Worst, Space)
        item {
            SectionHeader("Time & Space Complexity")
            Spacer(Modifier.height(6.dp))
            ComplexityTable(
                timeBest = def.timeBest,
                timeAverage = def.timeAverage,
                timeWorst = def.timeWorst,
                space = def.spaceComplexity
            )
        }

        // 6. Common Mistakes
        item {
            SectionHeader("Common Mistakes")
            Spacer(Modifier.height(6.dp))
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    def.commonMistakes.forEach { mistake ->
                        Text("• $mistake", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        // 7. Related Algorithms
        if (state.relatedAlgorithms.isNotEmpty()) {
            item {
                SectionHeader("Related Algorithms")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.relatedAlgorithms.forEach { rel ->
                        Surface(
                            modifier = Modifier.clickable { onOpenRelated(rel.id) },
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Text(
                                text = rel.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
