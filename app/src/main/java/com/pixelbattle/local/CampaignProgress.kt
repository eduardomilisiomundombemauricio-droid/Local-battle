package com.pixelbattle.local

import android.content.Context

data class CampaignMission(val id: Int, val title: String, val briefing: String, val objective: String, val opponentIndex: Int, val difficulty: Int, val reward: Int)

class CampaignProgress(context: Context) {
    private val prefs = context.getSharedPreferences("pixel_battle_campaign", Context.MODE_PRIVATE)
    val missions = listOf(
        CampaignMission(0, "O Despertar Solar", "Uma energia desconhecida desperta nas ruínas.", "Vence a primeira batalha.", 1, 1, 100),
        CampaignMission(1, "Sombras em Movimento", "Uma força misteriosa bloqueia as rotas entre reinos.", "Vence sem perder toda a energia.", 4, 2, 150),
        CampaignMission(2, "O Desafio Dracónico", "Um guerreiro ancestral testa a tua determinação.", "Derrota o adversário.", 5, 3, 200),
        CampaignMission(3, "O Coração de Magma", "O núcleo da arena está prestes a colapsar.", "Vence uma batalha de dificuldade elevada.", 9, 4, 300),
        CampaignMission(4, "A Batalha Final", "O destino dos reinos será decidido neste combate.", "Conquista a vitória final.", 27, 5, 500)
    )
    fun unlockedMission(): Int = prefs.getInt("unlocked", 0).coerceIn(0, missions.lastIndex)
    fun completedMissionIds(): Set<Int> = prefs.getStringSet("completed", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    fun coins(): Int = prefs.getInt("coins", 0)
    fun isUnlocked(id: Int): Boolean = id in missions.indices && id <= unlockedMission()
    @Synchronized fun complete(id: Int): Boolean {
        if (id !in missions.indices || !isUnlocked(id)) return false
        val done = completedMissionIds().toMutableSet()
        if (!done.add(id)) return false
        prefs.edit().putStringSet("completed", done.map { it.toString() }.toSet())
            .putInt("coins", coins() + missions[id].reward)
            .putInt("unlocked", maxOf(unlockedMission(), (id + 1).coerceAtMost(missions.lastIndex))).apply()
        return true
    }
}
