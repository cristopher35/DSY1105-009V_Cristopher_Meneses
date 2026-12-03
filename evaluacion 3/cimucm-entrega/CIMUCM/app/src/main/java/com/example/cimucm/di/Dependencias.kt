package com.example.cimucm.di

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cimucm.data.local.SharedPrefsFavoritosStorage
import com.example.cimucm.data.remote.RetrofitClient
import com.example.cimucm.data.repository.ContactoRepository
import com.example.cimucm.data.repository.ContactoRepositoryImpl
import com.example.cimucm.data.repository.ProyectoRepository
import com.example.cimucm.data.repository.ProyectoRepositoryImpl
import com.example.cimucm.data.repository.PublicacionRepository
import com.example.cimucm.data.repository.PublicacionRepositoryImpl
import com.example.cimucm.viewmodel.BuscarViewModel
import com.example.cimucm.viewmodel.ContactoViewModel
import com.example.cimucm.viewmodel.FavoritosViewModel
import com.example.cimucm.viewmodel.ProyectosViewModel
import com.example.cimucm.viewmodel.PublicacionesViewModel
import com.example.cimucm.viewmodel.SolicitudesViewModel

// Repositorios compartidos por toda la app.
// Por defecto usan Retrofit; las pruebas de interfaz pueden reemplazarlos por repositorios falsos.
object Dependencias {
    private var proyectos: ProyectoRepository? = null
    private var contactos: ContactoRepository? = null
    private var publicaciones: PublicacionRepository? = null

    var proyectoRepository: ProyectoRepository
        get() = proyectos ?: ProyectoRepositoryImpl(RetrofitClient.proyectos).also { proyectos = it }
        set(value) { proyectos = value }

    var contactoRepository: ContactoRepository
        get() = contactos ?: ContactoRepositoryImpl(RetrofitClient.contactos).also { contactos = it }
        set(value) { contactos = value }

    var publicacionRepository: PublicacionRepository
        get() = publicaciones ?: PublicacionRepositoryImpl(RetrofitClient.crossref).also { publicaciones = it }
        set(value) { publicaciones = value }

    // Vuelve a las implementaciones reales
    fun restablecer() {
        proyectos = null
        contactos = null
        publicaciones = null
    }
}

// Fábrica que le entrega a cada ViewModel sus dependencias (arquitectura MVVM)
class FabricaViewModels(private val aplicacion: Application) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(ProyectosViewModel::class.java) ->
                ProyectosViewModel(Dependencias.proyectoRepository)
            modelClass.isAssignableFrom(SolicitudesViewModel::class.java) ->
                SolicitudesViewModel(Dependencias.contactoRepository)
            modelClass.isAssignableFrom(ContactoViewModel::class.java) ->
                ContactoViewModel(Dependencias.contactoRepository)
            modelClass.isAssignableFrom(PublicacionesViewModel::class.java) ->
                PublicacionesViewModel(Dependencias.publicacionRepository)
            modelClass.isAssignableFrom(FavoritosViewModel::class.java) ->
                FavoritosViewModel(SharedPrefsFavoritosStorage(aplicacion))
            modelClass.isAssignableFrom(BuscarViewModel::class.java) ->
                BuscarViewModel()
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
        return viewModel as T
    }
}
