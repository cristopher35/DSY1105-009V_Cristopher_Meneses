package com.example.cimucm.data

import com.example.cimucm.data.remote.ConfigRed
import com.example.cimucm.data.remote.RetrofitClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DatosYConfigTest {

    @Test
    fun `oportunidades simuladas tienen datos completos y ids unicos`() {
        val lista = DatosSimulados.oportunidades
        assertEquals(2, lista.size)
        assertEquals(lista.size, lista.map { it.id }.toSet().size)
        assertTrue(lista.all { it.titulo.isNotBlank() && it.area.isNotBlank() && it.descripcion.isNotBlank() })
    }

    @Test
    fun `ConfigRed arma las urls con los puertos de cada microservicio`() {
        assertEquals("http://10.0.2.2:8081/", ConfigRed.URL_PROYECTOS)
        assertEquals("http://10.0.2.2:8082/", ConfigRed.URL_CONTACTOS)
        assertEquals("https://api.crossref.org/", ConfigRed.URL_CROSSREF)
    }

    @Test
    fun `RetrofitClient crea las tres APIs y reutiliza la instancia`() {
        assertNotNull(RetrofitClient.proyectos)
        assertNotNull(RetrofitClient.contactos)
        assertNotNull(RetrofitClient.crossref)
        assertSame(RetrofitClient.proyectos, RetrofitClient.proyectos)
    }
}
