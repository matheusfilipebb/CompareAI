package br.ufu.facom.compareai.data.model

data class CategoryData(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String = "category",
    val criteria: List<Criterion>,
    val pairwiseMatrix: List<List<Double>>,
    val products: List<Product>
)
