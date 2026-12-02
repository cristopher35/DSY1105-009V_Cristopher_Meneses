package com.example.cimucm.data.repository

import com.example.cimucm.data.remote.ApiProyectos
import com.example.cimucm.data.remote.aDto
import com.example.cimucm.data.remote.aModelo
import com.example.cimucm.model.Proyecto
import com.example.cimucm.util.Resultado
import com.example.cimucm.util.llamadaSegura

// Acceso a los proyectos del microservicio proyectos-service
interface ProyectoRepository {
    suspend fun obtenerTodos(): Resultado<List<Proyecto>>
    suspend fun crear(proyecto: Proyecto): Resultado<Proyecto>
    suspend fun actualizar(proyecto: Proyecto): Resultado<Proyecto>
    suspend fun eliminar(id: String): Resultado<Unit>
}

class ProyectoRepositoryImpl(private val api: ApiProyectos) : ProyectoRepository {

    override suspend fun obtenerTodos() = llamadaSegura {
        api.listar().map { it.aModelo() }
    }

    override suspend fun crear(proyecto: Proyecto) = llamadaSegura {
        api.crear(proyecto.aDto()).aModelo()
    }

    override suspend fun actualizar(proyecto: Proyecto) = llamadaSegura {
        api.actualizar(proyecto.id.toLong(), proyecto.aDto()).aModelo()
    }

    override suspend fun eliminar(id: String) = llamadaSegura {
        api.eliminar(id.toLong())
    }
}
