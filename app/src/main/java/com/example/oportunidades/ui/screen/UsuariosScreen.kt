package com.example.oportunidades.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.oportunidades.model.Catalogos
import com.example.oportunidades.model.Usuario
import com.example.oportunidades.ui.components.BarraTitulo
import com.example.oportunidades.ui.components.Selector
import com.example.oportunidades.ui.utils.obtenerAnchoContenido
import com.example.oportunidades.viewmodel.AdminUsuariosViewModel

// Administrador: crea usuarios, los activa o desactiva y los elimina
@Composable
fun UsuariosScreen(
    nombreSesion: String,
    viewModel: AdminUsuariosViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val anchoContenido = obtenerAnchoContenido()
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    // Al entrar se descarga la lista desde el microservicio
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { BarraTitulo("Usuarios") }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .fillMaxWidth(anchoContenido)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Gestión de usuarios",
                    style = MaterialTheme.typography.headlineMedium
                )

                // Formulario: crear usuario
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Crear usuario", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            value = estado.nombre,
                            onValueChange = viewModel::onNombreChange,
                            label = { Text("Nombre") },
                            isError = estado.errores.nombre != null,
                            supportingText = {
                                estado.errores.nombre?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.correo,
                            onValueChange = viewModel::onCorreoChange,
                            label = { Text("Correo") },
                            isError = estado.errores.correo != null,
                            supportingText = {
                                estado.errores.correo?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.clave,
                            onValueChange = viewModel::onClaveChange,
                            label = { Text("Contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            isError = estado.errores.clave != null,
                            supportingText = {
                                estado.errores.clave?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Selector(
                            etiqueta = "Perfil",
                            valor = estado.perfil,
                            opciones = Catalogos.perfiles.map { it to it },
                            error = estado.errores.perfil,
                            onChange = viewModel::onPerfilChange
                        )

                        Button(
                            onClick = viewModel::crear,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Crear usuario")
                        }
                    }
                }

                if (estado.mensaje.isNotBlank()) {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.primary)
                }

                OutlinedButton(
                    onClick = viewModel::cargar,
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (estado.cargando) "Cargando..." else "Actualizar desde el servidor")
                }

                Text(
                    "Usuarios registrados (${estado.usuarios.size})",
                    style = MaterialTheme.typography.titleLarge
                )

                estado.usuarios.forEach { usuario ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(usuario.correo)
                            Text("${usuario.perfil} · ${usuario.area}")
                            Text(
                                if (usuario.activo) "Activo" else "Inactivo",
                                color = if (usuario.activo)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )

                            // El administrador no puede desactivarse ni eliminarse a sí mismo
                            if (usuario.nombre != nombreSesion) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.cambiarActivo(usuario) }) {
                                        Text(if (usuario.activo) "Desactivar" else "Activar")
                                    }
                                    OutlinedButton(onClick = { porEliminar = usuario }) {
                                        Text("Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmación antes de eliminar
    porEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(usuario)
                    porEliminar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
