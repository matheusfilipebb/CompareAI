package br.ufu.facom.compareai.data.repository

import android.content.Context
import br.ufu.facom.compareai.data.model.CategoryData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DecisionRepository(private val context: Context) {

    private val gson = Gson()
    private var cachedCategories: MutableList<CategoryData>? = null

    fun getCategories(): List<CategoryData> {
        if (cachedCategories != null) {
            return cachedCategories!!
        }
        val categories = loadCategoriesFromAssets()
        cachedCategories = categories.toMutableList()
        return categories
    }

    fun getCategoryById(id: String): CategoryData? {
        return getCategories().find { it.id == id }
    }

    fun updateCategory(updatedCategory: CategoryData) {
        val list = cachedCategories ?: getCategories().toMutableList()
        val index = list.indexOfFirst { it.id == updatedCategory.id }
        if (index != -1) {
            list[index] = updatedCategory
            cachedCategories = list
        }
    }

    private fun loadCategoriesFromAssets(): List<CategoryData> {
        return try {
            val jsonString = context.assets.open("dados-categorias-ahp-topsis.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<Map<String, List<CategoryData>>>() {}.type
            val map: Map<String, List<CategoryData>> = gson.fromJson(jsonString, type)
            map["categories"] ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
