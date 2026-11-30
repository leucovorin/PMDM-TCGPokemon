package com.example.myapplication.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toLong
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import com.example.myapplication.model.Carta
import com.example.myapplication.model.Rareza
import com.example.myapplication.ui.screen.HomeScreen
import com.example.myapplication.R
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.myapplication.model.CartaColeccion
import com.example.myapplication.model.Coleccion
import com.example.myapplication.model.listaColecciones
import com.example.myapplication.ui.screen.CartaFormScreen
import com.example.myapplication.ui.screen.ColeccionScreen
import com.example.myapplication.ui.screen.DetalleCCScreen
import com.example.myapplication.ui.screen.DetalleScreen
import com.example.myapplication.ui.screen.ListaColeccionesScreen
import com.example.myapplication.ui.screen.MiColeccion
import com.example.myapplication.ui.screen.PerfilScreen
import com.example.myapplication.viewmodel.AppCartasViewModel

object Rutas {
    const val HOME = "home"
     const val MICOLECCION = "micoleccion"
    const val PERFIL = "perfil"

    const val COLECCIONES = "colecciones"
    const val DETALLE = "detalle/{cartaId}"
    const val DETALLECC = "detallecc/{cartaId}"

    const val COLECCION = "coleccion/{coleccionId}"

    const val NUEVA_CARTA = "nueva_carta?cartaId={cartaId}"

    const val EDITAR_CARTA = "editar_carta?cartaId={cartaId}"

    fun detalleConIdCarta(cartaId: Long) = "detalle/$cartaId"
    fun detalleConIdCartaCC(cartaId: Long) = "detallecc/$cartaId"
    fun detalleConIdColeccion(coleccionId: Long) = "coleccion/$coleccionId"
}

@Composable
fun AppNavHost (
    navController: NavHostController,
    modifier: Modifier
) {

    val viewModel: AppCartasViewModel = viewModel()

    val misCartas by viewModel.misCartas.collectAsStateWithLifecycle()


    val masColeccionadas = viewModel.masColeccionadas

    val listaCartas = viewModel.listaCartas

    NavHost(
        navController = navController,
        startDestination = Rutas.HOME,
        modifier = modifier
    ) {
        composable(Rutas.HOME) {
            HomeScreen(
                modifier = Modifier,
                cartas = listaCartas,
                onCartaClick = { navController.navigate(Rutas.detalleConIdCarta(it))},
                onExplorarClick = { navController.navigate(Rutas.COLECCIONES) },
                onMiColeccionClick = { navController.navigate(Rutas.MICOLECCION) }
            )
        }
        composable(Rutas.MICOLECCION) {
            MiColeccion(
                modifier = Modifier,
                misCartas = misCartas.sortedBy { it.id },
                onCartaClick = { navController.navigate(Rutas.detalleConIdCartaCC(it))}
            )
        }
        composable(Rutas.PERFIL) {
            PerfilScreen(
                modifier = Modifier,
                listaCartas = listaCartas,
                misCartas = misCartas,
                onProgresoClick = { navController.navigate("${Rutas.COLECCIONES}?ordenar=true") },
                masColeccionadas = masColeccionadas
            )
        }
        composable(
            route = "${Rutas.COLECCIONES}?ordenar={ordenar}",
            arguments = listOf(
                navArgument("ordenar") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->

            val ordenar = backStackEntry.arguments
                ?.getBoolean("ordenar") ?: false

            val coleccionesAMostrar = if (ordenar) {
                listaColecciones.sortedByDescending { coleccion ->
                    misCartas.count { carta ->
                        carta.carta.coleccion.id == coleccion.id
                    }
                }
            } else {
                listaColecciones
            }

            ListaColeccionesScreen(
                modifier = Modifier,
                colecciones = coleccionesAMostrar,
                onColeccionClick = { navController.navigate(Rutas.detalleConIdColeccion(it)) },
                misCartas = misCartas,
                cartas = listaCartas
            )
        }
        composable("coleccion/{coleccionId}") { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getString("coleccionId")
                ?.toLongOrNull()

            val coleccion = id?.let { coleccionId ->
                listaColecciones.firstOrNull {
                    it.id == coleccionId
                }
            }

            if (id != null && coleccion != null) {
                ColeccionScreen(
                    modifier = Modifier,
                    coleccionId = id,
                    cartas = listaCartas,
                    onCartaClick = { cartaId ->
                        navController.navigate(
                            Rutas.detalleConIdCarta(cartaId)
                        )
                    },
                    coleccion = coleccion
                )
            }
        }
        composable("detalle/{cartaId}") { backStackEntry ->

            val cartaId = backStackEntry.arguments
                ?.getString("cartaId")
                ?.toLongOrNull()

            val carta = cartaId?.let { id ->
                listaCartas.firstOrNull { it.id == id }
            }

            if( carta != null ) {
                DetalleScreen(
                    carta = carta,
                    onAnadirCarta = { navController.navigate("nueva_carta?cartaId=${carta.id}") }
                )
            }
        }
        composable("detallecc/{cartaId}") { backStackEntry ->

            val cartaId = backStackEntry.arguments
                ?.getString("cartaId")
                ?.toLongOrNull()

            val carta = cartaId?.let { id ->
                misCartas.firstOrNull { it.id == id }
            }

            if( carta != null ) {
                DetalleCCScreen(
                    carta = carta,
                    onEditarCarta = { navController.navigate("editar_carta?cartaId=${carta.id}") },
                    onBorrarCarta = {
                        viewModel.eliminarCarta(carta)
                        navController.navigate(Rutas.MICOLECCION)
                    }
                )
            }

        }

        composable(
            route = Rutas.NUEVA_CARTA,
            arguments = listOf(navArgument("cartaId") {type = NavType.LongType})
        ) { arg ->
                CartaFormScreen(
                    modifier = Modifier,
                    onSaveClick = {
                        viewModel.anadirCarta(it)
                        navController.popBackStack()
                    },
                    onCancelarClick = { navController.popBackStack() },
                    cartaInicial = null,
                    misCartas = misCartas,
                    carta = listaCartas.find { it.id == arg.arguments?.getLong("cartaId") }!!,
                    onBorrarCarta = {}
                )
        }

        composable(
            route = Rutas.EDITAR_CARTA,
            arguments = listOf(navArgument("cartaId") {type = NavType.LongType})
        ) { arg ->

            val idBuscado = arg.arguments?.getLong("cartaId") ?: 0L
            val carta = misCartas.find { it.id == idBuscado }

            CartaFormScreen(
                modifier = Modifier,
                onSaveClick = {
                    viewModel.anadirCarta(it)
                    navController.popBackStack()
                },
                onCancelarClick = { navController.popBackStack() },
                cartaInicial = carta,
                misCartas = misCartas,
                carta = carta?.carta ?: listaCartas.find { it.id == idBuscado }!!,
                onBorrarCarta = { viewModel.eliminarCarta(it) }
            )
        }
    }
}