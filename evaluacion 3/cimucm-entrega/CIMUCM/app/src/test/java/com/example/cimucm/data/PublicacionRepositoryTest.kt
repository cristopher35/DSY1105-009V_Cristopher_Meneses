package com.example.cimucm.data

import com.example.cimucm.data.remote.ApiCrossref
import com.example.cimucm.data.remote.CrossrefAutor
import com.example.cimucm.data.remote.CrossrefFecha
import com.example.cimucm.data.remote.CrossrefItem
import com.example.cimucm.data.remote.CrossrefMensaje
import com.example.cimucm.data.remote.CrossrefRespuesta
import com.example.cimucm.data.repository.PublicacionRepositoryImpl
import com.example.cimucm.data.repository.PublicacionRepositoryImpl.Companion.aPublicacion
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PublicacionRepositoryTest {

    private val api = mockk<ApiCrossref>()
    private val repo = PublicacionRepositoryImpl(api)

    private val item = CrossrefItem(
        title = listOf("Mass timber buildings"),
        author = listOf(CrossrefAutor("Ana", "Perez"), CrossrefAutor("Luis", "Soto")),
        issued = CrossrefFecha(listOf(listOf(2021, 5, 1))),
        containerTitle = listOf("Journal of Wood"),
        doi = "10.1000/abc"
    )

    @Test
    fun `convierte cada linea de investigacion en una consulta en ingles`() {
        assertEquals("tall timber buildings", PublicacionRepositoryImpl.consultaPara("Edificación en Altura"))
        assertEquals("timber construction carbon footprint", PublicacionRepositoryImpl.consultaPara("Sustentabilidad y Clima"))
        assertEquals("bio-based wood adhesives", PublicacionRepositoryImpl.consultaPara("Tecnología de Materiales"))
        assertEquals("cross laminated timber", PublicacionRepositoryImpl.consultaPara("Otra linea"))
    }

    @Test
    fun `mapea un item completo a publicacion`() {
        val p = item.aPublicacion()
        assertEquals("10.1000/abc", p.id)
        assertEquals("Mass timber buildings", p.titulo)
        assertEquals("Ana Perez, Luis Soto", p.autores)
        assertEquals("2021", p.anio)
        assertEquals("Journal of Wood", p.revista)
    }

    @Test
    fun `usa valores por defecto cuando faltan datos`() {
        val p = CrossrefItem(null, null, null, null, null).aPublicacion()
        assertEquals("(Sin título)", p.titulo)
        assertEquals("Autor no informado", p.autores)
        assertEquals("s/f", p.anio)
        assertEquals("Sin revista", p.revista)
        assertEquals("(Sin título)", p.id)
    }

    @Test
    fun `con mas de tres autores agrega et al`() {
        val muchos = item.copy(
            author = listOf("A", "B", "C", "D").map { CrossrefAutor(it, "X") }
        )
        assertEquals("A X, B X, C X et al.", muchos.aPublicacion().autores)
    }

    @Test
    fun `buscarPorLinea consulta Crossref y mapea los resultados`() = runTest {
        coEvery { api.buscar(any(), any(), any()) } returns CrossrefRespuesta(CrossrefMensaje(listOf(item)))

        val resultado = repo.buscarPorLinea("Edificación en Altura") as Resultado.Exito

        assertEquals(1, resultado.datos.size)
        coVerify { api.buscar("tall timber buildings", 5, any()) }
    }

    @Test
    fun `respuesta sin items devuelve lista vacia`() = runTest {
        coEvery { api.buscar(any(), any(), any()) } returns CrossrefRespuesta(null)

        assertEquals(Resultado.Exito(emptyList<Any>()), repo.buscarPorLinea("x"))
    }

    @Test
    fun `error de red devuelve Fallo`() = runTest {
        coEvery { api.buscar(any(), any(), any()) } throws IOException()

        assertTrue(repo.buscarPorLinea("x") is Resultado.Fallo)
    }
}
