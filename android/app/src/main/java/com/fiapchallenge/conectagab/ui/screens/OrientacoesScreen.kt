package com.fiapchallenge.conectagab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.repository.DiretrizRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private data class Orientacao(
    val titulo: String,
    val icone: ImageVector,
    val topicos: List<String>
)

private val orientacoesFallback = listOf(
    Orientacao(
        titulo = "Como registrar uma ideia",
        icone = Icons.Default.Lightbulb,
        topicos = listOf(
            "Acesse a tela inicial e toque em 'Registrar Ideia'.",
            "Use o botão de microfone para gravar sua ideia por voz ou preencha os campos manualmente.",
            "Revise o título, a descrição e a área impactada gerados automaticamente.",
            "Toque em 'Enviar Ideia' para submeter ao gestor responsável.",
            "Acompanhe o status da sua ideia na aba 'Minhas Ideias'."
        )
    ),
    Orientacao(
        titulo = "Critérios de aprovação",
        icone = Icons.Default.CheckCircle,
        topicos = listOf(
            "A ideia deve ser viável operacionalmente dentro do contexto do Grupo Águia Branca.",
            "Deve haver um impacto claro: redução de custo, aumento de eficiência ou melhoria de segurança.",
            "Ideias duplicadas ou já implementadas serão arquivadas.",
            "O gestor tem até 5 dias úteis para avaliar cada ideia recebida.",
            "Em caso de reprovação, o colaborador recebe o motivo por escrito."
        )
    ),
    Orientacao(
        titulo = "Fluxo de aprovação",
        icone = Icons.Default.AccountTree,
        topicos = listOf(
            "1. Operador registra a ideia → status 'Pendente'.",
            "2. Gestor analisa e aprova ou reprova → status atualizado.",
            "3. Ideias aprovadas são convertidas em projetos pela liderança.",
            "4. O projeto recebe um responsável e prazo de execução.",
            "5. ROI e resultado são medidos e exibidos no dashboard da liderança."
        )
    ),
    Orientacao(
        titulo = "Boas práticas ao gravar por voz",
        icone = Icons.Default.Mic,
        topicos = listOf(
            "Fale em ambiente silencioso para melhorar o reconhecimento.",
            "Comece pelo problema: 'No setor X, acontece Y...'.",
            "Mencione a área impactada durante a fala para preenchimento automático.",
            "Fale em ritmo natural — não é necessário pausas longas.",
            "Revise sempre o texto transcrito antes de enviar."
        )
    ),
    Orientacao(
        titulo = "Política de inovação",
        icone = Icons.Default.Policy,
        topicos = listOf(
            "Qualquer colaborador ativo pode registrar ideias.",
            "Não há limite de ideias por colaborador.",
            "Ideias com ROI comprovado acima de R\$ 10.000 recebem reconhecimento formal.",
            "Os dados das ideias são confidenciais e acessados apenas por gestores e liderança.",
            "O programa de inovação é revisado trimestralmente pela liderança."
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrientacoesScreen(onVoltar: (() -> Unit)? = null) {
    val repository = remember { DiretrizRepository() }
    var orientacoes by remember { mutableStateOf(orientacoesFallback) }
    var expandido by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val diretrizes = repository.listarDiretrizes()
            if (diretrizes.isNotEmpty()) {
                orientacoes = diretrizes.map { d ->
                    Orientacao(
                        titulo = d.titulo,
                        icone = Icons.Default.Description,
                        topicos = listOf(d.diretriz)
                    )
                }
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
                title = { Text("Orientações", color = BrancoPuro, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onVoltar != null) {
                        IconButton(onClick = onVoltar) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = BrancoPuro)
                        }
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = AzulEscuro)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = BrancoPuro,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Toque em cada seção para expandir as orientações.",
                                color = BrancoPuro,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                if (!isLoading) {
                    items(orientacoes) { item ->
                        val aberto = expandido == item.titulo
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandido = if (aberto) null else item.titulo },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = BrancoPuro),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = item.icone,
                                        contentDescription = null,
                                        tint = AzulEscuro,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = item.titulo,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF212121),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (aberto) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = AzulEscuro
                                    )
                                }

                                AnimatedVisibility(
                                    visible = aberto,
                                    enter = expandVertically(),
                                    exit = shrinkVertically()
                                ) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        HorizontalDivider(color = CinzaClaro, thickness = 1.dp)
                                        Spacer(Modifier.height(10.dp))
                                        item.topicos.forEach { topico ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = "•",
                                                    color = AzulEscuro,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    modifier = Modifier.padding(top = 1.dp, end = 8.dp)
                                                )
                                                Text(
                                                    text = topico,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFF424242),
                                                    lineHeight = 20.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewOrientacoesScreen() {
    ConectaGABTheme(dynamicColor = false) {
        OrientacoesScreen()
    }
}
