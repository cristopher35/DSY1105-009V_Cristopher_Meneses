package com.example.cimucm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cimucm.model.Solicitud
import com.example.cimucm.ui.components.CargaPantallaCompleta
import com.example.cimucm.ui.components.MensajeError
import com.example.cimucm.ui.theme.Blanco
import com.example.cimucm.ui.theme.CafeSecundario
import com.example.cimucm.ui.theme.ColorError
import com.example.cimucm.ui.theme.VerdePrincipal
import com.example.cimucm.viewmodel.EstadoLista

// Lista de solicitudes guardadas en contactos-service, con edición y eliminación
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSolicitudes(
    estado: EstadoLista<Solicitud>,
    onReintentar: () -> Unit,
    onEditar: (Solicitud, String) -> Unit,
    onEliminar: (String) -> Unit,
    onNuevaSolicitud: () -> Unit
) {
    var solicitudAEditar by remember { mutableStateOf<Solicitud?>(null) }
    var solicitudAEliminar by remember { mutableStateOf<Solicitud?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Solicitudes", fontWeight = FontWeight.Bold, color = Blanco) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdePrincipal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevaSolicitud, containerColor = VerdePrincipal) {
                Icon(Icons.Default.Add, contentDescription = "Nueva solicitud", tint = Blanco)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                estado.cargando -> CargaPantallaCompleta()
                estado.error != null -> MensajeError(estado.error, onReintentar)
                estado.datos.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no has enviado solicitudes.\nToca + para crear una.",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.datos, key = { it.id }) { solicitud ->
                        TarjetaSolicitud(
                            solicitud = solicitud,
                            onEditar = { solicitudAEditar = solicitud },
                            onEliminar = { solicitudAEliminar = solicitud }
                        )
                    }
                }
            }
        }
    }

    // Diálogo para editar el mensaje (UPDATE)
    solicitudAEditar?.let { solicitud ->
        var texto by remember(solicitud.id) { mutableStateOf(solicitud.mensaje) }
        val invalido = texto.trim().length < 10
        AlertDialog(
            onDismissRequest = { solicitudAEditar = null },
            title = { Text("Editar mensaje") },
            text = {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    isError = invalido,
                    supportingText = { if (invalido) Text("Mínimo 10 caracteres") },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !invalido,
                    onClick = {
                        onEditar(solicitud, texto)
                        solicitudAEditar = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { solicitudAEditar = null }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo de confirmación para eliminar (DELETE)
    solicitudAEliminar?.let { solicitud ->
        AlertDialog(
            onDismissRequest = { solicitudAEliminar = null },
            title = { Text("Eliminar solicitud") },
            text = { Text("¿Seguro que quieres eliminar esta solicitud? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar(solicitud.id)
                    solicitudAEliminar = null
                }) { Text("Eliminar", color = ColorError) }
            },
            dismissButton = {
                TextButton(onClick = { solicitudAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaSolicitud(
    solicitud: Solicitud,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = solicitud.asunto.ifBlank { "Consulta general" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePrincipal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${solicitud.nombre} · ${solicitud.email}",
                fontSize = 12.sp,
                color = CafeSecundario
            )
            if (solicitud.fecha.isNotBlank()) {
                Text(text = solicitud.fecha, fontSize = 11.sp, color = CafeSecundario)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = solicitud.mensaje, fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = VerdePrincipal)
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = ColorError)
                }
            }
        }
    }
}
