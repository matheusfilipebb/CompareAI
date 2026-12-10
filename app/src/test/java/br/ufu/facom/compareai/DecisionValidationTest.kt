package br.ufu.facom.compareai

import br.ufu.facom.compareai.data.model.Criterion
import br.ufu.facom.compareai.data.model.CriterionType
import br.ufu.facom.compareai.data.model.Product
import br.ufu.facom.compareai.domain.engine.AhpEngine
import br.ufu.facom.compareai.domain.engine.DecisionValidation
import br.ufu.facom.compareai.domain.engine.TopsisEngine
import org.junit.Assert.*
import org.junit.Test

class DecisionValidationTest {
    private val criteria = listOf(Criterion("price", "Preço", CriterionType.COST, "R$", ""))

    @Test fun rejectsInvalidInputs() {
        assertFalse(DecisionValidation.validValue(null))
        assertFalse(DecisionValidation.validValue(Double.NaN))
        assertFalse(DecisionValidation.validValue(Double.POSITIVE_INFINITY))
        assertFalse(DecisionValidation.validValue(-1.0))
        assertTrue(DecisionValidation.validValue(0.0))
    }

    @Test fun inconsistentMatrixIsBlocked() {
        val m = listOf(listOf(1.0, 9.0, 1.0/9.0), listOf(1.0/9.0, 1.0, 9.0), listOf(9.0, 1.0/9.0, 1.0))
        assertFalse(AhpEngine.calculateWeightsAndConsistency(m).isConsistent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidMatrixIsRejected() {
        AhpEngine.calculateWeightsAndConsistency(listOf(listOf(1.0, 0.0), listOf(1.0, 1.0)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingCriterionIsRejected() {
        TopsisEngine.calculateRanking(listOf(Product("1", "A"), Product("2", "B")), criteria, listOf(1.0))
    }

    @Test fun costCriterionFavorsLowerValue() {
        val products = listOf(Product("1", "A", values = mapOf("price" to 100.0)), Product("2", "B", values = mapOf("price" to 50.0)))
        val result = TopsisEngine.calculateRanking(products, criteria, listOf(1.0)).results
        assertEquals("2", result.first().product.id)
        assertEquals(1.0, result.first().closenessCoefficient, 0.0001)
        assertEquals(0.0, result.last().closenessCoefficient, 0.0001)
    }

    @Test fun identicalAlternativesHaveEqualCoefficient() {
        val products = listOf(Product("1", "A", values = mapOf("price" to 50.0)), Product("2", "B", values = mapOf("price" to 50.0)))
        val result = TopsisEngine.calculateRanking(products, criteria, listOf(1.0)).results
        assertEquals(0.5, result.first().closenessCoefficient, 0.0001)
        assertEquals(0.5, result.last().closenessCoefficient, 0.0001)
    }
}
