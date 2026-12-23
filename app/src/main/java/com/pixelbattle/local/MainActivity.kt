package com.pixelbattle.local

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        requestHighRefreshRate()
        setContentView(FighterGameView(this))
    }

    private fun requestHighRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val modes = windowManager.defaultDisplay.supportedModes
            val best = modes.filter { it.physicalWidth >= 800 }.maxByOrNull { it.refreshRate }
            if (best != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val params = window.attributes
                params.preferredDisplayModeId = best.modeId
                window.attributes = params
            }
        }
    }
}

private data class Fighter(
    val name: String, val title: String, val main: Int, val dark: Int,
    val energy: Int, val speed: Float, val power: Int,
    val skillNames: List<String>, val ultimateName: String
)

private data class Arena(val name: String, val sky: Int, val floor: Int, val accent: Int)

private class FighterGameView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spriteSheets = SpriteSheetRepository(context)
    private val fighters = listOf(
        Fighter("THOR", "Trovão Ancestral", Color.rgb(235, 190, 65), Color.rgb(89, 72, 24), Color.rgb(255, 190, 100), 4.1f, 11, listOf("Martelo Celeste", "Arco de Raios", "Impacto Tempestuoso"), "Fúria do Trovão"),
        Fighter("STEVE ROGERS", "Sentinela", Color.rgb(65, 90, 160), Color.rgb(24, 34, 60), Color.rgb(255, 90, 160), 4.2f, 9, listOf("Arremesso de Escudo", "Contra-ataque", "Investida Tática"), "Última Resistência"),
        Fighter("SAM WILSON", "Águia de Combate", Color.rgb(190, 65, 55), Color.rgb(72, 24, 20), Color.rgb(255, 90, 100), 4.8f, 8, listOf("Mergulho Aéreo", "Rajada de Asas", "Disparo Tático"), "Tempestade Aérea"),
        Fighter("SCOTT LANG", "Gigante Atómico", Color.rgb(90, 60, 180), Color.rgb(34, 22, 68), Color.rgb(255, 90, 180), 4.4f, 8, listOf("Pulso Quântico", "Salto Dimensional", "Impacto Crescente"), "Escala Titânica"),
        Fighter("LOKI", "Mestre da Ilusão", Color.rgb(90, 80, 190), Color.rgb(34, 30, 72), Color.rgb(255, 90, 190), 4.7f, 9, listOf("Lâminas Arcanas", "Duplicata Ilusória", "Laço Místico"), "Trono das Sombras"),
        Fighter("SHANG-CHI", "Punho dos Anéis", Color.rgb(205, 90, 70), Color.rgb(77, 34, 26), Color.rgb(255, 90, 100), 4.9f, 10, listOf("Anel Ascendente", "Punho Circular", "Onda de Chi"), "Dragão dos Dez Anéis"),
        Fighter("MR FANTASTIC", "Elasticidade Suprema", Color.rgb(80, 110, 190), Color.rgb(30, 41, 72), Color.rgb(255, 110, 190), 4.2f, 9, listOf("Punho Extensível", "Rede Elástica", "Prisão Flexível"), "Expansão Infinita"),
        Fighter("INVISIBLE WOMAN", "Escudo Invisível", Color.rgb(90, 150, 220), Color.rgb(34, 57, 83), Color.rgb(255, 150, 220), 4.1f, 8, listOf("Pulso Invisível", "Barreira Prismática", "Campo de Força"), "Cúpula Absoluta"),
        Fighter("HUMAN TORCH", "Chama Viva", Color.rgb(240, 90, 55), Color.rgb(91, 34, 20), Color.rgb(255, 90, 100), 5f, 10, listOf("Rastro Flamejante", "Esfera Ígnea", "Mergulho Solar"), "Nova Flamejante"),
        Fighter("THE THING", "Força Rochosa", Color.rgb(170, 110, 70), Color.rgb(64, 41, 26), Color.rgb(255, 110, 100), 3.4f, 13, listOf("Punho de Rocha", "Tremor de Terra", "Muralha Granítica"), "Colisão Sísmica"),
        Fighter("MAGNETO", "Senhor do Metal", Color.rgb(180, 80, 220), Color.rgb(68, 30, 83), Color.rgb(255, 90, 220), 3.8f, 11, listOf("Lança Magnética", "Campo Repulsor", "Chuva de Metal"), "Domínio Magnético"),
        Fighter("CYCLOPS", "Líder Óptico", Color.rgb(210, 70, 75), Color.rgb(79, 26, 28), Color.rgb(255, 90, 100), 4.5f, 10, listOf("Rajada Óptica", "Feixe Concentrado", "Salto Tático"), "Catarata de Energia"),
        Fighter("BEAST", "Força Mutante", Color.rgb(70, 100, 190), Color.rgb(26, 38, 72), Color.rgb(255, 100, 190), 4.9f, 10, listOf("Salto Bestial", "Garras Rápidas", "Investida Selvagem"), "Fúria Mutante"),
        Fighter("NIGHTCRAWLER", "Salto Sombrio", Color.rgb(100, 85, 210), Color.rgb(38, 32, 79), Color.rgb(255, 90, 210), 5f, 8, listOf("Teleporte Curto", "Corte Dimensional", "Aparição Dupla"), "Dança Dimensional"),
        Fighter("MYSTIQUE", "Mimetismo", Color.rgb(70, 120, 190), Color.rgb(26, 45, 72), Color.rgb(255, 120, 190), 4.8f, 9, listOf("Ataque Surpresa", "Rosto Falso", "Evasão Fluida"), "Identidade Mutável"),
        Fighter("GAMBIT", "Cartas Cinéticas", Color.rgb(175, 85, 160), Color.rgb(66, 32, 60), Color.rgb(255, 90, 160), 4.7f, 10, listOf("Carta Explosiva", "Bastão Cinético", "Rajada de Cartas"), "Baralho Instável"),
        Fighter("YELENA", "Agente Fantasma", Color.rgb(100, 85, 90), Color.rgb(38, 32, 34), Color.rgb(255, 90, 100), 4.9f, 9, listOf("Duplo Disparo", "Rolamento Tático", "Golpe Preciso"), "Operação Silenciosa"),
        Fighter("BUCKY BARNES", "Braço de Aço", Color.rgb(110, 100, 85), Color.rgb(41, 38, 32), Color.rgb(255, 100, 100), 4f, 11, listOf("Gancho Metálico", "Impacto de Aço", "Contra-ataque"), "Protocolo Soldado"),
        Fighter("U.S. AGENT", "Escudo de Combate", Color.rgb(170, 80, 70), Color.rgb(64, 30, 26), Color.rgb(255, 90, 100), 4f, 11, listOf("Investida de Escudo", "Golpe Pesado", "Defesa Reforçada"), "Carga Patriota"),
        Fighter("RED GUARDIAN", "Titã Vermelho", Color.rgb(180, 90, 60), Color.rgb(68, 34, 22), Color.rgb(255, 90, 100), 3.7f, 12, listOf("Arremesso Pesado", "Punho Sísmico", "Bloqueio Total"), "Força do Urso"),
        Fighter("GHOST", "Fase Fantasma", Color.rgb(120, 80, 210), Color.rgb(45, 30, 79), Color.rgb(255, 90, 210), 4.8f, 9, listOf("Passagem Etérea", "Toque Instável", "Deslocamento Quântico"), "Colapso de Fase"),
        Fighter("SENTRY", "Poder Radiante", Color.rgb(250, 180, 210), Color.rgb(95, 68, 79), Color.rgb(255, 180, 210), 4.2f, 13, listOf("Raio Dourado", "Onda de Poder", "Barreira Radiante"), "Sol Interior"),
        Fighter("SHURI", "Génio de Wakanda", Color.rgb(100, 140, 190), Color.rgb(38, 53, 72), Color.rgb(255, 140, 190), 4.7f, 9, listOf("Lâminas Sónicas", "Pulso Tecnológico", "Drones de Defesa"), "Lança Vibranium"),
        Fighter("M'BAKU", "Rei da Montanha", Color.rgb(90, 90, 55), Color.rgb(34, 34, 20), Color.rgb(255, 90, 100), 3.5f, 13, listOf("Bastão de Guerra", "Rugido de Montanha", "Impacto Real"), "Ira do Gorila"),
        Fighter("NAMOR", "Rei das Marés", Color.rgb(205, 150, 150), Color.rgb(77, 57, 57), Color.rgb(255, 150, 150), 4.8f, 11, listOf("Lança das Marés", "Onda Abissal", "Mergulho Veloz"), "Tsunami Real"),
        Fighter("NAMORA", "Guerreira Abissal", Color.rgb(180, 130, 165), Color.rgb(68, 49, 62), Color.rgb(255, 130, 165), 4.9f, 10, listOf("Lança Aquática", "Corte de Corrente", "Vórtice Azul"), "Maré Suprema"),
        Fighter("ATTUMA", "Senhor das Profundezas", Color.rgb(160, 130, 65), Color.rgb(60, 49, 24), Color.rgb(255, 130, 100), 3.6f, 12, listOf("Tridente Pesado", "Correnteza Brutal", "Muralha Oceânica"), "Abismo Devastador"),
        Fighter("DOCTOR DOOM", "Soberano Arcano", Color.rgb(210, 190, 200), Color.rgb(79, 72, 76), Color.rgb(255, 190, 200), 3.8f, 12, listOf("Rajada Arcana", "Campo de Energia", "Correntes Místicas"), "Domínio do Destino")
    )
    private val arenas = listOf(
        Arena("Templo Celeste", Color.rgb(20, 35, 75), Color.rgb(46, 55, 76), Color.rgb(73, 164, 205)),
        Arena("Ruinas Neon", Color.rgb(38, 19, 58), Color.rgb(38, 38, 55), Color.rgb(218, 79, 201)),
        Arena("Deserto Rubro", Color.rgb(103, 43, 39), Color.rgb(77, 49, 43), Color.rgb(255, 167, 77))
    )
    private val buttons = mutableMapOf<String, RectF>()
    private var screen = "home"
    private var mode = "CPU"
    private var playerChoice = 0
    private var rosterPage = 0
    private var enemyChoice = 1
    private var arenaChoice = 0
    private var x1 = 260f
    private var x2 = 700f
    private var hp1 = 100f
    private var hp2 = 100f
    private var energy1 = 0f
    private var energy2 = 0f
    private var jump1 = 0f
    private var jump2 = 0f
    private var block1 = false
    private var block2 = false
    private var action1 = "idle"
    private var action2 = "idle"
    private var actionFrame1 = 0f
    private var actionFrame2 = 0f
    private var frameClock = SystemClock.elapsedRealtimeNanos()
    private var cpuClock = 0f
    private var message = "Escolhe um modo para começar"
    private var winner = ""
    private var activePointers = mutableMapOf<Int, String>()
    private var tournamentRound = 0
    private var campaignLevel = 1
    private var paused = false

    init {
        isFocusable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val sx = width / 960f
        val sy = height / 540f
        canvas.save()
        canvas.scale(sx, sy)
        val now = SystemClock.elapsedRealtimeNanos()
        val dt = min(0.04f, (now - frameClock) / 1_000_000_000f).coerceAtLeast(0f)
        frameClock = now
        if (screen == "battle" && !paused && winner.isEmpty()) updateGame(dt)
        when (screen) {
            "home" -> drawHome(canvas)
            "select" -> drawCharacterSelect(canvas)
            "arena" -> drawArenaSelect(canvas)
            "battle" -> drawBattle(canvas)
            "tournament" -> drawTournament(canvas)
            "campaign" -> drawCampaign(canvas)
            "wifi" -> drawWifi(canvas)
        }
        canvas.restore()
        postInvalidateOnAnimation()
    }

    private fun color(c: Int) { p.color = c; p.style = Paint.Style.FILL; p.alpha = 255 }
    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, col: Int) {
        color(col); c.drawRect(x, y, x + w, y + h, p)
    }
    private fun round(c: Canvas, x: Float, y: Float, w: Float, h: Float, r: Float, col: Int) {
        color(col); c.drawRoundRect(x, y, x + w, y + h, r, r, p)
    }
    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float = 20f, col: Int = Color.WHITE, center: Boolean = false) {
        color(col); p.textSize = size; p.typeface = android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD)
        p.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
        c.drawText(value, x, y, p)
    }
    private fun button(c: Canvas, id: String, label: String, x: Float, y: Float, w: Float, h: Float, accent: Int = Color.rgb(190, 55, 62)) {
        val r = RectF(x, y, x + w, y + h)
        buttons[id] = r
        round(c, x, y, w, h, 8f, Color.rgb(23, 29, 43))
        color(accent); p.style = Paint.Style.STROKE; p.strokeWidth = 2f; c.drawRoundRect(r, 8f, 8f, p); p.style = Paint.Style.FILL
        text(c, label, x + w / 2f, y + h / 2f + 7f, 17f, Color.WHITE, true)
    }
    private fun background(c: Canvas, arena: Arena) {
        c.drawColor(arena.sky)
        for (i in 0..7) {
            val xx = i * 145f
            rect(c, xx, 150f + (i % 3) * 18f, 70f, 210f, blend(arena.sky, Color.BLACK, 0.18f))
            rect(c, xx + 12f, 174f + (i % 3) * 18f, 8f, 8f, arena.accent)
            rect(c, xx + 42f, 205f + (i % 3) * 18f, 8f, 8f, arena.accent)
        }
        rect(c, 0f, 365f, 960f, 175f, arena.floor)
        rect(c, 0f, 365f, 960f, 5f, arena.accent)
        for (i in 0..18) rect(c, i * 54f, 420f + (i % 2) * 25f, 2f, 85f, blend(arena.floor, Color.WHITE, 0.12f))
    }
    private fun blend(a: Int, b: Int, t: Float): Int {
        val u = t.coerceIn(0f, 1f)
        return Color.rgb((Color.red(a) * (1-u) + Color.red(b) * u).toInt(), (Color.green(a) * (1-u) + Color.green(b) * u).toInt(), (Color.blue(a) * (1-u) + Color.blue(b) * u).toInt())
    }
    private fun drawHome(c: Canvas) {
        buttons.clear()
        c.drawColor(Color.rgb(8, 11, 20))
        for (i in 0..13) rect(c, i * 75f, 0f, 1f, 540f, Color.rgb(20, 27, 43))
        text(c, "PIXEL", 72f, 165f, 76f, Color.WHITE)
        text(c, "BATTLE", 72f, 235f, 76f, Color.rgb(245, 83, 76))
        text(c, "LOCAL", 78f, 278f, 25f, Color.LTGRAY)
        text(c, "LUTA 2D • PIXEL ART • ECRÃ HORIZONTAL", 78f, 330f, 17f, Color.LTGRAY)
        val opts = listOf("Batalha contra CPU", "1 contra 1 local", "Treino", "Campanha", "Torneio 8 jogadores", "Multiplayer Wi-Fi")
        opts.forEachIndexed { i, label -> button(c, "mode$i", label, 520f, 65f + i * 67f, 350f, 50f, if (i == 0) Color.rgb(229, 72, 72) else Color.rgb(67, 105, 157)) }
        text(c, "ALVO: 120 FPS • ANIMAÇÕES DE 60 FRAMES", 78f, 475f, 18f, Color.rgb(119, 220, 191))
        text(c, "Versão de desenvolvimento jogável", 78f, 505f, 15f, Color.LTGRAY)
    }
    private fun drawCharacterSelect(c: Canvas) {
        buttons.clear(); c.drawColor(Color.rgb(9, 13, 24))
        text(c, "ESCOLHE O TEU LUTADOR", 480f, 55f, 32f, Color.WHITE, true)
        val pageCount = (fighters.size + 3) / 4
        val first = rosterPage * 4
        for (slot in 0 until 4) {
            val i = first + slot
            if (i < fighters.size) {
                val f = fighters[i]
                val x = 52f + slot * 220f
                val selected = i == playerChoice
                round(c, x, 100f, 190f, 300f, 12f, if (selected) Color.rgb(52, 66, 92) else Color.rgb(23, 29, 43))
                if (selected) { color(Color.rgb(245, 184, 68)); p.style = Paint.Style.STROKE; p.strokeWidth = 3f; c.drawRoundRect(x,100f,x+190f,400f,12f,12f,p); p.style=Paint.Style.FILL }
                drawFighter(c, x + 95f, 310f, f, 0f, "idle", false, 0f, true)
                text(c, f.name, x + 95f, 355f, 19f, Color.WHITE, true)
                text(c, f.title, x + 95f, 379f, 14f, Color.LTGRAY, true)
                button(c, "pick$slot", if (selected) "Selecionado" else "Escolher", x + 24f, 415f, 142f, 40f, if (selected) Color.rgb(209, 157, 55) else Color.rgb(69, 112, 163))
            }
        }
        text(c, "Página ${rosterPage + 1}/$pageCount", 480f, 455f, 16f, Color.LTGRAY, true)
        button(c, "pagePrev", "◀", 330f, 475f, 70f, 44f, Color.rgb(67, 105, 157))
        button(c, "back", "Voltar", 55f, 475f, 150f, 44f)
        button(c, "pageNext", "▶", 415f, 475f, 70f, 44f, Color.rgb(67, 105, 157))
        button(c, "next", "Continuar", 745f, 475f, 160f, 44f)
    }
    private fun drawArenaSelect(c: Canvas) {
        buttons.clear(); c.drawColor(Color.rgb(8, 12, 21))
        text(c, "ESCOLHE O CENÁRIO", 480f, 55f, 34f, Color.WHITE, true)
        arenas.forEachIndexed { i, a ->
            val x = 65f + i * 290f
            round(c, x, 110f, 245f, 260f, 12f, a.sky)
            rect(c, x, 275f, 245f, 95f, a.floor)
            rect(c, x, 275f, 245f, 5f, a.accent)
            for (j in 0..4) rect(c, x + 25f + j * 48f, 180f + (j%2)*20f, 18f, 95f, blend(a.sky, Color.BLACK, .25f))
            text(c, a.name, x + 122f, 340f, 19f, Color.WHITE, true)
            button(c, "arena$i", if (arenaChoice == i) "Selecionado" else "Selecionar", x + 48f, 390f, 150f, 43f)
        }
        button(c, "back", "Voltar", 55f, 475f, 150f, 44f)
        button(c, "start", "COMEÇAR LUTA", 700f, 475f, 205f, 44f, Color.rgb(54, 150, 116))
    }
    private fun drawBattle(c: Canvas) {
        buttons.clear()
        background(c, arenas[arenaChoice])
        text(c, fighters[playerChoice].name, 40f, 38f, 20f)
        text(c, fighters[enemyChoice].name, 920f, 38f, 20f, Color.WHITE, true)
        round(c, 40f, 52f, 380f, 20f, 6f, Color.rgb(56, 24, 32))
        round(c, 540f, 52f, 380f, 20f, 6f, Color.rgb(56, 24, 32))
        round(c, 40f, 52f, 380f * hp1 / 100f, 20f, 6f, Color.rgb(75, 220, 132))
        round(c, 540f + 380f * (1f - hp2 / 100f), 52f, 380f * hp2 / 100f, 20f, 6f, Color.rgb(75, 220, 132))
        text(c, "ENERGIA " + energy1.toInt() + "%", 42f, 91f, 15f, Color.YELLOW)
        text(c, "ENERGIA " + energy2.toInt() + "%", 918f, 91f, 15f, Color.YELLOW, true)
        drawFighter(c, x1, 365f - jump1, fighters[playerChoice], actionFrame1, if (jump1 > 0f) "jump" else action1, block1, 1f, true)
        drawFighter(c, x2, 365f - jump2, fighters[enemyChoice], actionFrame2, if (jump2 > 0f) "jump" else action2, block2, -1f, false)
        text(c, message, 480f, 132f, 18f, Color.WHITE, true)
        if (mode == "CPU") text(c, "CPU", 480f, 157f, 13f, Color.LTGRAY, true) else text(c, "JOGADOR 2", 480f, 157f, 13f, Color.LTGRAY, true)
        button(c, "left", "◀", 22f, 430f, 58f, 65f, Color.rgb(63, 104, 154))
        button(c, "right", "▶", 88f, 430f, 58f, 65f, Color.rgb(63, 104, 154))
        button(c, "jump", "SALTO", 155f, 430f, 78f, 65f, Color.rgb(63, 104, 154))
        button(c, "block", "DEFESA", 242f, 430f, 82f, 65f, Color.rgb(63, 104, 154))
        button(c, "punch", "SOCO", 610f, 430f, 70f, 65f)
        button(c, "kick", "PONTAPÉ", 686f, 430f, 82f, 65f)
        button(c, "s1", "ESPECIAL 1", 774f, 430f, 76f, 65f, Color.rgb(118, 78, 177))
        button(c, "s2", "ESPECIAL 2", 855f, 430f, 76f, 65f, Color.rgb(118, 78, 177))
        button(c, "s3", "ESP. 3", 774f, 500f, 76f, 35f, Color.rgb(118, 78, 177))
        button(c, "ult", "ULTIMATE", 855f, 500f, 76f, 35f, Color.rgb(203, 133, 39))
        if (mode == "LOCAL") {
            text(c, "JOGADOR 2 • CONTROLOS NO TOPO", 480f, 190f, 13f, Color.CYAN, true)
            button(c, "p2left", "P2 ◀", 350f, 220f, 62f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2right", "P2 ▶", 416f, 220f, 62f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2jump", "SALTO", 482f, 220f, 55f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2block", "DEF", 541f, 220f, 55f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2punch", "SOCO", 600f, 220f, 60f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2kick", "PÉ", 664f, 220f, 48f, 38f, Color.rgb(40, 125, 150))
            button(c, "p2s1", "E1", 716f, 220f, 42f, 38f, Color.rgb(118, 78, 177))
            button(c, "p2s2", "E2", 762f, 220f, 42f, 38f, Color.rgb(118, 78, 177))
            button(c, "p2s3", "E3", 808f, 220f, 42f, 38f, Color.rgb(118, 78, 177))
            button(c, "p2ult", "ULT", 854f, 220f, 55f, 38f, Color.rgb(203, 133, 39))
        }
        button(c, "menu", "MENU", 345f, 455f, 90f, 48f, Color.rgb(74, 83, 103))
        button(c, "pause", if (paused) "RETOMAR" else "PAUSA", 445f, 455f, 105f, 48f, Color.rgb(74, 83, 103))
        if (winner.isNotEmpty()) {
            round(c, 300f, 185f, 360f, 150f, 18f, Color.rgb(9, 13, 24))
            text(c, winner, 480f, 240f, 34f, Color.rgb(255, 222, 130), true)
            button(c, "again", "JOGAR NOVAMENTE", 330f, 270f, 145f, 45f, Color.rgb(54, 150, 116))
            button(c, "home", "MENU", 485f, 270f, 125f, 45f)
        }
    }

    private fun drawFighter(c: Canvas, x: Float, ground: Float, f: Fighter, frame: Float, action: String, blocking: Boolean, facing: Float, big: Boolean) {
        val scale = if (big) 1.0f else 1.0f
        val t = (frame % 60f) / 60f
        val wave = sin(t * 6.28318f)
        val idle = if (action == "idle") wave * 2.2f else 0f
        val run = if (action == "walk") sin(t * 12.566f) * 10f else 0f
        val jump = if (action == "jump") -abs(sin(t * 3.14159f)) * 12f else 0f
        val attack = if (action == "punch" || action.startsWith("skill") || action == "ultimate") sin(t * 3.14159f) else 0f
        val kick = if (action == "kick") sin(t * 3.14159f) else 0f
        val cx = x
        val top = ground - 104f + idle + jump
        val clip = when {
            action == "walk" -> "run"
            action == "block" -> "block"
            action == "jump" -> "jump"
            action == "punch" -> "punch"
            action == "kick" -> "kick"
            action == "ultimate" -> "ultimate"
            action == "skill1" -> "special_1"
            action == "skill2" -> "special_2"
            action == "skill3" -> "special_3"
            action == "hit" -> "hit"
            action == "ko" -> "ko"
            else -> "idle"
        }
        val spriteId = f.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val spriteRect = RectF(cx - 58f, ground - 164f + jump, cx + 58f, ground + 2f)
        if (spriteSheets.drawFrame(c, spriteId, clip, frame.toInt(), spriteRect, facing < 0f)) return
        val skin = Color.rgb(242, 190, 147)
        val facingDir = facing
        // Pixel shadow and boots
        round(c, cx - 32f, ground - 5f, 64f, 9f, 4f, Color.argb(100, 0, 0, 0))
        rect(c, cx - 23f + run, ground - 20f, 20f, 15f, f.dark)
        rect(c, cx + 3f - run, ground - 20f, 22f, 15f, f.dark)
        // Legs animate independently
        rect(c, cx - 19f + run, ground - 48f + jump, 15f, 31f, f.main)
        rect(c, cx + 5f - run, ground - 48f + jump, 15f, 31f, f.main)
        rect(c, cx - 21f + run, ground - 22f, 20f, 8f, f.dark)
        rect(c, cx + 3f - run, ground - 22f, 23f, 8f, f.dark)
        // Torso and belt
        rect(c, cx - 25f, top + 32f, 50f, 43f, f.main)
        rect(c, cx - 25f, top + 66f, 50f, 8f, f.dark)
        rect(c, cx - 6f, top + 35f, 12f, 31f, blend(f.main, Color.WHITE, .24f))
        // Head, hair and eyes
        rect(c, cx - 17f, top + 3f, 34f, 30f, skin)
        rect(c, cx - 19f, top - 2f, 38f, 12f, f.dark)
        rect(c, cx - 18f, top + 5f, 8f, 8f, f.dark)
        rect(c, cx + 10f, top + 5f, 8f, 8f, f.dark)
        rect(c, cx + 5f * facingDir, top + 17f, 6f, 4f, Color.WHITE)
        rect(c, cx + 7f * facingDir, top + 18f, 3f, 3f, Color.BLACK)
        // Arms have separate animated positions
        val armY = top + 43f
        val reach = attack * 38f * facingDir
        val guard = if (blocking) 18f else 0f
        rect(c, cx - 34f, armY + wave * 2f, 13f, 28f, f.dark)
        rect(c, cx - 38f, armY + 21f + wave * 2f, 17f, 13f, skin)
        rect(c, cx + 21f, armY - guard - attack * 4f, 13f, 28f, f.dark)
        rect(c, cx + 24f + reach, armY + 17f - guard, 18f, 13f, skin)
        if (blocking) {
            color(f.energy); p.style = Paint.Style.STROKE; p.strokeWidth = 4f
            c.drawArc(cx - 48f, top + 18f, cx + 48f, top + 105f, 205f, 130f, false, p); p.style = Paint.Style.FILL
        }
        if (action.startsWith("skill") || action == "ultimate") {
            val radius = 12f + attack * 24f
            color(f.energy); c.drawCircle(cx + 44f * facingDir + reach, top + 62f, radius, p)
            color(Color.argb(100, 255, 255, 255)); c.drawCircle(cx + 44f * facingDir + reach, top + 62f, radius * .55f, p)
        }
        if (kick > 0f) {
            rect(c, cx + 12f * facingDir, ground - 54f + jump, 42f * kick, 12f, f.main)
            rect(c, cx + 46f * facingDir * kick, ground - 54f + jump, 12f, 12f, f.dark)
        }
        if (action == "ultimate" && attack > .65f) {
            color(Color.argb(100, Color.red(f.energy), Color.green(f.energy), Color.blue(f.energy)))
            c.drawCircle(cx + 40f * facingDir, ground - 68f, 55f * attack, p)
        }
    }

    private fun updateGame(dt: Float) {
        val f1 = fighters[playerChoice]
        val f2 = fighters[enemyChoice]
        val step = dt * 120f
        actionFrame1 = (actionFrame1 + step) % 60f
        actionFrame2 = (actionFrame2 + step) % 60f
        if (activePointers.values.contains("left")) { x1 = max(55f, x1 - f1.speed * step); action1 = "walk" }
        else if (activePointers.values.contains("right")) { x1 = min(905f, x1 + f1.speed * step); action1 = "walk" }
        else if (action1 == "walk") action1 = "idle"
        if (activePointers.values.contains("jump")) { jump1 = min(105f, jump1 + 9f * step) }
        else jump1 = max(0f, jump1 - 7f * step)
        block1 = activePointers.values.contains("block")
        if (block1) action1 = "block" else if (action1 == "block") action1 = "idle"
        if (mode == "LOCAL") {
            if (activePointers.values.contains("p2left")) { x2 = max(55f, x2 - f2.speed * step); action2 = "walk" }
            else if (activePointers.values.contains("p2right")) { x2 = min(905f, x2 + f2.speed * step); action2 = "walk" }
            if (activePointers.values.contains("p2jump")) jump2 = min(105f, jump2 + 9f * step)
            else jump2 = max(0f, jump2 - 7f * step)
            if (!activePointers.values.contains("p2left") && !activePointers.values.contains("p2right") && action2 == "walk") action2 = "idle"
            block2 = activePointers.values.contains("p2block")
            if (block2) action2 = "block" else if (action2 == "block") action2 = "idle"
        }
        if ((mode == "CPU" || mode == "CAMPANHA") && winner.isEmpty()) {
            cpuClock += step
            if (cpuClock > 38f) {
                cpuClock = 0f
                if (abs(x2 - x1) > 130f) { x2 += if (x1 > x2) 28f else -28f; action2 = "walk" }
                else {
                    action2 = if (energy2 > 80f) "skill3" else if (SystemClock.uptimeMillis() % 3L == 0L) "kick" else "punch"
                    actionFrame2 = 0f
                    if (!block1 && jump1 < 20f) hp1 = max(0f, hp1 - if (action2 == "kick") 7f else 5f)
                    energy2 = min(100f, energy2 + 7f)
                }
            }
        }
        if (actionFrame1 >= 59f && action1 != "walk" && action1 != "idle" && action1 != "block") action1 = "idle"
        if (actionFrame2 >= 59f && action2 != "walk" && action2 != "idle" && action2 != "block") action2 = "idle"
        if (mode == "TREINO" && hp2 <= 0f) { hp2 = 100f; message = "Alvo reiniciado • dano registado" }
        if (hp1 <= 0f) winner = fighters[enemyChoice].name + " VENCEU!"
        if (hp2 <= 0f && mode != "TREINO") winner = fighters[playerChoice].name + " VENCEU!"
    }
    private fun perform(action: String) {
        if (winner.isNotEmpty() || paused) return
        val dist = abs(x1 - x2)
        when (action) {
            "punch", "kick" -> {
                action1 = action; actionFrame1 = 0f
                if (dist < 155f && jump2 < 45f && !block2) {
                    hp2 = max(0f, hp2 - (if (action == "kick") 13f else 9f) - fighters[playerChoice].power * .35f)
                    energy1 = min(100f, energy1 + 13f)
                    message = if (action == "kick") "Pontapé certeiro!" else "Soco certeiro!"
                } else { energy1 = min(100f, energy1 + 5f); message = "Ataque no ar!" }
            }
            "s1", "s2", "s3" -> {
                if (energy1 >= 25f) {
                    energy1 -= 25f; action1 = "skill" + action.last(); actionFrame1 = 0f
                    if (dist < 260f && !block2) hp2 = max(0f, hp2 - (17f + fighters[playerChoice].power))
                    message = fighters[playerChoice].skillNames[action.last().digitToInt() - 1] + "!"
                } else message = "Precisas de 25% de energia."
            }
            "ult" -> {
                if (energy1 >= 100f) {
                    energy1 = 0f; action1 = "ultimate"; actionFrame1 = 0f
                    if (dist < 340f && !block2) hp2 = max(0f, hp2 - 42f)
                    message = fighters[playerChoice].ultimateName + "!"
                } else message = "Ultimate requer energia a 100%."
            }
        }
    }

    private fun drawTournament(c: Canvas) {
        buttons.clear(); c.drawColor(Color.rgb(9, 13, 24))
        text(c, "TORNEIO LOCAL • 8 PARTICIPANTES", 480f, 65f, 30f, Color.WHITE, true)
        text(c, "Estrutura: Quartas de final → Semifinais → Final", 480f, 110f, 20f, Color.LTGRAY, true)
        val labels = listOf("QF 1", "QF 2", "QF 3", "QF 4", "SEMIFINAL 1", "SEMIFINAL 2", "FINAL")
        labels.forEachIndexed { i, s ->
            val x = if (i < 4) 65f + i * 215f else if (i < 6) 265f + (i - 4) * 245f else 405f
            val y = if (i < 4) 190f else if (i < 6) 300f else 410f
            button(c, "round$i", s, x, y, 170f, 48f, Color.rgb(72, 111, 160))
        }
        text(c, "Quadro de torneio ilustrativo; partidas entre dispositivos ainda não estão ligadas.", 480f, 485f, 15f, Color.YELLOW, true)
        button(c, "back", "VOLTAR", 35f, 475f, 120f, 42f)
    }
    private fun drawCampaign(c: Canvas) {
        buttons.clear(); c.drawColor(Color.rgb(13, 17, 29))
        text(c, "CAMPANHA • CRÓNICAS DOS QUATRO REINOS", 480f, 65f, 29f, Color.WHITE, true)
        val names = listOf("O Despertar Solar", "Sombras em Movimento", "O Desafio Draconico", "O Coração de Magma", "A Batalha Final")
        names.forEachIndexed { i, name -> button(c, "chapter$i", "CAP. " + (i+1) + "  " + name, 280f, 115f + i * 65f, 400f, 48f, if (campaignLevel == i+1) Color.rgb(191, 135, 54) else Color.rgb(70, 105, 150)) }
        button(c, "back", "VOLTAR", 35f, 475f, 120f, 42f)
    }
    private fun drawWifi(c: Canvas) {
        buttons.clear(); c.drawColor(Color.rgb(9, 13, 24))
        text(c, "MULTIPLAYER LOCAL WI-FI", 480f, 75f, 32f, Color.WHITE, true)
        text(c, "Modo de rede planeado para hotspot ou router local, sem dados móveis.", 480f, 150f, 18f, Color.LTGRAY, true)
        text(c, "A sala real, descoberta de anfitrião e sincronização de 8 dispositivos", 480f, 195f, 17f, Color.YELLOW, true)
        text(c, "ainda precisam de implementação e testes entre telemóveis.", 480f, 225f, 17f, Color.YELLOW, true)
        button(c, "back", "VOLTAR", 380f, 330f, 200f, 55f)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val sx = width / 960f
        val sy = height / 540f
        val x = event.x / sx
        val y = event.y / sy
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val id = event.getPointerId(index)
                val px = event.getX(index) / sx
                val py = event.getY(index) / sy
                if (screen == "battle") {
                    val key = buttons.entries.firstOrNull { it.value.contains(px, py) }?.key
                    if (key != null) {
                        activePointers[id] = key
                        handleBattleKey(key)
                    }
                } else {
                    val key = buttons.entries.firstOrNull { it.value.contains(px, py) }?.key
                    if (key != null) handleMenuKey(key)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val id = event.getPointerId(event.actionIndex.coerceAtMost(event.pointerCount - 1))
                activePointers.remove(id)
            }
        }
        invalidate()
        return true
    }
    private fun handleBattleKey(key: String) {
        when (key) {
            "punch", "kick", "s1", "s2", "s3", "ult" -> perform(key)
            "p2punch", "p2kick", "p2s1", "p2s2", "p2s3", "p2ult" -> performPlayer2(key.removePrefix("p2"))
            "menu" -> { screen = "home"; winner = ""; activePointers.clear() }
            "pause" -> paused = !paused
            "again" -> resetBattle()
            "home" -> { screen = "home"; winner = "" }
            "left", "right", "jump", "block", "p2left", "p2right", "p2jump", "p2block" -> Unit
        }
    }
    private fun performPlayer2(action: String) {
        if (mode != "LOCAL" || winner.isNotEmpty() || paused) return
        val distance = abs(x1 - x2)
        when (action) {
            "punch", "kick" -> {
                action2 = action; actionFrame2 = 0f
                if (distance < 155f && jump1 < 45f && !block1) {
                    hp1 = max(0f, hp1 - (if (action == "kick") 13f else 9f) - fighters[enemyChoice].power * .35f)
                    energy2 = min(100f, energy2 + 13f)
                    message = "Jogador 2 acertou!"
                } else energy2 = min(100f, energy2 + 5f)
            }
            "s1", "s2", "s3" -> {
                if (energy2 >= 25f) {
                    energy2 -= 25f; action2 = "skill" + action.last(); actionFrame2 = 0f
                    if (distance < 260f && !block1) hp1 = max(0f, hp1 - (17f + fighters[enemyChoice].power))
                    message = fighters[enemyChoice].skillNames[action.last().digitToInt() - 1] + "!"
                } else message = "Jogador 2 precisa de 25% de energia."
            }
            "ult" -> {
                if (energy2 >= 100f) {
                    energy2 = 0f; action2 = "ultimate"; actionFrame2 = 0f
                    if (distance < 340f && !block1) hp1 = max(0f, hp1 - 42f)
                    message = fighters[enemyChoice].ultimateName + "!"
                }
            }
        }
    }
    private fun handleMenuKey(key: String) {
        when {
            key.startsWith("mode") -> {
                mode = when (key) {
                    "mode0" -> "CPU"
                    "mode1" -> "LOCAL"
                    "mode2" -> "TREINO"
                    "mode3" -> "CAMPANHA"
                    "mode4" -> { screen = "tournament"; return }
                    else -> { screen = "wifi"; return }
                }
                screen = if (mode == "CAMPANHA") "campaign" else "select"
            }
            key.startsWith("pick") -> playerChoice = rosterPage * 4 + key.removePrefix("pick").toInt()
            key == "pagePrev" -> rosterPage = max(0, rosterPage - 1)
            key == "pageNext" -> rosterPage = min((fighters.size - 1) / 4, rosterPage + 1)
            key == "next" -> { enemyChoice = (playerChoice + 1) % fighters.size; screen = "arena" }
            key.startsWith("arena") -> arenaChoice = key.removePrefix("arena").toInt()
            key == "start" -> { resetBattle(); screen = "battle" }
            key.startsWith("chapter") -> {
                campaignLevel = key.removePrefix("chapter").toInt() + 1
                mode = "CAMPANHA"
                enemyChoice = campaignLevel % fighters.size
                screen = "arena"
            }
            key == "back" -> screen = when (screen) { "select" -> "home"; "arena" -> "select"; else -> "home" }
        }
    }
    private fun resetBattle() {
        hp1 = 100f; hp2 = 100f; energy1 = 0f; energy2 = 0f
        x1 = 260f; x2 = 700f; jump1 = 0f; jump2 = 0f
        action1 = "idle"; action2 = "idle"; actionFrame1 = 0f; actionFrame2 = 0f
        winner = ""; message = "Combate iniciado!"; paused = false; cpuClock = 0f
    }
}
