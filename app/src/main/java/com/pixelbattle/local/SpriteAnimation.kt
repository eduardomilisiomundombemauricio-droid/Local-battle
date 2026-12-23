package com.pixelbattle.local

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class SpritePose(val bodyLean: Float, val bodyBob: Float, val leftArm: Float, val rightArm: Float, val leftLeg: Float, val rightLeg: Float, val scaleX: Float, val scaleY: Float)
enum class MoveClip { IDLE, RUN, JUMP, PUNCH, KICK, BLOCK, SPECIAL_1, SPECIAL_2, SPECIAL_3, ULTIMATE, HIT, KO }

/**
 * 30 poses temporais distintas por clip para um rig original.
 * É uma base procedural de animação, não spritesheet artístico final.
 */
class SpriteAnimation(private val clip: MoveClip, private val seed: Int = 0) {
    val frameCount = 30
    private val poses = (0 until frameCount).map { i ->
        val t = i / 30f
        val phase = (2.0 * PI * t).toFloat()
        val wave = sin(phase)
        val second = cos(phase * 2f + seed * .31f)
        when (clip) {
            MoveClip.IDLE -> SpritePose(wave * 1.5f, wave * 2.2f, second * 3f, -second * 3f, wave, -wave, 1f, 1f)
            MoveClip.RUN -> SpritePose(wave * 5f, -abs(wave) * 3f, wave * 18f, -wave * 18f, second * 22f, -second * 22f, 1f, 1f)
            MoveClip.JUMP -> SpritePose(-wave * 5f, -abs(wave) * 18f, -8f, 12f, wave * 12f, -wave * 12f, 1f, 1f)
            MoveClip.PUNCH -> { val a = envelope(t, .18f, .48f, .72f); SpritePose(-a*12f,-a*2f,-a*10f,a*65f,-a*8f,a*4f,1f+a*.06f,1f-a*.025f) }
            MoveClip.KICK -> { val a = envelope(t, .15f, .5f, .78f); SpritePose(-a*8f,-a*4f,-a*8f,a*15f,a*55f,-a*12f,1f,1f) }
            MoveClip.BLOCK -> SpritePose(-4f,0f,28f+wave,34f-wave,-4f,4f,1f,1f)
            MoveClip.SPECIAL_1, MoveClip.SPECIAL_2, MoveClip.SPECIAL_3 -> { val a=envelope(t,.12f,.55f,.92f); SpritePose(-a*15f,-a*5f,a*30f,a*48f,-a*10f,a*8f,1f+a*.12f,1f-a*.08f) }
            MoveClip.ULTIMATE -> { val a=envelope(t,.08f,.62f,.98f); SpritePose(-a*22f,-a*10f,a*70f,a*70f,-a*15f,a*15f,1f+a*.2f,1f-a*.12f) }
            MoveClip.HIT -> SpritePose(wave*12f,abs(wave)*5f,-wave*20f,wave*20f,-wave*8f,wave*8f,1f-abs(wave)*.08f,1f+abs(wave)*.06f)
            MoveClip.KO -> SpritePose(75f*t,15f*t,20f,-20f,35f*t,-35f*t,1f-.25f*t,1f-.2f*t)
        }
    }
    fun pose(frame: Int): SpritePose = poses[Math.floorMod(frame, frameCount)]
    fun distinctPoseCount(): Int = poses.distinct().size
    private fun envelope(t: Float, start: Float, peak: Float, end: Float): Float =
        if (t < start || t > end) 0f else if (t <= peak) (t-start)/(peak-start) else (end-t)/(end-peak)
}
data class CombatVfx(val kind: String, val colorArgb: Int, val durationMs: Long, val radius: Float, val intensity: Float)
