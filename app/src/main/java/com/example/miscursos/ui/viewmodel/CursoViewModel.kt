package com.example.miscursos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miscursos.data.model.Curso
import com.example.miscursos.data.repository.CursoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CursoUiState(
    val cursos: List<Curso> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CursoViewModel(private val cursoRepository: CursoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CursoUiState())
    val uiState: StateFlow<CursoUiState> = _uiState.asStateFlow()

    // init block removed to allow manual loading from UI


    fun cargarCursos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val cursos = cursoRepository.obtenerCursos()
            _uiState.value = _uiState.value.copy(cursos = cursos, isLoading = false)
        }
    }

    fun crearCurso(curso: Curso, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = cursoRepository.crearCurso(curso)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                cargarCursos()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Error al crear curso"
                )
            }
        }
    }

    fun actualizarCurso(curso: Curso, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = cursoRepository.actualizarCurso(curso)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                cargarCursos()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar curso"
                )
            }
        }
    }

    fun eliminarCurso(cursoId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = cursoRepository.eliminarCurso(cursoId)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                cargarCursos()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar curso"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

