package com.example.oportunidades

import com.example.oportunidades.model.Catalogos
import com.example.oportunidades.model.Usuario
import com.example.oportunidades.repository.UsuarioRepository
import com.example.oportunidades.viewmodel.AdminUsuariosViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminUsuariosViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    val admin = Usuario(4, "Camila Demo", "admin@example.com", Catalogos.ADMINISTRADOR, "Administración", "Santiago")
    val activa = Usuario(1, "Carla Demo", "ejecutivo@example.com", Catalogos.EJECUTIVO, "Comercial", "Santiago", true)

    "el formulario vacío muestra errores en todos los campos" {
        val viewModel = AdminUsuariosViewModel(mockk())

        viewModel.validarFormulario() shouldBe false
        val errores = viewModel.estado.value.errores
        errores.nombre shouldBe "El nombre es obligatorio"
        errores.correo shouldBe "Correo inválido"
        errores.clave shouldBe "Debe tener al menos 6 caracteres"
        errores.perfil shouldBe "Selecciona un perfil"
    }

    "un formulario completo y correcto es válido" {
        val viewModel = AdminUsuariosViewModel(mockk())
        viewModel.onNombreChange("Usuario Nuevo")
        viewModel.onCorreoChange("nuevo@example.com")
        viewModel.onClaveChange("Demo2026")
        viewModel.onPerfilChange(Catalogos.SUPERVISOR)

        viewModel.validarFormulario() shouldBe true
    }

    "el área se deduce del perfil" {
        val viewModel = AdminUsuariosViewModel(mockk())

        viewModel.areaDe(Catalogos.ADMINISTRADOR) shouldBe "Administración"
        viewModel.areaDe(Catalogos.ACTIVACIONES) shouldBe "Activaciones"
        viewModel.areaDe(Catalogos.EJECUTIVO) shouldBe "Comercial"
    }

    "cargar() deja en el estado la lista que entrega el microservicio" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listarUsuarios() } returns listOf(admin, activa)
        val viewModel = AdminUsuariosViewModel(repo)

        runTest(dispatcher) {
            viewModel.cargar()
            advanceUntilIdle()
            viewModel.estado.value.usuarios shouldBe listOf(admin, activa)
            viewModel.estado.value.cargando shouldBe false
        }
    }

    "cargar() muestra un aviso si el microservicio no responde" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listarUsuarios() } throws java.io.IOException()
        val viewModel = AdminUsuariosViewModel(repo)

        runTest(dispatcher) {
            viewModel.cargar()
            advanceUntilIdle()
            viewModel.estado.value.mensaje shouldBe "No se pudo conectar con el microservicio de usuarios"
        }
    }

    "cambiarActivo() desactiva una cuenta activa" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.actualizarUsuario(any(), any()) } returns activa.copy(activo = false)
        coEvery { repo.listarUsuarios() } returns emptyList()
        val viewModel = AdminUsuariosViewModel(repo)

        runTest(dispatcher) {
            viewModel.cambiarActivo(activa)
            advanceUntilIdle()
            coVerify { repo.actualizarUsuario(1, match { !it.activo && it.clave == null }) }
            viewModel.estado.value.mensaje shouldBe "Usuario desactivado"
        }
    }
})
