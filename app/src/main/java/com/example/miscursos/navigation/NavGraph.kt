package com.example.miscursos.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.miscursos.data.model.Curso
import com.example.miscursos.data.repository.AuthRepository
import com.example.miscursos.data.repository.CursoRepository
import com.example.miscursos.ui.screens.CursoFormScreen
import com.example.miscursos.ui.screens.CursosScreen
import com.example.miscursos.ui.screens.LoginScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Cursos : Screen("cursos")
    object AddCurso : Screen("add_curso")
    data class EditCurso(val cursoId: String = "") : Screen("edit_curso/{cursoId}") {
        fun createRoute(cursoId: String) = "edit_curso/$cursoId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    authRepository: AuthRepository,
    cursoRepository: CursoRepository,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authRepository = authRepository,
                onLoginSuccess = {
                    navController.navigate(Screen.Cursos.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Cursos.route) {
            CursosScreen(
                authRepository = authRepository,
                cursoRepository = cursoRepository,
                onNavigateToAddCurso = {
                    navController.navigate(Screen.AddCurso.route)
                },
                onNavigateToEditCurso = { curso ->
                    navController.navigate(Screen.EditCurso("").createRoute(curso.id))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddCurso.route) {
            CursoFormScreen(
                cursoRepository = cursoRepository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.EditCurso("").route) { backStackEntry ->
            val cursoId = backStackEntry.arguments?.getString("cursoId") ?: ""
            CursoFormScreen(
                cursoRepository = cursoRepository,
                cursoId = cursoId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

