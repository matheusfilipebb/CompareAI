package br.ufu.facom.compareai.data.repository

import br.ufu.facom.compareai.data.model.CategoryData
import br.ufu.facom.compareai.data.source.CategoryDataSource
import br.ufu.facom.compareai.data.source.CatalogResult
import br.ufu.facom.compareai.domain.engine.DecisionValidation

class DecisionRepository(private val source: CategoryDataSource) {
    private var cachedCategories: List<CategoryData> = emptyList()

    suspend fun getCategories(): CatalogResult {
        val result = source.loadCategories()
        DecisionValidation.validateCatalog(result.categories)
        cachedCategories = result.categories
        return result
    }

    fun getCategoryById(id: String): CategoryData? = cachedCategories.find { it.id == id }
}
