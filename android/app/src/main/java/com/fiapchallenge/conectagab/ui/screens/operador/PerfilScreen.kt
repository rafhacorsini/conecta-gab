package com.fiapchallenge.conectagab.ui.screens.operador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)
private val Dourado = Color(0xFFFFC107)

private data class Conquista(val titulo: String, val descricao: String, val icone: ImageVector, val conquistada: Boolean)

private val conquistas = listOf(
    Conquista("Primeira Ideia", "Registrou sua primeira ideia", Icons.Default.Lightbulb, true),
    Conquista("Ideia Aprovada", "Teve uma ideia aprovada pelo gestor", Icons.Default.CheckCircle, true),
    Conquista("Voz Ativa", "Registrou uma ideia por voz", Icons.Default.Mic, true),
    Conquista("Inovador", "Registrou 5 ideias ou mais", Icons.Default.Star, false),
    Conquista("Impacto Real", "Teve uma ideia transformada em projeto", Icons.Default.Folder, false)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(onVoltar: () -> Unit = {}, onSair: () -> Unit = {}) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meu Perfil", color = BrancoPuro, fontWeight = FontWeight.Bold) },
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
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CardPerfil() }
            item {
                Text("Conquistas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            }
            items(conquistas) { conquista ->
                CardConquista(conquista)
            }
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onSair,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color(0xFFC62828))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sair", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun CardPerfil() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AzulEscuro),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(BrancoPuro.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("CS", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = BrancoPuro)
            }
            Spacer(Modifier.height(12.dp))
            Text("Carlos Silva", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrancoPuro)
            Text("Matrícula: 20250101", fontSize = 13.sp, color = BrancoPuro.copy(alpha = 0.7f))
            Text("Operador de Linha", fontSize = 13.sp, color = BrancoPuro.copy(alpha = 0.7f))
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = Dourado.copy(alpha = 0.15f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Dourado, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("320 pontos", color = Dourado, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun CardConquista(conquista: Conquista) {
    val alpha = if (conquista.conquistada) 1f else 0.4f
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(if (conquista.conquistada) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (conquista.conquistada) Dourado.copy(alpha = 0.15f) else CinzaClaro
            ) {
                Icon(
                    conquista.icone,
                    contentDescription = null,
                    tint = if (conquista.conquistada) Dourado else Color.LightGray,
                    modifier = Modifier.padding(10.dp).size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(conquista.titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                    color = Color(0xFF212121).copy(alpha = alpha))
                Text(conquista.descricao, fontSize = 12.sp, color = Color(0xFF757575).copy(alpha = alpha))
            }
            if (conquista.conquistada) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewPerfilScreen() {
    ConectaGABTheme(dynamicColor = false) { PerfilScreen() }
}
