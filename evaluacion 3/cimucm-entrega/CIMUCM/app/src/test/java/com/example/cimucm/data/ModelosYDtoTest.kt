package com.example.cimucm.data

import com.example.cimucm.data.remote.ContactoDto
import com.example.cimucm.data.remote.CrossrefAutor
import com.example.cimucm.data.remote.CrossrefFecha
import com.example.cimucm.data.remote.CrossrefItem
import com.example.cimucm.data.remote.CrossrefMensaje
import com.example.cimucm.data.remote.CrossrefRespuesta
import com.example.cimucm.data.remote.aDto
import com.example.cimucm.data.remote.aModelo
import com.example.cimucm.model.Oportunidad
import com.example.cimucm.model.Publicacion
import com.example.cimucm.model.Solicitud
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModelosYDtoTest {

    @Test
    fun `ContactoDto se mapea a Solicitud con fecha legible`() {
        val dto = ContactoDto(7L, "Ana", "a@b.cl", null, null, "hola", "2026-12-02T10:15:30.123")
        val s = dto.aModelo()
        assertEquals("7", s.id)
        assertEquals("", s.telefono)
        assertEquals("", s.asunto)
        assertEquals("2026-12-02 10:15", s.fecha)
    }

    @Test
    fun `Solicitud se mapea a dto con id numerico o nulo`() {
        val s = Solicitud(id = "7", nombre = "Ana", email = "a@b.cl", mensaje = "hola")
        assertEquals(7L, s.aDto().id)
        assertNull(s.copy(id = "").aDto().id)
    }

    @Test
    fun `data classes del modelo cumplen igualdad y copia`() {
        val o = Oportunidad("1", "t", "a", "tipo", "d")
        assertEquals(o, o.copy())
        assertNotEquals(o, o.copy(id = "2"))
        assertEquals(o.hashCode(), o.copy().hashCode())
        assertEquals(true, o.toString().contains("Oportunidad"))

        val p = Publicacion("1", "t", "autor", "2020", "rev")
        assertEquals(p, p.copy())
        assertNotEquals(p, p.copy(anio = "2021"))
        assertEquals(p.hashCode(), p.copy().hashCode())
        assertEquals(true, p.toString().contains("Publicacion"))

        val s = Solicitud(nombre = "n", email = "e", mensaje = "m")
        assertEquals(s, s.copy())
        assertEquals(s.hashCode(), s.copy().hashCode())
        assertEquals(true, s.toString().contains("Solicitud"))
    }

    @Test
    fun `DTOs de Crossref guardan sus campos`() {
        val item = CrossrefItem(
            listOf("T"), listOf(CrossrefAutor("A", "B")),
            CrossrefFecha(listOf(listOf(2024))), listOf("Rev"), "10.1/x"
        )
        val resp = CrossrefRespuesta(CrossrefMensaje(listOf(item)))
        assertEquals(item, resp.message?.items?.first())
        assertEquals(item.copy(), item)
        assertEquals(item.hashCode(), item.copy().hashCode())
        assertEquals(CrossrefAutor("A", "B"), item.author?.first())
        assertEquals(2024, item.issued?.dateParts?.first()?.first())
    }
}
