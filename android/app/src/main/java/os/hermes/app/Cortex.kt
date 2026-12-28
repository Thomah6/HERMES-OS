package os.hermes.app

import kotlin.math.exp

/**
 * Cortex de routines LIF/STDP — port Kotlin du prototype Python (cortex/).
 * Apprend les enchaînements d'événements du téléphone et anticipe.
 * 100 % sur l'appareil, aucun réseau.
 */
class LifNeuron(
    val name: String,
    var threshold: Double = 1.0,
    var tauMinutes: Double = 30.0,
) {
    var potential: Double = 0.0
        private set
    var lastSpikeMinute: Double = Double.NEGATIVE_INFINITY
        private set
    private var lastUpdateMinute: Double = 0.0

    fun integrate(input: Double, nowMinute: Double): Boolean {
        val dt = (nowMinute - lastUpdateMinute).coerceAtLeast(0.0)
        potential *= exp(-dt / tauMinutes)
        lastUpdateMinute = nowMinute
        potential += input
        if (potential >= threshold) {
            potential = 0.0
            lastSpikeMinute = nowMinute
            return true
        }
        return false
    }

    fun forceSpike(nowMinute: Double) {
        potential = 0.0
        lastSpikeMinute = nowMinute
        lastUpdateMinute = nowMinute
    }
}

data class Synapse(val pre: String, val post: String, var weight: Double = 0.3)

class Cortex {
    private val neurons = mutableMapOf<String, LifNeuron>()
    private val synapses = mutableListOf<Synapse>()

    fun neuron(name: String): LifNeuron = neurons.getOrPut(name) { LifNeuron(name) }

    fun connect(pre: String, post: String, weight: Double = 0.3) {
        neuron(pre); neuron(post)
        synapses += Synapse(pre, post, weight)
    }

    /** Un événement réel du téléphone. Retourne les anticipations déclenchées. */
    fun event(name: String, nowMinute: Double): List<String> {
        val anticipations = mutableListOf<String>()
        val source = neuron(name)
        source.forceSpike(nowMinute)
        // Propagation bornée en cascade
        var frontier = listOf(name)
        repeat(4) {
            val next = mutableListOf<String>()
            for (syn in synapses.filter { it.pre in frontier }) {
                val target = neuron(syn.post)
                if (target.integrate(syn.weight, nowMinute)) {
                    anticipations += syn.post
                    next += syn.post
                }
            }
            frontier = next
            if (frontier.isEmpty()) return@repeat
        }
        learn(nowMinute)
        return anticipations
    }

    /** STDP : pré avant post renforce, post avant pré affaiblit. */
    private fun learn(nowMinute: Double) {
        for (syn in synapses) {
            val pre = neuron(syn.pre).lastSpikeMinute
            val post = neuron(syn.post).lastSpikeMinute
            if (!pre.isFinite() || !post.isFinite()) continue
            val dt = post - pre
            if (dt in 0.0..60.0) {
                syn.weight = (syn.weight + 0.08 * exp(-dt / 20.0)).coerceAtMost(1.0)
            } else if (dt in -60.0..0.0) {
                syn.weight = (syn.weight - 0.06 * exp(dt / 20.0)).coerceAtLeast(0.0)
            }
        }
        // Homéostasie : normaliser les poids entrants de chaque neurone
        for ((_, incoming) in synapses.groupBy { it.post }) {
            val sum = incoming.sumOf { it.weight }
            if (sum > 1.2) incoming.forEach { it.weight *= 1.2 / sum }
        }
    }

    fun weights(): List<Synapse> = synapses.toList()
}
