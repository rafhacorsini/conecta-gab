package com.fiapchallenge.conectagab.ui.screens.gestor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.tooling.preview.Preview
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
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
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.repository.IdeiaRepository
import kotlinx.coroutines.launch

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private val ideiasParaAprovarFallback = listOf(
    Ideia(idIdeia = 1, titulo = "Otimização da linha de montagem", status = "PENDENTE",
        descricao = "Reorganizar a sequência das estações para reduzir o tempo de ciclo em 15%.",
        usuario = Usuario(nome = "Carlos Silva")),
    Ideia(idIdeia = 2, titulo = "Sistema de alertas visuais", status = "PENDENTE",
        descricao = "Implementar sinalizadores LED nas máquinas para indicar status operacional.",
        usuario = Usuario(nome = "Ana Costa")),
    Ideia(idIdeia = 3, titulo = "Reaproveitamento de embalagens", status = "PENDENTE",
        descricao = "Criar processo de triagem e reutilização de embalagens secundárias.",
        usuario = Usuario(nome = "João Lima"))
)

private enum class TabGestor(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    IDEIAS("Ideias", Icons.Default.Lightbulb),
    PROJETOS("Projetos", Icons.Default.Folder),
    ORIENTACOES("Orientações", Icons.AutoMirrored.Filled.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestorHomeScreen(
    onNavigateToOrientacoes: () -> Unit = {},
    onNavigateToIdeias: () -> Unit = {},
    onNavigateToProjetos: () -> Unit = {}
) {
    val repository = remember { IdeiaRepository() }
    val coroutineScope = rememberCoroutineScope()

    var tabSelecionada by remember { mutableStateOf(TabGestor.HOME) }
    var ideiasApi by remember { mutableStateOf(ideiasParaAprovarFallback) }
    var isLoading by remember { mutableStateOf(false) }
    val ideiasAprovadas = remember { mutableStateListOf<Long>() }
    val ideiasReprovadas = remember { mutableStateListOf<Long>() }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val todas = repository.listarIdeias()
            ideiasApi = todas.filter { it.status.uppercase() == "PENDENTE" }
        } catch (e: Exception) {
            // mantém fallback
        } finally {
            isLoading = false
        }
    }

    val itensPendentes = ideiasApi.filter {
        it.idIdeia !in ideiasAprovadas && it.idIdeia !in ideiasReprovadas
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Olá, Gestor",
                        color = BrancoPuro,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulEscuro)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AzulEscuro) {
                TabGestor.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tabSelecionada == tab,
                        onClick = {
                            when (tab) {
                                TabGestor.ORIENTACOES -> onNavigateToOrientacoes()
                                TabGestor.IDEIAS -> onNavigateToIdeias()
                                TabGestor.PROJETOS -> onNavigateToProjetos()
                                else -> tabSelecionada = tab
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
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
                item { CardResumoGestor(pendentes = itensPendentes.size) }
                item {
                    Text(
                        text = "Ideias para Aprovar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEscuro
                    )
                }
                if (!isLoading) {
                    if (itensPendentes.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = BrancoPuro)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Nenhuma ideia pendente",
                                        color = Color(0xFF9E9E9E),
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(itensPendentes, key = { it.idIdeia }) { ideia ->
                            CardIdeiaGestor(
                                ideia = ideia,
                                onAprovar = {
                                    ideiasAprovadas.add(ideia.idIdeia)
                                    coroutineScope.launch {
                                        try {
                                            repository.atualizarIdeia(ideia.copy(status = "APROVADA"))
                                        } catch (e: Exception) { /* sem rollback */ }
                                    }
                                },
                                onReprovar = {
                                    ideiasReprovadas.add(ideia.idIdeia)
                                    coroutineScope.launch {
                                        try {
                                            repository.atualizarIdeia(ideia.copy(status = "REPROVADA"))
                                        } catch (e: Exception) { /* sem rollback */ }
                                    }
                                }
                            )
                        }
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
private fun CardResumoGestor(pendentes: Int) {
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
            Column {
                Text(
                    text = "Aguardando revisão",
                    color = BrancoPuro.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$pendentes ${if (pendentes == 1) "ideia pendente" else "ideias pendentes"}",
                    color = BrancoPuro,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = Icons.Default.Pending,
                contentDescription = null,
                tint = BrancoPuro.copy(alpha = 0.25f),
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
private fun CardIdeiaGestor(
    ideia: Ideia,
    onAprovar: () -> Unit,
    onReprovar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = ideia.titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF212121)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Por: ${ideia.usuario.nome}",
                fontSize = 12.sp,
                color = Color(0xFF757575)
            )
            if (ideia.divisao.isNotEmpty()) {
                Text(
                    text = "Área: ${ideia.divisao}",
                    fontSize = 12.sp,
                    color = Color(0xFF757575)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ideia.descricao,
                fontSize = 13.sp,
                color = Color(0xFF424242),
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onReprovar,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFEBEE),
                        contentColor = Color(0xFFC62828)
                    )
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reprovar", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onAprovar,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32),
                        contentColor = BrancoPuro
                    )
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aprovar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Gestor Home")
@Composable
fun PreviewGestorHomeScreen() {
    ConectaGABTheme(dynamicColor = false) {
        GestorHomeScreen()
    }
}
