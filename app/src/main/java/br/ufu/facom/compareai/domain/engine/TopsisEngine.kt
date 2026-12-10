package br.ufu.facom.compareai.domain.engine

import br.ufu.facom.compareai.data.model.Criterion
import br.ufu.facom.compareai.data.model.CriterionType
import br.ufu.facom.compareai.data.model.DecisionResult
import br.ufu.facom.compareai.data.model.Product
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class TopsisCalculationDetails(
    val results: List<DecisionResult>,
    val normalizedWeightedMatrix: List<List<Double>>,
    val idealPositive: List<Double>,
    val idealNegative: List<Double>
)

object TopsisEngine {

    fun calculateRanking(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: List<Double>
    ): TopsisCalculationDetails {
        val m = products.size
        val n = criteria.size

        require(DecisionValidation.validProducts(products, criteria)) { "Valores de produtos inválidos." }
        require(weights.size == n && weights.all { it.isFinite() && it >= 0.0 } && kotlin.math.abs(weights.sum() - 1.0) < 0.001) { "Pesos inválidos." }

        val rawMatrix = Array(m) { DoubleArray(n) }
        for (i in 0 until m) {
            val p = products[i]
            for (j in 0 until n) {
                val c = criteria[j]
                rawMatrix[i][j] = p.values.getValue(c.id)
            }
        }

        val normDenominators = DoubleArray(n)
        for (j in 0 until n) {
            var sumSq = 0.0
            for (i in 0 until m) {
                val valSq = rawMatrix[i][j] * rawMatrix[i][j]
                sumSq += valSq
            }
            normDenominators[j] = if (sumSq > 0.0) sqrt(sumSq) else 1.0
        }

        val weightedMatrix = List(m) { DoubleArray(n) }
        for (i in 0 until m) {
            for (j in 0 until n) {
                val r = rawMatrix[i][j] / normDenominators[j]
                val w = weights[j]
                weightedMatrix[i][j] = r * w
            }
        }

        val idealPositive = DoubleArray(n)
        val idealNegative = DoubleArray(n)

        for (j in 0 until n) {
            val criterionType = criteria[j].type
            var colMin = weightedMatrix[0][j]
            var colMax = weightedMatrix[0][j]

            for (i in 1 until m) {
                colMin = min(colMin, weightedMatrix[i][j])
                colMax = max(colMax, weightedMatrix[i][j])
            }

            if (criterionType == CriterionType.BENEFIT) {
                idealPositive[j] = colMax
                idealNegative[j] = colMin
            } else {
                idealPositive[j] = colMin
                idealNegative[j] = colMax
            }
        }

        val unrankedResults = mutableListOf<DecisionResult>()

        for (i in 0 until m) {
            var sumSqDistPos = 0.0
            var sumSqDistNeg = 0.0

            for (j in 0 until n) {
                val vij = weightedMatrix[i][j]
                val diffPos = vij - idealPositive[j]
                val diffNeg = vij - idealNegative[j]

                sumSqDistPos += diffPos * diffPos
                sumSqDistNeg += diffNeg * diffNeg
            }

            val dPlus = sqrt(sumSqDistPos)
            val dMinus = sqrt(sumSqDistNeg)

            val denomCC = dPlus + dMinus
            val cc = if (denomCC > 0.0) dMinus / denomCC else 0.5

            unrankedResults.add(
                DecisionResult(
                    product = products[i],
                    distanceToIdeal = dPlus,
                    distanceToAntiIdeal = dMinus,
                    closenessCoefficient = cc,
                    rankPosition = 0
                )
            )
        }

        val sortedResults = unrankedResults.sortedByDescending { it.closenessCoefficient }
            .mapIndexed { index, res ->
                res.copy(rankPosition = index + 1)
            }

        val matrixAsList = weightedMatrix.map { it.toList() }

        return TopsisCalculationDetails(
            results = sortedResults,
            normalizedWeightedMatrix = matrixAsList,
            idealPositive = idealPositive.toList(),
            idealNegative = idealNegative.toList()
        )
    }
}
