package br.ufu.facom.compareai

import br.ufu.facom.compareai.data.model.Criterion
import br.ufu.facom.compareai.data.model.CriterionType
import br.ufu.facom.compareai.data.model.Product
import br.ufu.facom.compareai.domain.engine.TopsisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TopsisEngineTest {

    @Test
    fun testTopsisRanking_CalculatesCorrectRankings() {
        val criteria = listOf(
            Criterion("C1", "Desempenho", CriterionType.BENEFIT, "Pts", "CPU"),
            Criterion("C2", "Preço", CriterionType.COST, "R$", "Valor"),
            Criterion("C3", "Bateria", CriterionType.BENEFIT, "Horas", "Autonomia")
        )

        val products = listOf(
            Product("p1", "Prod A", values = mapOf("C1" to 9000.0, "C2" to 10000.0, "C3" to 10.0)),
            Product("p2", "Prod B", values = mapOf("C1" to 5000.0, "C2" to 4000.0, "C3" to 15.0)),
            Product("p3", "Prod C", values = mapOf("C1" to 7000.0, "C2" to 7000.0, "C3" to 8.0))
        )

        val weights = listOf(0.5, 0.3, 0.2)

        val details = TopsisEngine.calculateRanking(products, criteria, weights)
        val results = details.results

        assertEquals(3, results.size)
        val ranks = results.map { it.rankPosition }
        assertEquals(listOf(1, 2, 3), ranks)

        assertTrue(results[0].closenessCoefficient >= results[1].closenessCoefficient)
        assertTrue(results[1].closenessCoefficient >= results[2].closenessCoefficient)

        val winner = results.first()
        assertEquals(1, winner.rankPosition)
        assertNotNull(winner.product)
    }
}
