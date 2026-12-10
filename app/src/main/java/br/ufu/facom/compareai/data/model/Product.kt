package br.ufu.facom.compareai.data.model

data class Product(
    val id: String,
    val name: String,
    val model: String? = null,
    val manufacturer: String? = null,
    val values: Map<String, Double> = emptyMap(),
    val imageUrl: String? = null,
    val imageCredit: String? = null,
    val imageSourceUrl: String? = null
)
