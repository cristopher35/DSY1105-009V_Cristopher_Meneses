package com.example.cimucm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cimucm.data.repository.ProyectoRepository
import com.example.cimucm.model.Proyecto
import com.example.cimucm.util.fold
import com.example.cimucm.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel de proyectos: lista, crea, actualiza y elimina contra proyectos-service (CRUD completo)
class ProyectosViewModel(private val repositorio: ProyectoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLista<Proyecto>(cargando = true))
    val estado: StateFlow<EstadoLista<Proyecto>> = _estado.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    // Mensaje de confirmación o error de la última operación (se muestra en un Snackbar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    // READ
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repositorio.obtenerTodos().fold(
                onExito = { lista -> _estado.value = EstadoLista(cargando = false, datos = lista) },
                onFallo = { e -> _estado.update { it.copy(cargando = false, error = mensajeDeError(e)) } }
            )
        }
    }

    fun obtenerPorId(id: String): Proyecto? = _estado.value.datos.find { it.id == id }

    // CREATE (id vacío) o UPDATE (id existente)
    fun guardar(proyecto: Proyecto, onListo: () -> Unit) {
        viewModelScope.launch {
            val esNuevo = proyecto.id.isBlank()
            _guardando.value = true
            val resultado = if (esNuevo) repositorio.crear(proyecto) else repositorio.actualizar(proyecto)
            _guardando.value = false
            resultado.fold(
                onExito = { guardado ->
                    _estado.update { actual ->
                        val nuevaLista = if (esNuevo) {
                            actual.datos + guardado
                        } else {
                            actual.datos.map { if (it.id == guardado.id) guardado else it }
                        }
                        actual.copy(datos = nuevaLista, error = null)
                    }
                    _mensaje.value = if (esNuevo) "Proyecto creado" else "Proyecto actualizado"
                    onListo()
                },
                onFallo = { e -> _mensaje.value = "No se pudo guardar: ${mensajeDeError(e)}" }
            )
        }
    }

    // DELETE
    fun eliminar(id: String, onListo: () -> Unit) {
        viewModelScope.launch {
            repositorio.eliminar(id).fold(
                onExito = {
                    _estado.update { actual -> actual.copy(datos = actual.datos.filterNot { it.id == id }) }
                    _mensaje.value = "Proyecto eliminado"
                    onListo()
                },
                onFallo = { e -> _mensaje.value = "No se pudo eliminar: ${mensajeDeError(e)}" }
            )
        }
    }

    fun consumirMensaje() {
        _mensaje.value = null
    }
}
