package br.ufu.facom.compareai.domain.engine

import kotlin.math.abs

object AhpEngine {

    private val RANDOM_INDEX_MAP = mapOf(
        1 to 0.00,
        2 to 0.00,
        3 to 0.58,
        4 to 0.90,
        5 to 1.12,
        6 to 1.24,
        7 to 1.32,
        8 to 1.41,
        9 to 1.45,
        10 to 1.49
    )

    fun calculateWeightsAndConsistency(matrix: List<List<Double>>): AhpResult {
        val n = matrix.size
        if (n == 0) {
            return AhpResult(emptyList(), 0.0, 0.0, 0.0, true)
        }

        val columnSums = DoubleArray(n) { 0.0 }
        for (j in 0 until n) {
            var sum = 0.0
            for (i in 0 until n) {
                sum += matrix[i][j]
            }
            columnSums[j] = sum
        }

        val weights = DoubleArray(n) { 0.0 }
        for (i in 0 until n) {
            var rowSumNormalized = 0.0
            for (j in 0 until n) {
                val colSum = if (columnSums[j] != 0.0) columnSums[j] else 1.0
                rowSumNormalized += matrix[i][j] / colSum
            }
            weights[i] = rowSumNormalized / n
        }

        var lambdaSum = 0.0
        for (i in 0 until n) {
            var awi = 0.0
            for (j in 0 until n) {
                awi += matrix[i][j] * weights[j]
            }
            val wVal = if (weights[i] != 0.0) weights[i] else 1.0
            lambdaSum += awi / wVal
        }
        val lambdaMax = lambdaSum / n

        val ci = if (n > 1) (lambdaMax - n) / (n - 1) else 0.0
        val absCi = abs(ci)

        val ri = RANDOM_INDEX_MAP[n] ?: 1.12
        val cr = if (ri > 0.0) absCi / ri else 0.0

        val isConsistent = cr <= 0.10000001

        return AhpResult(
            weights = weights.toList(),
            maxEigenvalue = lambdaMax,
            consistencyIndex = absCi,
            consistencyRatio = cr,
            isConsistent = isConsistent
        )
    }
}
