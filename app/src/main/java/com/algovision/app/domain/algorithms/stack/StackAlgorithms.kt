package com.algovision.app.domain.algorithms.stack

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.StackSnapshot
import com.algovision.app.domain.model.VisualizationEvent

object StackAlgorithms {

    enum class Operation {
        PUSH,
        POP,
        PEEK,
        IS_EMPTY,
        IS_FULL
    }

    fun execute(
        isArrayBacked: Boolean,
        operation: Operation,
        initialElements: List<Int>,
        capacity: Int = 5,
        valueArg: Int = 99
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val stack = initialElements.take(if (isArrayBacked) capacity else Int.MAX_VALUE).toMutableList()
        val addresses = mutableListOf<String>()

        fun syncLinkedMemory(highlightedAddr: String? = null) {
            if (isArrayBacked) return
            stack.forEachIndexed { idx, v ->
                val addr = addresses[idx]
                val nextAddr = if (idx > 0) addresses[idx - 1] else "NULL"
                recorder.putMemoryBlock(
                    MemoryBlock(
                        address = addr,
                        label = "StackNode($v)",
                        data = v.toString(),
                        nextAddress = nextAddr,
                        allocated = true,
                        highlighted = addr == highlightedAddr
                    )
                )
            }
        }

        if (!isArrayBacked) {
            stack.forEach { _ -> addresses.add(recorder.allocateAddress()) }
            syncLinkedMemory()
        }

        fun snap(
            highlightedIndex: Int? = null,
            overflow: Boolean = false,
            underflow: Boolean = false
        ) = StackSnapshot(
            isArrayBacked = isArrayBacked,
            capacity = if (isArrayBacked) capacity else maxOf(stack.size + 1, capacity),
            elements = stack.toList(),
            topIndex = stack.lastIndex,
            highlightedIndex = highlightedIndex,
            isOverflow = overflow,
            isUnderflow = underflow
        )

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${if (isArrayBacked) "Array" else "Linked"} Stack"),
            snapshot = snap(),
            variables = mapOf(
                "top" to stack.lastIndex.toString(),
                "size" to stack.size.toString(),
                (if (isArrayBacked) "capacity" else "head") to (if (isArrayBacked) capacity.toString() else (addresses.lastOrNull() ?: "NULL"))
            ),
            explanation = "Stack initialized with ${stack.size} element(s). Top index = ${stack.lastIndex}."
        )

        when (operation) {
            Operation.PUSH -> {
                if (isArrayBacked && stack.size >= capacity) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Overflow("Stack"),
                        snapshot = snap(overflow = true),
                        variables = mapOf("top" to stack.lastIndex.toString(), "capacity" to capacity.toString(), "error" to "OVERFLOW"),
                        explanation = "Stack Overflow! Array stack is full (top == capacity - 1 = ${capacity - 1}). Cannot push $valueArg."
                    )
                } else {
                    if (!isArrayBacked) {
                        val newAddr = recorder.allocateAddress()
                        addresses.add(newAddr)
                        stack.add(valueArg)
                        syncLinkedMemory(newAddr)
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.AllocateMemory(newAddr, valueArg.toString()),
                            snapshot = snap(highlightedIndex = stack.lastIndex),
                            variables = mapOf("newNode" to newAddr, "val" to valueArg.toString(), "top" to newAddr),
                            explanation = "Allocated node $valueArg at $newAddr, linked next to previous top, and updated top."
                        )
                    } else {
                        stack.add(valueArg)
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.InsertNode(valueArg.toString(), "top"),
                            snapshot = snap(highlightedIndex = stack.lastIndex),
                            variables = mapOf("top" to stack.lastIndex.toString(), "arr[top]" to valueArg.toString()),
                            explanation = "Incremented top to ${stack.lastIndex} and placed $valueArg at arr[${stack.lastIndex}]."
                        )
                    }
                }
            }

            Operation.POP -> {
                if (stack.isEmpty()) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Stack"),
                        snapshot = snap(underflow = true),
                        variables = mapOf("top" to "-1", "error" to "UNDERFLOW"),
                        explanation = "Stack Underflow! Stack is empty (top == -1). Nothing to pop."
                    )
                } else {
                    val popped = stack.removeAt(stack.lastIndex)
                    if (!isArrayBacked) {
                        val freedAddr = addresses.removeAt(addresses.lastIndex)
                        recorder.markMemoryDeallocated(freedAddr)
                        syncLinkedMemory()
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.DeallocateMemory(freedAddr, popped.toString()),
                            snapshot = snap(highlightedIndex = stack.lastIndex.takeIf { it >= 0 }),
                            variables = mapOf("popped" to popped.toString(), "freed" to freedAddr, "top" to (addresses.lastOrNull() ?: "NULL")),
                            explanation = "Popped $popped from top, moved top to ${addresses.lastOrNull() ?: "NULL"}, and freed $freedAddr."
                        )
                    } else {
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.DeleteNode(popped.toString(), "top"),
                            snapshot = snap(highlightedIndex = stack.lastIndex.takeIf { it >= 0 }),
                            variables = mapOf("popped" to popped.toString(), "top" to stack.lastIndex.toString()),
                            explanation = "Returned top element $popped and decremented top to ${stack.lastIndex}."
                        )
                    }
                }
            }

            Operation.PEEK -> {
                if (stack.isEmpty()) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Stack"),
                        snapshot = snap(underflow = true),
                        variables = mapOf("top" to "-1"),
                        explanation = "Stack is empty; peek() cannot read a top element."
                    )
                } else {
                    val topVal = stack.last()
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.VisitNode(topVal.toString()),
                        snapshot = snap(highlightedIndex = stack.lastIndex),
                        variables = mapOf("top" to stack.lastIndex.toString(), "peek" to topVal.toString()),
                        explanation = "Peeked at top element without removing it: $topVal."
                    )
                }
            }

            Operation.IS_EMPTY -> {
                val empty = stack.isEmpty()
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.Info("isEmpty() -> $empty"),
                    snapshot = snap(),
                    variables = mapOf("top" to stack.lastIndex.toString(), "isEmpty" to empty.toString()),
                    explanation = if (empty) "top == -1, so isEmpty() returns true." else "top == ${stack.lastIndex}, so isEmpty() returns false."
                )
            }

            Operation.IS_FULL -> {
                val full = isArrayBacked && stack.size >= capacity
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.Info("isFull() -> $full"),
                    snapshot = snap(),
                    variables = mapOf("size" to stack.size.toString(), "capacity" to capacity.toString(), "isFull" to full.toString()),
                    explanation = if (!isArrayBacked) "Linked-list stack grows dynamically until memory is exhausted."
                    else if (full) "size == capacity ($capacity), so isFull() returns true."
                    else "size (${stack.size}) < capacity ($capacity), so isFull() returns false."
                )
            }
        }

        return ExecutionResult(
            algorithmId = if (isArrayBacked) "stack_array" else "stack_linked",
            title = if (isArrayBacked) "Array Stack" else "Linked List Stack",
            cppCode = cppCodeFor(isArrayBacked, operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(isArrayBacked: Boolean, op: Operation): List<String> = when (op) {
        Operation.PUSH -> if (isArrayBacked) listOf(
            "void push(int x) {",
            "    if (top == CAPACITY - 1) { /* Stack Overflow */ return; }",
            "    top++;",
            "    arr[top] = x;",
            "}"
        ) else listOf(
            "void push(int x) {",
            "    Node* newNode = new Node(x);",
            "    newNode->next = top;",
            "    top = newNode;",
            "}"
        )
        Operation.POP -> if (isArrayBacked) listOf(
            "int pop() {",
            "    if (top == -1) { /* Stack Underflow */ return -1; }",
            "    int val = arr[top];",
            "    top--; return val;",
            "}"
        ) else listOf(
            "int pop() {",
            "    if (top == nullptr) { /* Stack Underflow */ return -1; }",
            "    Node* temp = top; int val = temp->data;",
            "    top = top->next; delete temp; return val;",
            "}"
        )
        Operation.PEEK -> listOf(
            "int peek() {",
            "    if (isEmpty()) return -1;",
            "    return topElement;",
            "}"
        )
        Operation.IS_EMPTY -> listOf(
            "bool isEmpty() {",
            "    return top == -1;",
            "}"
        )
        Operation.IS_FULL -> listOf(
            "bool isFull() {",
            "    return top == CAPACITY - 1;",
            "}"
        )
    }
}
