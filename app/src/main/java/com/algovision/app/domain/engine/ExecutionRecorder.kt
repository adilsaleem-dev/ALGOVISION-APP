package com.algovision.app.domain.engine

import com.algovision.app.domain.model.CallStackFrame
import com.algovision.app.domain.model.ExecutionStep
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot
import com.algovision.app.domain.model.VariableState
import com.algovision.app.domain.model.VisualizationEvent

/**
 * Pure Kotlin execution recorder used by all algorithm implementations
 * to emit immutable, synchronized ExecutionStep snapshots.
 */
class ExecutionRecorder {
    private val steps = mutableListOf<ExecutionStep>()
    private var previousVariables = emptyMap<String, String>()
    private val callStack = mutableListOf<CallStackFrame>()
    private var nextFrameId = 1
    private var nextAddressOffset = 0x1000
    private val memoryMap = linkedMapOf<String, MemoryBlock>()

    fun allocateAddress(): String {
        val address = "0x${nextAddressOffset.toString(16).uppercase()}"
        nextAddressOffset += 0x10
        return address
    }

    fun putMemoryBlock(block: MemoryBlock) {
        memoryMap[block.address] = block
    }

    fun markMemoryDeallocated(address: String) {
        val existing = memoryMap[address] ?: return
        memoryMap[address] = existing.copy(
            allocated = false,
            highlighted = false,
            label = "${existing.label} (freed)"
        )
    }

    fun setMemoryHighlight(highlightedAddresses: Set<String>) {
        memoryMap.keys.forEach { addr ->
            val block = memoryMap[addr] ?: return@forEach
            memoryMap[addr] = block.copy(highlighted = addr in highlightedAddresses)
        }
    }

    fun pushCall(functionName: String, arguments: String) {
        val updated = callStack.map { it.copy(isActive = false) }
        callStack.clear()
        callStack.addAll(updated)
        callStack.add(
            CallStackFrame(
                id = nextFrameId++,
                functionName = functionName,
                arguments = arguments,
                depth = callStack.size,
                isActive = true
            )
        )
    }

    fun popCall(returnValue: String? = null) {
        if (callStack.isEmpty()) return
        callStack.removeAt(callStack.lastIndex)
        if (callStack.isNotEmpty()) {
            val last = callStack.removeAt(callStack.lastIndex)
            callStack.add(last.copy(isActive = true, returnValue = returnValue))
        }
    }

    fun record(
        codeLine: Int,
        event: VisualizationEvent,
        snapshot: StructureSnapshot,
        variables: Map<String, String> = emptyMap(),
        explanation: String
    ) {
        val variableStates = variables.map { (name, value) ->
            val prev = previousVariables[name]
            VariableState(
                name = name,
                value = value,
                previousValue = prev,
                changed = prev != null && prev != value || (prev == null)
            )
        }
        previousVariables = variables

        steps.add(
            ExecutionStep(
                stepIndex = steps.size,
                codeLine = codeLine,
                event = event,
                structureSnapshot = snapshot,
                variables = variableStates,
                callStack = callStack.map { it.copy() },
                memoryBlocks = memoryMap.values.map { it.copy() },
                explanation = explanation
            )
        )
    }

    fun build(): List<ExecutionStep> = steps.toList()
}
