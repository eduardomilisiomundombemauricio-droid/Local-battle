package com.pixelbattle.local

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContent { PixelBattleApp() }
    }
}

@Composable
private fun PixelBattleApp() {
    var screen by remember { mutableStateOf("home") }
    var selectedMode by remember { mutableStateOf("Batalha contra CPU") }
    var chapter by remember { mutableIntStateOf(1) }
    var p1Hp by remember { mutableIntStateOf(100) }
    var p2Hp by remember { mutableIntStateOf(100) }
    var energy by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Escolhe um modo para começar.") }

    fun startBattle(mode: String) {
        selectedMode = mode
        p1Hp = 100
        p2Hp = 100
        energy = 0
        message = "Combate iniciado: $mode"
        screen = "battle"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFEF4444),
        background = Color(0xFF090B10),
        surface = Color(0xFF171B24)
    )) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF090B10)) {
            when (screen) {
                "home" -> {
                    Row(
                        Modifier.fillMaxSize().padding(22.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("PIXEL BATTLE", style = MaterialTheme.typography.displaySmall, color = Color.White)
                            Text("Luta 2D • Pixel art • Ecrã horizontal", color = Color.LightGray)
                            Text("Escolhe o teu modo de jogo", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ModeButton("Batalha contra CPU") { startBattle("Batalha contra CPU") }
                            ModeButton("Batalha local 1 contra 1") { startBattle("Batalha local 1 contra 1") }
                            ModeButton("Multiplayer por Wi-Fi") { screen = "wifi" }
                            ModeButton("Torneio (até 8 jogadores)") { screen = "tournament" }
                            ModeButton("Treino") { startBattle("Treino") }
                            ModeButton("História / Campanha") { screen = "campaign" }
                        }
                    }
                }
                "campaign" -> {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("MODO HISTÓRIA", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text("Escolhe um capítulo da campanha.", color = Color.LightGray)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            (1..5).forEach { n ->
                                OutlinedButton(onClick = { chapter = n }) { Text("Capítulo $n") }
                            }
                        }
                        Text("Capítulo selecionado: $chapter", color = Color.White)
                        Text("Protótipo de campanha: os capítulos ainda não têm narrativa, cenas ou adversários próprios.", color = Color(0xFFFBBF24))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { startBattle("Campanha • Capítulo $chapter") }) { Text("Iniciar capítulo") }
                            OutlinedButton(onClick = { screen = "home" }) { Text("Voltar") }
                        }
                    }
                }
                "battle" -> {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PIXEL BATTLE", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                            Text(selectedMode, color = Color(0xFFFCA5A5))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            HealthPanel("JOGADOR 1", p1Hp, Modifier.weight(1f))
                            HealthPanel(if (selectedMode == "Batalha contra CPU") "CPU" else "JOGADOR 2", p2Hp, Modifier.weight(1f))
                        }
                        Text(message, color = Color.LightGray)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Controlos P1", color = Color.White)
                                Button(onClick = { p2Hp = (p2Hp - 8).coerceAtLeast(0); energy = (energy + 15).coerceAtMost(100); message = "Jogador 1 acertou um golpe." }) { Text("Soco") }
                                Button(onClick = { p2Hp = (p2Hp - 12).coerceAtLeast(0); energy = (energy + 20).coerceAtMost(100); message = "Jogador 1 acertou um pontapé." }) { Text("Pontapé") }
                                Button(onClick = { if (energy >= 50) { p2Hp = (p2Hp - 25).coerceAtLeast(0); energy -= 50; message = "Ataque especial!" } else message = "Energia insuficiente (mínimo 50)." }) { Text("Especial") }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Energia: $energy%", color = Color.White)
                                Button(onClick = { p1Hp = 100; p2Hp = 100; energy = 0; message = "Combate reiniciado." }) { Text("Reiniciar") }
                                OutlinedButton(onClick = { screen = "home" }) { Text("Menu principal") }
                            }
                            if (selectedMode == "Batalha local 1 contra 1") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Controlos P2", color = Color.White)
                                    Button(onClick = { p1Hp = (p1Hp - 8).coerceAtLeast(0); message = "Jogador 2 acertou um golpe." }) { Text("Soco P2") }
                                    Button(onClick = { p1Hp = (p1Hp - 12).coerceAtLeast(0); message = "Jogador 2 acertou um pontapé." }) { Text("Pontapé P2") }
                                }
                            }
                        }
                        if (p1Hp == 0 || p2Hp == 0) {
                            Text(if (p1Hp == 0) "Jogador 2 venceu!" else "Jogador 1 venceu!", color = Color(0xFF86EFAC))
                        }
                    }
                }
                "wifi" -> {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("MULTIPLAYER LOCAL POR WI-FI", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text("Liga os dispositivos à mesma rede Wi-Fi ou hotspot. Não é necessário internet.", color = Color.LightGray)
                        Text("A descoberta de salas, entrada de convidados e sincronização dos combates ainda precisam de implementação.", color = Color(0xFFFBBF24))
                        Button(onClick = { startBattle("Demonstração de batalha Wi-Fi") }) { Text("Ver demonstração de combate") }
                        OutlinedButton(onClick = { screen = "home" }) { Text("Voltar") }
                    }
                }
                "tournament" -> {
                    var draws by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("TORNEIO • 8 JOGADORES", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text("Sorteio aleatório das quartas de final.", color = Color.LightGray)
                        Button(onClick = {
                            val shuffled = (1..8).map { "Jogador $it" }.shuffled(Random.Default)
                            draws = (0..3).map { shuffled[it * 2] to shuffled[it * 2 + 1] }
                        }) { Text("Sortear confrontos") }
                        draws.forEachIndexed { i, pair ->
                            Text("Quarta de final ${i + 1}: ${pair.first} vs ${pair.second}", color = Color.White)
                        }
                        Text("O avanço automático dos vencedores até à final ainda será implementado.", color = Color(0xFFFBBF24))
                        OutlinedButton(onClick = { screen = "home" }) { Text("Voltar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
private fun HealthPanel(name: String, hp: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$name  $hp/100", color = Color.White)
        LinearProgressIndicator(progress = { hp / 100f }, modifier = Modifier.fillMaxWidth())
    }
}
