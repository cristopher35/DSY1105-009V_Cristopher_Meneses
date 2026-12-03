package com.example.cimucm.data.remote

import com.example.cimucm.model.Proyecto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// DTO que viaja entre la app y proyectos-service (el id es numérico en el servidor)
data class ProyectoDto(
    val id: Long? = null,
    val titulo: String,
    val lineaInvestigacion: String,
    val descripcionCorta: String,
    val descripcionCompleta: String,
    val lider: String,
    val anio: String
)

fun ProyectoDto.aModelo() = Proyecto(
    id = id?.toString().orEmpty(),
    titulo = titulo,
    lineaInvestigacion = lineaInvestigacion,
    descripcionCorta = descripcionCorta,
    descripcionCompleta = descripcionCompleta,
    lider = lider,
    anio = anio
)

fun Proyecto.aDto() = ProyectoDto(
    id = id.toLongOrNull(),
    titulo = titulo,
    lineaInvestigacion = lineaInvestigacion,
    descripcionCorta = descripcionCorta,
    descripcionCompleta = descripcionCompleta,
    lider = lider,
    anio = anio
)

// Endpoints de proyectos-service (puerto 8081)
interface ApiProyectos {
    @GET("api/proyectos")
    suspend fun listar(): List<ProyectoDto>

    @GET("api/proyectos/{id}")
    suspend fun obtener(@Path("id") id: Long): ProyectoDto

    @POST("api/proyectos")
    suspend fun crear(@Body proyecto: ProyectoDto): ProyectoDto

    @PUT("api/proyectos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body proyecto: ProyectoDto): ProyectoDto

    @DELETE("api/proyectos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}
