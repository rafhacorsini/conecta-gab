package com.fiapchallenge.conectagab.data.repository

import com.fiapchallenge.conectagab.data.model.Diretriz
import com.fiapchallenge.conectagab.data.remote.RetrofitClient

class DiretrizRepository {
    private val api = RetrofitClient.api

    suspend fun listarDiretrizes(): List<Diretriz> = api.listarDiretrizes()

    suspend fun buscarPorId(id: Long): Diretriz = api.buscarDiretrizPorId(id)

    suspend fun criarDiretriz(diretriz: Diretriz): Diretriz = api.criarDiretriz(diretriz)

    suspend fun atualizarDiretriz(diretriz: Diretriz): Diretriz = api.atualizarDiretriz(diretriz)

    suspend fun deletarDiretriz(id: Long) = api.deletarDiretriz(id)
}
