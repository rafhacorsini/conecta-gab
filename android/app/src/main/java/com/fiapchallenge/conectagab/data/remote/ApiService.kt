package com.fiapchallenge.conectagab.data.remote

import com.fiapchallenge.conectagab.data.model.Diretriz
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Projeto
import com.fiapchallenge.conectagab.data.model.Usuario
import retrofit2.http.*

interface ApiService {

    // Usuario
    @POST("usuario")
    suspend fun criarUsuario(@Body usuario: Usuario): Usuario

    @GET("usuario")
    suspend fun listarUsuarios(): List<Usuario>

    @GET("usuario/{id}")
    suspend fun buscarUsuarioPorId(@Path("id") id: Long): Usuario

    @PUT("usuario")
    suspend fun atualizarUsuario(@Body usuario: Usuario): Usuario

    @DELETE("usuario/{id}")
    suspend fun deletarUsuario(@Path("id") id: Long)

    // Ideia
    @POST("ideia")
    suspend fun criarIdeia(@Body ideia: Ideia): Ideia

    @GET("ideia")
    suspend fun listarIdeias(): List<Ideia>

    @GET("ideia/{id}")
    suspend fun buscarIdeiaPorId(@Path("id") id: Long): Ideia

    @PUT("ideia")
    suspend fun atualizarIdeia(@Body ideia: Ideia): Ideia

    @DELETE("ideia/{id}")
    suspend fun deletarIdeia(@Path("id") id: Long)

    // Projeto
    @POST("projeto")
    suspend fun criarProjeto(@Body projeto: Projeto): Projeto

    @GET("projeto")
    suspend fun listarProjetos(): List<Projeto>

    @GET("projeto/{id}")
    suspend fun buscarProjetoPorId(@Path("id") id: Long): Projeto

    @PUT("projeto")
    suspend fun atualizarProjeto(@Body projeto: Projeto): Projeto

    @DELETE("projeto/{id}")
    suspend fun deletarProjeto(@Path("id") id: Long)

    // Diretriz
    @POST("diretriz")
    suspend fun criarDiretriz(@Body diretriz: Diretriz): Diretriz

    @GET("diretriz")
    suspend fun listarDiretrizes(): List<Diretriz>

    @GET("diretriz/{id}")
    suspend fun buscarDiretrizPorId(@Path("id") id: Long): Diretriz

    @PUT("diretriz")
    suspend fun atualizarDiretriz(@Body diretriz: Diretriz): Diretriz

    @DELETE("diretriz/{id}")
    suspend fun deletarDiretriz(@Path("id") id: Long)
}
