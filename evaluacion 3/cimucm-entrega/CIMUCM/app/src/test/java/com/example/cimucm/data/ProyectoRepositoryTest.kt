package com.example.cimucm.data

import com.example.cimucm.data.remote.ApiProyectos
import com.example.cimucm.data.remote.ProyectoDto
import com.example.cimucm.data.remote.aDto
import com.example.cimucm.data.remote.aModelo
import com.example.cimucm.data.repository.ProyectoRepositoryImpl
import com.example.cimucm.model.Proyecto
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ProyectoRepositoryTest {

    private val api = mockk<ApiProyectos>()
    private val repo = ProyectoRepositoryImpl(api)

    private val dto = ProyectoDto(5L, "Titulo", "Linea", "corta", "completa", "Lider", "2025")
    private val modelo = Proyecto("5", "Titulo", "Linea", "corta", "completa", "Lider", "2025")

    @Test
    fun `mapea dto a modelo con id texto`() {
        assertEquals(modelo, dto.aModelo())
        assertEquals("", dto.copy(id = null).aModelo().id)
    }

    @Test
    fun `mapea modelo a dto con id numerico`() {
        assertEquals(dto, modelo.aDto())
        assertNull(modelo.copy(id = "").aDto().id)
    }

    @Test
    fun `obtenerTodos devuelve los proyectos mapeados`() = runTest {
        coEvery { api.listar() } returns listOf(dto)

        val resultado = repo.obtenerTodos()

        assertEquals(Resultado.Exito(listOf(modelo)), resultado)
    }

    @Test
    fun `obtenerTodos convierte una excepcion en Fallo`() = runTest {
        coEvery { api.listar() } throws IOException("sin red")

        assertTrue(repo.obtenerTodos() is Resultado.Fallo)
    }

    @Test
    fun `crear envia el dto y devuelve el proyecto creado`() = runTest {
        coEvery { api.crear(any()) } returns dto

        val resultado = repo.crear(modelo.copy(id = ""))

        assertEquals(Resultado.Exito(modelo), resultado)
        coVerify { api.crear(dto.copy(id = null)) }
    }

    @Test
    fun `actualizar usa el id del proyecto`() = runTest {
        coEvery { api.actualizar(5L, any()) } returns dto

        val resultado = repo.actualizar(modelo)

        assertEquals(Resultado.Exito(modelo), resultado)
        coVerify { api.actualizar(5L, dto) }
    }

    @Test
    fun `actualizar con id invalido devuelve Fallo`() = runTest {
        assertTrue(repo.actualizar(modelo.copy(id = "abc")) is Resultado.Fallo)
    }

    @Test
    fun `eliminar llama al endpoint con el id numerico`() = runTest {
        coEvery { api.eliminar(5L) } just Runs

        val resultado = repo.eliminar("5")

        assertEquals(Resultado.Exito(Unit), resultado)
        coVerify { api.eliminar(5L) }
    }

    @Test
    fun `eliminar con error de red devuelve Fallo`() = runTest {
        coEvery { api.eliminar(any()) } throws IOException()

        assertTrue(repo.eliminar("5") is Resultado.Fallo)
    }
}
