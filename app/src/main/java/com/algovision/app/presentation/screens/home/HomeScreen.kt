package com.algovision.app.presentation.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.algovision.app.domain.model.AlgorithmCategory
import com.algovision.app.presentation.components.AlgoVisionLogo
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.SectionHeader
import com.algovision.app.presentation.components.StatusPill
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.StatusSuccessDim
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.HomeUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenAlgorithm: (String) -> Unit,
    onLaunchVisualizer: (String) -> Unit,
    onSelectCategory: (AlgorithmCategory) -> Unit,
    onOpenExplore: () -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenProfile: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AlgoVisionLogo(size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("AlgoVision", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Offline C++ & DSA Debugger  •  adyy.c",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(onClick = onOpenProfile) {
                    Icon(Icons.Outlined.Person, contentDescription = "Profile", tint = TextSecondary)
                }
            }
        }

        // Quick Access
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenExplore,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                ) {
                    Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Library", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenPlayground,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Icon(Icons.Outlined.Terminal, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Playground", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
        }

        // Continue Learning (real Room data only)
        item {
            SectionHeader(title = "Continue Learning")
            Spacer(Modifier.height(8.dp))
            val recent = state.continueLearning
            if (recent == null) {
                AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("No topic opened yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Open any algorithm from the library to start tracking your progress offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenExplore,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text("Browse Algorithms", color = AccentPurple)
                    }
                }
            } else {
                AlgoVisionPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAlgorithm(recent.algorithmId) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill("LAST OPENED", AccentPurple, AccentPurpleDim)
                            Spacer(Modifier.height(6.dp))
                            Text(recent.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Opened ${recent.viewCount} time(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onLaunchVisualizer(recent.algorithmId) }) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = "Visualize", tint = AccentCyan)
                        }
                    }
                }
            }
        }

        // Daily DSA Challenge
        item {
            val challenge = state.dailyChallenge
            SectionHeader(title = "Daily DSA Challenge")
            Spacer(Modifier.height(8.dp))
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(challenge.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    StatusPill("TODAY", AccentCyan, AccentCyanDim)
                }
                Spacer(Modifier.height(6.dp))
                Text(challenge.prompt, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hint: ${challenge.hint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onLaunchVisualizer(challenge.algorithmId) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Outlined.Code, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Trace", color = AccentCyan, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Real Learning Progress
        item {
            SectionHeader(title = "Learning Activity")
            Spacer(Modifier.height(8.dp))
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricItem("Completed", "${state.completedCount}/${state.totalTopicsCount}", Modifier.weight(1f))
                    MetricItem("Bookmarks", state.bookmarkedCount.toString(), Modifier.weight(1f))
                    MetricItem("Quizzes", state.quizCount.toString(), Modifier.weight(1f))
                    MetricItem("Avg Score", state.averageQuizPercent?.let { "$it%" } ?: "—", Modifier.weight(1f))
                }
            }
        }

        // Recently Viewed
        if (state.recentlyViewed.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Viewed")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.recentlyViewed, key = { it.algorithmId }) { item ->
                        Surface(
                            modifier = Modifier
                                .width(200.dp)
                                .clickable { onOpenAlgorithm(item.algorithmId) },
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (item.isCompleted) "Completed" else "In progress",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.isCompleted) StatusSuccess else TextMuted
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Explore Categories
        item {
            SectionHeader(title = "Data Structures & Algorithms")
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlgorithmCategory.entries.forEach { cat ->
                    Surface(
                        modifier = Modifier.clickable { onSelectCategory(cat) },
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = cat.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MonoValueStyle, color = TextPrimary)
    }
}
