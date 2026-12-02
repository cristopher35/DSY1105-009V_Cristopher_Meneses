package com.example.cimucm.viewmodel

import com.example.cimucm.MainDispatcherRule
import com.example.cimucm.data.repository.PublicacionRepository
import com.example.cimucm.model.Publicacion
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class PublicacionesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<PublicacionRepository>()
    private val publicacion = Publicacion("doi1", "Titulo", "Autor", "2024", "Revista")

    @Test
    fun `cargar obtiene las publicaciones de la API externa`() {
        coEvery { repo.buscarPorLinea("Linea A") } returns Resultado.Exito(listOf(publicacion))
        val vm = PublicacionesViewModel(repo)

        vm.cargar("Linea A")

        assertEquals(1, vm.estado.value.datos.size)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun `si la API falla expone el error`() {
        coEvery { repo.buscarPorLinea(any()) } returns Resultado.Fallo(IOException())
        val vm = PublicacionesViewModel(repo)

        vm.cargar("Linea A")

        assertNotNull(vm.estado.value.error)
    }

    @Test
    fun `no repite la consulta para la misma linea`() {
        coEvery { repo.buscarPorLinea(any()) } returns Resultado.Exito(listOf(publicacion))
        val vm = PublicacionesViewModel(repo)

        vm.cargar("Linea A")
        vm.cargar("Linea A")

        coVerify(exactly = 1) { repo.buscarPorLinea("Linea A") }
    }

    @Test
    fun `consulta de nuevo si cambia la linea o se fuerza`() {
        coEvery { repo.buscarPorLinea(any()) } returns Resultado.Exito(listOf(publicacion))
        val vm = PublicacionesViewModel(repo)

        vm.cargar("Linea A")
        vm.cargar("Linea B")
        vm.cargar("Linea B", forzar = true)

        coVerify(exactly = 1) { repo.buscarPorLinea("Linea A") }
        coVerify(exactly = 2) { repo.buscarPorLinea("Linea B") }
    }

    @Test
    fun `reintenta automaticamente si la ultima consulta fallo`() {
        coEvery { repo.buscarPorLinea(any()) } returns Resultado.Fallo(IOException())
        val vm = PublicacionesViewModel(repo)
        vm.cargar("Linea A")
        coEvery { repo.buscarPorLinea(any()) } returns Resultado.Exito(listOf(publicacion))

        vm.cargar("Linea A")

        assertNull(vm.estado.value.error)
        assertEquals(1, vm.estado.value.datos.size)
    }
}
