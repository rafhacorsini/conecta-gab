package com.fiapchallenge.conectagab.ui.screens.lideranca

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.ui.tooling.preview.Preview
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)
private val AzulMedio = Color(0xFF2952A3)

private data class Metrica(
    val titulo: String,
    val valor: String,
    val icone: ImageVector,
    val corIcone: Color
)

private val metricas = listOf(
    Metrica("Total Ideias", "127", Icons.Default.Lightbulb, Color(0xFF1565C0)),
    Metrica("Aprovadas", "84", Icons.Default.CheckCircle, Color(0xFF2E7D32)),
    Metrica("Proj. Ativos", "12", Icons.Default.Folder, Color(0xFFE65100)),
    Metrica("ROI Total", "R$\n248k", Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF6A1B9A))
)

private val ideasPorMes = listOf(
    Pair("Jan", 8f),
    Pair("Fev", 14f),
    Pair("Mar", 11f),
    Pair("Abr", 19f),
    Pair("Mai", 22f),
    Pair("Jun", 17f)
)

private enum class TabLideranca(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    PROJETOS("Projetos", Icons.Default.Folder),
    DASHBOARD("Dashboard", Icons.Default.BarChart),
    ORIENTACOES("Orientações", Icons.AutoMirrored.Filled.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiderancaHomeScreen(
    onNavigateToOrientacoes: () -> Unit = {},
    onNavigateToProjetos: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    var tabSelecionada by remember { mutableStateOf(TabLideranca.HOME) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Olá, Liderança",
                        color = BrancoPuro,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulEscuro)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AzulEscuro) {
                TabLideranca.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tabSelecionada == tab,
                        onClick = {
                            when (tab) {
                                TabLideranca.ORIENTACOES -> onNavigateToOrientacoes()
                                TabLideranca.PROJETOS -> onNavigateToProjetos()
                                TabLideranca.DASHBOARD -> onNavigateToDashboard()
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item { GridMetricas() }
            item { CardGraficoBarras() }
        }
    }
}

@Composable
private fun GridMetricas() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Visão Geral",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AzulEscuro
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(200.dp)
        ) {
            items(metricas) { metrica ->
                CardMetrica(metrica)
            }
        }
    }
}

@Composable
private fun CardMetrica(metrica: Metrica) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = metrica.icone,
                contentDescription = null,
                tint = metrica.corIcone,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = metrica.valor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AzulEscuro,
                lineHeight = 26.sp
            )
            Text(
                text = metrica.titulo,
                fontSize = 12.sp,
                color = Color(0xFF757575)
            )
        }
    }
}

@Composable
private fun CardGraficoBarras() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Ideias por Mês",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AzulEscuro
            )
            Text(
                text = "Últimos 6 meses",
                fontSize = 12.sp,
                color = Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.height(20.dp))
            GraficoBarras(dados = ideasPorMes)
        }
    }
}

@Composable
private fun GraficoBarras(dados: List<Pair<String, Float>>) {
    val maxValor = dados.maxOf { it.second }
    val corBarra = AzulMedio
    val corBarraSelecionada = Color(0xFF64B5F6)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            dados.forEachIndexed { index, (_, valor) ->
                val fracao = valor / maxValor
                val cor = if (index == dados.lastIndex) corBarraSelecionada else corBarra

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = valor.toInt().toString(),
                        fontSize = 11.sp,
                        color = AzulEscuro,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .fillMaxHeight(fracao)
                    ) {
                        drawRoundRect(
                            color = cor,
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            topLeft = Offset.Zero
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = CinzaClaro, thickness = 1.dp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            dados.forEach { (mes, _) ->
                Text(
                    text = mes,
                    fontSize = 11.sp,
                    color = Color(0xFF757575),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Liderança Home")
@Composable
fun PreviewLiderancaHomeScreen() {
    ConectaGABTheme(dynamicColor = false) {
        LiderancaHomeScreen()
    }
}
