package br.ufu.facom.compareai.data.model

enum class CriterionType {
    BENEFIT, // Quanto maior, melhor (Max)
    COST     // Quanto menor, melhor (Min)
}

data class Criterion(
    val id: String,
    val name: String,
    val type: CriterionType,
    val unit: String,
    val description: String
)
