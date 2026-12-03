package com.example.cimucm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cimucm.ui.theme.Blanco
import com.example.cimucm.ui.theme.ColorError
import com.example.cimucm.ui.theme.VerdePrincipal

// Indicador de carga centrado, usado mientras se consulta un microservicio o la API externa
@Composable
fun IndicadorCarga(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = VerdePrincipal)
    }
}

// Mensaje de error con botón para reintentar la consulta
@Composable
fun MensajeError(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = mensaje,
            color = ColorError,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onReintentar,
            colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Reintentar", color = Blanco)
        }
    }
}

// Pantalla completa de carga (para pantallas cuyo contenido depende totalmente del servidor)
@Composable
fun CargaPantallaCompleta() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = VerdePrincipal)
    }
}
