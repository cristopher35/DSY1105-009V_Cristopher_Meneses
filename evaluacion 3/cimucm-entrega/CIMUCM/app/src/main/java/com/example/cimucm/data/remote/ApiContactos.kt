package com.example.cimucm.data.remote

import com.example.cimucm.model.Solicitud
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// DTO que viaja entre la app y contactos-service
data class ContactoDto(
    val id: Long? = null,
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val asunto: String? = null,
    val mensaje: String,
    val fechaCreacion: String? = null
)

fun ContactoDto.aModelo() = Solicitud(
    id = id?.toString().orEmpty(),
    nombre = nombre,
    email = email,
    telefono = telefono.orEmpty(),
    asunto = asunto.orEmpty(),
    mensaje = mensaje,
    // El servidor envía "2026-12-02T10:15:30.123"; se muestra como "2026-12-02 10:15"
    fecha = fechaCreacion.orEmpty().take(16).replace('T', ' ')
)

fun Solicitud.aDto() = ContactoDto(
    id = id.toLongOrNull(),
    nombre = nombre,
    email = email,
    telefono = telefono,
    asunto = asunto,
    mensaje = mensaje
)

// Endpoints de contactos-service (puerto 8082)
interface ApiContactos {
    @GET("api/contactos")
    suspend fun listar(): List<ContactoDto>

    @POST("api/contactos")
    suspend fun crear(@Body contacto: ContactoDto): ContactoDto

    @PUT("api/contactos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body contacto: ContactoDto): ContactoDto

    @DELETE("api/contactos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}
