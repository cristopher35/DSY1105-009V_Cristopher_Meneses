package com.example.cimucm.data

import com.example.cimucm.model.Oportunidad

// Oportunidades de colaboración en memoria (los proyectos y las solicitudes vienen de los microservicios)
object DatosSimulados {
    val oportunidades = listOf(
        Oportunidad(
            id = "o1",
            titulo = "Pasantía en Ensayos Sísmicos",
            area = "Estructuras",
            tipo = "Pasantía Investigacion y Desarrollo",
            descripcion = "Apoyo en el laboratorio estructural midiendo aceleraciones en marcos de madera."
        ),
        Oportunidad(
            id = "o2",
            titulo = "Tesis en Huella de Carbono CLT",
            area = "Sustentabilidad",
            tipo = "Memoria / Tesis",
            descripcion = "Modelamiento de ciclo de vida en faenas constructivas en el sur de Chile."
        )
    )
}