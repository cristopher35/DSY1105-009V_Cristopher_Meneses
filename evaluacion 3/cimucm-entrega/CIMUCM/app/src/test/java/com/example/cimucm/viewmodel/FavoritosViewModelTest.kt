package com.example.cimucm.viewmodel

import com.example.cimucm.data.local.FavoritosStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritosViewModelTest {

    // Almacenamiento falso en memoria (reemplaza a SharedPreferences)
    private class AlmacenFalso(var ids: Set<String> = emptySet()) : FavoritosStorage {
        override fun cargar(): Set<String> = ids
        override fun guardar(ids: Set<String>) {
            this.ids = ids
        }
    }

    @Test
    fun `carga los favoritos guardados al iniciar`() {
        val vm = FavoritosViewModel(AlmacenFalso(setOf("1", "2")))
        assertTrue(vm.esFavorito("1"))
        assertTrue(vm.esFavorito("2"))
        assertFalse(vm.esFavorito("3"))
    }

    @Test
    fun `alternar agrega y persiste`() {
        val almacen = AlmacenFalso()
        val vm = FavoritosViewModel(almacen)

        vm.alternarFavorito("5")

        assertTrue(vm.esFavorito("5"))
        assertEquals(setOf("5"), almacen.ids)
    }

    @Test
    fun `alternar dos veces quita el favorito`() {
        val almacen = AlmacenFalso()
        val vm = FavoritosViewModel(almacen)

        vm.alternarFavorito("5")
        vm.alternarFavorito("5")

        assertFalse(vm.esFavorito("5"))
        assertTrue(almacen.ids.isEmpty())
    }

    @Test
    fun `quitar elimina un favorito existente y persiste`() {
        val almacen = AlmacenFalso(setOf("1", "2"))
        val vm = FavoritosViewModel(almacen)

        vm.quitar("1")

        assertFalse(vm.esFavorito("1"))
        assertEquals(setOf("2"), almacen.ids)
    }

    @Test
    fun `quitar un id inexistente no cambia nada`() {
        val almacen = AlmacenFalso(setOf("1"))
        val vm = FavoritosViewModel(almacen)

        vm.quitar("99")

        assertEquals(setOf("1"), almacen.ids)
        assertEquals(1, vm.favoritosIds.size)
    }
}
