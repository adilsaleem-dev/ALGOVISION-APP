package com.algovision.app.presentation.screens.practice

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.algovision.app.data.local.PracticeMode
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.CodePanel
import com.algovision.app.presentation.components.StatusPill
import com.algovision.app.presentation.components.VariableInspector
import com.algovision.app.presentation.screens.visualizer.StructureCanvas
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.StatusError
import com.algovision.app.presentation.theme.StatusErrorDim
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.StatusSuccessDim
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.PracticeUiState

@Composable
fun PracticeScreen(
    state: PracticeUiState,
    onStartMode: (PracticeMode) -> Unit,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onExitMode: () -> Unit
) {
    val activeMode = state.selectedMode
    if (activeMode == null) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BgPrimary)
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Practice & Assessment", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Test conceptual understanding, trace paused execution steps, and analyze complexity.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            items(PracticeMode.entries) { mode ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartMode(mode) },
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(Modifier.height(3.dp))
                            Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusPill("START", AccentPurple, AccentPurpleDim)
                    }
                }
            }
        }
        return
    }

    if (state.isFinished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgPrimary)
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                StatusPill("ASSESSMENT COMPLETE", StatusSuccess, StatusSuccessDim)
                Spacer(Modifier.height(10.dp))
                Text(activeMode.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Score: ${state.score} / ${state.questions.size}",
                    style = MonoValueStyle,
                    color = AccentCyan
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your score has been saved locally to your profile history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onStartMode(activeMode) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text("Retry", color = TextPrimary)
                    }
                    Button(
                        onClick = onExitMode,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                    ) {
                        Text("All Modes")
                    }
                }
            }
        }
        return
    }

    val question = state.currentQuestion ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExitMode) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(activeMode.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            StatusPill("${state.currentIndex + 1} / ${state.questions.size}", AccentCyan, AccentCyanDim)
        }

        Text(question.prompt, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)

        if (question.codeSnippet.isNotEmpty()) {
            CodePanel(codeLines = question.codeSnippet, activeLine = -1)
        }

        if (question.executionPreview != null) {
            StructureCanvas(snapshot = question.executionPreview.structureSnapshot)
            VariableInspector(variables = question.executionPreview.variables)
        }

        question.options.forEachIndexed { idx, optionText ->
            val isSelected = state.selectedOption == idx
            val isCorrect = idx == question.correctIndex
            val bgColor = when {
                state.isSubmitted && isCorrect -> StatusSuccessDim
                state.isSubmitted && isSelected && !isCorrect -> StatusErrorDim
                isSelected -> AccentPurpleDim
                else -> SurfaceCard
            }
            val borderColor = when {
                state.isSubmitted && isCorrect -> StatusSuccess
                state.isSubmitted && isSelected && !isCorrect -> StatusError
                isSelected -> AccentPurple
                else -> BorderSubtle
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !state.isSubmitted) { onSelectOption(idx) },
                shape = RoundedCornerShape(8.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = optionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (state.isSubmitted) {
            AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
                val correct = state.selectedOption == question.correctIndex
                StatusPill(
                    text = if (correct) "CORRECT" else "INCORRECT",
                    color = if (correct) StatusSuccess else StatusError,
                    backgroundColor = if (correct) StatusSuccessDim else StatusErrorDim
                )
                Spacer(Modifier.height(6.dp))
                Text(question.explanation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text(if (state.currentIndex < state.questions.lastIndex) "Next Question" else "Finish Assessment")
            }
        } else {
            Button(
                onClick = onSubmit,
                enabled = state.selectedOption != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text("Submit Answer")
            }
        }
    }
}
