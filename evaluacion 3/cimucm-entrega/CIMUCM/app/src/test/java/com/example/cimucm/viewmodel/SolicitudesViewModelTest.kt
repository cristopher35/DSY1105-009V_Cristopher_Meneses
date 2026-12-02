package com.example.cimucm.viewmodel

import com.example.cimucm.MainDispatcherRule
import com.example.cimucm.data.repository.ContactoRepository
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class SolicitudesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<ContactoRepository>()

    private fun solicitud(id: String, mensaje: String = "Mensaje de prueba $id") = Solicitud(
        id = id, nombre = "Ana Perez", email = "ana@uc.cl", mensaje = mensaje
    )

    @Test
    fun `carga las solicitudes al iniciar`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(listOf(solicitud("1"), solicitud("2")))

        val vm = SolicitudesViewModel(repo)

        assertEquals(2, vm.estado.value.datos.size)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun `si falla la carga expone el error`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Fallo(IOException())

        val vm = SolicitudesViewModel(repo)

        assertNotNull(vm.estado.value.error)
    }

    @Test
    fun `editarMensaje actualiza la solicitud en la lista`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(listOf(solicitud("1")))
        val enviada = slot<Solicitud>()
        coEvery { repo.actualizar(capture(enviada)) } answers { Resultado.Exito(enviada.captured) }
        val vm = SolicitudesViewModel(repo)

        vm.editarMensaje(solicitud("1"), "  Mensaje editado con espacios  ")

        assertEquals("Mensaje editado con espacios", enviada.captured.mensaje)
        assertEquals("Mensaje editado con espacios", vm.estado.value.datos.first().mensaje)
        assertEquals("Solicitud actualizada", vm.mensaje.value)
    }

    @Test
    fun `si editar falla muestra mensaje de error`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(listOf(solicitud("1")))
        coEvery { repo.actualizar(any()) } returns Resultado.Fallo(IOException())
        val vm = SolicitudesViewModel(repo)

        vm.editarMensaje(solicitud("1"), "Otro mensaje valido")

        assertTrue(vm.mensaje.value!!.startsWith("No se pudo actualizar"))
        assertEquals("Mensaje de prueba 1", vm.estado.value.datos.first().mensaje)
    }

    @Test
    fun `eliminar quita la solicitud de la lista`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(listOf(solicitud("1"), solicitud("2")))
        coEvery { repo.eliminar("1") } returns Resultado.Exito(Unit)
        val vm = SolicitudesViewModel(repo)

        vm.eliminar("1")

        coVerify { repo.eliminar("1") }
        assertEquals(listOf("2"), vm.estado.value.datos.map { it.id })
        assertEquals("Solicitud eliminada", vm.mensaje.value)
    }

    @Test
    fun `si eliminar falla la lista no cambia`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(listOf(solicitud("1")))
        coEvery { repo.eliminar("1") } returns Resultado.Fallo(IOException())
        val vm = SolicitudesViewModel(repo)

        vm.eliminar("1")

        assertEquals(1, vm.estado.value.datos.size)
        assertTrue(vm.mensaje.value!!.startsWith("No se pudo eliminar"))
    }

    @Test
    fun `consumirMensaje limpia el mensaje`() {
        coEvery { repo.obtenerTodas() } returns Resultado.Exito(emptyList())
        coEvery { repo.eliminar(any()) } returns Resultado.Exito(Unit)
        val vm = SolicitudesViewModel(repo)
        vm.eliminar("9")

        vm.consumirMensaje()

        assertNull(vm.mensaje.value)
    }
}
