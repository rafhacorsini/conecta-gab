package com.fiapchallenge.conectagab.ui.screens.operador

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.window.Dialog
import com.fiapchallenge.conectagab.data.SessionManager
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.repository.IdeiaRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private val ideiasOperadorMock = listOf(
    Ideia(1, "Reduzir desperdício no setor B", "Reorganizar o descarte de materiais no setor B para diminuir perdas.", "Operações", "APROVADA", "05/05/2025", Usuario(nome = "Você")),
    Ideia(2, "Novo fluxo de triagem de materiais", "Criar uma esteira de triagem automatizada para separar materiais recicláveis.", "Logística", "PENDENTE", "10/05/2025", Usuario(nome = "Você")),
    Ideia(3, "Melhoria na comunicação de turnos", "Implementar um quadro digital de passagem de turno com alertas automáticos.", "Operações", "REPROVADA", "12/05/2025", Usuario(nome = "Você")),
    Ideia(4, "Sistema de alertas de manutenção", "Sensores IoT nas máquinas para alertar manutenção preventiva.", "Manutenção", "EM_PROJETO", "15/05/2025", Usuario(nome = "Você")),
    Ideia(5, "Reaproveitamento de embalagens", "Lavar e reutilizar embalagens secundárias no processo de carga.", "Logística", "APROVADA", "18/05/2025", Usuario(nome = "Você"))
)

private fun statusLabel(status: String) = when (status.uppercase()) {
    "APROVADA" -> "Aprovada"
    "REPROVADA" -> "Reprovada"
    "EM_PROJETO" -> "Em Projeto"
    else -> "Pendente"
}

private fun statusCores(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "APROVADA" -> Color(0xFF2E7D32) to Color(0xFFE8F5E9)
    "REPROVADA" -> Color(0xFFC62828) to Color(0xFFFFEBEE)
    "EM_PROJETO" -> Color(0xFF1B3A6B) to Color(0xFFE3F2FD)
    else -> Color(0xFFFFA000) to Color(0xFFFFF8E1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinhasIdeiaScreen(onVoltar: () -> Unit = {}) {
    val repository = remember { IdeiaRepository() }
    var ideias by remember { mutableStateOf(ideiasOperadorMock) }
    var isLoading by remember { mutableStateOf(false) }
    var ideiaDetalhe by remember { mutableStateOf<Ideia?>(null) }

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
                title = { Text("Minhas Ideias", color = BrancoPuro, fontWeight = FontWeight.Bold) },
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
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isLoading) {
                    item {
                        Text(
                            "${ideias.size} ${if (ideias.size == 1) "ideia registrada" else "ideias registradas"}",
                            fontSize = 13.sp,
                            color = Color(0xFF757575)
                        )
                    }
                    items(ideias, key = { it.idIdeia }) { ideia ->
                        CardMinhaIdeia(ideia, onClick = { ideiaDetalhe = ideia })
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

    ideiaDetalhe?.let { ideia ->
        Dialog(onDismissRequest = { ideiaDetalhe = null }) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BrancoPuro)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    val (corStatus, corFundo) = statusCores(ideia.status)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Detalhes da Ideia", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulEscuro)
                        Surface(shape = RoundedCornerShape(20.dp), color = corFundo) {
                            Text(statusLabel(ideia.status), color = corStatus, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(ideia.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF212121))
                    Spacer(Modifier.height(8.dp))
                    Text(ideia.descricao, fontSize = 13.sp, color = Color(0xFF424242), lineHeight = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = CinzaClaro)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Área", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                            Text(ideia.divisao.ifEmpty { "Geral" }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AzulEscuro)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Data de envio", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                            Text(ideia.dataEnvio, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AzulEscuro)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { ideiaDetalhe = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulEscuro)
                    ) { Text("Fechar", color = BrancoPuro) }
                }
            }
        }
    }
}

@Composable
private fun CardMinhaIdeia(ideia: Ideia, onClick: () -> Unit) {
    val (corStatus, corFundo) = statusCores(ideia.status)
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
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
                Text(ideia.titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF212121))
                Spacer(Modifier.height(2.dp))
                Text("${ideia.divisao.ifEmpty { "Geral" }}  •  ${ideia.dataEnvio}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
            }
            Spacer(Modifier.width(10.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = corFundo) {
                Text(statusLabel(ideia.status), color = corStatus, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewMinhasIdeiaScreen() {
    ConectaGABTheme(dynamicColor = false) { MinhasIdeiaScreen() }
}
