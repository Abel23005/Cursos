package com.example.miscursos.data.repository

import com.example.miscursos.data.model.Curso
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CursoRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val cursosCollection = db.collection("cursos")

    // Obtener todos los cursos del usuario autenticado
    suspend fun obtenerCursos(): List<Curso> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        return try {
            cursosCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .documents
                .map { document ->
                    document.toObject(Curso::class.java)?.copy(id = document.id) ?: Curso()
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Crear un nuevo curso
    suspend fun crearCurso(curso: Curso): Result<String> {
        val userId = auth.currentUser?.uid
        return if (userId != null) {
            try {
                val cursoConUsuario = curso.copy(userId = userId)
                val docRef = cursosCollection.add(cursoConUsuario).await()
                Result.success(docRef.id)
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Exception("Usuario no autenticado"))
        }
    }

    // Actualizar un curso existente
    suspend fun actualizarCurso(curso: Curso): Result<Unit> {
        val userId = auth.currentUser?.uid
        return if (userId != null && curso.userId == userId && curso.id.isNotEmpty()) {
            try {
                cursosCollection.document(curso.id).set(curso).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Exception("No autorizado o curso inválido"))
        }
    }

    // Obtener un curso por ID
    suspend fun obtenerCursoPorId(cursoId: String): Result<Curso> {
        val userId = auth.currentUser?.uid
        return if (userId != null) {
            try {
                val document = cursosCollection.document(cursoId).get().await()
                val curso = document.toObject(Curso::class.java)?.copy(id = document.id)
                if (curso != null && curso.userId == userId) {
                    Result.success(curso)
                } else {
                    Result.failure(Exception("Curso no encontrado o no autorizado"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Exception("Usuario no autenticado"))
        }
    }

    // Eliminar un curso
    suspend fun eliminarCurso(cursoId: String): Result<Unit> {
        val userId = auth.currentUser?.uid
        return if (userId != null) {
            try {
                val curso = cursosCollection.document(cursoId).get().await()
                val cursoData = curso.toObject(Curso::class.java)
                if (cursoData?.userId == userId) {
                    cursosCollection.document(cursoId).delete().await()
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("No autorizado"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Exception("Usuario no autenticado"))
        }
    }
}

