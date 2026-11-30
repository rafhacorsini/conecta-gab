package com.fiapchallenge.conectagab

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes instrumentados de navegação do LoginScreen.
 *
 * Quando a API não está disponível, o app usa o fallback:
 * navega diretamente pelo perfil selecionado no dropdown.
 * Os testes exploram esse comportamento sem dependência de backend.
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // ── Teste 1 ──────────────────────────────────────────────────────────────

    @Test
    fun teste1_telaDeLoginAparece() {
        composeTestRule.onNodeWithText("ConectaGAB").assertIsDisplayed()
        composeTestRule.onNodeWithText("Matrícula").assertIsDisplayed()
        composeTestRule.onNodeWithText("Senha").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entrar").assertIsDisplayed()
    }

    // ── Teste 2 ──────────────────────────────────────────────────────────────

    @Test
    fun teste2_perfilOperador_navegaParaOperadorHomeScreen() {
        // Perfil padrão já é Operador; basta clicar Entrar
        composeTestRule.onNodeWithText("Entrar").performClick()

        // Aguarda até a tela do Operador aparecer (API falha → fallback navega)
        composeTestRule.waitUntil(timeoutMillis = 20_000) {
            composeTestRule
                .onAllNodesWithText("Minhas Ideias")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithText("Minhas Ideias").assertIsDisplayed()
    }

    // ── Teste 3 ──────────────────────────────────────────────────────────────

    @Test
    fun teste3_perfilGestor_navegaParaGestorHomeScreen() {
        // Abre o dropdown de perfil (mostra "Operador" atualmente)
        composeTestRule.onNodeWithText("Operador").performClick()

        // Seleciona "Gestor" no menu expandido
        composeTestRule.onNodeWithText("Gestor").performClick()

        // Clica em Entrar
        composeTestRule.onNodeWithText("Entrar").performClick()

        // Aguarda a tela do Gestor aparecer
        composeTestRule.waitUntil(timeoutMillis = 20_000) {
            composeTestRule
                .onAllNodesWithText("Ideias para Aprovar")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithText("Ideias para Aprovar").assertIsDisplayed()
    }

    // ── Teste 4 ──────────────────────────────────────────────────────────────

    @Test
    fun teste4_perfilLideranca_navegaParaLiderancaHomeScreen() {
        // Abre o dropdown de perfil
        composeTestRule.onNodeWithText("Operador").performClick()

        // Seleciona "Liderança"
        composeTestRule.onNodeWithText("Liderança").performClick()

        // Clica em Entrar
        composeTestRule.onNodeWithText("Entrar").performClick()

        // Aguarda a tela de Liderança aparecer
        composeTestRule.waitUntil(timeoutMillis = 20_000) {
            composeTestRule
                .onAllNodesWithText("Olá, Liderança")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithText("Olá, Liderança").assertIsDisplayed()
    }
}
