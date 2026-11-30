package com.fiapchallenge.conectagab.data.model

data class Projeto(
    val idProjeto: Long = 0,
    val statusProjeto: String = "",
    val orcEstimado: Double = 0.0,
    val retornoFinanceiro: Double = 0.0,
    val dataInicio: String = "",
    val ideia: Ideia = Ideia(),
    val idGestor: String = ""
)
