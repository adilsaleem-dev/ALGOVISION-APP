package com.algovision.app.domain.model

data class ExecutionStep(
    val stepIndex: Int,
    val codeLine: Int,
    val event: VisualizationEvent,
    val structureSnapshot: StructureSnapshot,
    val variables: List<VariableState>,
    val callStack: List<CallStackFrame>,
    val memoryBlocks: List<MemoryBlock>,
    val explanation: String
)

data class ExecutionResult(
    val algorithmId: String,
    val title: String,
    val cppCode: List<String>,
    val steps: List<ExecutionStep>
)

data class AlgorithmDefinition(
    val id: String,
    val title: String,
    val category: AlgorithmCategory,
    val shortSummary: String,
    val introduction: String,
    val problemSolved: String,
    val howItWorks: String,
    val cppCode: List<String>,
    val timeBest: String,
    val timeAverage: String,
    val timeWorst: String,
    val spaceComplexity: String,
    val commonMistakes: List<String>,
    val relatedIds: List<String>,
    val supportsPlayground: Boolean = true
)
