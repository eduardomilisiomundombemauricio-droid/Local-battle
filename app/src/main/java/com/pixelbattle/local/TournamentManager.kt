package com.pixelbattle.local

data class TournamentMatch(val round: Int, val slot: Int, val playerA: String, val playerB: String, var winner: String? = null) {
    val isComplete: Boolean get() = winner != null
}

/** Chaveamento eliminatório: 4 quartos, 2 semifinais e uma final. */
class TournamentManager(participants: List<String>) {
    private val entrants = participants.distinct().take(8)
    private val matches = mutableListOf<TournamentMatch>()
    init {
        require(entrants.size == 8) { "O torneio exige exatamente oito participantes distintos." }
        repeat(4) { i -> matches += TournamentMatch(0, i, entrants[i * 2], entrants[i * 2 + 1]) }
    }
    fun allMatches(): List<TournamentMatch> = matches.toList()
    fun recordWinner(round: Int, slot: Int, winner: String) {
        val match = matches.firstOrNull { it.round == round && it.slot == slot } ?: error("Partida não encontrada.")
        require(!match.isComplete) { "Esta partida já terminou." }
        require(winner == match.playerA || winner == match.playerB) { "O vencedor não pertence a esta partida." }
        match.winner = winner
        advanceIfReady(round)
    }
    private fun advanceIfReady(round: Int) {
        val current = matches.filter { it.round == round }.sortedBy { it.slot }
        if (current.size != 4 / (1 shl round) || !current.all { it.isComplete } || round >= 2) return
        current.chunked(2).forEachIndexed { index, pair ->
            matches += TournamentMatch(round + 1, index, pair[0].winner!!, pair[1].winner!!)
        }
    }
    fun champion(): String? = matches.firstOrNull { it.round == 2 && it.slot == 0 }?.winner
    fun isComplete(): Boolean = champion() != null
}
