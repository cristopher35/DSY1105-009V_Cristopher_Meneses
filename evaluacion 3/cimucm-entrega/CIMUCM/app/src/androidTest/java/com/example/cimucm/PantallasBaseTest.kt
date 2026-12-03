package com.example.cimucm

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.example.cimucm.ui.components.CargaPantallaCompleta
import com.example.cimucm.ui.components.IndicadorCarga
import com.example.cimucm.ui.components.MensajeError
import com.example.cimucm.ui.screens.PantallaDetalle
import com.example.cimucm.ui.screens.PantallaSimple
import com.example.cimucm.ui.screens.TarjetaOportunidad
import com.example.cimucm.ui.theme.CIMUCMTheme
import com.example.cimucm.model.Oportunidad
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Pruebas de componentes sueltos (sin navegación ni servicios)
class PantallasBaseTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun pantalla_simple_muestra_el_titulo() {
        rule.setContent { CIMUCMTheme { PantallaSimple("Hola CIM") } }
        rule.onNodeWithText("Hola CIM").assertIsDisplayed()
    }

    @Test
    fun pantalla_detalle_muestra_tipo_e_id_y_vuelve() {
        var volvio = false
        rule.setContent { CIMUCMTheme { PantallaDetalle("proyecto", "7") { volvio = true } } }
        rule.onNodeWithText("P04 Detalle (proyecto #7)").assertIsDisplayed()
        rule.onNodeWithContentDescription("Volver").performClick()
        assertEquals(true, volvio)
    }

    @Test
    fun mensaje_de_error_llama_a_reintentar() {
        var reintentos = 0
        rule.setContent { CIMUCMTheme { MensajeError("Falló", { reintentos++ }) } }
        rule.onNodeWithText("Falló").assertIsDisplayed()
        rule.onNodeWithText("Reintentar").performClick()
        assertEquals(1, reintentos)
    }

    @Test
    fun indicadores_de_carga_se_dibujan() {
        rule.setContent { CIMUCMTheme { IndicadorCarga(); CargaPantallaCompleta() } }
        rule.waitForIdle()
    }

    @Test
    fun tarjeta_de_oportunidad_postula() {
        var postulo = false
        val o = Oportunidad("1", "Beca X", "Área Y", "Tipo Z", "Descripción W")
        rule.setContent { CIMUCMTheme { TarjetaOportunidad(o) { postulo = true } } }
        rule.onNodeWithText("Beca X").assertIsDisplayed()
        rule.onNodeWithText("Postular / Consultar").performClick()
        assertEquals(true, postulo)
    }
}
