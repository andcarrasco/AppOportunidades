package com.example.oportunidades.model

// Errores por campo del formulario "Crear usuario"
data class AdminUsuariosErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val clave: String? = null,
    val perfil: String? = null
)

// Estado de la pantalla de gestión de usuarios (solo Administrador)
data class AdminUsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),   // Lista que entrega el microservicio
    val cargando: Boolean = false,               // Indica si se está consultando el servidor
    val mensaje: String = "",                    // Aviso para la UI
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val perfil: String = "",
    val errores: AdminUsuariosErrores = AdminUsuariosErrores()
)
