package com.example.oportunidades.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oportunidades.model.AdminUsuariosErrores
import com.example.oportunidades.model.AdminUsuariosUiState
import com.example.oportunidades.model.Catalogos
import com.example.oportunidades.model.Usuario
import com.example.oportunidades.model.UsuarioNuevo
import com.example.oportunidades.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Lógica del perfil Administrador: listar, crear, activar/desactivar y eliminar usuarios
class AdminUsuariosViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(AdminUsuariosUiState())
    val estado: StateFlow<AdminUsuariosUiState> = _estado

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onPerfilChange(valor: String) {
        _estado.update { it.copy(perfil = valor, errores = it.errores.copy(perfil = null)) }
    }

    // El área del usuario se deduce del perfil elegido
    fun areaDe(perfil: String): String = when (perfil) {
        Catalogos.ACTIVACIONES -> "Activaciones"
        Catalogos.ADMINISTRADOR -> "Administración"
        else -> "Comercial"
    }

    // Validación del formulario, separada de la UI
    fun validarFormulario(): Boolean {
        val s = _estado.value
        val correoValido = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(s.correo.trim())

        val errores = AdminUsuariosErrores(
            nombre = if (s.nombre.isBlank()) "El nombre es obligatorio" else null,
            correo = if (!correoValido) "Correo inválido" else null,
            clave = if (s.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            perfil = if (s.perfil !in Catalogos.perfiles) "Selecciona un perfil" else null
        )

        _estado.update { it.copy(errores = errores) }

        return listOfNotNull(errores.nombre, errores.correo, errores.clave, errores.perfil).isEmpty()
    }

    // GET /api/usuarios
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val lista = repository.listarUsuarios()
                _estado.update { it.copy(usuarios = lista, cargando = false) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        cargando = false,
                        mensaje = "No se pudo conectar con el microservicio de usuarios"
                    )
                }
            }
        }
    }

    // POST /api/usuarios
    fun crear() {
        if (!validarFormulario()) return
        val s = _estado.value

        viewModelScope.launch {
            try {
                repository.crearUsuario(
                    UsuarioNuevo(
                        nombre = s.nombre.trim(),
                        correo = s.correo.trim(),
                        clave = s.clave,
                        perfil = s.perfil,
                        area = areaDe(s.perfil)
                    )
                )
                _estado.update {
                    it.copy(
                        nombre = "", correo = "", clave = "", perfil = "",
                        errores = AdminUsuariosErrores(),
                        mensaje = "Usuario creado"
                    )
                }
                cargar()
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    _estado.update {
                        it.copy(errores = it.errores.copy(correo = "Ya existe un usuario con ese correo"))
                    }
                } else {
                    _estado.update { it.copy(mensaje = "No se pudo crear el usuario (error ${e.code()})") }
                }
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "Sin conexión con el microservicio de usuarios") }
            }
        }
    }

    // PUT /api/usuarios/{id}: cambia solo el campo activo (sin clave, se mantiene la actual)
    fun cambiarActivo(usuario: Usuario) {
        viewModelScope.launch {
            try {
                repository.actualizarUsuario(
                    usuario.id,
                    UsuarioNuevo(
                        nombre = usuario.nombre,
                        correo = usuario.correo,
                        clave = null,
                        perfil = usuario.perfil,
                        area = usuario.area,
                        zona = usuario.zona,
                        activo = !usuario.activo
                    )
                )
                _estado.update {
                    it.copy(mensaje = if (usuario.activo) "Usuario desactivado" else "Usuario activado")
                }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "No se pudo actualizar el usuario") }
            }
        }
    }

    // DELETE /api/usuarios/{id}
    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            try {
                if (repository.eliminarUsuario(usuario.id)) {
                    _estado.update { it.copy(mensaje = "Usuario eliminado") }
                    cargar()
                } else {
                    _estado.update { it.copy(mensaje = "No se pudo eliminar el usuario") }
                }
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = "Sin conexión con el microservicio de usuarios") }
            }
        }
    }

    // Limpia todo al cerrar sesión
    fun limpiar() {
        _estado.value = AdminUsuariosUiState()
    }
}
