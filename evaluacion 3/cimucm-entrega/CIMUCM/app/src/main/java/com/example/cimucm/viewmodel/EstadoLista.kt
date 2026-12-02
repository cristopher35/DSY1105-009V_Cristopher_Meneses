package com.example.cimucm.viewmodel

// Estado de una pantalla que carga una lista desde un microservicio
data class EstadoLista<T>(
    val cargando: Boolean = false,
    val datos: List<T> = emptyList(),
    val error: String? = null
)
