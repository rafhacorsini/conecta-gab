package com.fiapchallenge.conectagab.ui.screens.gestor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.repository.IdeiaRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import kotlinx.coroutines.launch

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private val todasIdeiasMock = listOf(
    Ideia(1, "Otimização da linha de montagem", "Reorganizar a sequência das estações para reduzir o tempo de ciclo em 15%.", "Operações", "PENDENTE", "05/05/2025", Usuario(nome = "Carlos Silva")),
    Ideia(2, "Sistema de alertas visuais", "Implementar sinalizadores LED nas máquinas para indicar status operacional.", "Manutenção", "PENDENTE", "07/05/2025", Usuario(nome = "Ana Costa")),
    Ideia(3, "Reaproveitamento de embalagens", "Criar processo de triagem e reutilização de embalagens secundárias.", "Logística", "APROVADA", "10/05/2025", Usuario(nome = "João Lima")),
    Ideia(4, "Novo fluxo de triagem de materiais", "Criar uma esteira automatizada para separar materiais recicláveis.", "Logística", "REPROVADA", "12/05/2025", Usuario(nome = "Maria Santos")),
    Ideia(5, "Melhoria na comunicação de turnos", "Quadro digital de passagem de turno com alertas automáticos.", "Operações", "APROVADA", "15/05/2025", Usuario(nome = "Pedro Rocha")),
    Ideia(6, "Automação de relatórios de produção", "Scripts para geração automática de relatórios diários de produção.", "TI", "PENDENTE", "18/05/2025", Usuario(nome = "Lucia Ferreira"))
)

private val filtros = listOf("Todas", "Pendentes", "Aprovadas", "Reprovadas")

private fun statusLabel(status: String) = when (status.uppercase()) {
    "APROVADA" -> "Aprovada"
    "REPROVADA" -> "Reprovada"
    else -> "Pendente"
}

private fun statusCores(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "APROVADA" -> Color(0xFF2E7D32) to Color(0xFFE8F5E9)
    "REPROVADA" -> Color(0xFFC62828) to Color(0xFFFFEBEE)
    else -> Color(0xFFFFA000) to Color(0xFFFFF8E1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeiaGestorScreen(onVoltar: () -> Unit = {}) {
    val repository = remember { IdeiaRepository() }
    val coroutineScope = rememberCoroutineScope()

    var filtroSelecionado by remember { mutableStateOf("Todas") }
    var ideiasBase by remember { mutableStateOf(todasIdeiasMock) }
    var isLoading by remember { mutableStateOf(false) }
    val aprovadas = remember { mutableStateListOf<Long>() }
    val reprovadas = remember { mutableStateListOf<Long>() }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            ideiasBase = repository.listarIdeias()
        } catch (e: Exception) {
            // mantém fallback
        } finally {
            isLoading = false
        }
    }

    val ideiasComStatus = ideiasBase.map { ideia ->
        when {
            ideia.idIdeia in aprovadas -> ideia.copy(status = "APROVADA")
            ideia.idIdeia in reprovadas -> ideia.copy(status = "REPROVADA")
            else -> ideia
        }
    }

    val ideiasExibidas = ideiasComStatus.filter { ideia ->
        when (filtroSelecionado) {
            "Pendentes" -> ideia.status.uppercase() == "PENDENTE"
            "Aprovadas" -> ideia.status.uppercase() == "APROVADA"
            "Reprovadas" -> ideia.status.uppercase() == "REPROVADA"
            else -> true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ideias", color = BrancoPuro, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = BrancoPuro)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulEscuro)
            )
        },
        containerColor = CinzaClaro
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtros) { filtro ->
                            FilterChip(
                                selected = filtroSelecionado == filtro,
                                onClick = { filtroSelecionado = filtro },
                                label = { Text(filtro, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AzulEscuro,
                                    selectedLabelColor = BrancoPuro
                                )
                            )
                        }
                    }
                }
                if (!isLoading) {
                    items(ideiasExibidas, key = { it.idIdeia }) { ideia ->
                        CardIdeiaGestorFull(
                            ideia = ideia,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            onAprovar = {
                                if (ideia.status.uppercase() == "PENDENTE") {
                                    aprovadas.add(ideia.idIdeia)
                                    coroutineScope.launch {
                                        try {
                                            repository.atualizarIdeia(ideia.copy(status = "APROVADA"))
                                        } catch (e: Exception) { /* sem rollback */ }
                                    }
                                }
                            },
                            onReprovar = {
                                if (ideia.status.uppercase() == "PENDENTE") {
                                    reprovadas.add(ideia.idIdeia)
                                    coroutineScope.launch {
                                        try {
                                            repository.atualizarIdeia(ideia.copy(status = "REPROVADA"))
                                        } catch (e: Exception) { /* sem rollback */ }
                                    }
                                }
                            }
                        )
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
private fun CardIdeiaGestorFull(ideia: Ideia, modifier: Modifier = Modifier, onAprovar: () -> Unit, onReprovar: () -> Unit) {
    val (corStatus, corFundo) = statusCores(ideia.status)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ideia.titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF212121))
                    Spacer(Modifier.height(2.dp))
                    Text("${ideia.usuario.nome}  •  ${ideia.dataEnvio}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                }
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = corFundo) {
                    Text(statusLabel(ideia.status), color = corStatus, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(ideia.descricao, fontSize = 12.sp, color = Color(0xFF424242), lineHeight = 17.sp, maxLines = 2)
            if (ideia.divisao.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Área: ${ideia.divisao}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
            }
            if (ideia.status.uppercase() == "PENDENTE") {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onReprovar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color(0xFFC62828))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reprovar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = onAprovar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = BrancoPuro)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Aprovar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewIdeiaGestorScreen() {
    ConectaGABTheme(dynamicColor = false) { IdeiaGestorScreen() }
}
