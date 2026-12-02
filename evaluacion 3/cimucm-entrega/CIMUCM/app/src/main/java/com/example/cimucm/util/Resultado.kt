package com.example.cimucm.util

import kotlin.coroutines.cancellation.CancellationException

// Resultado propio (éxito o fallo) para que los repositorios sean fáciles de probar con MockK
sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Fallo(val error: Throwable) : Resultado<Nothing>()
}

inline fun <T, R> Resultado<T>.fold(
    onExito: (T) -> R,
    onFallo: (Throwable) -> R
): R = when (this) {
    is Resultado.Exito -> onExito(datos)
    is Resultado.Fallo -> onFallo(error)
}

// Ejecuta una llamada de red y convierte cualquier excepción en Resultado.Fallo
suspend fun <T> llamadaSegura(bloque: suspend () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Fallo(e)
    }
