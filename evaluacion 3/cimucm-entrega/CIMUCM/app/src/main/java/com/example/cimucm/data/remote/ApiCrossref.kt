package com.example.cimucm.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

// Respuesta de la API externa Crossref (https://api.crossref.org/works)
// Todos los campos son opcionales porque la API no siempre los entrega.
data class CrossrefRespuesta(val message: CrossrefMensaje?)

data class CrossrefMensaje(val items: List<CrossrefItem>?)

data class CrossrefItem(
    val title: List<String>?,
    val author: List<CrossrefAutor>?,
    val issued: CrossrefFecha?,
    @SerializedName("container-title") val containerTitle: List<String>?,
    @SerializedName("DOI") val doi: String?
)

data class CrossrefAutor(val given: String?, val family: String?)

data class CrossrefFecha(
    @SerializedName("date-parts") val dateParts: List<List<Int?>>?
)

interface ApiCrossref {
    @GET("works")
    suspend fun buscar(
        @Query("query") consulta: String,
        @Query("rows") filas: Int,
        @Query("select") campos: String
    ): CrossrefRespuesta
}
