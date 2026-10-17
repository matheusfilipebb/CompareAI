package br.ufu.facom.compareai

import br.ufu.facom.compareai.domain.engine.AhpEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AhpEngineTest {

    @Test
    fun testAhpWeightsAndConsistency_ConsistentMatrix() {
        val matrix = listOf(
            listOf(1.0, 3.0, 2.0, 4.0, 3.0),
            listOf(1.0/3.0, 1.0, 0.5, 2.0, 1.0),
            listOf(0.5, 2.0, 1.0, 3.0, 2.0),
            listOf(0.25, 0.5, 1.0/3.0, 1.0, 0.5),
            listOf(1.0/3.0, 1.0, 0.5, 2.0, 1.0)
        )

        val result = AhpEngine.calculateWeightsAndConsistency(matrix)

        assertEquals(5, result.weights.size)
        val sumWeights = result.weights.sum()
        assertEquals(1.0, sumWeights, 0.001)

        assertTrue("A matriz deve ser consistente (RC <= 0.10)", result.consistencyRatio <= 0.10)
        assertTrue(result.isConsistent)
    }

    @Test
    fun testAhpWeights_IdentityMatrix() {
        val matrix = List(5) { i -> List(5) { j -> if (i == j) 1.0 else 1.0 } }

        val result = AhpEngine.calculateWeightsAndConsistency(matrix)

        for (w in result.weights) {
            assertEquals(0.20, w, 0.001)
        }
        assertEquals(0.0, result.consistencyRatio, 0.001)
        assertTrue(result.isConsistent)
    }
}
