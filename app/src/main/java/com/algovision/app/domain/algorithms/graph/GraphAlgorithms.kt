package com.algovision.app.domain.algorithms.graph

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot
import com.algovision.app.domain.model.StructureSnapshot.GraphSnapshot.GraphEdge
import com.algovision.app.domain.model.VisualizationEvent

object GraphAlgorithms {

    enum class TraversalType {
        BFS,
        DFS
    }

    fun execute(
        traversalType: TraversalType,
        isDirected: Boolean,
        isWeighted: Boolean,
        vertices: List<String>,
        edges: List<GraphEdge>,
        startVertex: String
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val adj = linkedMapOf<String, MutableList<Pair<String, Int>>>()
        vertices.forEach { adj[it] = mutableListOf() }
        for (e in edges) {
            adj.getOrPut(e.from) { mutableListOf() }.add(e.to to e.weight)
            if (!isDirected && e.from != e.to) {
                adj.getOrPut(e.to) { mutableListOf() }.add(e.from to e.weight)
            }
        }
        adj.values.forEach { list -> list.sortBy { it.first } }

        val visited = linkedSetOf<String>()
        val order = mutableListOf<String>()

        fun snap(
            activeVertex: String? = null,
            activeEdge: Pair<String, String>? = null,
            frontier: List<String> = emptyList()
        ) = GraphSnapshot(
            isDirected = isDirected,
            isWeighted = isWeighted,
            vertices = vertices,
            edges = edges,
            visitedVertices = visited.toSet(),
            activeVertex = activeVertex,
            activeEdge = activeEdge,
            traversalOrder = order.toList(),
            frontier = frontier,
            frontierLabel = if (traversalType == TraversalType.BFS) "Queue" else "Stack"
        )

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${if (isDirected) "Directed" else "Undirected"} Graph"),
            snapshot = snap(),
            variables = mapOf("vertices" to vertices.size.toString(), "edges" to edges.size.toString(), "start" to startVertex),
            explanation = "Starting ${traversalType.name} on ${if (isDirected) "directed" else "undirected"} graph from vertex $startVertex."
        )

        if (vertices.isEmpty()) {
            recorder.record(
                codeLine = 2,
                event = VisualizationEvent.Info("Empty graph"),
                snapshot = snap(),
                variables = mapOf("vertices" to "0"),
                explanation = "Graph has no vertices to traverse."
            )
            return ExecutionResult(
                algorithmId = if (traversalType == TraversalType.BFS) "graph_bfs" else "graph_dfs",
                title = "Graph ${traversalType.name}",
                cppCode = cppCodeFor(traversalType),
                steps = recorder.build()
            )
        }

        val orderedStarts = buildList {
            if (startVertex in vertices) add(startVertex)
            vertices.forEach { if (it != startVertex) add(it) }
        }

        if (traversalType == TraversalType.BFS) {
            val queue = ArrayDeque<String>()
            for (seed in orderedStarts) {
                if (seed in visited) continue
                visited.add(seed)
                queue.addLast(seed)
                recorder.record(
                    codeLine = 3,
                    event = VisualizationEvent.EnqueueElement(seed),
                    snapshot = snap(activeVertex = seed, frontier = queue.toList()),
                    variables = mapOf("seed" to seed, "queue" to queue.toList().toString()),
                    explanation = if (order.isEmpty()) "Enqueued start vertex $seed and marked visited."
                    else "Disconnected component detected: starting BFS from unvisited vertex $seed."
                )

                while (queue.isNotEmpty()) {
                    val u = queue.removeFirst()
                    order.add(u)
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.VisitNode(u),
                        snapshot = snap(activeVertex = u, frontier = queue.toList()),
                        variables = mapOf("u" to u, "order" to order.toString(), "queue" to queue.toList().toString()),
                        explanation = "Dequeued and visited vertex $u."
                    )
                    for ((v, w) in adj[u].orEmpty()) {
                        recorder.record(
                            codeLine = 6,
                            event = VisualizationEvent.CompareNodes(u, v),
                            snapshot = snap(activeVertex = u, activeEdge = u to v, frontier = queue.toList()),
                            variables = mapOf("edge" to "$u -> $v${if (isWeighted) " (w=$w)" else ""}", "visited($v)" to (v in visited).toString()),
                            explanation = "Inspecting neighbor $v of $u${if (v in visited) " (already visited)" else " (unvisited)"}."
                        )
                        if (v !in visited) {
                            visited.add(v)
                            queue.addLast(v)
                            recorder.record(
                                codeLine = 8,
                                event = VisualizationEvent.EnqueueElement(v),
                                snapshot = snap(activeVertex = v, activeEdge = u to v, frontier = queue.toList()),
                                variables = mapOf("enqueued" to v, "queue" to queue.toList().toString()),
                                explanation = "Marked $v as visited and enqueued it."
                            )
                        }
                    }
                }
            }
        } else {
            // DFS with recursion stack
            fun dfsRec(u: String) {
                recorder.pushCall("dfs", "u=$u")
                visited.add(u)
                order.add(u)
                recorder.record(
                    codeLine = 3,
                    event = VisualizationEvent.VisitNode(u),
                    snapshot = snap(activeVertex = u, frontier = listOf(u)),
                    variables = mapOf("u" to u, "order" to order.toString()),
                    explanation = "Entered dfs($u): marked $u as visited and added to traversal order."
                )
                for ((v, w) in adj[u].orEmpty()) {
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.CompareNodes(u, v),
                        snapshot = snap(activeVertex = u, activeEdge = u to v),
                        variables = mapOf("edge" to "$u -> $v${if (isWeighted) " (w=$w)" else ""}", "visited($v)" to (v in visited).toString()),
                        explanation = "Checking neighbor $v from $u."
                    )
                    if (v !in visited) {
                        dfsRec(v)
                    }
                }
                recorder.popCall("void")
            }

            for (seed in orderedStarts) {
                if (seed !in visited) {
                    if (order.isNotEmpty()) {
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.Info("Disconnected component: starting DFS at $seed"),
                            snapshot = snap(activeVertex = seed),
                            variables = mapOf("componentSeed" to seed),
                            explanation = "Component finished; starting DFS on next unvisited component at $seed."
                        )
                    }
                    dfsRec(seed)
                }
            }
        }

        recorder.record(
            codeLine = 9,
            event = VisualizationEvent.Info("${traversalType.name} complete: ${order.joinToString(" -> ")}"),
            snapshot = snap(),
            variables = mapOf("traversalOrder" to order.toString()),
            explanation = "${traversalType.name} traversal finished. Order: ${order.joinToString(" → ")}."
        )

        return ExecutionResult(
            algorithmId = if (traversalType == TraversalType.BFS) "graph_bfs" else "graph_dfs",
            title = "Graph ${traversalType.name}",
            cppCode = cppCodeFor(traversalType),
            steps = recorder.build()
        )
    }

    fun buildAdjacencyMatrix(
        vertices: List<String>,
        edges: List<GraphEdge>,
        isDirected: Boolean
    ): List<List<Int>> {
        val index = vertices.withIndex().associate { it.value to it.index }
        val n = vertices.size
        val matrix = MutableList(n) { MutableList(n) { 0 } }
        for (e in edges) {
            val u = index[e.from] ?: continue
            val v = index[e.to] ?: continue
            matrix[u][v] = e.weight
            if (!isDirected) matrix[v][u] = e.weight
        }
        return matrix
    }

    private fun cppCodeFor(type: TraversalType): List<String> = when (type) {
        TraversalType.BFS -> listOf(
            "void bfs(int start, vector<vector<int>>& adj, vector<bool>& vis) {",
            "    if (adj.empty()) return;",
            "    queue<int> q; vis[start] = true; q.push(start);",
            "    while (!q.empty()) {",
            "        int u = q.front(); q.pop(); visit(u);",
            "        for (int v : adj[u]) {",
            "            if (!vis[v]) {",
            "                vis[v] = true; q.push(v);",
            "            }",
            "        }",
            "    }",
            "}"
        )
        TraversalType.DFS -> listOf(
            "void dfs(int u, vector<vector<int>>& adj, vector<bool>& vis) {",
            "    if (adj.empty()) return;",
            "    vis[u] = true; visit(u);",
            "    for (int v : adj[u]) {",
            "        if (!vis[v]) dfs(v, adj, vis);",
            "    }",
            "    // Repeat for any unvisited disconnected components",
            "}"
        )
    }
}
