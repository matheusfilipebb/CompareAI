package br.ufu.facom.compareai.data.source

import br.ufu.facom.compareai.data.model.CategoryData

interface CategoryDataSource {
    suspend fun loadCategories(): CatalogResult
}

data class CatalogResult(val categories: List<CategoryData>, val source: String)
