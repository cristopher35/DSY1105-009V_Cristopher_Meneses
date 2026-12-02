package com.example.cimucm

import com.example.cimucm.data.repository.ContactoRepository
import com.example.cimucm.data.repository.ProyectoRepository
import com.example.cimucm.data.repository.PublicacionRepository
import com.example.cimucm.model.Proyecto
import com.example.cimucm.model.Publicacion
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.Resultado
import java.io.IOException

// Repositorios en memoria para probar la interfaz sin red ni microservicios

class FakeProyectoRepository(
    var lista: MutableList<Proyecto>,
    var falla: Boolean = false,          // falla la lectura
    var fallaEscritura: Boolean = false  // fallan crear / actualizar / eliminar
) : ProyectoRepository {
    var creados = 0
    var actualizados = 0
    var eliminados = 0

    override suspend fun obtenerTodos(): Resultado<List<Proyecto>> =
        if (falla) Resultado.Fallo(IOException("sin red")) else Resultado.Exito(lista.toList())

    override suspend fun crear(proyecto: Proyecto): Resultado<Proyecto> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        creados++
        val nuevo = proyecto.copy(id = (100 + creados).toString())
        lista.add(nuevo)
        return Resultado.Exito(nuevo)
    }

    override suspend fun actualizar(proyecto: Proyecto): Resultado<Proyecto> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        actualizados++
        lista = lista.map { if (it.id == proyecto.id) proyecto else it }.toMutableList()
        return Resultado.Exito(proyecto)
    }

    override suspend fun eliminar(id: String): Resultado<Unit> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        eliminados++
        lista.removeAll { it.id == id }
        return Resultado.Exito(Unit)
    }
}

class FakeContactoRepository(
    var lista: MutableList<Solicitud> = mutableListOf(),
    var falla: Boolean = false,
    var fallaEscritura: Boolean = false
) : ContactoRepository {
    var creadas = 0
    var actualizadas = 0
    var eliminadas = 0

    override suspend fun obtenerTodas(): Resultado<List<Solicitud>> =
        if (falla) Resultado.Fallo(IOException("sin red")) else Resultado.Exito(lista.toList())

    override suspend fun crear(solicitud: Solicitud): Resultado<Solicitud> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        creadas++
        val nueva = solicitud.copy(id = (500 + creadas).toString())
        lista.add(nueva)
        return Resultado.Exito(nueva)
    }

    override suspend fun actualizar(solicitud: Solicitud): Resultado<Solicitud> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        actualizadas++
        lista = lista.map { if (it.id == solicitud.id) solicitud else it }.toMutableList()
        return Resultado.Exito(solicitud)
    }

    override suspend fun eliminar(id: String): Resultado<Unit> {
        if (fallaEscritura) return Resultado.Fallo(IOException("sin red"))
        eliminadas++
        lista.removeAll { it.id == id }
        return Resultado.Exito(Unit)
    }
}

class FakePublicacionRepository(
    var lista: List<Publicacion> = emptyList(),
    var falla: Boolean = false
) : PublicacionRepository {
    override suspend fun buscarPorLinea(lineaInvestigacion: String): Resultado<List<Publicacion>> =
        if (falla) Resultado.Fallo(IOException("sin red")) else Resultado.Exito(lista)
}

val proyectoUno = Proyecto(
    id = "1", titulo = "Proyecto Uno", lineaInvestigacion = "Edificación en Altura",
    descripcionCorta = "Corta uno", descripcionCompleta = "Descripción completa del proyecto uno",
    lider = "Dra. Uno", anio = "2024"
)
val proyectoDos = Proyecto(
    id = "2", titulo = "Proyecto Dos", lineaInvestigacion = "Sustentabilidad y Clima",
    descripcionCorta = "Corta dos", descripcionCompleta = "Descripción completa del proyecto dos",
    lider = "Dr. Dos", anio = "2023"
)
val publicacionPrueba = Publicacion("10.1/x", "Publicación de prueba", "Ana Pérez", "2022", "Revista Madera")
val solicitudPrueba = Solicitud(
    id = "9", nombre = "Luis Soto", email = "luis@uc.cl", telefono = "912345678",
    asunto = "Asunto de prueba", mensaje = "Mensaje original de la solicitud", fecha = "2026-12-01 10:00"
)
