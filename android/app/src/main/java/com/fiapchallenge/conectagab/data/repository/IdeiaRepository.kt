package com.fiapchallenge.conectagab.data.repository

import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.remote.RetrofitClient

class IdeiaRepository {
    private val api = RetrofitClient.api

    suspend fun listarIdeias(): List<Ideia> = api.listarIdeias()

    suspend fun buscarPorId(id: Long): Ideia = api.buscarIdeiaPorId(id)

    suspend fun criarIdeia(ideia: Ideia): Ideia = api.criarIdeia(ideia)

    suspend fun atualizarIdeia(ideia: Ideia): Ideia = api.atualizarIdeia(ideia)

    suspend fun deletarIdeia(id: Long) = api.deletarIdeia(id)
}
