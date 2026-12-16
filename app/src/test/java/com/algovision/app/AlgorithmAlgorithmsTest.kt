package com.algovision.app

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
import com.algovision.app.domain.model.StructureSnapshot.ArraySnapshot
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot.GraphEdge
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot
import com.algovision.app.domain.model.StructureSnapshot.HeapSnapshot
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.LinkedListVariant
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot.QueueVariant
import com.algovision.app.domain.model.StructureSnapshot.StackSnapshot
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot
import com.algovision.app.domain.model.VisualizationEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlgorithmAlgorithmsTest {

    @Test
    fun linkedList_handlesEmptyNullAndInvalidPosition() {
        val emptyDelete = LinkedListAlgorithms.execute(LinkedListVariant.SINGLY, LinkedListAlgorithms.Operation.DELETE_BEGIN, emptyList())
        assertTrue(emptyDelete.steps.any { it.event is VisualizationEvent.Underflow })

        val invalidPos = LinkedListAlgorithms.execute(LinkedListVariant.DOUBLY, LinkedListAlgorithms.Operation.INSERT_AT_POSITION, listOf(10, 20), valueArg = 5, positionArg = 99)
        assertTrue(invalidPos.steps.any { it.event is VisualizationEvent.Info && it.event.label.contains("Invalid") })

        val circular = LinkedListAlgorithms.execute(LinkedListVariant.CIRCULAR, LinkedListAlgorithms.Operation.INSERT_END, listOf(1, 2), valueArg = 3)
        val snap = circular.steps.last().structureSnapshot as LinkedListSnapshot
        assertEquals(listOf(1, 2, 3), snap.nodes.map { it.value })
        assertEquals(snap.headAddress, snap.nodes.last().nextAddress)
    }

    @Test
    fun bst_handlesLeafOneChildTwoChildDeletionAndDuplicates() {
        // Leaf deletion (20)
        val leafDel = BstAlgorithms.execute(BstAlgorithms.Operation.DELETE, listOf(50, 30, 70, 20), arg = 20)
        val leafSnap = leafDel.steps.last().structureSnapshot as TreeSnapshot
        assertFalse(leafSnap.nodes.any { it.value == 20 })

        // One-child deletion (30 has only 20)
        val oneChildDel = BstAlgorithms.execute(BstAlgorithms.Operation.DELETE, listOf(50, 30, 70, 20), arg = 30)
        val oneChildSnap = oneChildDel.steps.last().structureSnapshot as TreeSnapshot
        assertFalse(oneChildSnap.nodes.any { it.value == 30 })
        assertTrue(oneChildSnap.nodes.any { it.value == 20 })

        // Two-child deletion (30 has 20 and 40)
        val twoChildDel = BstAlgorithms.execute(BstAlgorithms.Operation.DELETE, listOf(50, 30, 70, 20, 40), arg = 30)
        val twoChildSnap = twoChildDel.steps.last().structureSnapshot as TreeSnapshot
        assertFalse(twoChildSnap.nodes.any { it.value == 30 })
        assertEquals(setOf(50, 40, 70, 20), twoChildSnap.nodes.map { it.value }.toSet())

        // Duplicate ignored
        val dupInsert = BstAlgorithms.execute(BstAlgorithms.Operation.INSERT, listOf(50, 30), arg = 30)
        val dupSnap = dupInsert.steps.last().structureSnapshot as TreeSnapshot
        assertEquals(2, dupSnap.nodes.size)
    }

    @Test
    fun avl_performsAllFourRotationsCorrectly() {
        // LL: 30, 20, insert 10 -> root becomes 20
        val ll = AvlAlgorithms.execute(AvlAlgorithms.Operation.INSERT, listOf(30, 20), arg = 10)
        assertTrue(ll.steps.any { it.event is VisualizationEvent.PerformRotation && (it.event as VisualizationEvent.PerformRotation).rotationType == "LL" })
        val llSnap = ll.steps.last().structureSnapshot as TreeSnapshot
        assertEquals(20, llSnap.nodes.first { it.id == llSnap.rootId }.value)

        // RR: 10, 20, insert 30 -> root becomes 20
        val rr = AvlAlgorithms.execute(AvlAlgorithms.Operation.INSERT, listOf(10, 20), arg = 30)
        assertTrue(rr.steps.any { it.event is VisualizationEvent.PerformRotation && (it.event as VisualizationEvent.PerformRotation).rotationType == "RR" })
        val rrSnap = rr.steps.last().structureSnapshot as TreeSnapshot
        assertEquals(20, rrSnap.nodes.first { it.id == rrSnap.rootId }.value)

        // LR: 30, 10, insert 20 -> root becomes 20
        val lr = AvlAlgorithms.execute(AvlAlgorithms.Operation.INSERT, listOf(30, 10), arg = 20)
        assertTrue(lr.steps.any { it.event is VisualizationEvent.PerformRotation && (it.event as VisualizationEvent.PerformRotation).rotationType.startsWith("LR") })
        val lrSnap = lr.steps.last().structureSnapshot as TreeSnapshot
        assertEquals(20, lrSnap.nodes.first { it.id == lrSnap.rootId }.value)

        // RL: 10, 30, insert 20 -> root becomes 20
        val rl = AvlAlgorithms.execute(AvlAlgorithms.Operation.INSERT, listOf(10, 30), arg = 20)
        assertTrue(rl.steps.any { it.event is VisualizationEvent.PerformRotation && (it.event as VisualizationEvent.PerformRotation).rotationType.startsWith("RL") })
        val rlSnap = rl.steps.last().structureSnapshot as TreeSnapshot
        assertEquals(20, rlSnap.nodes.first { it.id == rlSnap.rootId }.value)
    }

    @Test
    fun stack_handlesOverflowAndUnderflow() {
        val overflow = StackAlgorithms.execute(true, StackAlgorithms.Operation.PUSH, listOf(1, 2, 3, 4, 5), capacity = 5, valueArg = 6)
        assertTrue(overflow.steps.any { it.event is VisualizationEvent.Overflow })
        assertTrue((overflow.steps.last().structureSnapshot as StackSnapshot).isOverflow)

        val underflow = StackAlgorithms.execute(true, StackAlgorithms.Operation.POP, emptyList(), capacity = 5)
        assertTrue(underflow.steps.any { it.event is VisualizationEvent.Underflow })
        assertTrue((underflow.steps.last().structureSnapshot as StackSnapshot).isUnderflow)
    }

    @Test
    fun queue_handlesOverflowUnderflowAndCircularWrapAround() {
        val overflow = QueueAlgorithms.execute(QueueVariant.ARRAY, QueueAlgorithms.Operation.ENQUEUE, listOf(1, 2, 3), capacity = 3, valueArg = 4)
        assertTrue(overflow.steps.any { it.event is VisualizationEvent.Overflow })

        val underflow = QueueAlgorithms.execute(QueueVariant.CIRCULAR, QueueAlgorithms.Operation.DEQUEUE, emptyList(), capacity = 3)
        assertTrue(underflow.steps.any { it.event is VisualizationEvent.Underflow })

        val circular = QueueAlgorithms.execute(QueueVariant.CIRCULAR, QueueAlgorithms.Operation.ENQUEUE, listOf(10, 20), capacity = 3, valueArg = 30)
        val snap = circular.steps.last().structureSnapshot as QueueSnapshot
        assertEquals(3, snap.size)
        assertEquals(30, snap.slots[2])
    }

    @Test
    fun heap_maintainsMinAndMaxProperty() {
        val minRes = HeapAlgorithms.execute(isMinHeap = true, HeapAlgorithms.Operation.INSERT, listOf(10, 20, 30), valueArg = 5)
        val minSnap = minRes.steps.last().structureSnapshot as HeapSnapshot
        assertEquals(5, minSnap.elements.first())

        val maxSort = HeapAlgorithms.execute(isMinHeap = false, HeapAlgorithms.Operation.HEAP_SORT, listOf(4, 1, 9, -2, 7))
        val sortSnap = maxSort.steps.last().structureSnapshot as HeapSnapshot
        assertEquals(listOf(-2, 1, 4, 7, 9), sortSnap.elements)
    }

    @Test
    fun hashTable_handlesCollisionsAndTombstoneDeletes() {
        val chaining = HashTableAlgorithms.execute(true, HashTableAlgorithms.Operation.INSERT, listOf(7, 14), tableSize = 7, keyArg = 21)
        assertTrue(chaining.steps.any { it.event is VisualizationEvent.CollisionDetected })
        val cSnap = chaining.steps.last().structureSnapshot as HashTableSnapshot
        assertEquals(listOf(7, 14, 21), cSnap.buckets[0].map { it.key })

        val probingDel = HashTableAlgorithms.execute(false, HashTableAlgorithms.Operation.DELETE, listOf(7, 14), tableSize = 7, keyArg = 7)
        val pSnap = probingDel.steps.last().structureSnapshot as HashTableSnapshot
        assertEquals(HashTableSnapshot.SlotState.DELETED, pSnap.linearSlots[0].state)
    }

    @Test
    fun graph_handlesEmptyAndDisconnectedGraphs() {
        val emptyBfs = GraphAlgorithms.execute(GraphAlgorithms.TraversalType.BFS, false, false, emptyList(), emptyList(), "A")
        assertTrue(emptyBfs.steps.any { it.event is VisualizationEvent.Info && it.event.label.contains("Empty") })

        val disconnectedDfs = GraphAlgorithms.execute(
            GraphAlgorithms.TraversalType.DFS,
            isDirected = false,
            isWeighted = false,
            vertices = listOf("A", "B", "C", "D"),
            edges = listOf(GraphEdge("A", "B"), GraphEdge("C", "D")),
            startVertex = "A"
        )
        val gSnap = disconnectedDfs.steps.last().structureSnapshot as GraphSnapshot
        assertEquals(setOf("A", "B", "C", "D"), gSnap.visitedVertices)
    }

    @Test
    fun sorting_handlesEmptySingleDuplicatesNegativesSortedAndReverse() {
        val cases = listOf(
            emptyList(),
            listOf(42),
            listOf(5, -3, 5, 0, -10, 2),
            listOf(1, 2, 3, 4, 5),
            listOf(5, 4, 3, 2, 1)
        )
        for (algo in SortingAlgorithms.Algorithm.entries) {
            for (input in cases) {
                val res = SortingAlgorithms.execute(algo, input)
                val finalArr = (res.steps.last().structureSnapshot as ArraySnapshot).elements
                assertEquals("Failed for $algo on $input", input.sorted(), finalArr)
            }
        }
    }

    @Test
    fun searching_handlesFoundAndNotFound() {
        val linMiss = SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.LINEAR_SEARCH, listOf(3, 8, 1), target = 99)
        assertTrue(linMiss.steps.any { it.event is VisualizationEvent.SearchNotFound })

        val binFound = SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.BINARY_SEARCH, listOf(30, 10, 50, 20, 40), target = 40)
        assertTrue(binFound.steps.any { it.event is VisualizationEvent.SearchFound })

        val binMiss = SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.BINARY_SEARCH, listOf(1, 2, 3), target = -5)
        assertTrue(binMiss.steps.any { it.event is VisualizationEvent.SearchNotFound })
    }
}
