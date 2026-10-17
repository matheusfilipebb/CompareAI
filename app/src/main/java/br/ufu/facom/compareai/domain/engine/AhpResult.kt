package br.ufu.facom.compareai.domain.engine

data class AhpResult(
    val weights: List<Double>,         // Vetor de pesos w_j
    val maxEigenvalue: Double,         // Autovalor Máximo (lambda_max)
    val consistencyIndex: Double,      // Índice de Consistência (IC / CI)
    val consistencyRatio: Double,      // Razão de Consistência (RC / CR)
    val isConsistent: Boolean          // Validação: RC <= 0.10
)
