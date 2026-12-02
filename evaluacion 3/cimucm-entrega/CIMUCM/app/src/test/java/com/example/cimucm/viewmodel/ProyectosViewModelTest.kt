package com.example.cimucm.viewmodel

import com.example.cimucm.MainDispatcherRule
import com.example.cimucm.data.repository.ProyectoRepository
import com.example.cimucm.model.Proyecto
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ProyectosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<ProyectoRepository>()

    private fun proyecto(id: String, titulo: String = "Proyecto $id") = Proyecto(
        id = id, titulo = titulo, lineaInvestigacion = "Linea", descripcionCorta = "corta",
        descripcionCompleta = "completa", lider = "Lider", anio = "2025"
    )

    @Test
    fun `al iniciar carga los proyectos del servidor`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1"), proyecto("2")))

        val vm = ProyectosViewModel(repo)

        assertFalse(vm.estado.value.cargando)
        assertEquals(2, vm.estado.value.datos.size)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun `si el servidor falla expone un mensaje de error`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Fallo(IOException("sin red"))

        val vm = ProyectosViewModel(repo)

        assertFalse(vm.estado.value.cargando)
        assertNotNull(vm.estado.value.error)
        assertTrue(vm.estado.value.datos.isEmpty())
    }

    @Test
    fun `reintentar despues de un error carga los datos`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Fallo(IOException())
        val vm = ProyectosViewModel(repo)
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1")))

        vm.cargar()

        assertNull(vm.estado.value.error)
        assertEquals(1, vm.estado.value.datos.size)
    }

    @Test
    fun `obtenerPorId devuelve el proyecto o null`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1"), proyecto("2")))
        val vm = ProyectosViewModel(repo)

        assertEquals("Proyecto 2", vm.obtenerPorId("2")?.titulo)
        assertNull(vm.obtenerPorId("99"))
    }

    @Test
    fun `guardar un proyecto nuevo llama a crear y lo agrega a la lista`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1")))
        coEvery { repo.crear(any()) } returns Resultado.Exito(proyecto("2"))
        val vm = ProyectosViewModel(repo)
        var listo = false

        vm.guardar(proyecto(""), onListo = { listo = true })

        coVerify(exactly = 1) { repo.crear(any()) }
        assertEquals(2, vm.estado.value.datos.size)
        assertEquals("Proyecto creado", vm.mensaje.value)
        assertTrue(listo)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun `guardar un proyecto existente llama a actualizar y reemplaza en la lista`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1")))
        coEvery { repo.actualizar(any()) } returns Resultado.Exito(proyecto("1", "Titulo nuevo"))
        val vm = ProyectosViewModel(repo)

        vm.guardar(proyecto("1", "Titulo nuevo"), onListo = {})

        coVerify(exactly = 1) { repo.actualizar(any()) }
        assertEquals("Titulo nuevo", vm.estado.value.datos.first().titulo)
        assertEquals("Proyecto actualizado", vm.mensaje.value)
    }

    @Test
    fun `si guardar falla muestra mensaje y no ejecuta onListo`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(emptyList())
        coEvery { repo.crear(any()) } returns Resultado.Fallo(IOException())
        val vm = ProyectosViewModel(repo)
        var listo = false

        vm.guardar(proyecto(""), onListo = { listo = true })

        assertTrue(vm.mensaje.value!!.startsWith("No se pudo guardar"))
        assertFalse(listo)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun `eliminar quita el proyecto de la lista`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1"), proyecto("2")))
        coEvery { repo.eliminar("1") } returns Resultado.Exito(Unit)
        val vm = ProyectosViewModel(repo)
        var listo = false

        vm.eliminar("1") { listo = true }

        assertEquals(listOf("2"), vm.estado.value.datos.map { it.id })
        assertEquals("Proyecto eliminado", vm.mensaje.value)
        assertTrue(listo)
    }

    @Test
    fun `si eliminar falla la lista queda igual`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(listOf(proyecto("1")))
        coEvery { repo.eliminar("1") } returns Resultado.Fallo(IOException())
        val vm = ProyectosViewModel(repo)
        var listo = false

        vm.eliminar("1") { listo = true }

        assertEquals(1, vm.estado.value.datos.size)
        assertTrue(vm.mensaje.value!!.startsWith("No se pudo eliminar"))
        assertFalse(listo)
    }

    @Test
    fun `consumirMensaje limpia el mensaje`() {
        coEvery { repo.obtenerTodos() } returns Resultado.Exito(emptyList())
        coEvery { repo.eliminar(any()) } returns Resultado.Exito(Unit)
        val vm = ProyectosViewModel(repo)
        vm.eliminar("1") {}

        vm.consumirMensaje()

        assertNull(vm.mensaje.value)
    }
}
