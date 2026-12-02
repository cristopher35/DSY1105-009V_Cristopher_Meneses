package com.example.cimucm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cimucm.data.repository.PublicacionRepository
import com.example.cimucm.model.Publicacion
import com.example.cimucm.util.fold
import com.example.cimucm.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel que consume la API externa (Crossref) para mostrar publicaciones relacionadas
class PublicacionesViewModel(private val repositorio: PublicacionRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLista<Publicacion>())
    val estado: StateFlow<EstadoLista<Publicacion>> = _estado.asStateFlow()

    private var lineaCargada: String? = null

    // Carga las publicaciones de una línea de investigación (evita repetir la misma consulta)
    fun cargar(lineaInvestigacion: String, forzar: Boolean = false) {
        if (!forzar && lineaCargada == lineaInvestigacion && _estado.value.error == null) return
        lineaCargada = lineaInvestigacion
        viewModelScope.launch {
            _estado.value = EstadoLista(cargando = true)
            repositorio.buscarPorLinea(lineaInvestigacion).fold(
                onExito = { lista -> _estado.value = EstadoLista(cargando = false, datos = lista) },
                onFallo = { e -> _estado.value = EstadoLista(cargando = false, error = mensajeDeError(e)) }
            )
        }
    }
}
