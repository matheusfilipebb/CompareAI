package br.ufu.facom.compareai.data.model

data class DecisionResult(
    val product: Product,
    val distanceToIdeal: Double,     // d+ (Distância à Solução Ideal Positiva)
    val distanceToAntiIdeal: Double, // d- (Distância à Solução Ideal Negativa)
    val closenessCoefficient: Double,// CC_i (Coeficiente de Proximidade Relativa)
    val rankPosition: Int            // Posição no Ranking (1 = Vencedor)
)
