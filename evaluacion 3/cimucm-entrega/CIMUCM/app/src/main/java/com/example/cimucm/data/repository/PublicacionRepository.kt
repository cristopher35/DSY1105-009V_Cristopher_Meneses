package com.example.cimucm.data.repository

import com.example.cimucm.data.remote.ApiCrossref
import com.example.cimucm.data.remote.CrossrefItem
import com.example.cimucm.model.Publicacion
import com.example.cimucm.util.Resultado
import com.example.cimucm.util.llamadaSegura

// Publicaciones científicas obtenidas desde la API externa Crossref
interface PublicacionRepository {
    suspend fun buscarPorLinea(lineaInvestigacion: String): Resultado<List<Publicacion>>
}

class PublicacionRepositoryImpl(private val api: ApiCrossref) : PublicacionRepository {

    override suspend fun buscarPorLinea(lineaInvestigacion: String) = llamadaSegura {
        val respuesta = api.buscar(
            consulta = consultaPara(lineaInvestigacion),
            filas = 5,
            campos = "title,author,issued,container-title,DOI"
        )
        respuesta.message?.items.orEmpty().map { it.aPublicacion() }
    }

    companion object {
        // Crossref indexa en inglés: se traduce la línea de investigación a una consulta
        fun consultaPara(linea: String): String = when (linea.trim()) {
            "Edificación en Altura" -> "tall timber buildings"
            "Sustentabilidad y Clima" -> "timber construction carbon footprint"
            "Tecnología de Materiales" -> "bio-based wood adhesives"
            else -> "cross laminated timber"
        }

        fun CrossrefItem.aPublicacion(): Publicacion {
            val titulo = title?.firstOrNull() ?: "(Sin título)"
            val nombres = author.orEmpty()
                .map { listOfNotNull(it.given, it.family).joinToString(" ") }
                .filter { it.isNotBlank() }
            val autores = when {
                nombres.isEmpty() -> "Autor no informado"
                nombres.size > 3 -> nombres.take(3).joinToString(", ") + " et al."
                else -> nombres.joinToString(", ")
            }
            return Publicacion(
                id = doi ?: titulo,
                titulo = titulo,
                autores = autores,
                anio = issued?.dateParts?.firstOrNull()?.firstOrNull()?.toString() ?: "s/f",
                revista = containerTitle?.firstOrNull() ?: "Sin revista"
            )
        }
    }
}
