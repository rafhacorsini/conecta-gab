package com.fiapchallenge.conectagab.data.repository

import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.remote.RetrofitClient

class UsuarioRepository {
    private val api = RetrofitClient.api

    suspend fun listarUsuarios(): List<Usuario> = api.listarUsuarios()

    suspend fun buscarPorId(id: Long): Usuario = api.buscarUsuarioPorId(id)

    suspend fun criarUsuario(usuario: Usuario): Usuario = api.criarUsuario(usuario)

    suspend fun atualizarUsuario(usuario: Usuario): Usuario = api.atualizarUsuario(usuario)

    suspend fun deletarUsuario(id: Long) = api.deletarUsuario(id)
}
