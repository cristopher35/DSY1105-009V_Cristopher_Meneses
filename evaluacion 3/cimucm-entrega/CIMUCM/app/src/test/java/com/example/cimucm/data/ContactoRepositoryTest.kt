package com.example.cimucm.data

import com.example.cimucm.data.remote.ApiContactos
import com.example.cimucm.data.remote.ContactoDto
import com.example.cimucm.data.remote.aDto
import com.example.cimucm.data.remote.aModelo
import com.example.cimucm.data.repository.ContactoRepositoryImpl
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.Resultado
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ContactoRepositoryTest {

    private val api = mockk<ApiContactos>()
    private val repo = ContactoRepositoryImpl(api)

    private val dto = ContactoDto(3L, "Ana Perez", "ana@uc.cl", "912345678", "Torre", "Mensaje de prueba", "2026-12-02T10:15:30.123456")

    @Test
    fun `dto a modelo formatea la fecha y evita nulos`() {
        val modelo = dto.aModelo()
        assertEquals("3", modelo.id)
        assertEquals("2026-12-02 10:15", modelo.fecha)

        val sinOpcionales = dto.copy(telefono = null, asunto = null, fechaCreacion = null).aModelo()
        assertEquals("", sinOpcionales.telefono)
        assertEquals("", sinOpcionales.asunto)
        assertEquals("", sinOpcionales.fecha)
    }

    @Test
    fun `modelo a dto no envia la fecha`() {
        val solicitud = Solicitud("3", "Ana Perez", "ana@uc.cl", "912345678", "Torre", "Mensaje de prueba", "2026-12-02 10:15")
        val enviado = solicitud.aDto()
        assertEquals(3L, enviado.id)
        assertNull(enviado.fechaCreacion)
        assertNull(solicitud.copy(id = "").aDto().id)
    }

    @Test
    fun `obtenerTodas mapea la lista`() = runTest {
        coEvery { api.listar() } returns listOf(dto)

        val resultado = repo.obtenerTodas() as Resultado.Exito

        assertEquals(1, resultado.datos.size)
        assertEquals("Ana Perez", resultado.datos.first().nombre)
    }

    @Test
    fun `obtenerTodas con error devuelve Fallo`() = runTest {
        coEvery { api.listar() } throws IOException()

        assertTrue(repo.obtenerTodas() is Resultado.Fallo)
    }

    @Test
    fun `crear devuelve la solicitud guardada`() = runTest {
        coEvery { api.crear(any()) } returns dto

        val resultado = repo.crear(dto.aModelo().copy(id = "")) as Resultado.Exito

        assertEquals("3", resultado.datos.id)
    }

    @Test
    fun `actualizar usa el id numerico`() = runTest {
        coEvery { api.actualizar(3L, any()) } returns dto

        val resultado = repo.actualizar(dto.aModelo())

        assertTrue(resultado is Resultado.Exito)
        coVerify { api.actualizar(3L, any()) }
    }

    @Test
    fun `actualizar con id invalido devuelve Fallo`() = runTest {
        assertTrue(repo.actualizar(dto.aModelo().copy(id = "")) is Resultado.Fallo)
    }

    @Test
    fun `eliminar llama al endpoint`() = runTest {
        coEvery { api.eliminar(3L) } just Runs

        assertEquals(Resultado.Exito(Unit), repo.eliminar("3"))
    }
}
