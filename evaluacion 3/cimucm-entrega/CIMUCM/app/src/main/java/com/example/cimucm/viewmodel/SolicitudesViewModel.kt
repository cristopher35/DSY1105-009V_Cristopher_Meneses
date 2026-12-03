package com.example.cimucm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cimucm.data.repository.ContactoRepository
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.fold
import com.example.cimucm.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel de "Mis Solicitudes": lista, edita y elimina las solicitudes guardadas en contactos-service
class SolicitudesViewModel(private val repositorio: ContactoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLista<Solicitud>(cargando = true))
    val estado: StateFlow<EstadoLista<Solicitud>> = _estado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    // READ
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repositorio.obtenerTodas().fold(
                onExito = { lista -> _estado.value = EstadoLista(cargando = false, datos = lista) },
                onFallo = { e -> _estado.update { it.copy(cargando = false, error = mensajeDeError(e)) } }
            )
        }
    }

    // UPDATE: edita el mensaje de una solicitud
    fun editarMensaje(solicitud: Solicitud, nuevoMensaje: String) {
        viewModelScope.launch {
            repositorio.actualizar(solicitud.copy(mensaje = nuevoMensaje.trim())).fold(
                onExito = { actualizada ->
                    _estado.update { actual ->
                        actual.copy(datos = actual.datos.map { if (it.id == actualizada.id) actualizada else it })
                    }
                    _mensaje.value = "Solicitud actualizada"
                },
                onFallo = { e -> _mensaje.value = "No se pudo actualizar: ${mensajeDeError(e)}" }
            )
        }
    }

    // DELETE
    fun eliminar(id: String) {
        viewModelScope.launch {
            repositorio.eliminar(id).fold(
                onExito = {
                    _estado.update { actual -> actual.copy(datos = actual.datos.filterNot { it.id == id }) }
                    _mensaje.value = "Solicitud eliminada"
                },
                onFallo = { e -> _mensaje.value = "No se pudo eliminar: ${mensajeDeError(e)}" }
            )
        }
    }

    fun consumirMensaje() {
        _mensaje.value = null
    }
}
