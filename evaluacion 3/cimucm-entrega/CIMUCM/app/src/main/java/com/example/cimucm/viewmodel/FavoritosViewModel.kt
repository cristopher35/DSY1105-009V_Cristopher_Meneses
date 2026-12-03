package com.example.cimucm.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.cimucm.data.local.FavoritosStorage

// ViewModel que gestiona favoritos con almacenamiento local (SharedPreferences) (IE 2.3.1)
class FavoritosViewModel(private val almacenamiento: FavoritosStorage) : ViewModel() {

    // Lista observable de IDs favoritos
    val favoritosIds = mutableStateListOf<String>()

    init {
        // Carga los favoritos guardados al iniciar la app
        favoritosIds.addAll(almacenamiento.cargar())
    }

    // Comprueba si un elemento está marcado como favorito
    fun esFavorito(id: String): Boolean = favoritosIds.contains(id)

    // Alterna favorito y persiste en disco de inmediato
    fun alternarFavorito(id: String) {
        if (favoritosIds.contains(id)) {
            favoritosIds.remove(id)
        } else {
            favoritosIds.add(id)
        }
        almacenamiento.guardar(favoritosIds.toSet())
    }

    // Quita un favorito si existe (por ejemplo, cuando se elimina el proyecto)
    fun quitar(id: String) {
        if (favoritosIds.remove(id)) {
            almacenamiento.guardar(favoritosIds.toSet())
        }
    }
}
