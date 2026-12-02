package com.example.cimucm.ui

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cimucm.di.FabricaViewModels
import com.example.cimucm.navigation.DestinoBarra
import com.example.cimucm.navigation.listaDestinosBarra
import com.example.cimucm.ui.screens.*
import com.example.cimucm.ui.theme.VerdeClaro
import com.example.cimucm.ui.theme.VerdePrincipal
import com.example.cimucm.viewmodel.BuscarViewModel
import com.example.cimucm.viewmodel.ContactoViewModel
import com.example.cimucm.viewmodel.FavoritosViewModel
import com.example.cimucm.viewmodel.ProyectosViewModel
import com.example.cimucm.viewmodel.PublicacionesViewModel
import com.example.cimucm.viewmodel.SolicitudesViewModel

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val fabrica = remember { FabricaViewModels(contexto.applicationContext as Application) }

    // ViewModels (MVVM). Los de proyectos, solicitudes y publicaciones consumen microservicios / API externa
    val buscarViewModel: BuscarViewModel = viewModel(factory = fabrica)
    val favoritosViewModel: FavoritosViewModel = viewModel(factory = fabrica)
    val contactoViewModel: ContactoViewModel = viewModel(factory = fabrica)
    val proyectosViewModel: ProyectosViewModel = viewModel(factory = fabrica)
    val solicitudesViewModel: SolicitudesViewModel = viewModel(factory = fabrica)
    val publicacionesViewModel: PublicacionesViewModel = viewModel(factory = fabrica)

    val estadoProyectos by proyectosViewModel.estado.collectAsState()
    val guardandoProyecto by proyectosViewModel.guardando.collectAsState()
    val estadoSolicitudes by solicitudesViewModel.estado.collectAsState()

    // Mensajes de confirmación / error de las operaciones CRUD
    val snackbarHostState = remember { SnackbarHostState() }
    val mensajeProyectos by proyectosViewModel.mensaje.collectAsState()
    val mensajeSolicitudes by solicitudesViewModel.mensaje.collectAsState()
    LaunchedEffect(mensajeProyectos) {
        mensajeProyectos?.let {
            snackbarHostState.showSnackbar(it)
            proyectosViewModel.consumirMensaje()
        }
    }
    LaunchedEffect(mensajeSolicitudes) {
        mensajeSolicitudes?.let {
            snackbarHostState.showSnackbar(it)
            solicitudesViewModel.consumirMensaje()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val mostrarBarraInferior = listaDestinosBarra.any { it.ruta == rutaActual }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (mostrarBarraInferior) {
                NavigationBar(containerColor = VerdeClaro) {
                    listaDestinosBarra.forEach { destino ->
                        val seleccionado = rutaActual == destino.ruta
                        NavigationBarItem(
                            selected = seleccionado,
                            onClick = {
                                navController.navigate(destino.ruta) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destino.icono, contentDescription = destino.titulo) },
                            label = { Text(destino.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = VerdePrincipal,
                                selectedIconColor = VerdeClaro,
                                selectedTextColor = VerdePrincipal
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValores ->
        NavHost(
            navController = navController,
            startDestination = DestinoBarra.Inicio.ruta,
            modifier = Modifier.padding(paddingValores)
        ) {
            // P01 Inicio
            composable(DestinoBarra.Inicio.ruta) {
                PantallaInicio(
                    proyectos = estadoProyectos.datos,
                    cargando = estadoProyectos.cargando,
                    error = estadoProyectos.error,
                    onReintentar = { proyectosViewModel.cargar() },
                    onNavegarDetalle = { tipo, id ->
                        navController.navigate("detalle/$tipo/$id")
                    }
                )
            }

            // P02 Buscar y P03 Filtros (+ botón para crear proyecto)
            composable(DestinoBarra.Buscar.ruta) {
                PantallaBuscar(
                    viewModel = buscarViewModel,
                    proyectos = estadoProyectos.datos,
                    cargando = estadoProyectos.cargando,
                    error = estadoProyectos.error,
                    onReintentar = { proyectosViewModel.cargar() },
                    onCrearProyecto = { navController.navigate("proyecto/nuevo") },
                    onNavegarDetalle = { tipo, id ->
                        navController.navigate("detalle/$tipo/$id")
                    }
                )
            }

            // P05 Oportunidades
            composable(DestinoBarra.Oportunidades.ruta) {
                PantallaOportunidades(
                    onPostular = { asunto ->
                        contactoViewModel.iniciarConAsunto(asunto)
                        navController.navigate("contacto")
                    }
                )
            }

            // P08 Favoritos con Persistencia Local (SharedPreferences)
            composable(DestinoBarra.Favoritos.ruta) {
                PantallaFavoritos(
                    viewModel = favoritosViewModel,
                    proyectos = estadoProyectos.datos,
                    onNavegarDetalle = { tipo, id ->
                        navController.navigate("detalle/$tipo/$id")
                    }
                )
            }

            // P09 Mis Solicitudes (CRUD sobre contactos-service)
            composable(DestinoBarra.Solicitudes.ruta) {
                // Se recarga cada vez que se entra, para ver las solicitudes recién enviadas
                LaunchedEffect(Unit) { solicitudesViewModel.cargar() }
                PantallaSolicitudes(
                    estado = estadoSolicitudes,
                    onReintentar = { solicitudesViewModel.cargar() },
                    onEditar = { solicitud, nuevoMensaje ->
                        solicitudesViewModel.editarMensaje(solicitud, nuevoMensaje)
                    },
                    onEliminar = { id -> solicitudesViewModel.eliminar(id) },
                    onNuevaSolicitud = {
                        contactoViewModel.iniciarConAsunto("")
                        navController.navigate("contacto")
                    }
                )
            }

            // P04 Detalle Real (datos del microservicio + publicaciones de la API externa)
            composable(
                route = "detalle/{tipo}/{id}",
                arguments = listOf(
                    navArgument("tipo") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType }
                )
            ) { entrada ->
                val tipo = entrada.arguments?.getString("tipo") ?: ""
                val id = entrada.arguments?.getString("id") ?: ""
                PantallaDetalleReal(
                    tipo = tipo,
                    id = id,
                    proyecto = estadoProyectos.datos.find { it.id == id },
                    favoritosViewModel = favoritosViewModel,
                    publicacionesViewModel = publicacionesViewModel,
                    alVolver = { navController.popBackStack() },
                    onIrContacto = { tituloProyecto ->
                        contactoViewModel.iniciarConAsunto(tituloProyecto)
                        navController.navigate("contacto")
                    },
                    onEditar = { idProyecto -> navController.navigate("proyecto/editar/$idProyecto") },
                    onEliminar = { idProyecto ->
                        proyectosViewModel.eliminar(idProyecto) {
                            favoritosViewModel.quitar(idProyecto)
                            navController.popBackStack()
                        }
                    }
                )
            }

            // P10 Crear proyecto
            composable("proyecto/nuevo") {
                PantallaFormularioProyecto(
                    proyectoInicial = null,
                    guardando = guardandoProyecto,
                    onGuardar = { proyecto ->
                        proyectosViewModel.guardar(proyecto) { navController.popBackStack() }
                    },
                    alVolver = { navController.popBackStack() }
                )
            }

            // P11 Editar proyecto
            composable(
                route = "proyecto/editar/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entrada ->
                val id = entrada.arguments?.getString("id") ?: ""
                PantallaFormularioProyecto(
                    proyectoInicial = estadoProyectos.datos.find { it.id == id },
                    guardando = guardandoProyecto,
                    onGuardar = { proyecto ->
                        proyectosViewModel.guardar(proyecto) { navController.popBackStack() }
                    },
                    alVolver = { navController.popBackStack() }
                )
            }

            // P06 Contacto (guarda la solicitud en contactos-service)
            composable("contacto") {
                PantallaContacto(
                    viewModel = contactoViewModel,
                    alVolver = { navController.popBackStack() },
                    onEnvioExitoso = {
                        navController.navigate("confirmacion")
                    }
                )
            }

            // P07 Confirmación
            composable("confirmacion") {
                PantallaConfirmacion(
                    onVolverInicio = {
                        contactoViewModel.limpiarFormulario()
                        navController.navigate(DestinoBarra.Inicio.ruta) {
                            popUpTo(DestinoBarra.Inicio.ruta) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
