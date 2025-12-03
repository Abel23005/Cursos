package com.example.miscursos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miscursos.data.model.Curso
import com.example.miscursos.data.repository.CursoRepository
import com.example.miscursos.ui.viewmodel.CursoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursoFormScreen(
    cursoRepository: CursoRepository,
    curso: Curso? = null,
    cursoId: String? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: CursoViewModel = viewModel { CursoViewModel(cursoRepository) }
    val uiState by viewModel.uiState.collectAsState()

    var cursoActual by remember { mutableStateOf<Curso?>(curso) }
    var isLoadingCurso by remember { mutableStateOf(cursoId != null && curso == null) }

    LaunchedEffect(cursoId) {
        if (cursoId != null && curso == null) {
            val result = cursoRepository.obtenerCursoPorId(cursoId)
            if (result.isSuccess) {
                cursoActual = result.getOrNull()
            }
            isLoadingCurso = false
        }
    }

    var nombre by remember { mutableStateOf(cursoActual?.nombre ?: "") }
    var estado by remember { mutableStateOf(cursoActual?.estado ?: "") }
    var categoria by remember { mutableStateOf(cursoActual?.categoria ?: "") }
    var duracion by remember { mutableStateOf(cursoActual?.duracion ?: "") }

    LaunchedEffect(cursoActual) {
        nombre = cursoActual?.nombre ?: ""
        estado = cursoActual?.estado ?: ""
        categoria = cursoActual?.categoria ?: ""
        duracion = cursoActual?.duracion ?: ""
    }

    val isEditMode = cursoActual != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Editar Curso" else "Nuevo Curso", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Curso *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = estado,
                onValueChange = { estado = it },
                label = { Text("Estado") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoria") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = duracion,
                onValueChange = { duracion = it },
                label = { Text("Duración (ej: 40 horas)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            if (isLoadingCurso) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        val nuevoCurso = if (isEditMode && cursoActual != null) {
                            cursoActual!!.copy(
                                nombre = nombre,
                                estado = estado,
                                categoria = categoria,
                                duracion = duracion
                            )
                        } else {
                            Curso(
                                nombre = nombre,
                                estado = estado,
                                categoria = categoria,
                                duracion = duracion
                            )
                        }

                        if (isEditMode) {
                            viewModel.actualizarCurso(nuevoCurso, onNavigateBack)
                        } else {
                            viewModel.crearCurso(nuevoCurso, onNavigateBack)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.isLoading && nombre.isNotBlank()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Actualizar Curso" else "Crear Curso")
                }
            }
        }
    }
}

