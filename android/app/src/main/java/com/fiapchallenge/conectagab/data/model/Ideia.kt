package com.fiapchallenge.conectagab.data.model

data class Ideia(
    val idIdeia: Long = 0,
    val titulo: String = "",
    val descricao: String = "",
    val divisao: String = "",
    val status: String = "",
    val dataEnvio: String = "",
    val usuario: Usuario = Usuario(),
    val diretriz: Diretriz = Diretriz()
)
