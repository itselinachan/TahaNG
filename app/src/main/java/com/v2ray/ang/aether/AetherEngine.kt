package com.v2ray.ang.aether

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.net.InetSocketAddress
import java.net.Socket

/**
 * TahaNG · Aether layer
 *
 * Aether's own engine is not published as source, so TahaNG carries its philosophy natively on
 * top of the Xray core: probe every endpoint in parallel, score by real handshake latency, and
 * let the fastest living route win ("smart route"). Nothing here mutates configuration — it only
 * measures and recommends, so a bad scan can never brick a working profile.
 */
data class AetherTarget(
    val guid: String,
    val remarks: String,
    val host: String,
    val port: Int,
)

data class AetherProbe(
    val target: AetherTarget,
    val reachable: Boolean,
    val latencyMs: Long,
    val failure: String? = null,
)

data class AetherPlan(
    val probes: List<AetherProbe>,
    val best: AetherProbe?,
    val scannedAt: Long = System.currentTimeMillis(),
) {
    val reachableCount: Int get() = probes.count { it.reachable }
    val deadCount: Int get() = probes.size - reachableCount
    val latencyByGuid: Map<String, Long>
        get() = probes.associate { it.target.guid to if (it.reachable) it.latencyMs else -1L }
}

class AetherScanner(
    private val connectTimeoutMs: Int = 1_200,
    private val maxParallel: Int = 24,
) {
    /**
     * Probes all targets concurrently. A target is "alive" when a TCP handshake completes within
     * [connectTimeoutMs]; its latency is wall-clock milliseconds for the handshake.
     */
    suspend fun scan(targets: List<AetherTarget>, parallel: Int = maxParallel): AetherPlan =
        coroutineScope {
            val gate = Semaphore(parallel.coerceAtLeast(1))
            val probes = targets
                .distinctBy { it.guid }
                .map { target ->
                    async(Dispatchers.IO) {
                        gate.withPermit { probe(target) }
                    }
                }
                .awaitAll()
            AetherPlan(probes = probes, best = pickBest(probes))
        }

    private fun probe(target: AetherTarget): AetherProbe {
        if (target.host.isBlank() || target.port !in 1..65535) {
            return AetherProbe(target, reachable = false, latencyMs = -1L, failure = "invalid-endpoint")
        }
        val startedAt = System.nanoTime()
        return try {
            Socket().use { socket ->
                socket.tcpNoDelay = true
                socket.connect(InetSocketAddress(target.host, target.port), connectTimeoutMs)
            }
            val elapsedMs = ((System.nanoTime() - startedAt) / 1_000_000L).coerceAtLeast(1L)
            AetherProbe(target, reachable = true, latencyMs = elapsedMs)
        } catch (cancelled: java.util.concurrent.CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            AetherProbe(
                target,
                reachable = false,
                latencyMs = -1L,
                failure = error.javaClass.simpleName.ifBlank { "probe-failed" }
            )
        }
    }

    companion object {
        /** Lowest latency wins; ties resolve by name so the choice is deterministic. */
        fun pickBest(probes: List<AetherProbe>): AetherProbe? =
            probes.asSequence()
                .filter { it.reachable && it.latencyMs > 0L }
                .sortedWith(compareBy({ it.latencyMs }, { it.target.remarks.lowercase() }, { it.target.guid }))
                .firstOrNull()
    }
}
