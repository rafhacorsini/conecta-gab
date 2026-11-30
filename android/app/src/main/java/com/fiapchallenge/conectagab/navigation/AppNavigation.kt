package com.fiapchallenge.conectagab.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fiapchallenge.conectagab.ui.screens.OrientacoesScreen
import com.fiapchallenge.conectagab.ui.screens.auth.LoginScreen
import com.fiapchallenge.conectagab.ui.screens.gestor.GestorHomeScreen
import com.fiapchallenge.conectagab.ui.screens.gestor.IdeiaGestorScreen
import com.fiapchallenge.conectagab.ui.screens.gestor.ProjetosGestorScreen
import com.fiapchallenge.conectagab.ui.screens.lideranca.DashboardScreen
import com.fiapchallenge.conectagab.ui.screens.lideranca.LiderancaHomeScreen
import com.fiapchallenge.conectagab.ui.screens.lideranca.ProjetosLiderancaScreen
import com.fiapchallenge.conectagab.ui.screens.operador.MinhasIdeiaScreen
import com.fiapchallenge.conectagab.ui.screens.operador.OperadorHomeScreen
import com.fiapchallenge.conectagab.ui.screens.operador.PerfilScreen
import com.fiapchallenge.conectagab.ui.screens.operador.RegistrarIdeiaScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object OperadorHome : Screen("operador_home")
    object GestorHome : Screen("gestor_home")
    object LiderancaHome : Screen("lideranca_home")
    object RegistrarIdeia : Screen("registrar_ideia")
    object Orientacoes : Screen("orientacoes")
    object Dashboard : Screen("dashboard")
    object ProjetosLideranca : Screen("projetos_lideranca")
    object MinhasIdeias : Screen("minhas_ideias")
    object PerfilOperador : Screen("perfil_operador")
    object IdeiaGestor : Screen("ideias_gestor")
    object ProjetosGestor : Screen("projetos_gestor")
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToOperador = {
                    navController.navigate(Screen.OperadorHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToGestor = {
                    navController.navigate(Screen.GestorHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLideranca = {
                    navController.navigate(Screen.LiderancaHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Operador
        composable(Screen.OperadorHome.route) {
            OperadorHomeScreen(
                onNavigateToRegistrar = { navController.navigate(Screen.RegistrarIdeia.route) },
                onNavigateToOrientacoes = { navController.navigate(Screen.Orientacoes.route) },
                onNavigateToMinhasIdeias = { navController.navigate(Screen.MinhasIdeias.route) },
                onNavigateToPerfil = { navController.navigate(Screen.PerfilOperador.route) }
            )
        }
        composable(Screen.RegistrarIdeia.route) {
            RegistrarIdeiaScreen(onVoltar = { navController.popBackStack() })
        }
        composable(Screen.MinhasIdeias.route) {
            MinhasIdeiaScreen(onVoltar = { navController.popBackStack() })
        }
        composable(Screen.PerfilOperador.route) {
            PerfilScreen(
                onVoltar = { navController.popBackStack() },
                onSair = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Gestor
        composable(Screen.GestorHome.route) {
            GestorHomeScreen(
                onNavigateToOrientacoes = { navController.navigate(Screen.Orientacoes.route) },
                onNavigateToIdeias = { navController.navigate(Screen.IdeiaGestor.route) },
                onNavigateToProjetos = { navController.navigate(Screen.ProjetosGestor.route) }
            )
        }
        composable(Screen.IdeiaGestor.route) {
            IdeiaGestorScreen(onVoltar = { navController.popBackStack() })
        }
        composable(Screen.ProjetosGestor.route) {
            ProjetosGestorScreen(onVoltar = { navController.popBackStack() })
        }

        // Liderança
        composable(Screen.LiderancaHome.route) {
            LiderancaHomeScreen(
                onNavigateToOrientacoes = { navController.navigate(Screen.Orientacoes.route) },
                onNavigateToProjetos = { navController.navigate(Screen.ProjetosLideranca.route) },
                onNavigateToDashboard = { navController.navigate(Screen.Dashboard.route) }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(onVoltar = { navController.popBackStack() })
        }
        composable(Screen.ProjetosLideranca.route) {
            ProjetosLiderancaScreen(onVoltar = { navController.popBackStack() })
        }

        // Compartilhada
        composable(Screen.Orientacoes.route) {
            OrientacoesScreen(onVoltar = { navController.popBackStack() })
        }
    }
}
