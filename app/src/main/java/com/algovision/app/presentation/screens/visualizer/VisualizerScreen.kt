package com.algovision.app.presentation.screens.visualizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.CallStackInspector
import com.algovision.app.presentation.components.CodePanel
import com.algovision.app.presentation.components.EmptyStateView
import com.algovision.app.presentation.components.ExecutionControlsBar
import com.algovision.app.presentation.components.MemoryInspector
import com.algovision.app.presentation.components.StatusPill
import com.algovision.app.presentation.components.VariableInspector
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BgSecondary
import com.algovision.app.presentation.theme.CodeActiveLineBg
import com.algovision.app.presentation.theme.CodeTextStyle
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.VisualizerUiState

@Composable
fun VisualizerScreen(
    state: VisualizerUiState,
    showLineNumbers: Boolean = true,
    showSimulatedMemory: Boolean = true,
    onBack: (() -> Unit)? = null,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    val step = state.currentStep
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (showSimulatedMemory) listOf("Explain & Vars", "C++ Code", "Memory & Stack")
    else listOf("Explain & Vars", "C++ Code", "Call Stack")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // IDE Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                }
                Text(
                    text = state.title.ifEmpty { "Visualizer" },
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (step != null) {
                StatusPill(
                    text = step.event.label,
                    color = AccentCyan,
                    backgroundColor = AccentCyanDim
                )
            }
        }

        if (step == null) {
            Spacer(Modifier.height(24.dp))
            EmptyStateView(
                title = "No Execution Loaded",
                message = "Select an algorithm from Explore or run one in Playground."
            )
            return
        }

        Spacer(Modifier.height(8.dp))

        // Always-accessible Execution Controls
        ExecutionControlsBar(
            currentStepIndex = state.currentIndex,
            totalSteps = state.totalSteps,
            isPlaying = state.isPlaying,
            speedMultiplier = state.speedMultiplier,
            canStepBack = state.canStepBack,
            canStepForward = state.canStepForward,
            onPlayPause = onPlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            onReset = onReset,
            onSpeedChange = onSpeedChange
        )

        Spacer(Modifier.height(10.dp))

        // Scrollable Synchronized Three-Panel Workspace
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Panel B: Data Structure Canvas
            StructureCanvas(snapshot = step.structureSnapshot)

            // Active C++ Line Strip (always visible for instant sync)
            val activeCode = state.cppCode.getOrNull(step.codeLine - 1)?.trim() ?: ""
            if (activeCode.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CodeActiveLineBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("L${step.codeLine}", style = CodeTextStyle, color = AccentPurple)
                    Text(
                        text = activeCode,
                        style = CodeTextStyle,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Synchronized Inspector Tabs (Panel A & Panel C)
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = BgSecondary,
                contentColor = TextPrimary
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == idx) TextPrimary else TextSecondary
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Step Explanation", style = MaterialTheme.typography.labelLarge, color = AccentCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(step.explanation, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    VariableInspector(variables = step.variables)
                    if (step.callStack.isNotEmpty()) {
                        CallStackInspector(frames = step.callStack)
                    }
                }
                1 -> {
                    CodePanel(
                        codeLines = state.cppCode,
                        activeLine = step.codeLine,
                        showLineNumbers = showLineNumbers
                    )
                }
                2 -> {
                    CallStackInspector(frames = step.callStack)
                    if (showSimulatedMemory) {
                        MemoryInspector(blocks = step.memoryBlocks)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
