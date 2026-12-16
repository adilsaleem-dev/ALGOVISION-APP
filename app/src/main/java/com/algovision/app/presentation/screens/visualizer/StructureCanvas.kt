package com.algovision.app.presentation.screens.visualizer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.algovision.app.domain.model.StructureSnapshot
import com.algovision.app.domain.model.StructureSnapshot.ArraySnapshot
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot
import com.algovision.app.domain.model.StructureSnapshot.HeapSnapshot
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.LinkedListVariant
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot
import com.algovision.app.domain.model.StructureSnapshot.StackSnapshot
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot
import com.algovision.app.presentation.components.ErrorBanner
import com.algovision.app.presentation.components.StatusPill
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentCyanDim
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.StatusCompare
import com.algovision.app.presentation.theme.StatusError
import com.algovision.app.presentation.theme.StatusSuccess
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StructureCanvas(
    snapshot: StructureSnapshot,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = BgPrimary,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            when (snapshot) {
                is LinkedListSnapshot -> LinkedListCanvas(snapshot)
                is TreeSnapshot -> TreeCanvas(snapshot)
                is StackSnapshot -> StackCanvas(snapshot)
                is QueueSnapshot -> QueueCanvas(snapshot)
                is HeapSnapshot -> HeapCanvas(snapshot)
                is HashTableSnapshot -> HashTableCanvas(snapshot)
                is GraphSnapshot -> GraphCanvas(snapshot)
                is ArraySnapshot -> ArrayCanvas(snapshot)
            }
        }
    }
}

@Composable
private fun LinkedListCanvas(snapshot: LinkedListSnapshot) {
    val textMeasurer = rememberTextMeasurer()
    if (snapshot.nodes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("head → NULL (Empty List)", style = MonoValueStyle, color = TextSecondary)
        }
        return
    }

    val nodeWidth = 104.dp
    val spacing = 36.dp
    val totalWidth = (nodeWidth + spacing) * snapshot.nodes.size + 80.dp

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .height(175.dp)
            ) {
                val boxW = 104.dp.toPx()
                val boxH = 56.dp.toPx()
                val gap = 36.dp.toPx()
                val startX = 16.dp.toPx()
                val topY = 48.dp.toPx()

                snapshot.nodes.forEachIndexed { index, node ->
                    val x = startX + index * (boxW + gap)
                    val isHighlighted = node.address in snapshot.highlightedAddresses
                    val isComparing = node.address in snapshot.comparingAddresses
                    val strokeColor = when {
                        isComparing -> StatusCompare
                        isHighlighted -> AccentPurple
                        else -> BorderSubtle
                    }

                    // Pointer labels above node
                    val labels = buildList {
                        if (node.address == snapshot.headAddress) add("head")
                        if (node.address == snapshot.tailAddress) add("tail")
                        snapshot.activePointerLabels.forEach { (name, addr) ->
                            if (addr == node.address && name !in this) add(name)
                        }
                    }
                    if (labels.isNotEmpty()) {
                        drawCenteredText(
                            textMeasurer,
                            labels.joinToString("/"),
                            Offset(x + boxW / 2f, topY - 18.dp.toPx()),
                            AccentCyan,
                            11.sp
                        )
                    }

                    // Node box
                    drawRect(
                        color = if (isHighlighted) AccentPurpleDim else SurfaceCard,
                        topLeft = Offset(x, topY),
                        size = Size(boxW, boxH)
                    )
                    drawRect(
                        color = strokeColor,
                        topLeft = Offset(x, topY),
                        size = Size(boxW, boxH),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Value & simulated address
                    drawCenteredText(
                        textMeasurer,
                        node.value.toString(),
                        Offset(x + boxW / 2f, topY + 20.dp.toPx()),
                        TextPrimary,
                        15.sp,
                        FontWeight.Bold
                    )
                    drawCenteredText(
                        textMeasurer,
                        node.address,
                        Offset(x + boxW / 2f, topY + 41.dp.toPx()),
                        TextMuted,
                        10.sp
                    )

                    // Arrow to next
                    if (index < snapshot.nodes.lastIndex) {
                        val arrowStart = Offset(x + boxW, topY + boxH * 0.4f)
                        val arrowEnd = Offset(x + boxW + gap, topY + boxH * 0.4f)
                        drawArrow(arrowStart, arrowEnd, AccentPurple)
                        if (snapshot.variant == LinkedListVariant.DOUBLY) {
                            val backStart = Offset(x + boxW + gap, topY + boxH * 0.72f)
                            val backEnd = Offset(x + boxW, topY + boxH * 0.72f)
                            drawArrow(backStart, backEnd, AccentCyan)
                        }
                    } else {
                        if (snapshot.variant == LinkedListVariant.CIRCULAR && snapshot.nodes.size > 1) {
                            val yBot = topY + boxH + 28.dp.toPx()
                            val path = Path().apply {
                                moveTo(x + boxW / 2f, topY + boxH)
                                lineTo(x + boxW / 2f, yBot)
                                lineTo(startX + boxW / 2f, yBot)
                                lineTo(startX + boxW / 2f, topY + boxH)
                            }
                            drawPath(path, color = AccentCyan, style = Stroke(width = 2.dp.toPx()))
                        } else {
                            val nullPos = Offset(x + boxW + 24.dp.toPx(), topY + boxH / 2f)
                            drawArrow(Offset(x + boxW, topY + boxH / 2f), Offset(x + boxW + 14.dp.toPx(), topY + boxH / 2f), TextMuted)
                            drawCenteredText(textMeasurer, "NULL", Offset(nullPos.x + 12.dp.toPx(), nullPos.y), TextMuted, 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TreeCanvas(snapshot: TreeSnapshot) {
    val textMeasurer = rememberTextMeasurer()
    if (snapshot.nodes.isEmpty() || snapshot.rootId == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Empty Tree (root = NULL)", style = MonoValueStyle, color = TextSecondary)
        }
        return
    }

    val nodeMap = snapshot.nodes.associateBy { it.id }
    val positions = mutableMapOf<Int, Pair<Float, Float>>()

    var xCounter = 0f
    var maxDepth = 0
    fun assignInorder(nodeId: Int?, depth: Int) {
        if (nodeId == null) return
        val node = nodeMap[nodeId] ?: return
        maxDepth = maxOf(maxDepth, depth)
        assignInorder(node.leftId, depth + 1)
        positions[nodeId] = xCounter to depth.toFloat()
        xCounter += 1f
        assignInorder(node.rightId, depth + 1)
    }
    assignInorder(snapshot.rootId, 0)

    val canvasHeight = ((maxDepth + 1) * 62 + 40).coerceAtLeast(180).dp

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
        ) {
            val count = xCounter.coerceAtLeast(1f)
            val padX = 28.dp.toPx()
            val padY = 28.dp.toPx()
            val usableW = (size.width - padX * 2).coerceAtLeast(40f)
            val levelH = if (maxDepth == 0) 0f else (size.height - padY * 2) / maxDepth.toFloat()

            fun screenPos(id: Int): Offset {
                val (gx, gy) = positions[id] ?: (0f to 0f)
                val sx = if (count <= 1f) size.width / 2f else padX + (gx / (count - 1f)) * usableW
                val sy = padY + gy * levelH
                return Offset(sx, sy)
            }

            // Edges first
            snapshot.nodes.forEach { node ->
                val pPos = screenPos(node.id)
                node.leftId?.let { lid ->
                    drawLine(BorderSubtle, pPos, screenPos(lid), strokeWidth = 2.dp.toPx())
                }
                node.rightId?.let { rid ->
                    drawLine(BorderSubtle, pPos, screenPos(rid), strokeWidth = 2.dp.toPx())
                }
            }

            // Nodes
            val radius = 19.dp.toPx()
            snapshot.nodes.forEach { node ->
                val center = screenPos(node.id)
                val fill = when {
                    node.id in snapshot.rotatedNodeIds -> AccentCyanDim
                    node.id in snapshot.comparingNodeIds -> Color(0xFF382012)
                    node.id in snapshot.highlightedNodeIds -> AccentPurpleDim
                    else -> SurfaceCard
                }
                val border = when {
                    node.id in snapshot.rotatedNodeIds -> AccentCyan
                    node.id in snapshot.comparingNodeIds -> StatusCompare
                    node.id in snapshot.highlightedNodeIds -> AccentPurple
                    else -> BorderSubtle
                }

                drawCircle(color = fill, radius = radius, center = center)
                drawCircle(color = border, radius = radius, center = center, style = Stroke(width = 2.dp.toPx()))
                drawCenteredText(
                    textMeasurer,
                    node.value.toString(),
                    center,
                    TextPrimary,
                    12.sp,
                    FontWeight.SemiBold
                )
                if (snapshot.showBalanceFactors) {
                    val bfColor = if (node.balanceFactor !in -1..1) StatusError else AccentCyan
                    drawCenteredText(
                        textMeasurer,
                        "bf:${node.balanceFactor}",
                        Offset(center.x, center.y + radius + 10.dp.toPx()),
                        bfColor,
                        9.sp
                    )
                }
            }
        }

        if (snapshot.traversalOrder.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Traversal: ${snapshot.traversalOrder.joinToString(" → ")}",
                style = MonoValueStyle,
                color = AccentCyan
            )
        }
    }
}

@Composable
private fun StackCanvas(snapshot: StackSnapshot) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (snapshot.isOverflow) {
            ErrorBanner("STACK OVERFLOW: Capacity (${snapshot.capacity}) reached")
            Spacer(Modifier.height(8.dp))
        } else if (snapshot.isUnderflow) {
            ErrorBanner("STACK UNDERFLOW: Stack is empty (top = -1)")
            Spacer(Modifier.height(8.dp))
        }

        val slots = (snapshot.capacity - 1 downTo 0)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            slots.forEach { idx ->
                val value = snapshot.elements.getOrNull(idx)
                val isTop = idx == snapshot.topIndex
                val isHighlighted = idx == snapshot.highlightedIndex
                Row(
                    modifier = Modifier.fillMaxWidth(0.75f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTop) "top →" else "  [$idx]",
                        style = MonoValueStyle,
                        color = if (isTop) AccentCyan else TextMuted,
                        modifier = Modifier.width(54.dp)
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            isHighlighted -> AccentPurpleDim
                            value != null -> SurfaceCard
                            else -> BgPrimary
                        },
                        border = BorderStroke(1.dp, if (isTop) AccentPurple else BorderSubtle)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value?.toString() ?: "—",
                                style = MonoValueStyle,
                                color = if (value != null) TextPrimary else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueCanvas(snapshot: QueueSnapshot) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (snapshot.isOverflow) {
            ErrorBanner("QUEUE OVERFLOW: Cannot enqueue")
            Spacer(Modifier.height(8.dp))
        } else if (snapshot.isUnderflow) {
            ErrorBanner("QUEUE UNDERFLOW: Queue is empty")
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            snapshot.slots.forEachIndexed { idx, value ->
                val isFront = idx == snapshot.frontIndex
                val isRear = idx == snapshot.rearIndex
                val isHighlighted = idx == snapshot.highlightedIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = buildList {
                            if (isFront) add("F")
                            if (isRear) add("R")
                        }.joinToString("/").ifEmpty { " " },
                        style = MonoValueStyle,
                        color = AccentCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = if (isHighlighted) AccentPurpleDim else if (value != null) SurfaceCard else BgPrimary,
                        border = BorderStroke(1.dp, if (isHighlighted || isFront || isRear) AccentPurple else BorderSubtle)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value?.toString() ?: "∅",
                                style = MonoValueStyle,
                                color = if (value != null) TextPrimary else TextMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text("[$idx]", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun HeapCanvas(snapshot: HeapSnapshot) {
    val textMeasurer = rememberTextMeasurer()
    if (snapshot.elements.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Empty Heap", style = MonoValueStyle, color = TextSecondary)
        }
        return
    }

    // Synchronized View 1: Binary Tree representation + View 2: Array representation
    Column {
        Text(
            text = "${if (snapshot.isMinHeap) "Min" else "Max"} Heap Tree View (heapSize = ${snapshot.heapSize})",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            val n = snapshot.elements.size
            val levels = (32 - Integer.numberOfLeadingZeros(n)).coerceAtLeast(1)
            val padY = 24.dp.toPx()
            val levelH = if (levels <= 1) 0f else (size.height - padY * 2) / (levels - 1).toFloat()

            fun posFor(idx: Int): Offset {
                val level = 31 - Integer.numberOfLeadingZeros(idx + 1)
                val firstInLevel = (1 shl level) - 1
                val posInLevel = idx - firstInLevel
                val totalInLevel = 1 shl level
                val x = size.width * ((posInLevel + 0.5f) / totalInLevel.toFloat())
                val y = padY + level * levelH
                return Offset(x, y)
            }

            for (i in 0 until n) {
                val p = posFor(i)
                val l = 2 * i + 1
                val r = 2 * i + 2
                if (l < n) drawLine(BorderSubtle, p, posFor(l), strokeWidth = 2.dp.toPx())
                if (r < n) drawLine(BorderSubtle, p, posFor(r), strokeWidth = 2.dp.toPx())
            }

            val radius = 17.dp.toPx()
            for (i in 0 until n) {
                val center = posFor(i)
                val isActive = i < snapshot.heapSize
                val fill = when {
                    i in snapshot.swappedIndices -> AccentPurpleDim
                    i in snapshot.comparingIndices -> Color(0xFF382012)
                    i == snapshot.highlightedIndex -> AccentCyanDim
                    !isActive -> BgPrimary
                    else -> SurfaceCard
                }
                val border = when {
                    i in snapshot.swappedIndices -> AccentPurple
                    i in snapshot.comparingIndices -> StatusCompare
                    i == snapshot.highlightedIndex -> AccentCyan
                    !isActive -> StatusSuccess
                    else -> BorderSubtle
                }
                drawCircle(fill, radius, center)
                drawCircle(border, radius, center, style = Stroke(2.dp.toPx()))
                drawCenteredText(textMeasurer, snapshot.elements[i].toString(), center, TextPrimary, 11.sp, FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Synchronized Array View", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            snapshot.elements.forEachIndexed { i, v ->
                val border = when {
                    i in snapshot.swappedIndices -> AccentPurple
                    i in snapshot.comparingIndices -> StatusCompare
                    i >= snapshot.heapSize -> StatusSuccess
                    else -> BorderSubtle
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(v.toString(), style = MonoValueStyle, color = TextPrimary)
                        }
                    }
                    Text("[$i]", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun HashTableCanvas(snapshot: HashTableSnapshot) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (snapshot.probingSequence.isNotEmpty()) {
            Text(
                text = "Probe sequence: ${snapshot.probingSequence.joinToString(" → ")}",
                style = MonoValueStyle,
                color = AccentCyan
            )
        }
        if (snapshot.isSeparateChaining) {
            snapshot.buckets.forEachIndexed { idx, entries ->
                val isHighlighted = idx == snapshot.highlightedBucket
                val isCollision = idx == snapshot.collisionBucket
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.width(54.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = if (isHighlighted) AccentPurpleDim else SurfaceCard,
                        border = BorderStroke(1.dp, if (isCollision) StatusCompare else if (isHighlighted) AccentPurple else BorderSubtle)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text("[$idx]", style = MonoValueStyle, color = TextPrimary)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (entries.isEmpty()) {
                        Text("NULL", style = MonoValueStyle, color = TextMuted)
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            entries.forEach { entry ->
                                StatusPill(
                                    text = "${entry.key} (${entry.address})",
                                    color = TextPrimary,
                                    backgroundColor = SurfaceCard
                                )
                            }
                        }
                    }
                }
            }
        } else {
            snapshot.linearSlots.forEach { slot ->
                val isHighlighted = slot.index == snapshot.highlightedBucket
                val isCollision = slot.index == snapshot.collisionBucket
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isHighlighted) AccentPurpleDim else SurfaceCard,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("slot[${slot.index}]", style = MonoValueStyle, color = TextSecondary)
                    Text(
                        text = when (slot.state) {
                            HashTableSnapshot.SlotState.EMPTY -> "EMPTY"
                            HashTableSnapshot.SlotState.DELETED -> "DELETED (tombstone)"
                            HashTableSnapshot.SlotState.OCCUPIED -> slot.key.toString()
                        },
                        style = MonoValueStyle,
                        color = when {
                            isCollision -> StatusCompare
                            slot.state == HashTableSnapshot.SlotState.DELETED -> StatusError
                            slot.state == HashTableSnapshot.SlotState.OCCUPIED -> TextPrimary
                            else -> TextMuted
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GraphCanvas(snapshot: GraphSnapshot) {
    val textMeasurer = rememberTextMeasurer()
    if (snapshot.vertices.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Empty Graph", style = MonoValueStyle, color = TextSecondary)
        }
        return
    }

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            val n = snapshot.vertices.size
            val cx = size.width / 2f
            val cy = size.height / 2f
            val orbitR = (minOf(size.width, size.height) * 0.36f).coerceAtLeast(40f)
            val positions = snapshot.vertices.mapIndexed { idx, v ->
                val angle = -PI / 2.0 + (2.0 * PI * idx / n)
                v to Offset(
                    cx + (orbitR * cos(angle)).toFloat(),
                    cy + (orbitR * sin(angle)).toFloat()
                )
            }.toMap()

            val nodeR = 18.dp.toPx()

            snapshot.edges.forEach { edge ->
                val p1 = positions[edge.from] ?: return@forEach
                val p2 = positions[edge.to] ?: return@forEach
                val isActiveEdge = snapshot.activeEdge?.let {
                    (it.first == edge.from && it.second == edge.to) ||
                        (!snapshot.isDirected && it.first == edge.to && it.second == edge.from)
                } ?: false
                val edgeColor = if (isActiveEdge) StatusCompare else BorderSubtle

                val angle = atan2(p2.y - p1.y, p2.x - p1.x)
                val start = Offset(p1.x + nodeR * cos(angle), p1.y + nodeR * sin(angle))
                val end = Offset(p2.x - nodeR * cos(angle), p2.y - nodeR * sin(angle))

                if (snapshot.isDirected) {
                    drawArrow(start, end, edgeColor)
                } else {
                    drawLine(edgeColor, start, end, strokeWidth = if (isActiveEdge) 3.dp.toPx() else 2.dp.toPx())
                }

                if (snapshot.isWeighted) {
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f - 8.dp.toPx())
                    drawCenteredText(textMeasurer, edge.weight.toString(), mid, AccentCyan, 10.sp)
                }
            }

            snapshot.vertices.forEach { v ->
                val pos = positions[v] ?: return@forEach
                val isActive = v == snapshot.activeVertex
                val isVisited = v in snapshot.visitedVertices
                val fill = when {
                    isActive -> AccentPurpleDim
                    isVisited -> Color(0xFF123020)
                    else -> SurfaceCard
                }
                val border = when {
                    isActive -> AccentPurple
                    isVisited -> StatusSuccess
                    else -> BorderSubtle
                }
                drawCircle(fill, nodeR, pos)
                drawCircle(border, nodeR, pos, style = Stroke(2.dp.toPx()))
                drawCenteredText(textMeasurer, v, pos, TextPrimary, 12.sp, FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Visited: ${snapshot.traversalOrder.joinToString(" → ").ifEmpty { "—" }}",
                style = MonoValueStyle,
                color = StatusSuccess,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${snapshot.frontierLabel}: ${snapshot.frontier}",
                style = MonoValueStyle,
                color = AccentCyan
            )
        }
    }
}

@Composable
private fun ArrayCanvas(snapshot: ArraySnapshot) {
    if (snapshot.elements.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Empty Array []", style = MonoValueStyle, color = TextSecondary)
        }
        return
    }

    val maxAbs = snapshot.elements.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1)

    Column {
        if (snapshot.targetValue != null) {
            Text(
                text = "Target: ${snapshot.targetValue}",
                style = MonoValueStyle,
                color = AccentCyan
            )
            Spacer(Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            snapshot.elements.forEachIndexed { idx, value ->
                val isComparing = idx in snapshot.comparingIndices
                val isSwapped = idx in snapshot.swappedIndices
                val isSorted = idx in snapshot.sortedIndices
                val isFound = idx == snapshot.foundIndex
                val isPivot = idx == snapshot.pivotIndex
                val isMid = idx == snapshot.midIndex
                val inRange = snapshot.activeRange == null || idx in snapshot.activeRange

                val barColor = when {
                    isFound -> StatusSuccess
                    isSwapped -> AccentPurple
                    isComparing -> StatusCompare
                    isPivot || isMid -> AccentCyan
                    isSorted -> StatusSuccess.copy(alpha = 0.7f)
                    inRange -> SurfaceCard
                    else -> BgPrimary
                }
                val borderColor = when {
                    isFound -> StatusSuccess
                    isSwapped -> AccentPurple
                    isComparing -> StatusCompare
                    isPivot || isMid -> AccentCyan
                    isSorted -> StatusSuccess
                    else -> BorderSubtle
                }

                val fraction = (kotlin.math.abs(value).toFloat() / maxAbs.toFloat()).coerceIn(0.18f, 1f)
                val barHeight = (92 * fraction).dp

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val pointerLabel = buildList {
                        if (idx == snapshot.lowIndex) add("L")
                        if (idx == snapshot.midIndex) add("M")
                        if (idx == snapshot.highIndex) add("H")
                        if (idx == snapshot.pivotIndex) add("P")
                    }.joinToString("/")
                    if (pointerLabel.isNotEmpty()) {
                        Text(pointerLabel, style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                    }
                    Surface(
                        modifier = Modifier
                            .width(36.dp)
                            .height(barHeight),
                        shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp),
                        color = barColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value.toString(),
                                style = MonoValueStyle,
                                color = if (inRange) TextPrimary else TextMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text("[$idx]", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArrow(
    start: Offset,
    end: Offset,
    color: Color
) {
    drawLine(color = color, start = start, end = end, strokeWidth = 2.dp.toPx())
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLen = 7.dp.toPx()
    val a1 = angle - 0.45f
    val a2 = angle + 0.45f
    drawLine(
        color = color,
        start = end,
        end = Offset(end.x - headLen * cos(a1), end.y - headLen * sin(a1)),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = color,
        start = end,
        end = Offset(end.x - headLen * cos(a2), end.y - headLen * sin(a2)),
        strokeWidth = 2.dp.toPx()
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCenteredText(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight = FontWeight.Normal
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            x = center.x - result.size.width / 2f,
            y = center.y - result.size.height / 2f
        )
    )
}
