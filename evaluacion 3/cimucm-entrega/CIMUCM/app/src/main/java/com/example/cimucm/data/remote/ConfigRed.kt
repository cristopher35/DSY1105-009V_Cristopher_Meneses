package com.example.cimucm.data.remote

// Direcciones de los servicios.
// - Emulador de Android Studio: 10.0.2.2 apunta al localhost del PC donde corren los microservicios.
// - Celular físico: reemplaza HOST por la IP local del PC (ej: "http://192.168.1.50").
object ConfigRed {
    const val HOST = "http://10.0.2.2"
    const val URL_PROYECTOS = "$HOST:8081/"
    const val URL_CONTACTOS = "$HOST:8082/"
    const val URL_CROSSREF = "https://api.crossref.org/"
}
