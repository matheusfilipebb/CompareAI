package br.ufu.facom.compareai.domain.engine

import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.model.Product
import br.ufu.facom.compareai.data.model.Criterion
import kotlin.math.abs

object DecisionValidation {
    fun validValue(value: Double?): Boolean = value != null && value.isFinite() && value >= 0.0

    fun validProducts(products: List<Product>, criteria: List<Criterion>): Boolean =
        products.size >= 2 && criteria.isNotEmpty() && products.all { product ->
            criteria.all { criterion -> validValue(product.values[criterion.id]) }
        }

    fun validMatrix(matrix: List<List<Double>>, count: Int): Boolean {
        if (count !in 1..10 || matrix.size != count || matrix.any { it.size != count }) return false
        if (matrix.any { row -> row.any { !it.isFinite() || it <= 0.0 } }) return false
        return matrix.indices.all { i ->
            abs(matrix[i][i] - 1.0) < 0.0001 && matrix.indices.all { j ->
                abs(matrix[i][j] * matrix[j][i] - 1.0) < 0.001
            }
        }
    }

    fun validateCatalog(categories: List<CategoryData>) {
        require(categories.isNotEmpty()) { "Catálogo vazio. Verifique a coleção categories." }
        require(categories.map { it.id }.distinct().size == categories.size) { "Categorias duplicadas." }
        categories.forEach { category ->
            require(category.id.isNotBlank() && category.name.isNotBlank()) { "Categoria inválida." }
            require(category.criteria.map { it.id }.distinct().size == category.criteria.size && category.criteria.all { it.id.isNotBlank() && it.type.name.isNotBlank() }) { "Critérios inválidos." }
            require(validMatrix(category.pairwiseMatrix, category.criteria.size)) { "Matriz AHP inválida em ${category.name}." }
            require(category.products.map { it.id }.distinct().size == category.products.size && validProducts(category.products, category.criteria)) { "Dados incompletos em ${category.name}." }
        }
    }
}
