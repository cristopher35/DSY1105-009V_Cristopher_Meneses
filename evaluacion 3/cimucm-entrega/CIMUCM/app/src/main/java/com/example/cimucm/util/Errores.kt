package com.example.cimucm.util

import retrofit2.HttpException
import java.io.IOException

// Traduce una excepción técnica a un mensaje entendible para el usuario
fun mensajeDeError(error: Throwable): String = when (error) {
    is IOException ->
        "No se pudo conectar con el servidor. Revisa tu conexión y que los microservicios estén encendidos."
    is HttpException ->
        "El servidor respondió con un error (código ${error.code()})."
    else ->
        error.message ?: "Ocurrió un error inesperado."
}
