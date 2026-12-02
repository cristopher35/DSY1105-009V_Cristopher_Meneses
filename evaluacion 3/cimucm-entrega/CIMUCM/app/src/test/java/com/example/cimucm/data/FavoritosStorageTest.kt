package com.example.cimucm.data

import android.content.Context
import android.content.SharedPreferences
import com.example.cimucm.data.local.SharedPrefsFavoritosStorage
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritosStorageTest {

    private val prefs = mockk<SharedPreferences>()
    private val editor = mockk<SharedPreferences.Editor>(relaxed = true)
    private val context = mockk<Context> {
        every { getSharedPreferences("cim_favoritos_prefs", Context.MODE_PRIVATE) } returns prefs
    }
    private val storage = SharedPrefsFavoritosStorage(context)

    @Test
    fun `cargar devuelve los ids guardados`() {
        every { prefs.getStringSet("ids_favoritos", emptySet()) } returns setOf("1", "2")
        assertEquals(setOf("1", "2"), storage.cargar())
    }

    @Test
    fun `cargar devuelve vacio si no hay datos`() {
        every { prefs.getStringSet("ids_favoritos", emptySet()) } returns null
        assertEquals(emptySet<String>(), storage.cargar())
    }

    @Test
    fun `guardar escribe el conjunto de ids`() {
        every { prefs.edit() } returns editor
        every { editor.putStringSet(any(), any()) } returns editor

        storage.guardar(setOf("3"))

        verify { editor.putStringSet("ids_favoritos", setOf("3")) }
        verify { editor.apply() }
    }
}
