package com.algovision.app.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.algovision.app.domain.model.CallStackFrame
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.VariableState
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.StatusError
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.SurfaceElevated
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary

@Composable
fun ExecutionControlsBar(
    currentStepIndex: Int,
    totalSteps: Int,
    isPlaying: Boolean,
    speedMultiplier: Float,
    canStepBack: Boolean,
    canStepForward: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (totalSteps <= 1) 1f else currentStepIndex.toFloat() / (totalSteps - 1).toFloat()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${currentStepIndex + 1} / $totalSteps",
                    style = MonoValueStyle,
                    color = TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                        val selected = speedMultiplier == speed
                        FilterChip(
                            selected = selected,
                            onClick = { onSpeedChange(speed) },
                            label = {
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentPurpleDim,
                                selectedLabelColor = AccentPurple,
                                containerColor = BgPrimary,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BorderSubtle,
                                selectedBorderColor = AccentPurple
                            ),
                            modifier = Modifier.height(26.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = AccentPurple,
                trackColor = BgPrimary
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onReset) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "Reset", tint = TextSecondary)
                }
                IconButton(onClick = onPrevious, enabled = canStepBack) {
                    Icon(
                        Icons.Filled.SkipPrevious,
                        contentDescription = "Previous Step",
                        tint = if (canStepBack) TextPrimary else TextMuted
                    )
                }
                IconButton(
                    onClick = onPlayPause,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = AccentPurple,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }
                IconButton(onClick = onNext, enabled = canStepForward) {
                    Icon(
                        Icons.Filled.SkipNext,
                        contentDescription = "Next Step",
                        tint = if (canStepForward) TextPrimary else TextMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariableInspector(
    variables: List<VariableState>,
    modifier: Modifier = Modifier
) {
    AlgoVisionPanel(modifier = modifier.fillMaxWidth()) {
        Text("Variables", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        if (variables.isEmpty()) {
            Text("No active variables in this step.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                variables.forEach { v ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (v.changed) AccentCyanDim else BgPrimary,
                        border = BorderStroke(1.dp, if (v.changed) AccentCyan.copy(alpha = 0.5f) else BorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(v.name, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = v.value,
                                style = MonoValueStyle.copy(fontWeight = FontWeight.SemiBold),
                                color = if (v.changed) AccentCyan else TextPrimary
                            )
                            if (v.changed && v.previousValue != null && v.previousValue != v.value) {
                                Text(
                                    text = "was ${v.previousValue}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CallStackInspector(
    frames: List<CallStackFrame>,
    modifier: Modifier = Modifier
) {
    AlgoVisionPanel(modifier = modifier.fillMaxWidth()) {
        Text("Call Stack (Recursion)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        if (frames.isEmpty()) {
            Text("No active recursive calls.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                frames.asReversed().forEach { frame ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (frame.isActive) AccentPurpleDim else BgPrimary,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${"  ".repeat(frame.depth)}${frame.functionName}(${frame.arguments})",
                                style = MonoValueStyle,
                                color = if (frame.isActive) TextPrimary else TextSecondary
                            )
                            if (frame.returnValue != null) {
                                Text(
                                    text = "returned: ${frame.returnValue}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusSuccess
                                )
                            }
                        }
                        if (frame.isActive) {
                            StatusPill("ACTIVE", AccentPurple, SurfaceElevated)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryInspector(
    blocks: List<MemoryBlock>,
    modifier: Modifier = Modifier
) {
    AlgoVisionPanel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Memory Model", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            StatusPill("SIMULATED MEMORY ADDRESS", AccentCyan, AccentCyanDim)
        }
        Spacer(Modifier.height(8.dp))
        if (blocks.isEmpty()) {
            Text("No heap allocations for this structure.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                blocks.forEach { block ->
                    val borderColor = when {
                        !block.allocated -> StatusError.copy(alpha = 0.4f)
                        block.highlighted -> AccentPurple
                        else -> BorderSubtle
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        color = BgPrimary,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${block.address}  •  ${block.label}",
                                    style = MonoValueStyle,
                                    color = if (block.allocated) AccentCyan else StatusError
                                )
                                Text(
                                    text = if (block.allocated) "ALLOCATED" else "FREED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (block.allocated) StatusSuccess else StatusError
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            val ptrs = buildList {
                                block.prevAddress?.let { add("prev=$it") }
                                block.nextAddress?.let { add("next=$it") }
                                block.leftAddress?.let { add("left=$it") }
                                block.rightAddress?.let { add("right=$it") }
                            }.joinToString("  |  ")
                            Text(
                                text = "data=${block.data}${if (ptrs.isNotEmpty()) "  |  $ptrs" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
