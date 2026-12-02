package com.example.cimucm.viewmodel

import com.example.cimucm.MainDispatcherRule
import com.example.cimucm.data.repository.ContactoRepository
import com.example.cimucm.model.Solicitud
import com.example.cimucm.util.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ContactoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<ContactoRepository>()

    private fun vmConFormularioValido(): ContactoViewModel {
        val vm = ContactoViewModel(repo)
        vm.onNombreChange("Ana Perez")
        vm.onEmailChange("ana@uc.cl")
        vm.onTelefonoChange("912345678")
        vm.onMensajeChange("Hola, quiero colaborar en un proyecto")
        return vm
    }

    @Test
    fun `nombre corto genera error`() {
        val vm = ContactoViewModel(repo)
        vm.onNombreChange("Al")
        assertNotNull(vm.errorNombre)
        vm.onNombreChange("Alan")
        assertNull(vm.errorNombre)
    }

    @Test
    fun `valida el formato del correo`() {
        val vm = ContactoViewModel(repo)
        vm.onEmailChange("")
        assertEquals("El correo es obligatorio", vm.errorEmail)
        vm.onEmailChange("correo-invalido")
        assertNotNull(vm.errorEmail)
        vm.onEmailChange("usuario@uc.cl")
        assertNull(vm.errorEmail)
    }

    @Test
    fun `telefono solo acepta digitos y maximo 9`() {
        val vm = ContactoViewModel(repo)
        vm.onTelefonoChange("12ab")
        assertEquals("", vm.telefono)
        vm.onTelefonoChange("1234567890")
        assertEquals("", vm.telefono)
        vm.onTelefonoChange("12345")
        assertEquals("12345", vm.telefono)
        assertEquals("Debe contener 9 dígitos", vm.errorTelefono)
        vm.onTelefonoChange("123456789")
        assertNull(vm.errorTelefono)
    }

    @Test
    fun `mensaje corto genera error`() {
        val vm = ContactoViewModel(repo)
        vm.onMensajeChange("corto")
        assertNotNull(vm.errorMensaje)
        vm.onMensajeChange("Un mensaje suficientemente largo")
        assertNull(vm.errorMensaje)
    }

    @Test
    fun `formulario vacio no es valido y formulario completo si`() {
        assertFalse(ContactoViewModel(repo).esFormularioValido())
        assertTrue(vmConFormularioValido().esFormularioValido())
    }

    @Test
    fun `telefono es opcional`() {
        val vm = ContactoViewModel(repo)
        vm.onNombreChange("Ana Perez")
        vm.onEmailChange("ana@uc.cl")
        vm.onMensajeChange("Un mensaje suficientemente largo")
        assertTrue(vm.esFormularioValido())
    }

    @Test
    fun `iniciarConAsunto guarda el asunto`() {
        val vm = ContactoViewModel(repo)
        vm.iniciarConAsunto("Torre Experimental")
        assertEquals("Torre Experimental", vm.asunto)
    }

    @Test
    fun `enviar con formulario invalido no llama al servidor`() {
        val vm = ContactoViewModel(repo)
        var exito = false

        vm.enviar { exito = true }

        coVerify(exactly = 0) { repo.crear(any()) }
        assertFalse(exito)
    }

    @Test
    fun `enviar guarda la solicitud en el servidor y avisa el exito`() {
        val enviada = slot<Solicitud>()
        coEvery { repo.crear(capture(enviada)) } answers { Resultado.Exito(enviada.captured.copy(id = "7")) }
        val vm = vmConFormularioValido()
        vm.iniciarConAsunto("Torre Experimental")
        var exito = false

        vm.enviar { exito = true }

        assertTrue(exito)
        assertFalse(vm.enviando)
        assertNull(vm.errorEnvio)
        assertEquals("Ana Perez", enviada.captured.nombre)
        assertEquals("Torre Experimental", enviada.captured.asunto)
        assertEquals("912345678", enviada.captured.telefono)
    }

    @Test
    fun `enviar con falla de red muestra error y no avanza`() {
        coEvery { repo.crear(any()) } returns Resultado.Fallo(IOException())
        val vm = vmConFormularioValido()
        var exito = false

        vm.enviar { exito = true }

        assertFalse(exito)
        assertFalse(vm.enviando)
        assertTrue(vm.errorEnvio!!.startsWith("No se pudo enviar la solicitud"))
    }

    @Test
    fun `limpiarFormulario deja todo vacio`() {
        val vm = vmConFormularioValido()

        vm.limpiarFormulario()

        assertEquals("", vm.nombre)
        assertEquals("", vm.email)
        assertEquals("", vm.telefono)
        assertEquals("", vm.mensaje)
        assertNull(vm.errorNombre)
        assertNull(vm.errorEnvio)
    }
}
