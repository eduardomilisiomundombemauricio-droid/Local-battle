package com.pixelbattle.local

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class FighterCombatState(var health: Float = 100f, var energy: Float = 0f, var stunMs: Long = 0, var comboHits: Int = 0, var comboTimerMs: Long = 0, var guarding: Boolean = false, var airborne: Boolean = false)
data class AttackProfile(val damage: Float, val reach: Float, val startupMs: Long, val activeMs: Long, val recoveryMs: Long, val blockDamageScale: Float, val energyGain: Float)
data class HitResult(val landed: Boolean, val damage: Float, val combo: Int, val blocked: Boolean)

/** Regras determinísticas para serem chamadas pelo loop de combate. */
class CombatRules {
    val lightPunch = AttackProfile(8f, 92f, 90, 100, 180, .18f, 12f)
    val heavyKick = AttackProfile(13f, 118f, 160, 110, 280, .28f, 15f)
    val special = AttackProfile(19f, 220f, 260, 160, 420, .35f, 0f)
    val ultimate = AttackProfile(40f, 300f, 520, 260, 780, .45f, 0f)
    fun resolve(attackerX: Float, defenderX: Float, facing: Float, attacker: FighterCombatState, defender: FighterCombatState, attack: AttackProfile, elapsedMs: Long, power: Float = 1f): HitResult {
        if (elapsedMs < attack.startupMs || elapsedMs > attack.startupMs + attack.activeMs) return HitResult(false,0f,attacker.comboHits,false)
        val distance = abs(defenderX-attackerX)
        if ((defenderX-attackerX)*facing <= 0f || distance > attack.reach || defender.airborne) return HitResult(false,0f,attacker.comboHits,false)
        val blocked = defender.guarding
        val damage = attack.damage * power * if (blocked) attack.blockDamageScale else 1f
        defender.health = max(0f, defender.health-damage)
        defender.stunMs = max(defender.stunMs, if (blocked) 90L else 220L)
        attacker.energy = min(100f,attacker.energy+attack.energyGain)
        if (attacker.comboTimerMs <= 0L) attacker.comboHits = 0
        attacker.comboHits++
        attacker.comboTimerMs = 850L
        return HitResult(true,damage,attacker.comboHits,blocked)
    }
    fun tick(state: FighterCombatState, deltaMs: Long) {
        state.stunMs=max(0L,state.stunMs-deltaMs)
        state.comboTimerMs=max(0L,state.comboTimerMs-deltaMs)
        if(state.comboTimerMs==0L) state.comboHits=0
    }
}
