package com.example.oportunidades.remote

import com.example.oportunidades.model.Credenciales
import com.example.oportunidades.model.Usuario
import com.example.oportunidades.model.UsuarioNuevo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio de usuarios
interface UsuarioApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body credenciales: Credenciales): Usuario

    // Gestión de usuarios (perfil Administrador)
    @GET("api/usuarios")
    suspend fun getUsuarios(): List<Usuario>

    @POST("api/usuarios")
    suspend fun crear(@Body usuario: UsuarioNuevo): Usuario

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body usuario: UsuarioNuevo
    ): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
