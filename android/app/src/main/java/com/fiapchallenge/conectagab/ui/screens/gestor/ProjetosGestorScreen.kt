package com.fiapchallenge.conectagab.ui.screens.gestor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.fiapchallenge.conectagab.data.SessionManager
import com.fiapchallenge.conectagab.data.model.Projeto
import com.fiapchallenge.conectagab.data.repository.ProjetoRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import kotlinx.coroutines.launch

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)

private data class ProjetoGestor(
    val id: Long,
    val titulo: String,
    var status: String,
    var orcamento: String,
    var retorno: String,
    var dataInicio: String,
    val ideiaOrigem: String,
    val projetoOriginal: Projeto? = null
)

private val projetosGestorMock = listOf(
    ProjetoGestor(1L, "Otimização da Linha de Montagem", "EM_ANDAMENTO", "120000", "0", "10/01/2025", "Otimização da linha de montagem"),
    ProjetoGestor(2L, "Sistema de Alertas Visuais", "PLANEJAMENTO", "40000", "0", "15/02/2025", "Sistema de alertas visuais"),
    ProjetoGestor(3L, "Reaproveitamento de Embalagens", "CONCLUIDO", "60000", "180000", "01/11/2024", "Reaproveitamento de embalagens")
)

private val statusOptions = listOf("PLANEJAMENTO", "EM_ANDAMENTO", "CONCLUIDO")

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

private fun Projeto.toProjetoGestor() = ProjetoGestor(
    id = idProjeto,
    titulo = ideia.titulo.ifEmpty { "Projeto #$idProjeto" },
    status = statusProjeto,
    orcamento = orcEstimado.toLong().toString(),
    retorno = retornoFinanceiro.toLong().toString(),
    dataInicio = dataInicio,
    ideiaOrigem = ideia.titulo,
    projetoOriginal = this
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjetosGestorScreen(onVoltar: () -> Unit = {}) {
    val repository = remember { ProjetoRepository() }
    val coroutineScope = rememberCoroutineScope()

    val projetos = remember { mutableStateListOf<ProjetoGestor>() }
    var isLoading by remember { mutableStateOf(false) }
    var projetoEditando by remember { mutableStateOf<ProjetoGestor?>(null) }
    var mostrarFormulario by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val apiProjetos = repository.listarProjetos()
            projetos.clear()
            projetos.addAll(apiProjetos.map { it.toProjetoGestor() })
        } catch (e: Exception) {
            projetos.clear()
            projetos.addAll(projetosGestorMock)
        } finally {
            isLoading = false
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarFormulario = true },
                containerColor = AzulEscuro,
                contentColor = BrancoPuro
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo projeto")
            }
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
                    items(projetos, key = { it.id }) { projeto ->
                        CardProjetoGestor(projeto, onClick = { projetoEditando = projeto })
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

    projetoEditando?.let { projeto ->
        FormularioProjeto(
            projeto = projeto,
            onDismiss = { projetoEditando = null },
            onSalvar = { status, orc, ret, data ->
                val idx = projetos.indexOfFirst { it.id == projeto.id }
                if (idx >= 0) {
                    projetos[idx] = projetos[idx].copy(status = status, orcamento = orc, retorno = ret, dataInicio = data)
                }
                coroutineScope.launch {
                    try {
                        val original = projeto.projetoOriginal
                        if (original != null) {
                            repository.atualizarProjeto(
                                original.copy(
                                    statusProjeto = status,
                                    orcEstimado = orc.toDoubleOrNull() ?: 0.0,
                                    retornoFinanceiro = ret.toDoubleOrNull() ?: 0.0,
                                    dataInicio = data
                                )
                            )
                        }
                    } catch (e: Exception) { /* fallback local já aplicado */ }
                }
                projetoEditando = null
            }
        )
    }

    if (mostrarFormulario) {
        FormularioProjeto(
            projeto = null,
            onDismiss = { mostrarFormulario = false },
            onSalvar = { status, orc, ret, data ->
                coroutineScope.launch {
                    try {
                        val novoProjeto = Projeto(
                            statusProjeto = status,
                            orcEstimado = orc.toDoubleOrNull() ?: 0.0,
                            retornoFinanceiro = ret.toDoubleOrNull() ?: 0.0,
                            dataInicio = data,
                            idGestor = SessionManager.usuarioLogado?.matricula ?: ""
                        )
                        val criado = repository.criarProjeto(novoProjeto)
                        projetos.add(criado.toProjetoGestor())
                    } catch (e: Exception) {
                        val novoId = (projetos.maxOfOrNull { it.id } ?: 0L) + 1
                        projetos.add(ProjetoGestor(novoId, "Novo Projeto", status, orc, ret, data, ""))
                    }
                }
                mostrarFormulario = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioProjeto(
    projeto: ProjetoGestor?,
    onDismiss: () -> Unit,
    onSalvar: (String, String, String, String) -> Unit
) {
    var status by remember { mutableStateOf(projeto?.status ?: "PLANEJAMENTO") }
    var orcamento by remember { mutableStateOf(projeto?.orcamento ?: "") }
    var retorno by remember { mutableStateOf(projeto?.retorno ?: "") }
    var dataInicio by remember { mutableStateOf(projeto?.dataInicio ?: "") }
    var expandido by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BrancoPuro)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(if (projeto != null) "Editar Projeto" else "Novo Projeto",
                    fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AzulEscuro)
                if (projeto != null) {
                    Text(projeto.titulo, fontSize = 13.sp, color = Color(0xFF757575))
                }
                Spacer(Modifier.height(16.dp))

                ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
                    OutlinedTextField(
                        value = statusLabel(status),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status do projeto") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AzulEscuro, focusedLabelColor = AzulEscuro)
                    )
                    ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                        statusOptions.forEach { opt ->
                            DropdownMenuItem(text = { Text(statusLabel(opt)) }, onClick = { status = opt; expandido = false })
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = orcamento, onValueChange = { orcamento = it },
                    label = { Text("Orçamento estimado (R$)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AzulEscuro, focusedLabelColor = AzulEscuro)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = retorno, onValueChange = { retorno = it },
                    label = { Text("Retorno financeiro (R$)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AzulEscuro, focusedLabelColor = AzulEscuro)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = dataInicio, onValueChange = { dataInicio = it },
                    label = { Text("Data de início (dd/MM/aaaa)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AzulEscuro, focusedLabelColor = AzulEscuro)
                )
                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = { onSalvar(status, orcamento, retorno, dataInicio) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulEscuro)
                    ) { Text("Salvar", color = BrancoPuro) }
                }
            }
        }
    }
}

@Composable
private fun CardProjetoGestor(projeto: ProjetoGestor, onClick: () -> Unit) {
    val (corStatus, corFundo) = statusCores(projeto.status)
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(projeto.titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF212121), modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = corFundo) {
                    Text(statusLabel(projeto.status), color = corStatus, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = CinzaClaro)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Orçamento", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    Text("R$ ${"%,.0f".format(projeto.orcamento.toDoubleOrNull() ?: 0.0)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AzulEscuro)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Retorno", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    Text(if ((projeto.retorno.toDoubleOrNull() ?: 0.0) > 0) "R$ ${"%,.0f".format(projeto.retorno.toDouble())}" else "—",
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Início", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    Text(projeto.dataInicio, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AzulEscuro)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Toque para editar", fontSize = 11.sp, color = Color(0xFF9E9E9E))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewProjetosGestorScreen() {
    ConectaGABTheme(dynamicColor = false) { ProjetosGestorScreen() }
}
