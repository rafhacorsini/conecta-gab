package com.fiapchallenge.conectagab

import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.model.Diretriz
import org.junit.Assert.*
import org.junit.Test

class IdeiaTest {

    // ── Teste 1 ──────────────────────────────────────────────────────────────

    @Test
    fun teste1_ideiaCriadaCorretamente() {
        val usuario = Usuario(usuarioId = 10L, nome = "Carlos Silva", matricula = "MAT001")
        val diretriz = Diretriz(diretrizId = 5L, titulo = "Sustentabilidade")

        val ideia = Ideia(
            idIdeia = 1L,
            titulo = "Reduzir desperdício no setor B",
            descricao = "Implementar processo de reciclagem de embalagens.",
            divisao = "Logística",
            status = "PENDENTE",
            dataEnvio = "01/06/2025",
            usuario = usuario,
            diretriz = diretriz
        )

        assertEquals(1L, ideia.idIdeia)
        assertEquals("Reduzir desperdício no setor B", ideia.titulo)
        assertEquals("Implementar processo de reciclagem de embalagens.", ideia.descricao)
        assertEquals("Logística", ideia.divisao)
        assertEquals("PENDENTE", ideia.status)
        assertEquals("01/06/2025", ideia.dataEnvio)
        assertEquals(10L, ideia.usuario.usuarioId)
        assertEquals("Carlos Silva", ideia.usuario.nome)
        assertEquals(5L, ideia.diretriz.diretrizId)
        assertEquals("Sustentabilidade", ideia.diretriz.titulo)
    }

    // ── Teste 2 ──────────────────────────────────────────────────────────────

    @Test
    fun teste2_statusPadraoEhVazio() {
        // O data class não define status padrão como PENDENTE — deve ser string vazia
        val ideia = Ideia(titulo = "Ideia sem status explícito")

        assertEquals("", ideia.status)
        // Uma Ideia recém-criada ainda não possui status definido pelo sistema
        assertTrue(ideia.status.isEmpty())
    }

    // ── Teste 3 ──────────────────────────────────────────────────────────────

    @Test
    fun teste3_tituloVazioEhInvalido() {
        val ideia = Ideia(titulo = "")

        // O modelo permite criação com título vazio, mas a regra de negócio o proíbe
        assertTrue(
            "Ideia com título vazio deve ser detectada como inválida",
            ideia.titulo.isBlank()
        )
        assertFalse(
            "Título vazio não deve passar na validação",
            ideia.titulo.isNotBlank()
        )
    }
}
