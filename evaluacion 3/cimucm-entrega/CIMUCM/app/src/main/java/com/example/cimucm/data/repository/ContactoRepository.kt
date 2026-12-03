package com.example.cimucm.data.repository

import com.example.cimucm.data.remote.ApiContactos
import com.example.cimucm.data.remote.aDto
import com.example.cimucm.data.remote.aModelo
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.Resultado
import com.example.cimucm.util.llamadaSegura

// Acceso a las solicitudes de contacto del microservicio contactos-service
interface ContactoRepository {
    suspend fun obtenerTodas(): Resultado<List<Solicitud>>
    suspend fun crear(solicitud: Solicitud): Resultado<Solicitud>
    suspend fun actualizar(solicitud: Solicitud): Resultado<Solicitud>
    suspend fun eliminar(id: String): Resultado<Unit>
}

class ContactoRepositoryImpl(private val api: ApiContactos) : ContactoRepository {

    override suspend fun obtenerTodas() = llamadaSegura {
        api.listar().map { it.aModelo() }
    }

    override suspend fun crear(solicitud: Solicitud) = llamadaSegura {
        api.crear(solicitud.aDto()).aModelo()
    }

    override suspend fun actualizar(solicitud: Solicitud) = llamadaSegura {
        api.actualizar(solicitud.id.toLong(), solicitud.aDto()).aModelo()
    }

    override suspend fun eliminar(id: String) = llamadaSegura {
        api.eliminar(id.toLong())
    }
}
