package com.example.miscursos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.miscursos.data.repository.AuthRepository
import com.example.miscursos.data.repository.CursoRepository
import com.example.miscursos.navigation.NavGraph
import com.example.miscursos.navigation.Screen
import com.example.miscursos.ui.theme.MisCursosTheme

class MainActivity : ComponentActivity() {
    private val authRepository = AuthRepository()
    private val cursoRepository = CursoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MisCursosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    // Siempre empezar en Login, el ViewModel manejará la navegación si ya está logueado
                    NavGraph(
                        navController = navController,
                        authRepository = authRepository,
                        cursoRepository = cursoRepository,
                        startDestination = Screen.Login.route
                    )
                }
            }
        }
    }
}