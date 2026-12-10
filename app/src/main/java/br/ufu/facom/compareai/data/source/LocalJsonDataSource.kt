package br.ufu.facom.compareai.data.source

import android.content.Context
import br.ufu.facom.compareai.data.model.CategoryData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalJsonDataSource(context: Context) : CategoryDataSource {
    private val appContext = context.applicationContext
    override suspend fun loadCategories(): CatalogResult = withContext(Dispatchers.IO) {
        val json = appContext.assets.open("dados-categorias-ahp-topsis.json")
            .bufferedReader().use { it.readText() }
        val type = object : TypeToken<Map<String, List<CategoryData>>>() {}.type
        val data: Map<String, List<CategoryData>> = Gson().fromJson(json, type)
        CatalogResult(data["categories"].orEmpty(), "JSON local (modo demonstração)")
    }
}
