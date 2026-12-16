package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.algovision.app.domain.algorithms.avl.AvlAlgorithms
import com.algovision.app.domain.algorithms.bst.BstAlgorithms
import com.algovision.app.domain.algorithms.graph.GraphAlgorithms
import com.algovision.app.domain.algorithms.hashtable.HashTableAlgorithms
import com.algovision.app.domain.algorithms.heap.HeapAlgorithms
import com.algovision.app.domain.algorithms.linkedlist.LinkedListAlgorithms
import com.algovision.app.domain.algorithms.queue.QueueAlgorithms
import com.algovision.app.domain.algorithms.searching.SearchingAlgorithms
import com.algovision.app.domain.algorithms.sorting.SortingAlgorithms
import com.algovision.app.domain.algorithms.stack.StackAlgorithms
import com.algovision.app.domain.model.AlgorithmCategory
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot.GraphEdge
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.LinkedListVariant
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot.QueueVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlaygroundUiState(
    val selectedCategory: AlgorithmCategory = AlgorithmCategory.SORTING,
    val primaryInput: String = "38, 27, 43, 3, 9, 82, 10",
    val secondaryArg: String = "25",
    val positionArg: String = "1",
    val selectedOperationIndex: Int = 0,
    val variantFlag: Int = 0,
    val errorMessage: String? = null
)

class PlaygroundViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PlaygroundUiState())
    val uiState: StateFlow<PlaygroundUiState> = _uiState.asStateFlow()

    fun selectCategory(category: AlgorithmCategory) {
        val defaultPrimary = when (category) {
            AlgorithmCategory.LINKED_LISTS -> "10, 20, 30, 40"
            AlgorithmCategory.BST -> "50, 30, 70, 20, 40, 60"
            AlgorithmCategory.AVL -> "30, 20"
            AlgorithmCategory.STACKS -> "10, 20, 30"
            AlgorithmCategory.QUEUES -> "10, 20, 30"
            AlgorithmCategory.HEAPS -> "15, 30, 20, 40, 50"
            AlgorithmCategory.HASH_TABLES -> "10, 17, 24, 5"
            AlgorithmCategory.GRAPHS -> "A-B, A-C, B-D, C-E, D-E"
            AlgorithmCategory.SORTING -> "38, 27, 43, 3, 9, 82, 10"
            AlgorithmCategory.SEARCHING -> "3, 9, 14, 21, 27, 35, 42"
        }
        val defaultArg = when (category) {
            AlgorithmCategory.AVL -> "10"
            AlgorithmCategory.GRAPHS -> "A"
            AlgorithmCategory.SEARCHING -> "27"
            else -> "25"
        }
        _uiState.value = PlaygroundUiState(
            selectedCategory = category,
            primaryInput = defaultPrimary,
            secondaryArg = defaultArg,
            positionArg = "1",
            selectedOperationIndex = 0,
            variantFlag = 0,
            errorMessage = null
        )
    }

    fun updatePrimaryInput(value: String) {
        _uiState.update { it.copy(primaryInput = value, errorMessage = null) }
    }

    fun updateSecondaryArg(value: String) {
        _uiState.update { it.copy(secondaryArg = value, errorMessage = null) }
    }

    fun updatePositionArg(value: String) {
        _uiState.update { it.copy(positionArg = value, errorMessage = null) }
    }

    fun selectOperation(index: Int) {
        _uiState.update { it.copy(selectedOperationIndex = index, errorMessage = null) }
    }

    fun selectVariant(flag: Int) {
        _uiState.update { it.copy(variantFlag = flag, errorMessage = null) }
    }

    fun resetInputs() {
        selectCategory(_uiState.value.selectedCategory)
    }

    fun execute(): ExecutionResult? {
        val state = _uiState.value
        return when (state.selectedCategory) {
            AlgorithmCategory.GRAPHS -> executeGraph(state)
            else -> executeNumeric(state)
        }
    }

    private fun parseIntList(raw: String, allowEmpty: Boolean = false): List<Int>? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return if (allowEmpty) emptyList() else null
        }
        val parts = trimmed.split(",", " ").map { it.trim() }.filter { it.isNotEmpty() }
        val parsed = parts.mapNotNull { it.toIntOrNull() }
        if (parsed.size != parts.size || parsed.size > 15) return null
        return parsed
    }

    private fun executeGraph(state: PlaygroundUiState): ExecutionResult? {
        val raw = state.primaryInput.trim()
        if (raw.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Enter edges such as A-B, A-C, B-D") }
            return null
        }
        val tokens = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val edges = mutableListOf<GraphEdge>()
        val vertexSet = linkedSetOf<String>()

        for (t in tokens) {
            val parts = t.split("-", ">").map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.size < 2) {
                _uiState.update { it.copy(errorMessage = "Invalid edge '$t'. Use format A-B or A-B:weight") }
                return null
            }
            val from = parts[0].uppercase()
            val toPart = parts[1].split(":")
            val to = toPart[0].trim().uppercase()
            val weight = if (toPart.size > 1) toPart[1].trim().toIntOrNull() ?: 1 else 1
            vertexSet.add(from)
            vertexSet.add(to)
            edges.add(GraphEdge(from, to, weight))
        }

        val vertices = vertexSet.toList()
        val start = state.secondaryArg.trim().uppercase().ifEmpty { vertices.first() }
        if (start !in vertexSet) {
            _uiState.update { it.copy(errorMessage = "Start vertex '$start' is not in the graph (${vertices.joinToString()}).") }
            return null
        }

        val traversal = if (state.selectedOperationIndex == 0) GraphAlgorithms.TraversalType.BFS else GraphAlgorithms.TraversalType.DFS
        val isDirected = state.variantFlag == 1
        val isWeighted = edges.any { it.weight != 1 }

        return GraphAlgorithms.execute(
            traversalType = traversal,
            isDirected = isDirected,
            isWeighted = isWeighted,
            vertices = vertices,
            edges = edges,
            startVertex = start
        )
    }

    private fun executeNumeric(state: PlaygroundUiState): ExecutionResult? {
        val allowEmpty = state.selectedCategory in setOf(
            AlgorithmCategory.LINKED_LISTS,
            AlgorithmCategory.BST,
            AlgorithmCategory.AVL,
            AlgorithmCategory.STACKS,
            AlgorithmCategory.QUEUES,
            AlgorithmCategory.HASH_TABLES
        )
        val nums = parseIntList(state.primaryInput, allowEmpty = allowEmpty)
        if (nums == null) {
            _uiState.update { it.copy(errorMessage = "Enter up to 15 comma-separated integers (e.g. 10, 20, 30).") }
            return null
        }

        val arg = state.secondaryArg.trim().toIntOrNull()
        val pos = state.positionArg.trim().toIntOrNull() ?: 0

        return when (state.selectedCategory) {
            AlgorithmCategory.LINKED_LISTS -> {
                val variant = LinkedListVariant.entries.getOrElse(state.variantFlag) { LinkedListVariant.SINGLY }
                val op = LinkedListAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { LinkedListAlgorithms.Operation.INSERT_END }
                val needsArg = op in setOf(
                    LinkedListAlgorithms.Operation.INSERT_BEGIN,
                    LinkedListAlgorithms.Operation.INSERT_END,
                    LinkedListAlgorithms.Operation.INSERT_AT_POSITION,
                    LinkedListAlgorithms.Operation.SEARCH
                )
                if (needsArg && arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer value argument.") }
                    return null
                }
                LinkedListAlgorithms.execute(variant, op, nums, valueArg = arg ?: 0, positionArg = pos)
            }

            AlgorithmCategory.BST -> {
                val op = BstAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { BstAlgorithms.Operation.INSERT }
                val needsArg = op in setOf(BstAlgorithms.Operation.INSERT, BstAlgorithms.Operation.SEARCH, BstAlgorithms.Operation.DELETE)
                if (needsArg && arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer key for BST ${op.name.lowercase()}.") }
                    return null
                }
                BstAlgorithms.execute(op, nums, arg = arg ?: 0)
            }

            AlgorithmCategory.AVL -> {
                val op = AvlAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { AvlAlgorithms.Operation.INSERT }
                if (arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer key to ${op.name.lowercase()}.") }
                    return null
                }
                AvlAlgorithms.execute(op, nums, arg = arg)
            }

            AlgorithmCategory.STACKS -> {
                val op = StackAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { StackAlgorithms.Operation.PUSH }
                if (op == StackAlgorithms.Operation.PUSH && arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer to push.") }
                    return null
                }
                StackAlgorithms.execute(isArrayBacked = state.variantFlag == 0, operation = op, initialElements = nums, capacity = 5, valueArg = arg ?: 0)
            }

            AlgorithmCategory.QUEUES -> {
                val variant = QueueVariant.entries.getOrElse(state.variantFlag) { QueueVariant.ARRAY }
                val op = QueueAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { QueueAlgorithms.Operation.ENQUEUE }
                if (op == QueueAlgorithms.Operation.ENQUEUE && arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer to enqueue.") }
                    return null
                }
                QueueAlgorithms.execute(variant = variant, operation = op, initialElements = nums, capacity = 5, valueArg = arg ?: 0)
            }

            AlgorithmCategory.HEAPS -> {
                val op = HeapAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { HeapAlgorithms.Operation.INSERT }
                if (op == HeapAlgorithms.Operation.INSERT && arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer to insert into the heap.") }
                    return null
                }
                HeapAlgorithms.execute(isMinHeap = state.variantFlag == 0, operation = op, initialElements = nums, valueArg = arg ?: 0)
            }

            AlgorithmCategory.HASH_TABLES -> {
                val op = HashTableAlgorithms.Operation.entries.getOrElse(state.selectedOperationIndex) { HashTableAlgorithms.Operation.INSERT }
                if (arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter a valid integer key.") }
                    return null
                }
                HashTableAlgorithms.execute(isSeparateChaining = state.variantFlag == 0, operation = op, initialKeys = nums, tableSize = 7, keyArg = arg)
            }

            AlgorithmCategory.SORTING -> {
                if (nums.isEmpty()) {
                    _uiState.update { it.copy(errorMessage = "Enter at least 1 integer to sort.") }
                    return null
                }
                val algo = SortingAlgorithms.Algorithm.entries.getOrElse(state.selectedOperationIndex) { SortingAlgorithms.Algorithm.BUBBLE_SORT }
                SortingAlgorithms.execute(algo, nums)
            }

            AlgorithmCategory.SEARCHING -> {
                if (nums.isEmpty() || arg == null) {
                    _uiState.update { it.copy(errorMessage = "Enter an array and a valid integer target.") }
                    return null
                }
                val algo = SearchingAlgorithms.Algorithm.entries.getOrElse(state.selectedOperationIndex) { SearchingAlgorithms.Algorithm.BINARY_SEARCH }
                SearchingAlgorithms.execute(algo, nums, target = arg)
            }

            AlgorithmCategory.GRAPHS -> null
        }
    }
}
