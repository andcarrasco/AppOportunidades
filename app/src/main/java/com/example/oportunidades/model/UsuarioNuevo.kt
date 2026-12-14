package com.example.oportunidades.model

// Datos que se envían al microservicio para crear o actualizar un usuario.
// Si la clave va en null no se envía y el microservicio mantiene la actual.
data class UsuarioNuevo(
    val nombre: String,
    val correo: String,
    val clave: String? = null,
    val perfil: String,
    val area: String,
    val zona: String = "Santiago",
    val activo: Boolean = true
)
