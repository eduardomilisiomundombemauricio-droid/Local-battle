package com.pixelbattle.local

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections
import kotlin.random.Random

private enum class GameMode { NORMAL, TOURNAMENT }
private data class Player(val id: String, val name: String)
private data class Match(val round: String, val a: String, val b: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PixelBattleApp() }
    }
}

@Composable
private fun PixelBattleApp() {
    var screen by remember { mutableStateOf("home") }
    var mode by remember { mutableStateOf(GameMode.NORMAL) }
    var roomName by remember { mutableStateOf("Sala Pixel Battle") }
    var playerName by remember { mutableStateOf("Anfitrião") }
    var players by remember { mutableStateOf(listOf(Player("host", "Anfitrião"))) }
    var bracket by remember { mutableStateOf(emptyList<Match>()) }
    var status by remember { mutableStateOf("Cria uma sala para começar.") }
    var hostIp by remember { mutableStateOf("IP local ainda não detetado") }
    val roomCode = "PB-4821"

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFEF4444), background = Color(0xFF090B10), surface = Color(0xFF171B24))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF090B10)) {
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PIXEL BATTLE", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Multiplayer local • até 8 jogadores", color = Color.LightGray)
                when (screen) {
                    "home" -> {
                        Text("Criar ou entrar numa sala", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        OutlinedTextField(value = playerName, onValueChange = { playerName = it }, label = { Text("O teu nome") }, singleLine = true)
                        OutlinedTextField(value = roomName, onValueChange = { roomName = it }, label = { Text("Nome da sala") }, singleLine = true)
                        Button(onClick = { players = listOf(Player("host", playerName.ifBlank { "Anfitrião" })); hostIp = findLocalIp(); screen = "mode" }, modifier = Modifier.fillMaxWidth()) { Text("Criar sala") }
                        Text("Liga todos os telemóveis à mesma rede Wi-Fi ou hotspot. Não é necessário acesso à internet.", color = Color.Gray)
                        Text("A entrada de convidados por rede ainda não está implementada nesta versão.", color = Color(0xFFFBBF24))
                    }
                    "mode" -> {
                        Text("Escolhe o modo da sala", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Button(onClick = { mode = GameMode.NORMAL; screen = "lobby" }, modifier = Modifier.fillMaxWidth()) { Text("Batalha normal — 1 contra 1") }
                        Button(onClick = { mode = GameMode.TOURNAMENT; screen = "lobby" }, modifier = Modifier.fillMaxWidth()) { Text("Torneio — eliminação direta") }
                        OutlinedButton(onClick = { screen = "home" }) { Text("Voltar") }
                    }
                    "lobby" -> {
                        Text(roomName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("Modo: " + if (mode == GameMode.NORMAL) "Batalha normal" else "Torneio", color = Color(0xFFFCA5A5))
                        Text("Código: $roomCode", color = Color.White)
                        Text("IP do anfitrião: $hostIp", color = Color.White)
                        Text("Participantes: ${players.size}/8", color = Color.White)
                        LazyColumn(Modifier.weight(1f)) { items(players) { p -> Text("• ${p.name}" + if (p.id == "host") " (Anfitrião)" else "", color = Color.White, modifier = Modifier.padding(8.dp)) } }
                        if (mode == GameMode.NORMAL) {
                            Text("Apenas dois jogadores combatem de cada vez. O anfitrião escolhe os participantes.", color = Color.LightGray)
                            Button(onClick = { status = "Estrutura de batalha 1 contra 1 preparada; ligação de convidados ainda pendente." }, modifier = Modifier.fillMaxWidth()) { Text("Preparar batalha") }
                        } else {
                            Text("O torneio exige 8 jogadores para as quartas de final.", color = Color.LightGray)
                            Button(onClick = {
                                if (players.size == 8) {
                                    val s = players.shuffled(Random(System.currentTimeMillis()))
                                    bracket = listOf(Match("Quarta 1", s[0].name, s[1].name), Match("Quarta 2", s[2].name, s[3].name), Match("Quarta 3", s[4].name, s[5].name), Match("Quarta 4", s[6].name, s[7].name))
                                    status = "Sorteio concluído."
                                } else status = "Faltam ${8 - players.size} jogadores. O anfitrião também conta."
                            }, modifier = Modifier.fillMaxWidth()) { Text("Sortear confrontos") }
                            bracket.forEach { Text("${it.round}: ${it.a} vs ${it.b}", color = Color.White) }
                        }
                        Text(status, color = Color(0xFF86EFAC))
                        OutlinedButton(onClick = { screen = "home" }) { Text("Fechar sala") }
                    }
                }
                Text("Protótipo 0.2 — interface e lógica inicial; rede e combate ainda em desenvolvimento.", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun findLocalIp(): String {
    return try {
        val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
        for (intf in interfaces) {
            for (addr in Collections.list(intf.inetAddresses)) {
                val address = addr.hostAddress
                if (!addr.isLoopbackAddress && addr is InetAddress &&
                    address != null && !address.contains(':')
                ) {
                    return address
                }
            }
        }
        "IP não encontrado"
    } catch (_: Exception) {
        "IP não disponível"
    }
}
