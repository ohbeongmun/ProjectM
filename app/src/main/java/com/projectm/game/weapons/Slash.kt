package com.projectm.game.weapons

import com.projectm.config.GameConfig
import com.projectm.game.World
import com.projectm.game.entities.Enemy
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sqrt

/**
 * 베기 (명세서 8.2): 조준형.
 * 캐릭터 테두리(중심에서 조준 방향으로 offset)를 기준점으로 조준 방향 부채꼴, 반경 radius.
 * 한 번 휘두를 때 적마다 1회 명중. 그림은 effectTime 동안 캐릭터를 따라간다.
 * 넉백 방향은 플레이어 위치에서 적 쪽 (7.5).
 */
class Slash(initialLevel: Int = 1) : Weapon(WeaponId.Slash, initialLevel) {

    override val maxLevel: Int get() = GameConfig.SLASH_LEVELS.size

    private var cooldownLeft = 0f
    private val nearby = ArrayList<Enemy>(32)

    // 이펙트 (휘두를 때의 방향·반경을 기억하고, 위치는 캐릭터를 따라감). GameCanvas 가 읽는다
    private var effectLeft = 0f
    /** 마지막으로 휘두른 방향 (라디안, 세계 좌표) */
    var effectAngle = 0f
        private set
    var effectRadius = 0f
        private set

    /** 이펙트 남은 정도 0~1. 0 이면 그리지 않는다 */
    val effectStrength: Float
        get() = if (effectLeft <= 0f) 0f else (effectLeft / GameConfig.SLASH_EFFECT_TIME).coerceIn(0f, 1f)

    override fun update(dt: Float, world: World) {
        if (effectLeft > 0f) effectLeft -= dt
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return

        val stats = world.stats
        val lv = GameConfig.SLASH_LEVELS[level - 1]
        cooldownLeft = (cooldownLeft + lv.cooldown * stats.cooldownMultiplier).coerceAtLeast(0f)

        val player = world.player
        val aimX = player.lastMoveDir.x
        val aimY = player.lastMoveDir.y
        val radius = lv.radius * stats.areaMultiplier
        val offset = GameConfig.SLASH_OFFSET
        val anchorX = player.position.x + aimX * offset
        val anchorY = player.position.y + aimY * offset
        val minCos = cos(Math.toRadians(GameConfig.SLASH_ARC_DEG / 2.0)).toFloat()
        val damage = lv.damage * stats.damageMultiplier

        world.queryEnemies(anchorX, anchorY, radius + world.maxEnemyRadius(), nearby)
        for (i in nearby.indices) {
            val e = nearby[i]
            if (!e.alive) continue
            val dx = e.position.x - anchorX
            val dy = e.position.y - anchorY
            val reach = radius + e.radius
            val d2 = dx * dx + dy * dy
            if (d2 > reach * reach) continue
            // 기준점에 거의 붙어 있으면 각도와 상관없이 맞음
            val d = sqrt(d2)
            if (d > e.radius && (dx * aimX + dy * aimY) / d < minCos) continue

            var kx = e.position.x - player.position.x
            var ky = e.position.y - player.position.y
            val kd = sqrt(kx * kx + ky * ky)
            if (kd > 0.0001f) {
                kx /= kd
                ky /= kd
            } else {
                kx = aimX
                ky = aimY
            }
            world.hitEnemy(e, damage, kx, ky, GameConfig.SLASH_KNOCKBACK)
        }

        effectLeft = GameConfig.SLASH_EFFECT_TIME
        effectAngle = atan2(aimY, aimX)
        effectRadius = radius
    }
}
