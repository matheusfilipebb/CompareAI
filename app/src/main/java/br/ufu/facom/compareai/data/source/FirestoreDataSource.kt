package br.ufu.facom.compareai.data.source

import android.util.Log
import br.ufu.facom.compareai.data.model.CategoryData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreDataSource(private val firestore: FirebaseFirestore) : CategoryDataSource {
    override suspend fun loadCategories(): CatalogResult {
        val snapshot = firestore.collection("categories").get(Source.DEFAULT).await()
        return withContext(Dispatchers.Default) {
            val gson = Gson()
            val categories = snapshot.documents.map { document ->
                val json = gson.toJsonTree(requireNotNull(document.data)).asJsonObject
                json.addProperty("id", document.id)
                // Firestore stores each matrix row as a map {row: [...]}, not as a nested array.
                val matrix = json.getAsJsonArray("pairwiseMatrix")
                val converted = com.google.gson.JsonArray()
                matrix.forEach { entry -> converted.add(entry.asJsonObject.getAsJsonArray("row")) }
                json.add("pairwiseMatrix", converted)
                gson.fromJson(json, CategoryData::class.java)
            }.sortedBy { it.id }
            val source = if (snapshot.metadata.isFromCache) "Firestore (cache offline)" else "Firestore (servidor)"
            Log.i("CompareAI", "Catalogo: ${categories.size} categorias; origem: $source")
            CatalogResult(categories, source)
        }
    }
}
