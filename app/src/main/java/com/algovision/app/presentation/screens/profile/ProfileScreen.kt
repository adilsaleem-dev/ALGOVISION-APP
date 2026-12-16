package com.algovision.app.presentation.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.EmptyStateView
import com.algovision.app.presentation.components.SectionHeader
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.StatusError
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.ProfileUiState

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onOpenAlgorithm: (String) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onShowMemoryChange: (Boolean) -> Unit,
    onShowLineNumbersChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text("Offline local progress stored in Room database", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        // Local Stats
        item {
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Completed Topics", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text("${state.completedTopics.size} / ${state.totalCatalogTopics}", style = MonoValueStyle, color = StatusSuccess)
                    }
                    Column {
                        Text("Bookmarked", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(state.bookmarkedTopics.size.toString(), style = MonoValueStyle, color = AccentCyan)
                    }
                    Column {
                        Text("Quiz Attempts", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(state.quizHistory.size.toString(), style = MonoValueStyle, color = TextPrimary)
                    }
                }
            }
        }

        // App Settings
        item {
            SectionHeader("Debugger Settings")
            Spacer(Modifier.height(8.dp))
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                Text("Default Playback Speed", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                        FilterChip(
                            selected = state.preferences.defaultSpeedMultiplier == speed,
                            onClick = { onSpeedChange(speed) },
                            label = { Text("${speed}x") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentPurpleDim,
                                selectedLabelColor = AccentPurple,
                                containerColor = BgPrimary,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Show C++ Line Numbers",
                    checked = state.preferences.showLineNumbers,
                    onCheckedChange = onShowLineNumbersChange
                )
                SettingToggleRow(
                    title = "Show Simulated Memory Inspector",
                    checked = state.preferences.showSimulatedMemory,
                    onCheckedChange = onShowMemoryChange
                )
            }
        }

        // Bookmarked Algorithms
        item {
            SectionHeader("Bookmarked Algorithms")
        }
        if (state.bookmarkedTopics.isEmpty()) {
            item {
                EmptyStateView("No Bookmarks", "Bookmark algorithms from any learning page for quick access.")
            }
        } else {
            items(state.bookmarkedTopics, key = { "bm_${it.algorithmId}" }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAlgorithm(item.algorithmId) },
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(item.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // Quiz History
        item {
            SectionHeader("Quiz History")
        }
        if (state.quizHistory.isEmpty()) {
            item {
                EmptyStateView("No Quiz Attempts", "Complete an assessment in the Practice tab to record your score.")
            }
        } else {
            items(state.quizHistory.take(10), key = { it.id }) { q ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(q.mode, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("${q.score} / ${q.totalQuestions}", style = MonoValueStyle, color = AccentCyan)
                    }
                }
            }
        }

        // Reset Progress
        item {
            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f))
            ) {
                Text("Reset Local Learning Progress", color = StatusError)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = SurfaceCard,
            title = { Text("Reset Local Progress?", color = TextPrimary) },
            text = { Text("This clears all recently viewed topics, bookmarks, completed topics, and quiz scores.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                }) {
                    Text("Reset", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = TextPrimary, checkedTrackColor = AccentPurple)
        )
    }
}
