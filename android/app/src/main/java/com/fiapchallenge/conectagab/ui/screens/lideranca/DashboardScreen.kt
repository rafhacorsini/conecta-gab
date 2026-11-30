package com.fiapchallenge.conectagab.ui.screens.lideranca

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private data class MetricaFinanceira(val titulo: String, val valor: String, val icone: ImageVector, val cor: Color)

private val metricasFinanceiras = listOf(
    MetricaFinanceira("Total Investido", "R$ 485k", Icons.Default.AccountBalance, Color(0xFF1565C0)),
    MetricaFinanceira("Retorno Total", "R$ 1,2M", Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF2E7D32)),
    MetricaFinanceira("ROI Médio", "147%", Icons.Default.Percent, Color(0xFF6A1B9A)),
    MetricaFinanceira("Proj. Concluídos", "8", Icons.Default.CheckCircle, Color(0xFFE65100))
)

private data class RetornoProjeto(val nome: String, val retorno: Float, val investimento: Float)

private val retornosPorProjeto = listOf(
    RetornoProjeto("Otimiz. Linha", 280f, 120f),
    RetornoProjeto("Alertas LED", 95f, 40f),
    RetornoProjeto("Reaprov. Emb.", 180f, 60f),
    RetornoProjeto("Triagem Mat.", 310f, 130f),
    RetornoProjeto("Com. Turnos", 75f, 35f)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onVoltar: () -> Unit = {}) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Financeiro", color = BrancoPuro, fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Text("Visão Financeira", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    metricasFinanceiras.take(2).forEach { CardMetricaFin(it, Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    metricasFinanceiras.drop(2).forEach { CardMetricaFin(it, Modifier.weight(1f)) }
                }
            }
            item {
                CardGraficoRetorno()
            }
            item {
                Text("Retorno por Projeto", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            }
            items(retornosPorProjeto) { projeto ->
                CardRetornoProjeto(projeto)
            }
        }
    }
}

@Composable
private fun CardMetricaFin(metrica: MetricaFinanceira, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(metrica.icone, contentDescription = null, tint = metrica.cor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(metrica.valor, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            Text(metrica.titulo, fontSize = 11.sp, color = Color(0xFF757575))
        }
    }
}

@Composable
private fun CardGraficoRetorno() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Retorno vs Investimento (R$ mil)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            Text("Por projeto", fontSize = 12.sp, color = Color(0xFF9E9E9E))
            Spacer(Modifier.height(16.dp))
            val maxVal = retornosPorProjeto.maxOf { it.retorno }
            Row(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                retornosPorProjeto.forEach { proj ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth(0.55f).fillMaxHeight(proj.retorno / maxVal)) {
                            drawRoundRect(color = Color(0xFF2952A3), size = Size(size.width, size.height), cornerRadius = CornerRadius(4.dp.toPx()), topLeft = Offset.Zero)
                        }
                    }
                }
            }
            HorizontalDivider(color = CinzaClaro)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                retornosPorProjeto.forEach { proj ->
                    Text(proj.nome.take(6), fontSize = 9.sp, color = Color(0xFF757575), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp, 10.dp).padding(1.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) { drawRoundRect(color = Color(0xFF2952A3), cornerRadius = CornerRadius(2.dp.toPx())) }
                }
                Spacer(Modifier.width(4.dp))
                Text("Retorno (R$ mil)", fontSize = 11.sp, color = Color(0xFF757575))
            }
        }
    }
}

@Composable
private fun CardRetornoProjeto(projeto: RetornoProjeto) {
    val roi = ((projeto.retorno - projeto.investimento) / projeto.investimento * 100).toInt()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(projeto.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF212121))
                Spacer(Modifier.height(2.dp))
                Text("Investido: R$ ${projeto.investimento.toInt()}k  •  Retorno: R$ ${projeto.retorno.toInt()}k",
                    fontSize = 12.sp, color = Color(0xFF757575))
            }
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE8F5E9)) {
                Text("ROI $roi%", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewDashboardScreen() {
    ConectaGABTheme(dynamicColor = false) { DashboardScreen() }
}
