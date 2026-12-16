package com.algovision.app.domain.model

data class VariableState(
    val name: String,
    val value: String,
    val previousValue: String? = null,
    val changed: Boolean = false
)

data class CallStackFrame(
    val id: Int,
    val functionName: String,
    val arguments: String,
    val depth: Int,
    val isActive: Boolean = true,
    val returnValue: String? = null
)

data class MemoryBlock(
    val address: String,
    val label: String,
    val data: String,
    val nextAddress: String? = null,
    val prevAddress: String? = null,
    val leftAddress: String? = null,
    val rightAddress: String? = null,
    val allocated: Boolean = true,
    val highlighted: Boolean = false
)
