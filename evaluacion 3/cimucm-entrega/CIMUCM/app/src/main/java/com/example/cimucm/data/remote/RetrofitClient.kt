package com.example.cimucm.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Crea las instancias de Retrofit para los microservicios propios y la API externa
object RetrofitClient {

    private val clienteHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val proyectos: ApiProyectos by lazy { retrofit(ConfigRed.URL_PROYECTOS).create(ApiProyectos::class.java) }
    val contactos: ApiContactos by lazy { retrofit(ConfigRed.URL_CONTACTOS).create(ApiContactos::class.java) }
    val crossref: ApiCrossref by lazy { retrofit(ConfigRed.URL_CROSSREF).create(ApiCrossref::class.java) }
}
