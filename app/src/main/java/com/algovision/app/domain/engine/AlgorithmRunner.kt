package com.algovision.app.domain.engine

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
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot.GraphEdge
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.LinkedListVariant
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot.QueueVariant

object AlgorithmRunner {

    fun runDefault(algorithmId: String): ExecutionResult = when (algorithmId) {
        // Linked Lists
        "ll_singly_insert" -> LinkedListAlgorithms.execute(LinkedListVariant.SINGLY, LinkedListAlgorithms.Operation.INSERT_END, listOf(10, 20, 30), valueArg = 40)
        "ll_singly_delete" -> LinkedListAlgorithms.execute(LinkedListVariant.SINGLY, LinkedListAlgorithms.Operation.DELETE_AT_POSITION, listOf(10, 20, 30, 40), positionArg = 1)
        "ll_singly_reverse" -> LinkedListAlgorithms.execute(LinkedListVariant.SINGLY, LinkedListAlgorithms.Operation.REVERSE, listOf(10, 20, 30, 40))
        "ll_doubly_insert" -> LinkedListAlgorithms.execute(LinkedListVariant.DOUBLY, LinkedListAlgorithms.Operation.INSERT_AT_POSITION, listOf(12, 24, 36), valueArg = 30, positionArg = 2)
        "ll_circular_traverse" -> LinkedListAlgorithms.execute(LinkedListVariant.CIRCULAR, LinkedListAlgorithms.Operation.TRAVERSE, listOf(5, 15, 25, 35))

        // BST
        "bst_insert" -> BstAlgorithms.execute(BstAlgorithms.Operation.INSERT, listOf(50, 30, 70, 20, 40, 60), arg = 65)
        "bst_search" -> BstAlgorithms.execute(BstAlgorithms.Operation.SEARCH, listOf(50, 30, 70, 20, 40, 60, 80), arg = 40)
        "bst_delete" -> BstAlgorithms.execute(BstAlgorithms.Operation.DELETE, listOf(50, 30, 70, 20, 40, 60, 80), arg = 30)
        "bst_inorder" -> BstAlgorithms.execute(BstAlgorithms.Operation.INORDER, listOf(50, 30, 70, 20, 40, 60, 80))
        "bst_preorder" -> BstAlgorithms.execute(BstAlgorithms.Operation.PREORDER, listOf(50, 30, 70, 20, 40, 60, 80))
        "bst_postorder" -> BstAlgorithms.execute(BstAlgorithms.Operation.POSTORDER, listOf(50, 30, 70, 20, 40, 60, 80))
        "bst_level_order" -> BstAlgorithms.execute(BstAlgorithms.Operation.LEVEL_ORDER, listOf(50, 30, 70, 20, 40, 60, 80))
        "bst_height" -> BstAlgorithms.execute(BstAlgorithms.Operation.HEIGHT, listOf(50, 30, 70, 20, 40, 10))
        "bst_diameter" -> BstAlgorithms.execute(BstAlgorithms.Operation.DIAMETER, listOf(50, 30, 70, 20, 40, 10, 45))

        // AVL
        "avl_insert" -> AvlAlgorithms.execute(AvlAlgorithms.Operation.INSERT, listOf(30, 20), arg = 10)
        "avl_delete" -> AvlAlgorithms.execute(AvlAlgorithms.Operation.DELETE, listOf(40, 20, 60, 10, 30, 50, 70), arg = 10)

        // Stacks
        "stack_array" -> StackAlgorithms.execute(isArrayBacked = true, StackAlgorithms.Operation.PUSH, listOf(10, 20, 30), capacity = 5, valueArg = 40)
        "stack_linked" -> StackAlgorithms.execute(isArrayBacked = false, StackAlgorithms.Operation.POP, listOf(10, 20, 30), capacity = 5)

        // Queues
        "queue_array" -> QueueAlgorithms.execute(QueueVariant.ARRAY, QueueAlgorithms.Operation.ENQUEUE, listOf(10, 20, 30), capacity = 5, valueArg = 40)
        "queue_linked" -> QueueAlgorithms.execute(QueueVariant.LINKED_LIST, QueueAlgorithms.Operation.DEQUEUE, listOf(10, 20, 30), capacity = 5)
        "queue_circular" -> QueueAlgorithms.execute(QueueVariant.CIRCULAR, QueueAlgorithms.Operation.ENQUEUE, listOf(10, 20, 30, 40), capacity = 5, valueArg = 50)

        // Heaps
        "heap_min" -> HeapAlgorithms.execute(isMinHeap = true, HeapAlgorithms.Operation.INSERT, listOf(10, 20, 15, 30, 40), valueArg = 5)
        "heap_max" -> HeapAlgorithms.execute(isMinHeap = false, HeapAlgorithms.Operation.DELETE_ROOT, listOf(50, 30, 40, 10, 20))
        "heap_build" -> HeapAlgorithms.execute(isMinHeap = true, HeapAlgorithms.Operation.BUILD_HEAP, listOf(40, 10, 30, 50, 20, 5))

        // Hash Tables
        "hash_chaining" -> HashTableAlgorithms.execute(isSeparateChaining = true, HashTableAlgorithms.Operation.INSERT, listOf(10, 17, 24, 5, 12), tableSize = 7, keyArg = 31)
        "hash_linear_probing" -> HashTableAlgorithms.execute(isSeparateChaining = false, HashTableAlgorithms.Operation.INSERT, listOf(10, 17, 3, 11), tableSize = 7, keyArg = 24)

        // Graphs
        "graph_bfs" -> GraphAlgorithms.execute(
            traversalType = GraphAlgorithms.TraversalType.BFS,
            isDirected = false,
            isWeighted = false,
            vertices = listOf("A", "B", "C", "D", "E", "F"),
            edges = listOf(
                GraphEdge("A", "B"), GraphEdge("A", "C"),
                GraphEdge("B", "D"), GraphEdge("C", "E"),
                GraphEdge("D", "E"), GraphEdge("E", "F")
            ),
            startVertex = "A"
        )
        "graph_dfs" -> GraphAlgorithms.execute(
            traversalType = GraphAlgorithms.TraversalType.DFS,
            isDirected = true,
            isWeighted = true,
            vertices = listOf("A", "B", "C", "D", "E"),
            edges = listOf(
                GraphEdge("A", "B", 4), GraphEdge("A", "C", 2),
                GraphEdge("B", "D", 5), GraphEdge("C", "D", 1),
                GraphEdge("D", "E", 3)
            ),
            startVertex = "A"
        )

        // Sorting
        "bubble_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.BUBBLE_SORT, listOf(38, 27, 43, 3, 9, 82, 10))
        "selection_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.SELECTION_SORT, listOf(64, 25, 12, 22, 11))
        "insertion_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.INSERTION_SORT, listOf(12, 11, 13, 5, 6))
        "merge_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.MERGE_SORT, listOf(38, 27, 43, 3, 9, 82, 10))
        "quick_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.QUICK_SORT, listOf(10, 80, 30, 90, 40, 50, 70))
        "heap_sort" -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.HEAP_SORT, listOf(12, 11, 13, 5, 6, 7))

        // Searching
        "linear_search" -> SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.LINEAR_SEARCH, listOf(14, 33, 27, 10, 35, 19, 42), target = 35)
        "binary_search" -> SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.BINARY_SEARCH, listOf(3, 9, 14, 21, 27, 35, 42, 58), target = 27)

        else -> SortingAlgorithms.execute(SortingAlgorithms.Algorithm.BUBBLE_SORT, listOf(38, 27, 43, 3, 9, 82, 10))
    }
}
