package eus.julen.wherewasi.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import eus.julen.wherewasi.ui.components.AddOptionsPopup
import eus.julen.wherewasi.ui.components.BottomNavBar
import eus.julen.wherewasi.ui.components.TopBar
import eus.julen.wherewasi.ui.components.TopBarType
import eus.julen.wherewasi.ui.components.WhereWasITab
import eus.julen.wherewasi.ui.screens.AddEditLibroScreen
import eus.julen.wherewasi.ui.screens.AddEditNotaScreen
import eus.julen.wherewasi.ui.screens.BibliotecaScreen
import eus.julen.wherewasi.ui.screens.FichaLibroScreen
import eus.julen.wherewasi.ui.screens.HomeScreen
import eus.julen.wherewasi.ui.screens.NotasScreen

object WhereWasIRoutes {
    const val HOME = "inicio"
    const val NOTAS = "notas"
    const val BIBLIOTECA = "biblioteca"
    const val PERFIL = "perfil"
    const val ADD_EDIT_LIBRO = "add_edit_libro"
    const val ADD_EDIT_NOTA = "add_edit_nota"
    const val FICHA_LIBRO = "ficha_libro"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    var showAddMenu by remember { mutableStateOf(false) }
    var onSaveClickAction by remember { mutableStateOf<() -> Unit>({}) }

    val backStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = backStackEntry?.destination?.route ?: WhereWasIRoutes.HOME

    val isMainScreen = currentRoute in setOf(
        WhereWasIRoutes.HOME,
        WhereWasIRoutes.NOTAS,
        WhereWasIRoutes.BIBLIOTECA,
        WhereWasIRoutes.PERFIL
    )

    val isAddEditScreen = currentRoute.startsWith(WhereWasIRoutes.ADD_EDIT_LIBRO) ||
            currentRoute.startsWith(WhereWasIRoutes.ADD_EDIT_NOTA)

    val isFichaLibroScreen = currentRoute.startsWith(WhereWasIRoutes.FICHA_LIBRO)

    val topBarType = when {
        isMainScreen -> TopBarType.MAIN
        isAddEditScreen -> TopBarType.EDITOR
        else -> TopBarType.SECONDARY
    }

    val selectedTab = when (currentRoute) {
        WhereWasIRoutes.NOTAS -> WhereWasITab.Notas
        WhereWasIRoutes.BIBLIOTECA -> WhereWasITab.Biblioteca
        WhereWasIRoutes.PERFIL -> WhereWasITab.Perfil
        else -> WhereWasITab.Home
    }

    val editLibroId = backStackEntry?.arguments?.getInt("libroId") ?: -1
    val editNotaId = backStackEntry?.arguments?.getInt("notaId") ?: -1

    val title = when {
        currentRoute == WhereWasIRoutes.HOME -> "Where Was I?"
        currentRoute == WhereWasIRoutes.NOTAS -> "Notas"
        currentRoute == WhereWasIRoutes.BIBLIOTECA -> "Biblioteca"
        currentRoute == WhereWasIRoutes.PERFIL -> "Perfil"
        currentRoute.startsWith(WhereWasIRoutes.ADD_EDIT_LIBRO) ->
            if (editLibroId > 0) "Editar Libro" else "Nuevo Libro"
        currentRoute.startsWith(WhereWasIRoutes.ADD_EDIT_NOTA) ->
            if (editNotaId > 0) "Editar Nota" else "Nueva Nota"
        else -> ""
    }

    Scaffold(
        topBar = {
            if (!isFichaLibroScreen) {
                TopBar(
                    title = title,
                    type = topBarType,
                    onBackClick = { navController.popBackStack() },
                    onCloseClick = { navController.popBackStack() },
                    onSaveClick = { onSaveClickAction() },
                    onMenuClick = { }
                )
            }
        },
        bottomBar = {
            if (isMainScreen) {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        val route = when (tab) {
                            WhereWasITab.Home -> WhereWasIRoutes.HOME
                            WhereWasITab.Notas -> WhereWasIRoutes.NOTAS
                            WhereWasITab.Biblioteca -> WhereWasIRoutes.BIBLIOTECA
                            WhereWasITab.Perfil -> WhereWasIRoutes.PERFIL
                        }

                        navController.navigate(route) {
                            popUpTo(WhereWasIRoutes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddClick = {
                        showAddMenu = !showAddMenu
                    }
                )

                if (showAddMenu) {
                    AddOptionsPopup(
                        onDismissRequest = { showAddMenu = false },
                        onAddLibroClick = {
                            showAddMenu = false
                            navController.navigate(WhereWasIRoutes.ADD_EDIT_LIBRO)
                        },
                        onAddNotaClick = {
                            showAddMenu = false
                            navController.navigate(WhereWasIRoutes.ADD_EDIT_NOTA)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = WhereWasIRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(WhereWasIRoutes.HOME) {
                HomeScreen(
                    onVerTodasNotasClick = { _ ->
                        navController.navigate(WhereWasIRoutes.NOTAS) {
                            popUpTo(WhereWasIRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddLibroClick = {
                        navController.navigate(WhereWasIRoutes.ADD_EDIT_LIBRO)
                    },
                    onAddNotaClick = {
                        navController.navigate(WhereWasIRoutes.ADD_EDIT_NOTA)
                    },
                    onAddNotaLibroClick = { libroId ->
                        navController.navigate("${WhereWasIRoutes.ADD_EDIT_NOTA}?libroId=$libroId")
                    },
                    onEditarLibroClick = { libroId ->
                        navController.navigate("${WhereWasIRoutes.ADD_EDIT_LIBRO}?libroId=$libroId")
                    }
                )
            }

            composable(WhereWasIRoutes.NOTAS) {
                NotasScreen(
                    onNotaClick = { notaId ->
                        navController.navigate("${WhereWasIRoutes.ADD_EDIT_NOTA}?notaId=$notaId")
                    },
                    onAddNotaClick = {
                        navController.navigate(WhereWasIRoutes.ADD_EDIT_NOTA)
                    }
                )
            }

            composable(WhereWasIRoutes.BIBLIOTECA) {
                BibliotecaScreen(
                    onLibroClick = { libroId ->
                        navController.navigate("${WhereWasIRoutes.FICHA_LIBRO}/$libroId")
                    },
                    onAddLibroClick = {
                        navController.navigate(WhereWasIRoutes.ADD_EDIT_LIBRO)
                    }
                )
            }

            composable(WhereWasIRoutes.PERFIL) {
                PlaceholderScreen("Perfil")
            }

            // Detalle / Ficha de Libro
            composable(
                route = "${WhereWasIRoutes.FICHA_LIBRO}/{libroId}",
                arguments = listOf(
                    navArgument("libroId") { type = NavType.IntType }
                )
            ) {
                FichaLibroScreen(
                    onBackClick = { navController.popBackStack() },
                    onEditarLibroClick = { libroId ->
                        navController.navigate("${WhereWasIRoutes.ADD_EDIT_LIBRO}?libroId=$libroId")
                    },
                    onAddNotaLibroClick = { libroId ->
                        navController.navigate("${WhereWasIRoutes.ADD_EDIT_NOTA}?libroId=$libroId")
                    }
                )
            }

            // Alta/Edición de Libro
            composable(
                route = "${WhereWasIRoutes.ADD_EDIT_LIBRO}?libroId={libroId}",
                arguments = listOf(
                    navArgument("libroId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                AddEditLibroScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveActionReady = { action ->
                        onSaveClickAction = action
                    }
                )
            }

            // Alta/Edición de Nota
            composable(
                route = "${WhereWasIRoutes.ADD_EDIT_NOTA}?notaId={notaId}&libroId={libroId}",
                arguments = listOf(
                    navArgument("notaId") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument("libroId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                AddEditNotaScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveActionReady = { action ->
                        onSaveClickAction = action
                    }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}