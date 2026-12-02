package com.example.cimucm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cimucm.model.Proyecto
import com.example.cimucm.ui.theme.Blanco
import com.example.cimucm.ui.theme.VerdePrincipal
import com.example.cimucm.util.ValidadorProyecto

// Formulario para crear (proyectoInicial = null) o editar un proyecto en proyectos-service
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioProyecto(
    proyectoInicial: Proyecto?,
    guardando: Boolean,
    onGuardar: (Proyecto) -> Unit,
    alVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf(proyectoInicial?.titulo ?: "") }
    var linea by remember { mutableStateOf(proyectoInicial?.lineaInvestigacion ?: "") }
    var descCorta by remember { mutableStateOf(proyectoInicial?.descripcionCorta ?: "") }
    var descCompleta by remember { mutableStateOf(proyectoInicial?.descripcionCompleta ?: "") }
    var lider by remember { mutableStateOf(proyectoInicial?.lider ?: "") }
    var anio by remember { mutableStateOf(proyectoInicial?.anio ?: "") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val esEdicion = proyectoInicial != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (esEdicion) "Editar Proyecto" else "Nuevo Proyecto",
                        color = Blanco,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdePrincipal)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoProyecto("Título *", titulo, { titulo = it }, errores["titulo"])
            CampoProyecto(
                "Línea de investigación *", linea, { linea = it }, errores["lineaInvestigacion"],
                ayuda = "Ej: Edificación en Altura"
            )
            CampoProyecto("Descripción corta *", descCorta, { descCorta = it }, errores["descripcionCorta"])
            CampoProyecto(
                "Descripción completa *", descCompleta, { descCompleta = it }, errores["descripcionCompleta"],
                unaLinea = false
            )
            CampoProyecto("Líder de investigación *", lider, { lider = it }, errores["lider"])
            CampoProyecto(
                "Año *", anio, { if (it.length <= 4 && it.all { c -> c.isDigit() }) anio = it }, errores["anio"],
                teclado = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    errores = ValidadorProyecto.validar(titulo, linea, descCorta, descCompleta, lider, anio)
                    if (errores.isEmpty()) {
                        onGuardar(
                            Proyecto(
                                id = proyectoInicial?.id ?: "",
                                titulo = titulo.trim(),
                                lineaInvestigacion = linea.trim(),
                                descripcionCorta = descCorta.trim(),
                                descripcionCompleta = descCompleta.trim(),
                                lider = lider.trim(),
                                anio = anio.trim()
                            )
                        )
                    }
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = when {
                        guardando -> "Guardando..."
                        esEdicion -> "Guardar Cambios"
                        else -> "Crear Proyecto"
                    },
                    fontSize = 16.sp,
                    color = Blanco
                )
            }
        }
    }
}

@Composable
private fun CampoProyecto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    ayuda: String? = null,
    unaLinea: Boolean = true,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = {
            when {
                error != null -> Text(error, color = MaterialTheme.colorScheme.error)
                ayuda != null -> Text(ayuda)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else 4,
        modifier = Modifier.fillMaxWidth()
    )
}
