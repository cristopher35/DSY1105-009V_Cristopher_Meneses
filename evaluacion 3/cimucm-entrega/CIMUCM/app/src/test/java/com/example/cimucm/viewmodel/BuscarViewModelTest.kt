package com.example.cimucm.viewmodel

import com.example.cimucm.model.Proyecto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuscarViewModelTest {

    private val proyectos = listOf(
        Proyecto("1", "Torre Experimental", "Edificación en Altura", "Edificio de madera", "x", "A", "2024"),
        Proyecto("2", "Vivienda Social", "Sustentabilidad y Clima", "Alta eficiencia energética", "x", "B", "2025"),
        Proyecto("3", "Adhesivos Verdes", "Tecnología de Materiales", "Resinas ecológicas", "x", "C", "2024"),
        Proyecto("4", "Torre Mixta", "Edificación en Altura", "Estructura híbrida", "x", "D", "2025")
    )

    @Test
    fun `sin texto ni filtro devuelve todos`() {
        assertEquals(4, BuscarViewModel().filtrar(proyectos).size)
    }

    @Test
    fun `filtra por texto en el titulo sin distinguir mayusculas`() {
        val vm = BuscarViewModel()
        vm.onTextoBusquedaChange("torre")
        assertEquals(listOf("1", "4"), vm.filtrar(proyectos).map { it.id })
    }

    @Test
    fun `filtra por texto en la descripcion corta`() {
        val vm = BuscarViewModel()
        vm.onTextoBusquedaChange("resinas")
        assertEquals(listOf("3"), vm.filtrar(proyectos).map { it.id })
    }

    @Test
    fun `filtra por linea de investigacion`() {
        val vm = BuscarViewModel()
        vm.onFiltroSeleccionado("Sustentabilidad y Clima")
        assertEquals(listOf("2"), vm.filtrar(proyectos).map { it.id })
    }

    @Test
    fun `combina texto y linea`() {
        val vm = BuscarViewModel()
        vm.onTextoBusquedaChange("mixta")
        vm.onFiltroSeleccionado("Edificación en Altura")
        assertEquals(listOf("4"), vm.filtrar(proyectos).map { it.id })
    }

    @Test
    fun `sin coincidencias devuelve lista vacia`() {
        val vm = BuscarViewModel()
        vm.onTextoBusquedaChange("inexistente")
        assertTrue(vm.filtrar(proyectos).isEmpty())
    }

    @Test
    fun `lineas incluye Todas y no repite`() {
        assertEquals(
            listOf("Todas", "Edificación en Altura", "Sustentabilidad y Clima", "Tecnología de Materiales"),
            BuscarViewModel().lineas(proyectos)
        )
    }

    @Test
    fun `seleccionar un filtro cierra el panel de filtros`() {
        val vm = BuscarViewModel()
        vm.setMostrarFiltrosEstado(true)
        assertTrue(vm.mostrarFiltros)
        vm.onFiltroSeleccionado("Todas")
        assertFalse(vm.mostrarFiltros)
    }
}
