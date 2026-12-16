package com.algovision.app.presentation.screens.playground

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.algovision.app.domain.algorithms.avl.AvlAlgorithms
import com.algovision.app.domain.algorithms.bst.BstAlgorithms
import com.algovision.app.domain.algorithms.hashtable.HashTableAlgorithms
import com.algovision.app.domain.algorithms.heap.HeapAlgorithms
import com.algovision.app.domain.algorithms.linkedlist.LinkedListAlgorithms
import com.algovision.app.domain.algorithms.queue.QueueAlgorithms
import com.algovision.app.domain.algorithms.searching.SearchingAlgorithms
import com.algovision.app.domain.algorithms.sorting.SortingAlgorithms
import com.algovision.app.domain.algorithms.stack.StackAlgorithms
import com.algovision.app.domain.model.AlgorithmCategory
import com.algovision.app.presentation.components.AlgoVisionPanel
import com.algovision.app.presentation.components.ErrorBanner
import com.algovision.app.presentation.components.SectionHeader
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.PlaygroundUiState

@Composable
fun PlaygroundScreen(
    state: PlaygroundUiState,
    onSelectCategory: (AlgorithmCategory) -> Unit,
    onPrimaryInputChange: (String) -> Unit,
    onSecondaryArgChange: (String) -> Unit,
    onPositionArgChange: (String) -> Unit,
    onSelectOperation: (Int) -> Unit,
    onSelectVariant: (Int) -> Unit,
    onReset: () -> Unit,
    onRun: () -> Unit
) {
    val variantLabels = variantsFor(state.selectedCategory)
    val operationLabels = operationsFor(state.selectedCategory)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Algorithm Playground", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text(
            "Configure custom inputs and execute them directly on the AlgoVision engine.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        // Category selector
        SectionHeader("1. Structure or Algorithm")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AlgorithmCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentPurpleDim,
                        selectedLabelColor = AccentPurple,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        // Variant selector
        if (variantLabels.isNotEmpty()) {
            SectionHeader("2. Variant")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                variantLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = state.variantFlag == idx,
                        onClick = { onSelectVariant(idx) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentCyanDim,
                            selectedLabelColor = AccentCyan,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Operation selector
        if (operationLabels.isNotEmpty()) {
            SectionHeader(if (variantLabels.isNotEmpty()) "3. Operation / Algorithm" else "2. Operation / Algorithm")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                operationLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = state.selectedOperationIndex == idx,
                        onClick = { onSelectOperation(idx) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPurpleDim,
                            selectedLabelColor = AccentPurple,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Input fields
        AlgoVisionPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (state.selectedCategory == AlgorithmCategory.GRAPHS) "Edges (e.g. A-B, B-C:5, C-D)"
                else "Initial Elements (comma-separated, max 15)",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.primaryInput,
                onValueChange = onPrimaryInputChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPurple,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            if (needsSecondaryArg(state.selectedCategory)) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = when (state.selectedCategory) {
                        AlgorithmCategory.GRAPHS -> "Start Vertex"
                        AlgorithmCategory.SEARCHING -> "Search Target"
                        else -> "Value / Key Argument"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.secondaryArg,
                    onValueChange = onSecondaryArgChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            if (state.selectedCategory == AlgorithmCategory.LINKED_LISTS) {
                Spacer(Modifier.height(10.dp))
                Text("Position Index (0-based, for At-Position ops)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.positionArg,
                    onValueChange = onPositionArgChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        if (state.errorMessage != null) {
            ErrorBanner(state.errorMessage)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset", color = TextPrimary)
            }
            Button(
                onClick = onRun,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Run in Visualizer")
            }
        }

        Text(
            text = "Executes using the exact Kotlin execution engine and opens the synchronized 3-panel debugger.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

private fun variantsFor(category: AlgorithmCategory): List<String> = when (category) {
    AlgorithmCategory.LINKED_LISTS -> listOf("Singly", "Doubly", "Circular")
    AlgorithmCategory.STACKS -> listOf("Array Stack", "Linked Stack")
    AlgorithmCategory.QUEUES -> listOf("Array Queue", "Linked Queue", "Circular Queue")
    AlgorithmCategory.HEAPS -> listOf("Min Heap", "Max Heap")
    AlgorithmCategory.HASH_TABLES -> listOf("Separate Chaining", "Linear Probing")
    AlgorithmCategory.GRAPHS -> listOf("Undirected", "Directed")
    else -> emptyList()
}

private fun operationsFor(category: AlgorithmCategory): List<String> = when (category) {
    AlgorithmCategory.LINKED_LISTS -> LinkedListAlgorithms.Operation.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.BST -> BstAlgorithms.Operation.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.AVL -> AvlAlgorithms.Operation.entries.map { it.name.lowercase() }
    AlgorithmCategory.STACKS -> StackAlgorithms.Operation.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.QUEUES -> QueueAlgorithms.Operation.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.HEAPS -> HeapAlgorithms.Operation.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.HASH_TABLES -> HashTableAlgorithms.Operation.entries.map { it.name.lowercase() }
    AlgorithmCategory.GRAPHS -> listOf("BFS", "DFS")
    AlgorithmCategory.SORTING -> SortingAlgorithms.Algorithm.entries.map { it.name.lowercase().replace('_', ' ') }
    AlgorithmCategory.SEARCHING -> SearchingAlgorithms.Algorithm.entries.map { it.name.lowercase().replace('_', ' ') }
}

private fun needsSecondaryArg(category: AlgorithmCategory): Boolean =
    category != AlgorithmCategory.SORTING
