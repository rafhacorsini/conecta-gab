package com.fiapchallenge.conectagab.ui.screens.operador

import androidx.compose.foundation.layout.*
import androidx.compose.ui.tooling.preview.Preview
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.SessionManager
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.repository.IdeiaRepository

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private val ideiasExemplo = listOf(
    Ideia(idIdeia = 1, titulo = "Reduzir desperdício no setor B", status = "APROVADA", usuario = Usuario(nome = "Carlos Silva")),
    Ideia(idIdeia = 2, titulo = "Novo fluxo de triagem de materiais", status = "PENDENTE", usuario = Usuario(nome = "Ana Costa")),
    Ideia(idIdeia = 3, titulo = "Melhoria na comunicação de turnos", status = "REPROVADA", usuario = Usuario(nome = "João Lima"))
)

private fun statusCores(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "APROVADA" -> Color(0xFF2E7D32) to Color(0xFFE8F5E9)
    "REPROVADA" -> Color(0xFFC62828) to Color(0xFFFFEBEE)
    else -> Color(0xFFFFA000) to Color(0xFFFFF8E1)
}

private fun statusLabel(status: String): String = when (status.uppercase()) {
    "APROVADA" -> "Aprovada"
    "REPROVADA" -> "Reprovada"
    else -> "Pendente"
}

private enum class TabOperador(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    IDEIAS("Minhas Ideias", Icons.Default.Lightbulb),
    ORIENTACOES("Orientações", Icons.AutoMirrored.Filled.MenuBook),
    PERFIL("Perfil", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperadorHomeScreen(
    onNavigateToRegistrar: () -> Unit = {},
    onNavigateToOrientacoes: () -> Unit = {},
    onNavigateToMinhasIdeias: () -> Unit = {},
    onNavigateToPerfil: () -> Unit = {}
) {
    val repository = remember { IdeiaRepository() }
    var tabSelecionada by remember { mutableStateOf(TabOperador.HOME) }
    var ideias by remember { mutableStateOf(ideiasExemplo) }
    var isLoading by remember { mutableStateOf(false) }

    val nomeUsuario = SessionManager.usuarioLogado?.nome ?: "Operador"

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val todas = repository.listarIdeias()
            val usuarioId = SessionManager.usuarioLogado?.usuarioId
            ideias = if (usuarioId != null && usuarioId > 0) {
                todas.filter { it.usuario.usuarioId == usuarioId }
            } else {
                todas
            }
        } catch (e: Exception) {
            // mantém fallback
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Olá, $nomeUsuario",
                        color = BrancoPuro,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificações",
                            tint = BrancoPuro
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulEscuro)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AzulEscuro) {
                TabOperador.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tabSelecionada == tab,
                        onClick = {
                            when (tab) {
                                TabOperador.ORIENTACOES -> onNavigateToOrientacoes()
                                TabOperador.IDEIAS -> onNavigateToMinhasIdeias()
                                TabOperador.PERFIL -> onNavigateToPerfil()
                                else -> tabSelecionada = tab
                            }
                        },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrancoPuro,
                            selectedTextColor = BrancoPuro,
                            unselectedIconColor = BrancoPuro.copy(alpha = 0.5f),
                            unselectedTextColor = BrancoPuro.copy(alpha = 0.5f),
                            indicatorColor = AzulEscuro.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        containerColor = CinzaClaro
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item { CardRegistrarIdeia(onNavigateToRegistrar) }
                item {
                    Text(
                        text = "Minhas Ideias",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEscuro
                    )
                }
                if (!isLoading) {
                    items(ideias, key = { it.idIdeia }) { ideia ->
                        CardIdeia(ideia)
                    }
                }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AzulEscuro
                )
            }
        }
    }
}

@Composable
private fun CardRegistrarIdeia(onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AzulEscuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tem uma ideia?",
                    color = BrancoPuro.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Registrar Ideia",
                    color = BrancoPuro,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrancoPuro,
                        contentColor = AzulEscuro
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gravar / Escrever", fontWeight = FontWeight.Bold)
                }
            }
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = BrancoPuro.copy(alpha = 0.25f),
                modifier = Modifier.size(72.dp)
            )
        }
    }
}

@Composable
private fun CardIdeia(ideia: Ideia) {
    val (corStatus, corFundo) = statusCores(ideia.status)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ideia.titulo,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color(0xFF212121)
                )
                if (ideia.divisao.isNotEmpty()) {
                    Text(
                        text = ideia.divisao,
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = corFundo
            ) {
                Text(
                    text = statusLabel(ideia.status),
                    color = corStatus,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Operador Home")
@Composable
fun PreviewOperadorHomeScreen() {
    ConectaGABTheme(dynamicColor = false) {
        OperadorHomeScreen()
    }
}
