package com.fiapchallenge.conectagab.ui.screens.operador

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiapchallenge.conectagab.data.SessionManager
import com.fiapchallenge.conectagab.data.model.Diretriz
import com.fiapchallenge.conectagab.data.model.Ideia
import com.fiapchallenge.conectagab.data.model.Usuario
import com.fiapchallenge.conectagab.data.repository.IdeiaRepository
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val AzulEscuro = Color(0xFF1B3A6B)
private val BrancoPuro = Color.White
private val CinzaClaro = Color(0xFFF5F5F5)
private val VerdeEnvio = Color(0xFF2E7D32)

private enum class EstadoGravacao { IDLE, GRAVANDO, TRANSCRITO }

private fun estruturarTexto(texto: String): Triple<String, String, String> {
    val sentencas = texto.split(Regex("[.!?]")).map { it.trim() }.filter { it.isNotEmpty() }
    val titulo = sentencas.firstOrNull()?.take(60) ?: texto.take(60)
    val descricao = texto

    val areaKeywords = mapOf(
        "logística" to "Logística",
        "logistica" to "Logística",
        "manutenção" to "Manutenção",
        "manutencao" to "Manutenção",
        "ti" to "TI",
        "tecnologia" to "TI",
        "rh" to "Recursos Humanos",
        "recursos humanos" to "Recursos Humanos",
        "financeiro" to "Financeiro",
        "financ" to "Financeiro",
        "operac" to "Operações",
        "operação" to "Operações",
        "segurança" to "Segurança",
        "setor" to "Operações",
        "frota" to "Frota",
        "transporte" to "Transporte"
    )

    val textoLower = texto.lowercase()
    val area = areaKeywords.entries.firstOrNull { textoLower.contains(it.key) }?.value ?: "Geral"

    return Triple(titulo, descricao, area)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarIdeiaScreen(onVoltar: () -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember { IdeiaRepository() }
    val coroutineScope = rememberCoroutineScope()

    var estado by remember { mutableStateOf(EstadoGravacao.IDLE) }
    var textoTranscrito by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var areaImpactada by remember { mutableStateOf("") }
    var erroMsg by remember { mutableStateOf("") }
    var enviado by remember { mutableStateOf(false) }
    var isEnviando by remember { mutableStateOf(false) }

    val enviarIdeia: () -> Unit = {
        coroutineScope.launch {
            isEnviando = true
            erroMsg = ""
            val dataHoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            val novaIdeia = Ideia(
                titulo = titulo,
                descricao = descricao,
                divisao = areaImpactada.ifBlank { "Geral" },
                status = "PENDENTE",
                dataEnvio = dataHoje,
                usuario = SessionManager.usuarioLogado ?: Usuario(),
                diretriz = Diretriz()
            )
            try {
                repository.criarIdeia(novaIdeia)
                enviado = true
            } catch (e: Exception) {
                erroMsg = "Não foi possível conectar ao servidor. Tente novamente."
            } finally {
                isEnviando = false
            }
        }
    }

    val speechRecognizer = remember { runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull() }

    val iniciarGravacao = {
        erroMsg = ""
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { estado = EstadoGravacao.GRAVANDO }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                estado = EstadoGravacao.IDLE
                erroMsg = "Não foi possível reconhecer. Tente novamente."
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val texto = matches?.firstOrNull() ?: ""
                if (texto.isNotEmpty()) {
                    textoTranscrito = texto
                    val (t, d, a) = estruturarTexto(texto)
                    titulo = t
                    descricao = d
                    areaImpactada = a
                    estado = EstadoGravacao.TRANSCRITO
                } else {
                    estado = EstadoGravacao.IDLE
                    erroMsg = "Nenhum texto reconhecido. Tente novamente."
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val parcial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""
                if (parcial.isNotEmpty()) textoTranscrito = parcial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
        Unit
    }

    val permissaoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        if (concedida) iniciarGravacao()
        else erroMsg = "Permissão de microfone negada."
    }

    val onClicarMicrofone = {
        val jaTemPermissao = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (jaTemPermissao) iniciarGravacao()
        else permissaoLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    DisposableEffect(Unit) {
        onDispose { speechRecognizer?.destroy() }
    }

    val pulseScale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    if (enviado) {
        Box(Modifier.fillMaxSize().background(CinzaClaro), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ideia enviada!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = VerdeEnvio)
                Spacer(Modifier.height(8.dp))
                Text("Sua ideia foi registrada com sucesso.", color = Color.Gray)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onVoltar,
                    colors = ButtonDefaults.buttonColors(containerColor = AzulEscuro)
                ) { Text("Voltar", color = BrancoPuro) }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Ideia", color = BrancoPuro, fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            when (estado) {
                EstadoGravacao.IDLE -> {
                    Text(
                        "Pressione o microfone e fale sua ideia",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(32.dp))
                    BotaoMicrofone(
                        gravando = false,
                        scale = 1f,
                        onClick = { onClicarMicrofone() }
                    )
                    if (erroMsg.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text(erroMsg, color = Color.Red, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(32.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(24.dp))
                    Text("Ou preencha manualmente", fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    CamposIdeia(
                        titulo = titulo,
                        descricao = descricao,
                        areaImpactada = areaImpactada,
                        onTituloChange = { titulo = it },
                        onDescricaoChange = { descricao = it },
                        onAreaChange = { areaImpactada = it }
                    )
                    Spacer(Modifier.height(24.dp))
                    BotaoEnviar(
                        habilitado = titulo.isNotBlank() && descricao.isNotBlank() && !isEnviando,
                        isEnviando = isEnviando,
                        onClick = enviarIdeia
                    )
                }

                EstadoGravacao.GRAVANDO -> {
                    Text(
                        "Ouvindo...",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEscuro
                    )
                    if (textoTranscrito.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(textoTranscrito, fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(32.dp))
                    BotaoMicrofone(
                        gravando = true,
                        scale = pulseScale,
                        onClick = {
                            speechRecognizer?.stopListening()
                            estado = EstadoGravacao.IDLE
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Toque para parar", fontSize = 13.sp, color = Color.Gray)
                }

                EstadoGravacao.TRANSCRITO -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Texto transcrito", fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            Text(textoTranscrito, fontSize = 14.sp, color = Color(0xFF212121))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        textoTranscrito = ""
                        titulo = ""
                        descricao = ""
                        areaImpactada = ""
                        estado = EstadoGravacao.IDLE
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = AzulEscuro, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gravar novamente", color = AzulEscuro, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "A IA estruturou sua ideia. Revise e envie:",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    CamposIdeia(
                        titulo = titulo,
                        descricao = descricao,
                        areaImpactada = areaImpactada,
                        onTituloChange = { titulo = it },
                        onDescricaoChange = { descricao = it },
                        onAreaChange = { areaImpactada = it }
                    )
                    Spacer(Modifier.height(24.dp))
                    BotaoEnviar(
                        habilitado = titulo.isNotBlank() && descricao.isNotBlank() && !isEnviando,
                        isEnviando = isEnviando,
                        onClick = enviarIdeia
                    )
                }
            }
        }
    }
}

@Composable
private fun BotaoMicrofone(gravando: Boolean, scale: Float, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        if (gravando) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
                    .background(AzulEscuro.copy(alpha = 0.15f), CircleShape)
            )
        }
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(88.dp),
            containerColor = if (gravando) Color(0xFFC62828) else AzulEscuro,
            contentColor = BrancoPuro,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Icon(
                imageVector = if (gravando) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (gravando) "Parar" else "Gravar",
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
private fun CamposIdeia(
    titulo: String,
    descricao: String,
    areaImpactada: String,
    onTituloChange: (String) -> Unit,
    onDescricaoChange: (String) -> Unit,
    onAreaChange: (String) -> Unit
) {
    OutlinedTextField(
        value = titulo,
        onValueChange = onTituloChange,
        label = { Text("Título da ideia") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AzulEscuro,
            focusedLabelColor = AzulEscuro
        )
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = descricao,
        onValueChange = onDescricaoChange,
        label = { Text("Descrição") },
        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        maxLines = 5,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AzulEscuro,
            focusedLabelColor = AzulEscuro
        )
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = areaImpactada,
        onValueChange = onAreaChange,
        label = { Text("Área impactada") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AzulEscuro,
            focusedLabelColor = AzulEscuro
        )
    )
}

@Composable
private fun BotaoEnviar(habilitado: Boolean, isEnviando: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VerdeEnvio,
            contentColor = BrancoPuro,
            disabledContainerColor = Color.LightGray
        )
    ) {
        if (isEnviando) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = BrancoPuro,
                strokeWidth = 2.dp
            )
        } else {
            Text("Enviar Ideia", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewRegistrarIdeiaScreen() {
    ConectaGABTheme(dynamicColor = false) {
        RegistrarIdeiaScreen()
    }
}
