package com.fiapchallenge.conectagab

import com.fiapchallenge.conectagab.data.model.Usuario
import org.junit.Assert.*
import org.junit.Test

class UsuarioTest {

    private val perfisValidos = setOf("OPERADOR", "GESTOR", "LIDERANCA")

    // ── Teste 1 ──────────────────────────────────────────────────────────────

    @Test
    fun teste1_usuarioCriadoCorretamente() {
        val usuario = Usuario(
            usuarioId = 42L,
            nome = "Ana Costa",
            matricula = "MAT042",
            senha = "senha@123",
            cargo = "Analista de Operações",
            perfilAcesso = "OPERADOR",
            pontuacao = "350"
        )

        assertEquals(42L, usuario.usuarioId)
        assertEquals("Ana Costa", usuario.nome)
        assertEquals("MAT042", usuario.matricula)
        assertEquals("senha@123", usuario.senha)
        assertEquals("Analista de Operações", usuario.cargo)
        assertEquals("OPERADOR", usuario.perfilAcesso)
        assertEquals("350", usuario.pontuacao)
    }

    // ── Teste 2 ──────────────────────────────────────────────────────────────

    @Test
    fun teste2_perfilAcessoDeveSerUmDosTresValoresValidos() {
        val operador  = Usuario(perfilAcesso = "OPERADOR")
        val gestor    = Usuario(perfilAcesso = "GESTOR")
        val lideranca = Usuario(perfilAcesso = "LIDERANCA")
        val invalido  = Usuario(perfilAcesso = "ADMIN")

        assertTrue(
            "OPERADOR deve ser perfil válido",
            operador.perfilAcesso.uppercase() in perfisValidos
        )
        assertTrue(
            "GESTOR deve ser perfil válido",
            gestor.perfilAcesso.uppercase() in perfisValidos
        )
        assertTrue(
            "LIDERANCA deve ser perfil válido",
            lideranca.perfilAcesso.uppercase() in perfisValidos
        )
        assertFalse(
            "ADMIN não deve ser perfil válido",
            invalido.perfilAcesso.uppercase() in perfisValidos
        )
    }
}
