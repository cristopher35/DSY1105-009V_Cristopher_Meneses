package com.example.cimucm.data.local

import android.content.Context

// Abstracción del almacenamiento local de favoritos (permite probar el ViewModel sin Android)
interface FavoritosStorage {
    fun cargar(): Set<String>
    fun guardar(ids: Set<String>)
}

// Implementación real con SharedPreferences
class SharedPrefsFavoritosStorage(context: Context) : FavoritosStorage {
    private val prefs = context.getSharedPreferences("cim_favoritos_prefs", Context.MODE_PRIVATE)

    override fun cargar(): Set<String> =
        prefs.getStringSet("ids_favoritos", emptySet()) ?: emptySet()

    override fun guardar(ids: Set<String>) {
        prefs.edit().putStringSet("ids_favoritos", ids).apply()
    }
}
