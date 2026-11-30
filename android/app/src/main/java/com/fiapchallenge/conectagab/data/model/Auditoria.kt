package com.fiapchallenge.conectagab.data.model

data class Auditoria(
    val idLog: Long = 0,
    val acao: String = "",
    val descricao: String = "",
    val dataHora: String = "",
    val usuario: Usuario = Usuario(),
    val ideia: Ideia = Ideia()
)
