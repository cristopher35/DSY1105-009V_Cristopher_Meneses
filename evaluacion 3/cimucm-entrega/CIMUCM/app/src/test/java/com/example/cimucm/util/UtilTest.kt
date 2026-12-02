package com.example.cimucm.util

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class UtilTest {

    // ---- mensajeDeError ----
    @Test
    fun `error de red muestra mensaje de conexion`() {
        assertTrue(mensajeDeError(IOException()).contains("No se pudo conectar"))
    }

    @Test
    fun `error HTTP incluye el codigo`() {
        val respuesta = Response.error<Any>(500, "".toResponseBody("text/plain".toMediaType()))
        assertTrue(mensajeDeError(HttpException(respuesta)).contains("500"))
    }

    @Test
    fun `otros errores usan su mensaje o uno por defecto`() {
        assertEquals("falló algo", mensajeDeError(IllegalStateException("falló algo")))
        assertEquals("Ocurrió un error inesperado.", mensajeDeError(IllegalStateException()))
    }

    // ---- Resultado / llamadaSegura ----
    @Test
    fun `llamadaSegura devuelve Exito`() = runTest {
        assertEquals(Resultado.Exito(42), llamadaSegura { 42 })
    }

    @Test
    fun `llamadaSegura convierte excepciones en Fallo`() = runTest {
        val resultado = llamadaSegura<Int> { throw IOException("x") }
        assertTrue(resultado is Resultado.Fallo)
    }

    @Test
    fun `llamadaSegura no traga la cancelacion de corrutinas`() = runTest {
        try {
            llamadaSegura<Int> { throw CancellationException("cancelada") }
            fail("Debía propagar la cancelación")
        } catch (e: CancellationException) {
            assertEquals("cancelada", e.message)
        }
    }

    @Test
    fun `fold ejecuta la rama correcta`() {
        assertEquals("ok 1", Resultado.Exito(1).fold({ "ok $it" }, { "error" }))
        assertEquals("error x", Resultado.Fallo(IOException("x")).fold({ "ok" }, { "error ${it.message}" }))
    }

    // ---- ValidadorProyecto ----
    @Test
    fun `proyecto valido no tiene errores`() {
        val errores = ValidadorProyecto.validar("Titulo", "Linea", "corta", "completa", "Lider", "2025")
        assertTrue(errores.isEmpty())
    }

    @Test
    fun `campos vacios generan un error por campo`() {
        val errores = ValidadorProyecto.validar("", " ", "", "", "", "")
        assertEquals(
            setOf("titulo", "lineaInvestigacion", "descripcionCorta", "descripcionCompleta", "lider", "anio"),
            errores.keys
        )
    }

    @Test
    fun `valida largos maximos`() {
        val errores = ValidadorProyecto.validar(
            "a".repeat(151), "Linea", "b".repeat(301), "c".repeat(2001), "Lider", "2025"
        )
        assertEquals(setOf("titulo", "descripcionCorta", "descripcionCompleta"), errores.keys)
    }

    @Test
    fun `el año debe tener 4 digitos`() {
        assertTrue(ValidadorProyecto.validar("T", "L", "c", "d", "Li", "25").containsKey("anio"))
        assertTrue(ValidadorProyecto.validar("T", "L", "c", "d", "Li", "abcd").containsKey("anio"))
        assertTrue(ValidadorProyecto.validar("T", "L", "c", "d", "Li", "2025").isEmpty())
    }
}
