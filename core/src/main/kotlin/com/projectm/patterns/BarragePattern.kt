package com.projectm.patterns

import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector2
import com.projectm.data.PatternSpec
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import com.projectm.telegraph.ChargeTelegraph

/**
 * 원형 탄막 (명세서 7.3·8.3): chargeTime 동안 발광 → directions 방향(360° / directions 간격) 탄을
 * waveInterval 간격으로 waves 회. 회차마다 rotateDeg 회전해 앞 회차 탄 사이로 나간다.
 * 첫 회차의 기준 각도는 플레이어 방향.
 */
class BarragePattern(
    private val barrage: PatternSpec.Barrage,
    private val bulletLifetime: Float,
    private val bulletRadius: Float,
) : Pattern(barrage) {

    private val charge = ChargeTelegraph()
    private val dir = Vector2()
    private var chargeLeft = 0f
    private var wavesLeft = 0
    private var waveTimer = 0f
    private var baseAngle = 0f

    override val glow: Float get() = charge.glow

    override fun start(owner: Enemy, world: GameWorld) {
        charge.start(barrage.chargeTime)
        chargeLeft = barrage.chargeTime
        wavesLeft = barrage.waves
        waveTimer = 0f
    }

    override fun update(dt: Float, owner: Enemy, world: GameWorld): Boolean {
        if (chargeLeft > 0f) {
            chargeLeft -= dt
            charge.update(dt)
            if (chargeLeft > 0f) return false
            charge.stop()
            directionTo(owner.position, world.player.position, dir)
            baseAngle = MathUtils.atan2(dir.y, dir.x) * MathUtils.radiansToDegrees
        }
        waveTimer -= dt
        while (waveTimer <= 0f && wavesLeft > 0) {
            val wave = barrage.waves - wavesLeft
            val step = 360f / barrage.directions.coerceAtLeast(1)
            for (i in 0 until barrage.directions) {
                val angle = baseAngle + wave * barrage.rotateDeg + i * step
                world.fireEnemyBullet(
                    owner.position.x, owner.position.y, MathUtils.cosDeg(angle), MathUtils.sinDeg(angle),
                    barrage.bulletSpeed, bulletLifetime, barrage.damage, bulletRadius,
                )
            }
            wavesLeft--
            waveTimer += barrage.waveInterval
        }
        return wavesLeft <= 0
    }

    override fun cancel() = charge.stop()
}
