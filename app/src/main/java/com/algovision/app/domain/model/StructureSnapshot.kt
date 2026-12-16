package com.algovision.app.domain.model

sealed interface StructureSnapshot {

    data class LinkedListSnapshot(
        val variant: LinkedListVariant,
        val nodes: List<ListNodeSnapshot>,
        val headAddress: String?,
        val tailAddress: String?,
        val activePointerLabels: Map<String, String> = emptyMap(),
        val highlightedAddresses: Set<String> = emptySet(),
        val comparingAddresses: Set<String> = emptySet()
    ) : StructureSnapshot {
        enum class LinkedListVariant { SINGLY, DOUBLY, CIRCULAR }

        data class ListNodeSnapshot(
            val address: String,
            val value: Int,
            val nextAddress: String?,
            val prevAddress: String? = null
        )
    }

    data class TreeSnapshot(
        val nodes: List<TreeNodeSnapshot>,
        val rootId: Int?,
        val highlightedNodeIds: Set<Int> = emptySet(),
        val comparingNodeIds: Set<Int> = emptySet(),
        val rotatedNodeIds: Set<Int> = emptySet(),
        val traversalOrder: List<Int> = emptyList(),
        val showBalanceFactors: Boolean = false
    ) : StructureSnapshot {
        data class TreeNodeSnapshot(
            val id: Int,
            val value: Int,
            val leftId: Int?,
            val rightId: Int?,
            val parentId: Int?,
            val height: Int = 1,
            val balanceFactor: Int = 0,
            val address: String = ""
        )
    }

    data class StackSnapshot(
        val isArrayBacked: Boolean,
        val capacity: Int,
        val elements: List<Int>,
        val topIndex: Int,
        val highlightedIndex: Int? = null,
        val isOverflow: Boolean = false,
        val isUnderflow: Boolean = false
    ) : StructureSnapshot

    data class QueueSnapshot(
        val variant: QueueVariant,
        val capacity: Int,
        val slots: List<Int?>,
        val frontIndex: Int,
        val rearIndex: Int,
        val size: Int,
        val highlightedIndex: Int? = null,
        val isOverflow: Boolean = false,
        val isUnderflow: Boolean = false
    ) : StructureSnapshot {
        enum class QueueVariant { ARRAY, LINKED_LIST, CIRCULAR }
    }

    data class HeapSnapshot(
        val isMinHeap: Boolean,
        val elements: List<Int>,
        val comparingIndices: Set<Int> = emptySet(),
        val swappedIndices: Set<Int> = emptySet(),
        val highlightedIndex: Int? = null,
        val heapSize: Int = elements.size
    ) : StructureSnapshot

    data class HashTableSnapshot(
        val isSeparateChaining: Boolean,
        val tableSize: Int,
        val buckets: List<List<HashEntry>>,
        val linearSlots: List<ProbingSlot>,
        val highlightedBucket: Int? = null,
        val probingSequence: List<Int> = emptyList(),
        val collisionBucket: Int? = null
    ) : StructureSnapshot {
        data class HashEntry(val key: Int, val address: String)
        data class ProbingSlot(
            val index: Int,
            val key: Int? = null,
            val state: SlotState = SlotState.EMPTY
        )
        enum class SlotState { EMPTY, OCCUPIED, DELETED }
    }

    data class GraphSnapshot(
        val isDirected: Boolean,
        val isWeighted: Boolean,
        val vertices: List<String>,
        val edges: List<GraphEdge>,
        val visitedVertices: Set<String> = emptySet(),
        val activeVertex: String? = null,
        val activeEdge: Pair<String, String>? = null,
        val traversalOrder: List<String> = emptyList(),
        val frontier: List<String> = emptyList(),
        val frontierLabel: String = "Queue"
    ) : StructureSnapshot {
        data class GraphEdge(
            val from: String,
            val to: String,
            val weight: Int = 1
        )
    }

    data class ArraySnapshot(
        val elements: List<Int>,
        val comparingIndices: Set<Int> = emptySet(),
        val swappedIndices: Set<Int> = emptySet(),
        val sortedIndices: Set<Int> = emptySet(),
        val pivotIndex: Int? = null,
        val activeRange: IntRange? = null,
        val lowIndex: Int? = null,
        val highIndex: Int? = null,
        val midIndex: Int? = null,
        val foundIndex: Int? = null,
        val targetValue: Int? = null,
        val subArrayValues: List<Int> = emptyList()
    ) : StructureSnapshot
}
