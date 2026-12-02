package com.example.cimucm

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.isInternal
import androidx.test.espresso.intent.Intents.intending
import com.example.cimucm.di.Dependencias
import org.hamcrest.CoreMatchers.not
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas de interfaz: recorren la app completa (MainActivity) con repositorios falsos, sin red.
class FlujosAppTest {

    private val proyectos = FakeProyectoRepository(mutableListOf(proyectoUno, proyectoDos))
    private val contactos = FakeContactoRepository(mutableListOf(solicitudPrueba))
    private val publicaciones = FakePublicacionRepository(listOf(publicacionPrueba))

    init {
        // Se prepara antes de que la regla abra la MainActivity
        Dependencias.proyectoRepository = proyectos
        Dependencias.contactoRepository = contactos
        Dependencias.publicacionRepository = publicaciones
        ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("cim_favoritos_prefs", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @get:Rule
    val rule = createEmptyComposeRule()

    private var escenario: ActivityScenario<MainActivity>? = null

    // Abre la app real (MainActivity) con los repositorios falsos ya configurados
    private fun iniciar() {
        escenario?.close()
        escenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @Before
    fun preparar() {
        Intents.init()
        // Correo y "compartir" abren apps externas: se responden sin lanzarlas
        intending(not(isInternal())).respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
    }

    @After
    fun limpiar() {
        escenario?.close()
        Intents.release()
        Dependencias.restablecer()
    }

    // ---------- utilidades ----------
    private fun esperar(texto: String, substring: Boolean = false) {
        rule.waitUntil(10_000) {
            rule.onAllNodes(hasText(texto, substring = substring)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun noExiste(texto: String) {
        rule.waitUntil(10_000) {
            rule.onAllNodes(hasText(texto)).fetchSemanticsNodes().isEmpty()
        }
    }

    private fun irA(pestana: String) {
        rule.onAllNodes(hasText(pestana) and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
    }

    private fun tocar(texto: String) {
        rule.onNode(hasText(texto) and hasClickAction()).performClick()
        rule.waitForIdle()
    }

    private fun tocarEnDialogo(texto: String) {
        rule.onNode(hasText(texto) and hasAnyAncestor(isDialog())).performClick()
        rule.waitForIdle()
    }

    private fun campo(etiqueta: String): SemanticsMatcher = hasText(etiqueta) and hasSetTextAction()

    private fun escribir(etiqueta: String, valor: String) {
        rule.onNode(campo(etiqueta)).performTextInput(valor)
    }

    private fun volver() {
        rule.onNodeWithContentDescription("Volver").performClick()
        rule.waitForIdle()
    }

    private fun abrirDetalleUno() {
        esperar("Proyecto Uno")
        tocar("Proyecto Uno")
        esperar("Líder de Investigación: Dra. Uno")
    }

    // ---------- Inicio ----------
    @Test
    fun inicio_muestra_proyectos_del_servicio() {
        iniciar()
        esperar("Proyecto Uno")
        esperar("Proyecto Dos")
        esperar("Año: 2024")
        esperar("Centro de Innovación en Madera")
    }

    @Test
    fun inicio_muestra_error_y_permite_reintentar() {
        proyectos.falla = true
        iniciar()
        esperar("Reintentar")
        proyectos.falla = false
        tocar("Reintentar")
        esperar("Proyecto Uno")
    }

    @Test
    fun inicio_sin_proyectos_muestra_mensaje_vacio() {
        proyectos.lista = mutableListOf()
        iniciar()
        esperar("Aún no hay proyectos registrados.")
    }

    // ---------- Buscar ----------
    @Test
    fun buscar_filtra_por_texto_y_por_linea() {
        iniciar()
        esperar("Proyecto Uno")
        irA("Buscar")
        esperar("Proyecto Dos")

        rule.onNode(hasSetTextAction()).performTextInput("Uno")
        rule.waitForIdle()
        rule.onNodeWithText("Proyecto Dos").assertDoesNotExist()
        rule.onNodeWithContentDescription("Limpiar").performClick()
        esperar("Proyecto Dos")

        rule.onNode(hasSetTextAction()).performTextInput("zzzz")
        esperar("No se encontraron proyectos.")
        rule.onNodeWithContentDescription("Limpiar").performClick()

        tocar("Filtros")
        esperar("Sustentabilidad y Clima")
        tocar("Sustentabilidad y Clima")
        esperar("Filtro: Sustentabilidad y Clima")
        rule.onNodeWithText("Proyecto Uno").assertDoesNotExist()
    }

    @Test
    fun buscar_cierra_el_panel_de_filtros_con_atras() {
        iniciar()
        esperar("Proyecto Uno")
        irA("Buscar")
        tocar("Filtros")
        esperar("Todas")
        Espresso.pressBack()
        rule.waitForIdle()
        esperar("Filtro: Todas")
    }

    @Test
    fun buscar_error_de_servicio_muestra_reintentar() {
        proyectos.falla = true
        iniciar()
        irA("Buscar")
        esperar("Reintentar")
        proyectos.falla = false
        tocar("Reintentar")
        esperar("Proyecto Uno")
    }

    // ---------- Crear proyecto ----------
    @Test
    fun crear_proyecto_valida_campos_y_guarda() {
        iniciar()
        esperar("Proyecto Uno")
        irA("Buscar")
        rule.onNodeWithContentDescription("Nuevo proyecto").performClick()
        esperar("Nuevo Proyecto")

        // Sin datos: no se crea y se muestran errores
        tocar("Crear Proyecto")
        esperar("El título es obligatorio")
        assertEquals(0, proyectos.creados)

        // El año solo acepta dígitos
        escribir("Año *", "20ab")
        escribir("Título *", "Proyecto Nuevo")
        escribir("Línea de investigación *", "Tecnología de Materiales")
        escribir("Descripción corta *", "Resumen del proyecto nuevo")
        escribir("Descripción completa *", "Descripción completa del proyecto nuevo con detalle suficiente.")
        escribir("Líder de investigación *", "Dra. Nueva")
        escribir("Año *", "2025")
        tocar("Crear Proyecto")

        esperar("Proyecto Nuevo")
        esperar("Proyecto creado")
        assertEquals(1, proyectos.creados)
    }

    @Test
    fun crear_proyecto_con_error_del_servidor_muestra_mensaje() {
        iniciar()
        proyectos.fallaEscritura = true
        esperar("Proyecto Uno")
        irA("Buscar")
        rule.onNodeWithContentDescription("Nuevo proyecto").performClick()
        escribir("Título *", "Proyecto Nuevo")
        escribir("Línea de investigación *", "Tecnología de Materiales")
        escribir("Descripción corta *", "Resumen del proyecto nuevo")
        escribir("Descripción completa *", "Descripción completa del proyecto nuevo.")
        escribir("Líder de investigación *", "Dra. Nueva")
        escribir("Año *", "2025")
        tocar("Crear Proyecto")
        esperar("No se pudo guardar", substring = true)
        volver()
        esperar("Filtro: Todas")
    }

    // ---------- Detalle ----------
    @Test
    fun detalle_muestra_publicaciones_y_permite_favorito_compartir_y_contacto() {
        iniciar()
        abrirDetalleUno()
        esperar("Publicación de prueba")
        esperar("Fuente: Crossref")

        rule.onNodeWithContentDescription("Favorito").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Compartir").performClick()
        rule.waitForIdle()

        tocar("Solicitar Contacto / Colaboración")
        esperar("Referencia: Proyecto Uno")
        volver()
        esperar("Líder de Investigación: Dra. Uno")

        // Favorito guardado: aparece en la pestaña Favoritos
        volver()
        irA("Favoritos")
        esperar("Proyecto Uno")
        rule.onNodeWithContentDescription("Quitar").performClick()
        esperar("Aún no has guardado proyectos en favoritos.", substring = true)
    }

    @Test
    fun detalle_error_de_publicaciones_permite_reintentar() {
        iniciar()
        publicaciones.falla = true
        abrirDetalleUno()
        esperar("Reintentar")
        publicaciones.falla = false
        tocar("Reintentar")
        esperar("Publicación de prueba")
    }

    @Test
    fun detalle_sin_publicaciones_muestra_mensaje() {
        iniciar()
        publicaciones.lista = emptyList()
        abrirDetalleUno()
        esperar("No se encontraron publicaciones.")
    }

    @Test
    fun detalle_quita_favorito_al_tocar_dos_veces() {
        iniciar()
        abrirDetalleUno()
        rule.onNodeWithContentDescription("Favorito").performClick()
        rule.onNodeWithContentDescription("Favorito").performClick()
        rule.waitForIdle()
        volver()
        irA("Favoritos")
        esperar("Aún no has guardado proyectos en favoritos.", substring = true)
    }

    // ---------- Editar / eliminar proyecto ----------
    @Test
    fun editar_proyecto_actualiza_el_titulo() {
        iniciar()
        abrirDetalleUno()
        tocar("Editar")
        esperar("Editar Proyecto")
        rule.onNode(campo("Título *")).performTextReplacement("Proyecto Uno Editado")
        tocar("Guardar Cambios")
        esperar("Proyecto actualizado")
        esperar("Proyecto Uno Editado")
        assertEquals(1, proyectos.actualizados)
    }

    @Test
    fun editar_proyecto_vacio_no_guarda() {
        iniciar()
        abrirDetalleUno()
        tocar("Editar")
        rule.onNode(campo("Líder de investigación *")).performTextReplacement("")
        tocar("Guardar Cambios")
        esperar("El líder es obligatorio")
        assertEquals(0, proyectos.actualizados)
    }

    @Test
    fun eliminar_proyecto_pide_confirmacion_y_se_puede_cancelar() {
        iniciar()
        abrirDetalleUno()
        tocar("Eliminar")
        esperar("Eliminar proyecto")
        tocarEnDialogo("Cancelar")
        assertEquals(0, proyectos.eliminados)

        tocar("Eliminar")
        tocarEnDialogo("Eliminar")
        esperar("Proyecto eliminado")
        noExiste("Proyecto Uno")
        assertEquals(1, proyectos.eliminados)
    }

    @Test
    fun eliminar_proyecto_con_error_muestra_mensaje() {
        iniciar()
        abrirDetalleUno()
        proyectos.fallaEscritura = true
        tocar("Eliminar")
        tocarEnDialogo("Eliminar")
        esperar("No se pudo eliminar", substring = true)
        esperar("Líder de Investigación: Dra. Uno")
    }

    // ---------- Oportunidades, contacto y confirmación ----------
    @Test
    fun oportunidad_lleva_al_formulario_valida_y_envia() {
        iniciar()
        esperar("Proyecto Uno")
        irA("Oportunidades")
        esperar("Pasantía en Ensayos Sísmicos")
        rule.onAllNodesWithText("Postular / Consultar").onFirst().performClick()
        esperar("Referencia: Pasantía en Ensayos Sísmicos")

        // Formulario vacío: errores
        tocar("Enviar Solicitud")
        esperar("El nombre es obligatorio")
        assertEquals(0, contactos.creadas)

        escribir("Nombre Completo *", "Ana Pérez")
        escribir("Correo Institucional / Empresa *", "correo-malo")
        esperar("Formato de correo no válido", substring = true)
        rule.onNode(campo("Correo Institucional / Empresa *")).performTextReplacement("ana@uc.cl")
        escribir("Teléfono de Contacto (9 dígitos)", "9123")
        esperar("Debe contener 9 dígitos")
        escribir("Teléfono de Contacto (9 dígitos)", "abc")   // letras: se ignoran
        escribir("Teléfono de Contacto (9 dígitos)", "45678")
        escribir("Mensaje o Propuesta *", "corto")
        esperar("El mensaje debe tener al menos 10 caracteres")
        escribir("Mensaje o Propuesta *", " mensaje suficientemente largo")
        tocar("Enviar Solicitud")

        esperar("¡Solicitud Enviada!")
        assertEquals(1, contactos.creadas)
        tocar("Volver")
        esperar("Centro de Innovación en Madera")
    }

    @Test
    fun contacto_muestra_error_si_el_servidor_no_responde() {
        iniciar()
        contactos.fallaEscritura = true
        abrirDetalleUno()
        tocar("Solicitar Contacto / Colaboración")
        escribir("Nombre Completo *", "Ana Pérez")
        escribir("Correo Institucional / Empresa *", "ana@uc.cl")
        escribir("Mensaje o Propuesta *", "Mensaje suficientemente largo")
        tocar("Enviar Solicitud")
        esperar("No se pudo enviar la solicitud", substring = true)
    }

    // ---------- Solicitudes ----------
    @Test
    fun solicitudes_lista_edita_y_elimina() {
        iniciar()
        esperar("Proyecto Uno")
        irA("Solicitudes")
        esperar("Asunto de prueba")
        esperar("Mensaje original de la solicitud")
        esperar("2026-12-01 10:00")

        // Editar con mensaje demasiado corto, luego válido
        rule.onAllNodesWithContentDescription("Editar").onFirst().performClick()
        esperar("Editar mensaje")
        rule.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement("corto")
        esperar("Mínimo 10 caracteres")
        rule.onNode(hasSetTextAction() and hasAnyAncestor(isDialog()))
            .performTextReplacement("Mensaje actualizado desde la prueba")
        tocarEnDialogo("Guardar")
        esperar("Solicitud actualizada")
        esperar("Mensaje actualizado desde la prueba")
        assertEquals(1, contactos.actualizadas)

        // Cancelar eliminación y luego eliminar
        rule.onAllNodesWithContentDescription("Eliminar").onFirst().performClick()
        esperar("Eliminar solicitud")
        tocarEnDialogo("Cancelar")
        assertEquals(0, contactos.eliminadas)
        rule.onAllNodesWithContentDescription("Eliminar").onFirst().performClick()
        tocarEnDialogo("Eliminar")
        esperar("Solicitud eliminada")
        esperar("Aún no has enviado solicitudes.", substring = true)
        assertEquals(1, contactos.eliminadas)
    }

    @Test
    fun solicitudes_cancelar_edicion() {
        iniciar()
        irA("Solicitudes")
        esperar("Asunto de prueba")
        rule.onAllNodesWithContentDescription("Editar").onFirst().performClick()
        tocarEnDialogo("Cancelar")
        assertEquals(0, contactos.actualizadas)
    }

    @Test
    fun solicitudes_con_errores_de_escritura_muestran_mensaje() {
        iniciar()
        irA("Solicitudes")
        esperar("Asunto de prueba")
        contactos.fallaEscritura = true
        rule.onAllNodesWithContentDescription("Editar").onFirst().performClick()
        rule.onNode(hasSetTextAction() and hasAnyAncestor(isDialog()))
            .performTextReplacement("Otro mensaje suficientemente largo")
        tocarEnDialogo("Guardar")
        esperar("No se pudo actualizar", substring = true)
        rule.onAllNodesWithContentDescription("Eliminar").onFirst().performClick()
        tocarEnDialogo("Eliminar")
        esperar("No se pudo eliminar", substring = true)
    }

    @Test
    fun solicitudes_con_error_de_lectura_permiten_reintentar() {
        iniciar()
        contactos.falla = true
        irA("Solicitudes")
        esperar("Reintentar")
        contactos.falla = false
        tocar("Reintentar")
        esperar("Asunto de prueba")
    }

    @Test
    fun solicitudes_boton_nueva_abre_el_formulario() {
        iniciar()
        contactos.lista = mutableListOf()
        irA("Solicitudes")
        esperar("Aún no has enviado solicitudes.", substring = true)
        rule.onNodeWithContentDescription("Nueva solicitud").performClick()
        esperar("Formulario de Solicitud")
        volver()
        esperar("Mis Solicitudes")
    }

    @Test
    fun solicitud_sin_asunto_ni_fecha_usa_valores_por_defecto() {
        iniciar()
        contactos.lista = mutableListOf(solicitudPrueba.copy(asunto = "", fecha = ""))
        irA("Solicitudes")
        esperar("Consulta general")
        rule.onNodeWithText("Consulta general").assertIsDisplayed()
    }
}
