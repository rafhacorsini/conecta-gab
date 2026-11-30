package com.fiapchallenge.conectagab.data.model

data class Usuario(
    val usuarioId: Long = 0,
    val nome: String = "",
    val matricula: String = "",
    val senha: String = "",
    val cargo: String = "",
    val perfilAcesso: String = "",
    val pontuacao: String = ""
)
