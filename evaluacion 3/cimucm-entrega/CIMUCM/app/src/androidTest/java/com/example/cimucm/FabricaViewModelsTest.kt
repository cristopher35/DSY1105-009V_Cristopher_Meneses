package com.example.cimucm

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.test.core.app.ApplicationProvider
import com.example.cimucm.di.FabricaViewModels
import com.example.cimucm.viewmodel.BuscarViewModel
import com.example.cimucm.viewmodel.ContactoViewModel
import com.example.cimucm.viewmodel.FavoritosViewModel
import com.example.cimucm.viewmodel.ProyectosViewModel
import com.example.cimucm.viewmodel.PublicacionesViewModel
import com.example.cimucm.viewmodel.SolicitudesViewModel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import com.example.cimucm.di.Dependencias

class FabricaViewModelsTest {

    private val fabrica = FabricaViewModels(ApplicationProvider.getApplicationContext<Application>())

    @After
    fun limpiar() {
        Dependencias.restablecer()
    }

    @Test
    fun crea_cada_viewmodel_conocido() {
        Dependencias.proyectoRepository = FakeProyectoRepository(mutableListOf())
        Dependencias.contactoRepository = FakeContactoRepository()
        Dependencias.publicacionRepository = FakePublicacionRepository()
        assertTrue(fabrica.create(ProyectosViewModel::class.java) is ProyectosViewModel)
        assertTrue(fabrica.create(SolicitudesViewModel::class.java) is SolicitudesViewModel)
        assertTrue(fabrica.create(ContactoViewModel::class.java) is ContactoViewModel)
        assertTrue(fabrica.create(PublicacionesViewModel::class.java) is PublicacionesViewModel)
        assertTrue(fabrica.create(FavoritosViewModel::class.java) is FavoritosViewModel)
        assertTrue(fabrica.create(BuscarViewModel::class.java) is BuscarViewModel)
    }

    @Test
    fun usa_repositorios_reales_por_defecto() {
        Dependencias.restablecer()
        // No hace llamadas de red: solo construye los repositorios con Retrofit
        assertTrue(Dependencias.proyectoRepository.javaClass.simpleName.contains("ProyectoRepositoryImpl"))
        assertTrue(Dependencias.contactoRepository.javaClass.simpleName.contains("ContactoRepositoryImpl"))
        assertTrue(Dependencias.publicacionRepository.javaClass.simpleName.contains("PublicacionRepositoryImpl"))
    }

    @Test
    fun rechaza_un_viewmodel_desconocido() {
        class Otro : ViewModel()
        try {
            fabrica.create(Otro::class.java)
            fail("Debía lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("desconocido"))
        }
    }
}
