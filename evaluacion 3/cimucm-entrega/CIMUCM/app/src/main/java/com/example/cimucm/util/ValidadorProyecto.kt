package com.example.cimucm.util

// Validaciones del formulario de proyectos (mismas reglas que el microservicio)
object ValidadorProyecto {

    fun validar(
        titulo: String,
        lineaInvestigacion: String,
        descripcionCorta: String,
        descripcionCompleta: String,
        lider: String,
        anio: String
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        if (titulo.isBlank()) errores["titulo"] = "El título es obligatorio"
        else if (titulo.trim().length > 150) errores["titulo"] = "Máximo 150 caracteres"

        if (lineaInvestigacion.isBlank()) errores["lineaInvestigacion"] = "La línea de investigación es obligatoria"

        if (descripcionCorta.isBlank()) errores["descripcionCorta"] = "La descripción corta es obligatoria"
        else if (descripcionCorta.trim().length > 300) errores["descripcionCorta"] = "Máximo 300 caracteres"

        if (descripcionCompleta.isBlank()) errores["descripcionCompleta"] = "La descripción completa es obligatoria"
        else if (descripcionCompleta.trim().length > 2000) errores["descripcionCompleta"] = "Máximo 2000 caracteres"

        if (lider.isBlank()) errores["lider"] = "El líder es obligatorio"

        if (!anio.trim().matches(Regex("^\\d{4}$"))) errores["anio"] = "Ingresa un año de 4 dígitos (ej: 2025)"

        return errores
    }
}
