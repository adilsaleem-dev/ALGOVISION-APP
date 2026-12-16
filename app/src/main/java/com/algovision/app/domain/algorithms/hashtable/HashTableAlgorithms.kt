package com.algovision.app.domain.algorithms.hashtable

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot.HashEntry
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot.ProbingSlot
import com.algovision.app.domain.model.StructureSnapshot.HashTableSnapshot.SlotState
import com.algovision.app.domain.model.VisualizationEvent
import kotlin.math.abs

object HashTableAlgorithms {

    enum class Operation {
        INSERT,
        SEARCH,
        DELETE
    }

    fun execute(
        isSeparateChaining: Boolean,
        operation: Operation,
        initialKeys: List<Int>,
        tableSize: Int = 7,
        keyArg: Int = 18
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val size = tableSize.coerceIn(3, 13)
        val buckets = MutableList(size) { mutableListOf<HashEntry>() }
        val slots = MutableList(size) { ProbingSlot(it, null, SlotState.EMPTY) }

        fun hash(key: Int): Int = abs(key) % size

        // Seed initial keys
        for (k in initialKeys) {
            val h = hash(k)
            if (isSeparateChaining) {
                if (buckets[h].none { it.key == k }) {
                    val addr = recorder.allocateAddress()
                    buckets[h].add(HashEntry(k, addr))
                    recorder.putMemoryBlock(MemoryBlock(addr, "HashNode($k)", k.toString(), nextAddress = "NULL"))
                }
            } else {
                var idx = h
                var steps = 0
                while (slots[idx].state == SlotState.OCCUPIED && slots[idx].key != k && steps < size) {
                    idx = (idx + 1) % size
                    steps++
                }
                if (steps < size && slots[idx].key != k) {
                    slots[idx] = ProbingSlot(idx, k, SlotState.OCCUPIED)
                }
            }
        }

        fun snap(
            highlightedBucket: Int? = null,
            probingSequence: List<Int> = emptyList(),
            collisionBucket: Int? = null
        ) = HashTableSnapshot(
            isSeparateChaining = isSeparateChaining,
            tableSize = size,
            buckets = buckets.map { it.toList() },
            linearSlots = slots.toList(),
            highlightedBucket = highlightedBucket,
            probingSequence = probingSequence,
            collisionBucket = collisionBucket
        )

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized Hash Table (size=$size)"),
            snapshot = snap(),
            variables = mapOf("tableSize" to size.toString(), "key" to keyArg.toString()),
            explanation = "Initialized ${if (isSeparateChaining) "Separate Chaining" else "Linear Probing"} hash table with $size buckets."
        )

        val bucket = hash(keyArg)
        recorder.record(
            codeLine = 2,
            event = VisualizationEvent.HashCompute(keyArg, bucket),
            snapshot = snap(highlightedBucket = bucket, probingSequence = listOf(bucket)),
            variables = mapOf("key" to keyArg.toString(), "hash(key)" to "$keyArg % $size = $bucket"),
            explanation = "Computed hash index: abs($keyArg) % $size = $bucket."
        )

        if (isSeparateChaining) {
            when (operation) {
                Operation.INSERT -> {
                    val chain = buckets[bucket]
                    if (chain.isNotEmpty()) {
                        recorder.record(
                            codeLine = 3,
                            event = VisualizationEvent.CollisionDetected(keyArg, bucket),
                            snapshot = snap(highlightedBucket = bucket, collisionBucket = bucket),
                            variables = mapOf("bucket" to bucket.toString(), "chainSize" to chain.size.toString()),
                            explanation = "Collision at bucket $bucket! Bucket already holds ${chain.map { it.key }}. Appending $keyArg to the chain."
                        )
                    }
                    if (chain.any { it.key == keyArg }) {
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.Info("Key $keyArg already exists in bucket $bucket"),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("key" to keyArg.toString()),
                            explanation = "Key $keyArg is already present in bucket $bucket."
                        )
                    } else {
                        val addr = recorder.allocateAddress()
                        chain.add(HashEntry(keyArg, addr))
                        recorder.putMemoryBlock(MemoryBlock(addr, "HashNode($keyArg)", keyArg.toString(), highlighted = true))
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.InsertNode(keyArg.toString(), "bucket[$bucket]"),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("bucket" to bucket.toString(), "newNode" to addr),
                            explanation = "Inserted $keyArg at $addr into bucket[$bucket]."
                        )
                    }
                }

                Operation.SEARCH -> {
                    var found = false
                    for (entry in buckets[bucket]) {
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.CompareNodes(entry.key.toString(), keyArg.toString()),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("bucket" to bucket.toString(), "curr->key" to entry.key.toString()),
                            explanation = "Checking node ${entry.key} in bucket[$bucket] against target $keyArg."
                        )
                        if (entry.key == keyArg) {
                            found = true
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.SearchFound(keyArg.toString(), "bucket[$bucket]"),
                                snapshot = snap(highlightedBucket = bucket),
                                variables = mapOf("found" to entry.address),
                                explanation = "Found key $keyArg in bucket[$bucket] at ${entry.address}."
                            )
                            break
                        }
                    }
                    if (!found) {
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.SearchNotFound(keyArg.toString()),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("result" to "false"),
                            explanation = "Reached end of chain at bucket[$bucket]; key $keyArg not found."
                        )
                    }
                }

                Operation.DELETE -> {
                    val idx = buckets[bucket].indexOfFirst { it.key == keyArg }
                    if (idx == -1) {
                        recorder.record(
                            codeLine = 6,
                            event = VisualizationEvent.SearchNotFound(keyArg.toString()),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("bucket" to bucket.toString()),
                            explanation = "Key $keyArg not found in bucket[$bucket]; nothing deleted."
                        )
                    } else {
                        val removed = buckets[bucket].removeAt(idx)
                        recorder.markMemoryDeallocated(removed.address)
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.DeleteNode(keyArg.toString(), "bucket[$bucket]"),
                            snapshot = snap(highlightedBucket = bucket),
                            variables = mapOf("deleted" to keyArg.toString(), "freed" to removed.address),
                            explanation = "Removed $keyArg from bucket[$bucket] and freed ${removed.address}."
                        )
                    }
                }
            }
        } else {
            // Linear Probing
            val probed = mutableListOf<Int>()
            when (operation) {
                Operation.INSERT -> {
                    var idx = bucket
                    var firstDeleted = -1
                    var steps = 0
                    while (steps < size) {
                        probed.add(idx)
                        val slot = slots[idx]
                        if (slot.state == SlotState.EMPTY) {
                            val targetIdx = if (firstDeleted != -1) firstDeleted else idx
                            slots[targetIdx] = ProbingSlot(targetIdx, keyArg, SlotState.OCCUPIED)
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.InsertNode(keyArg.toString(), "slot[$targetIdx]"),
                                snapshot = snap(highlightedBucket = targetIdx, probingSequence = probed.toList()),
                                variables = mapOf("slot" to targetIdx.toString(), "probes" to probed.size.toString()),
                                explanation = "Inserted $keyArg into open slot[$targetIdx] after ${probed.size} probe(s)."
                            )
                            break
                        } else if (slot.state == SlotState.DELETED && firstDeleted == -1) {
                            firstDeleted = idx
                        } else if (slot.state == SlotState.OCCUPIED && slot.key == keyArg) {
                            recorder.record(
                                codeLine = 4,
                                event = VisualizationEvent.Info("Key $keyArg already exists at slot[$idx]"),
                                snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList()),
                                variables = mapOf("slot" to idx.toString()),
                                explanation = "Key $keyArg is already stored at slot[$idx]."
                            )
                            break
                        } else {
                            recorder.record(
                                codeLine = 3,
                                event = VisualizationEvent.CollisionDetected(keyArg, idx),
                                snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList(), collisionBucket = idx),
                                variables = mapOf("collisionAt" to idx.toString(), "occupiedBy" to slot.key.toString()),
                                explanation = "Collision at slot[$idx] (occupied by ${slot.key}). Probing next slot (${(idx + 1) % size})."
                            )
                        }
                        idx = (idx + 1) % size
                        steps++
                    }
                    if (steps == size) {
                        if (firstDeleted != -1) {
                            slots[firstDeleted] = ProbingSlot(firstDeleted, keyArg, SlotState.OCCUPIED)
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.InsertNode(keyArg.toString(), "slot[$firstDeleted]"),
                                snapshot = snap(highlightedBucket = firstDeleted, probingSequence = probed.toList()),
                                variables = mapOf("slot" to firstDeleted.toString()),
                                explanation = "Reused DELETED tombstone slot[$firstDeleted] for $keyArg."
                            )
                        } else {
                            recorder.record(
                                codeLine = 7,
                                event = VisualizationEvent.Overflow("HashTable"),
                                snapshot = snap(probingSequence = probed.toList()),
                                variables = mapOf("error" to "TABLE FULL"),
                                explanation = "Hash table is full; cannot insert $keyArg."
                            )
                        }
                    }
                }

                Operation.SEARCH -> {
                    var idx = bucket
                    var steps = 0
                    var found = false
                    while (steps < size) {
                        probed.add(idx)
                        val slot = slots[idx]
                        if (slot.state == SlotState.EMPTY) {
                            recorder.record(
                                codeLine = 6,
                                event = VisualizationEvent.SearchNotFound(keyArg.toString()),
                                snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList()),
                                variables = mapOf("slot" to idx.toString(), "state" to "EMPTY"),
                                explanation = "Hit EMPTY slot[$idx]. Key $keyArg is not in the table."
                            )
                            break
                        }
                        if (slot.state == SlotState.OCCUPIED && slot.key == keyArg) {
                            found = true
                            recorder.record(
                                codeLine = 4,
                                event = VisualizationEvent.SearchFound(keyArg.toString(), "slot[$idx]"),
                                snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList()),
                                variables = mapOf("foundAt" to idx.toString(), "probes" to probed.size.toString()),
                                explanation = "Found $keyArg at slot[$idx] after ${probed.size} probe(s)."
                            )
                            break
                        }
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.CompareNodes(slot.key?.toString() ?: "DELETED", keyArg.toString()),
                            snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList()),
                            variables = mapOf("slot" to idx.toString(), "state" to slot.state.name),
                            explanation = "Slot[$idx] is ${if (slot.state == SlotState.DELETED) "DELETED (tombstone)" else "occupied by ${slot.key}"}; probing next."
                        )
                        idx = (idx + 1) % size
                        steps++
                    }
                    if (!found && steps == size) {
                        recorder.record(
                            codeLine = 6,
                            event = VisualizationEvent.SearchNotFound(keyArg.toString()),
                            snapshot = snap(probingSequence = probed.toList()),
                            variables = mapOf("result" to "Not Found"),
                            explanation = "Probed entire table; $keyArg not found."
                        )
                    }
                }

                Operation.DELETE -> {
                    var idx = bucket
                    var steps = 0
                    var deleted = false
                    while (steps < size) {
                        probed.add(idx)
                        val slot = slots[idx]
                        if (slot.state == SlotState.EMPTY) break
                        if (slot.state == SlotState.OCCUPIED && slot.key == keyArg) {
                            slots[idx] = ProbingSlot(idx, null, SlotState.DELETED)
                            deleted = true
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.DeleteNode(keyArg.toString(), "slot[$idx]"),
                                snapshot = snap(highlightedBucket = idx, probingSequence = probed.toList()),
                                variables = mapOf("slot" to idx.toString(), "newState" to "DELETED"),
                                explanation = "Marked slot[$idx] as DELETED (tombstone) so future probes do not break."
                            )
                            break
                        }
                        idx = (idx + 1) % size
                        steps++
                    }
                    if (!deleted) {
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.SearchNotFound(keyArg.toString()),
                            snapshot = snap(probingSequence = probed.toList()),
                            variables = mapOf("key" to keyArg.toString()),
                            explanation = "Key $keyArg was not found; nothing deleted."
                        )
                    }
                }
            }
        }

        return ExecutionResult(
            algorithmId = if (isSeparateChaining) "hash_chaining" else "hash_linear_probing",
            title = if (isSeparateChaining) "Hash Table (Chaining)" else "Hash Table (Linear Probing)",
            cppCode = cppCodeFor(isSeparateChaining, operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(chaining: Boolean, op: Operation): List<String> =
        if (chaining) {
            when (op) {
                Operation.INSERT -> listOf(
                    "void insertKey(int key) {",
                    "    int idx = abs(key) % TABLE_SIZE;",
                    "    // If buckets[idx] is non-empty -> collision",
                    "    for (int k : buckets[idx]) if (k == key) return;",
                    "    buckets[idx].push_back(key);",
                    "}"
                )
                Operation.SEARCH -> listOf(
                    "bool searchKey(int key) {",
                    "    int idx = abs(key) % TABLE_SIZE;",
                    "    for (int k : buckets[idx]) {",
                    "        if (k == key)",
                    "            return true;",
                    "    }",
                    "    return false;",
                    "}"
                )
                Operation.DELETE -> listOf(
                    "void deleteKey(int key) {",
                    "    int idx = abs(key) % TABLE_SIZE;",
                    "    auto& chain = buckets[idx];",
                    "    for (auto it = chain.begin(); it != chain.end(); ++it)",
                    "        if (*it == key) { chain.erase(it); return; }",
                    "    // not found",
                    "}"
                )
            }
        } else {
            listOf(
                "void linearProbingOp(int key) {",
                "    int idx = abs(key) % TABLE_SIZE;",
                "    // Probe linearly on collision",
                "    while (state[idx] != EMPTY) {",
                "        if (state[idx] == OCCUPIED && table[idx] == key) /* found/insert/delete */",
                "        idx = (idx + 1) % TABLE_SIZE;",
                "    }",
                "}"
            )
        }
}
