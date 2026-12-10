package br.ufu.facom.compareai.data.source

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

object CategorySourceFactory {
    fun create(context: Context): CategoryDataSource =
        if (FirebaseApp.getApps(context).any { it.name == FirebaseApp.DEFAULT_APP_NAME }) {
            FirestoreDataSource(FirebaseFirestore.getInstance())
        } else {
            LocalJsonDataSource(context)
        }
}
