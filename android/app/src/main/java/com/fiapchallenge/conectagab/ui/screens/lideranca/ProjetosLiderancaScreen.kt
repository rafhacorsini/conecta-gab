package com.fiapchallenge.conectagab.ui.screens.lideranca

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.model.Projeto
import com.fiapchallenge.conectagab.data.repository.ProjetoRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private data class ProjetoLideranca(
    val id: Long,
    val titulo: String,
    val status: String,
    val orcamento: Double,
    val retorno: Double,
    val dataInicio: String,
    val gestor: String
)

private val projetosMock = listOf(
    ProjetoLideranca(1L, "Otimização da Linha de Montagem", "CONCLUIDO", 120_000.0, 280_000.0, "10/01/2025", "Ricardo Alves"),
    ProjetoLideranca(2L, "Sistema de Alertas Visuais", "EM_ANDAMENTO", 40_000.0, 95_000.0, "15/02/2025", "Fernanda Lima"),
    ProjetoLideranca(3L, "Reaproveitamento de Embalagens", "EM_ANDAMENTO", 60_000.0, 180_000.0, "01/03/2025", "Ricardo Alves"),
    ProjetoLideranca(4L, "Novo Fluxo de Triagem", "PLANEJAMENTO", 130_000.0, 0.0, "20/04/2025", "Marcos Souza"),
    ProjetoLideranca(5L, "Melhoria Comunicação de Turnos", "PLANEJAMENTO", 35_000.0, 0.0, "05/05/2025", "Fernanda Lima"),
    ProjetoLideranca(6L, "Automação de Relatórios", "CONCLUIDO", 80_000.0, 210_000.0, "12/11/2024", "Marcos Souza")
)

private val filtros = listOf("Todos", "Planejamento", "Em Andamento", "Concluído")

private fun statusLabel(status: String) = when (status) {
    "CONCLUIDO" -> "Concluído"
    "EM_ANDAMENTO" -> "Em Andamento"
    else -> "Planejamento"
}

private fun statusCores(status: String): Pair<Color, Color> = when (status) {
    "CONCLUIDO" -> Color(0xFF2E7D32) to Color(0xFFE8F5E9)
    "EM_ANDAMENTO" -> Color(0xFF1565C0) to Color(0xFFE3F2FD)
    else -> Color(0xFFFFA000) to Color(0xFFFFF8E1)
}

private fun Projeto.toProjetoLideranca() = ProjetoLideranca(
    id = idProjeto,
    titulo = ideia.titulo.ifEmpty { "Projeto #$idProjeto" },
    status = statusProjeto,
    orcamento = orcEstimado,
    retorno = retornoFinanceiro,
    dataInicio = dataInicio,
    gestor = idGestor
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjetosLiderancaScreen(onVoltar: () -> Unit = {}) {
    val repository = remember { ProjetoRepository() }
    var projetos by remember { mutableStateOf(projetosMock) }
    var filtroSelecionado by remember { mutableStateOf("Todos") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val apiProjetos = repository.listarProjetos()
            if (apiProjetos.isNotEmpty()) {
                projetos = apiProjetos.map { it.toProjetoLideranca() }
            }
        } catch (e: Exception) {
            // mantém fallback
        } finally {
            isLoading = false
        }
    }

    val projetosFiltrados = projetos.filter { proj ->
        when (filtroSelecionado) {
            "Planejamento" -> proj.status == "PLANEJAMENTO"
            "Em Andamento" -> proj.status == "EM_ANDAMENTO"
            "Concluído" -> proj.status == "CONCLUIDO"
            else -> true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Projetos", color = BrancoPuro, fontWeight = FontWeight.Bold) },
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
                    items(projetosFiltrados, key = { it.id }) { projeto ->
                        CardProjetoLideranca(projeto, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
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
private fun CardProjetoLideranca(projeto: ProjetoLideranca, modifier: Modifier = Modifier) {
    val (corStatus, corFundo) = statusCores(projeto.status)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(projeto.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF212121), modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = corFundo) {
                    Text(statusLabel(projeto.status), color = corStatus, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = CinzaClaro)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoItem("Investimento", "R$ ${"%.0f".format(projeto.orcamento / 1000)}k")
                InfoItem("Retorno", if (projeto.retorno > 0) "R$ ${"%.0f".format(projeto.retorno / 1000)}k" else "—")
                InfoItem("Início", projeto.dataInicio)
            }
            Spacer(Modifier.height(8.dp))
            Text("Gestor: ${projeto.gestor}", fontSize = 12.sp, color = Color(0xFF757575))
        }
    }
}

@Composable
private fun InfoItem(label: String, valor: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, fontSize = 11.sp, color = Color(0xFF9E9E9E))
        Text(valor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AzulEscuro)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewProjetosLiderancaScreen() {
    ConectaGABTheme(dynamicColor = false) { ProjetosLiderancaScreen() }
}
