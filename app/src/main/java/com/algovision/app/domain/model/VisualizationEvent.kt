package com.algovision.app.domain.model

sealed interface VisualizationEvent {
    val label: String

    data class CompareNodes(val first: String, val second: String) : VisualizationEvent {
        override val label: String = "Compare ($first, $second)"
    }

    data class SwapElements(val firstIndex: Int, val secondIndex: Int) : VisualizationEvent {
        override val label: String = "Swap [$firstIndex] ↔ [$secondIndex]"
    }

    data class InsertNode(val value: String, val target: String = "") : VisualizationEvent {
        override val label: String = "Insert $value"
    }

    data class DeleteNode(val value: String, val target: String = "") : VisualizationEvent {
        override val label: String = "Delete $value"
    }

    data class UpdatePointer(val pointerName: String, val targetAddress: String) : VisualizationEvent {
        override val label: String = "Pointer $pointerName → $targetAddress"
    }

    data class AllocateMemory(val address: String, val value: String) : VisualizationEvent {
        override val label: String = "Alloc $address ($value)"
    }

    data class DeallocateMemory(val address: String, val value: String) : VisualizationEvent {
        override val label: String = "Free $address ($value)"
    }

    data class RecursiveCall(val functionName: String, val args: String) : VisualizationEvent {
        override val label: String = "Call $functionName($args)"
    }

    data class ReturnFromCall(val functionName: String, val result: String) : VisualizationEvent {
        override val label: String = "Return $functionName → $result"
    }

    data class UpdateHeight(val nodeValue: String, val newHeight: Int) : VisualizationEvent {
        override val label: String = "Height($nodeValue) = $newHeight"
    }

    data class CalculateBalanceFactor(val nodeValue: String, val balanceFactor: Int) : VisualizationEvent {
        override val label: String = "BF($nodeValue) = $balanceFactor"
    }

    data class PerformRotation(val rotationType: String, val pivotValue: String) : VisualizationEvent {
        override val label: String = "$rotationType Rotation at $pivotValue"
    }

    data class VisitNode(val nodeLabel: String) : VisualizationEvent {
        override val label: String = "Visit $nodeLabel"
    }

    data class EnqueueElement(val value: String) : VisualizationEvent {
        override val label: String = "Enqueue $value"
    }

    data class DequeueElement(val value: String) : VisualizationEvent {
        override val label: String = "Dequeue $value"
    }

    data class HighlightRange(val low: Int, val high: Int) : VisualizationEvent {
        override val label: String = "Range [$low..$high]"
    }

    data class MarkSorted(val index: Int) : VisualizationEvent {
        override val label: String = "Sorted [$index]"
    }

    data class HashCompute(val key: Int, val bucket: Int) : VisualizationEvent {
        override val label: String = "hash($key) = $bucket"
    }

    data class CollisionDetected(val key: Int, val bucket: Int) : VisualizationEvent {
        override val label: String = "Collision at [$bucket] for $key"
    }

    data class SearchFound(val value: String, val location: String) : VisualizationEvent {
        override val label: String = "Found $value at $location"
    }

    data class SearchNotFound(val value: String) : VisualizationEvent {
        override val label: String = "$value Not Found"
    }

    data class Overflow(val structure: String) : VisualizationEvent {
        override val label: String = "$structure Overflow"
    }

    data class Underflow(val structure: String) : VisualizationEvent {
        override val label: String = "$structure Underflow"
    }

    data class Info(override val label: String) : VisualizationEvent
}
