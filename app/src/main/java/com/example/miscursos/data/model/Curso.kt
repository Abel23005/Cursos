package com.example.miscursos.data.model

data class Curso(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val instructor: String = "",
    val duracion: String = "",
    val userId: String = "" // ID del usuario que creó el curso
)

