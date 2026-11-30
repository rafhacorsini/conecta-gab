package com.fiapchallenge.conectagab.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.SessionManager
import com.fiapchallenge.conectagab.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White

enum class Perfil(val label: String) {
    OPERADOR("Operador"),
    GESTOR("Gestor"),
    LIDERANCA("Liderança")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToOperador: () -> Unit,
    onNavigateToGestor: () -> Unit,
    onNavigateToLideranca: () -> Unit
) {
    val repository = remember { UsuarioRepository() }
    val coroutineScope = rememberCoroutineScope()

    var matricula by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var perfilSelecionado by remember { mutableStateOf(Perfil.OPERADOR) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var erroLogin by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AzulEscuro),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "ConectaGAB",
                color = BrancoPuro,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = matricula,
                onValueChange = { matricula = it; erroLogin = null },
                label = { Text("Matrícula", color = BrancoPuro.copy(alpha = 0.8f)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = BrancoPuro,
                    unfocusedTextColor = BrancoPuro,
                    focusedBorderColor = BrancoPuro,
                    unfocusedBorderColor = BrancoPuro.copy(alpha = 0.5f),
                    cursorColor = BrancoPuro
                )
            )

            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it; erroLogin = null },
                label = { Text("Senha", color = BrancoPuro.copy(alpha = 0.8f)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = BrancoPuro,
                    unfocusedTextColor = BrancoPuro,
                    focusedBorderColor = BrancoPuro,
                    unfocusedBorderColor = BrancoPuro.copy(alpha = 0.5f),
                    cursorColor = BrancoPuro
                )
            )

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = perfilSelecionado.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Perfil", color = BrancoPuro.copy(alpha = 0.8f)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = BrancoPuro
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = BrancoPuro,
                        unfocusedTextColor = BrancoPuro,
                        focusedBorderColor = BrancoPuro,
                        unfocusedBorderColor = BrancoPuro.copy(alpha = 0.5f),
                        cursorColor = BrancoPuro
                    )
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    containerColor = AzulEscuro
                ) {
                    Perfil.entries.forEach { perfil ->
                        DropdownMenuItem(
                            text = { Text(perfil.label, color = BrancoPuro) },
                            onClick = {
                                perfilSelecionado = perfil
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            erroLogin?.let { erro ->
                Text(
                    text = erro,
                    color = Color(0xFFFF6B6B),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        erroLogin = null
                        try {
                            val usuarios = repository.listarUsuarios()
                            val usuario = usuarios.find {
                                it.matricula == matricula && it.senha == senha
                            }
                            if (usuario != null) {
                                SessionManager.usuarioLogado = usuario
                                val destino = when (usuario.perfilAcesso.uppercase()) {
                                    "GESTOR" -> Perfil.GESTOR
                                    "LIDERANCA", "LIDERANÇA" -> Perfil.LIDERANCA
                                    else -> Perfil.OPERADOR
                                }
                                when (destino) {
                                    Perfil.OPERADOR -> onNavigateToOperador()
                                    Perfil.GESTOR -> onNavigateToGestor()
                                    Perfil.LIDERANCA -> onNavigateToLideranca()
                                }
                            } else {
                                erroLogin = "Matrícula ou senha inválidos."
                            }
                        } catch (e: Exception) {
                            // fallback: navega pelo perfil selecionado sem validação
                            when (perfilSelecionado) {
                                Perfil.OPERADOR -> onNavigateToOperador()
                                Perfil.GESTOR -> onNavigateToGestor()
                                Perfil.LIDERANCA -> onNavigateToLideranca()
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrancoPuro,
                    contentColor = AzulEscuro
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = AzulEscuro,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Entrar",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Login")
@Composable
fun PreviewLoginScreen() {
    ConectaGABTheme(dynamicColor = false) {
        LoginScreen(
            onNavigateToOperador = {},
            onNavigateToGestor = {},
            onNavigateToLideranca = {}
        )
    }
}
