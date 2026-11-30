package com.fiapchallenge.conectagab.data.repository

import com.fiapchallenge.conectagab.data.model.Projeto
import com.fiapchallenge.conectagab.data.remote.RetrofitClient

class ProjetoRepository {
    private val api = RetrofitClient.api

    suspend fun listarProjetos(): List<Projeto> = api.listarProjetos()

    suspend fun buscarPorId(id: Long): Projeto = api.buscarProjetoPorId(id)

    suspend fun criarProjeto(projeto: Projeto): Projeto = api.criarProjeto(projeto)

    suspend fun atualizarProjeto(projeto: Projeto): Projeto = api.atualizarProjeto(projeto)

    suspend fun deletarProjeto(id: Long) = api.deletarProjeto(id)
}
