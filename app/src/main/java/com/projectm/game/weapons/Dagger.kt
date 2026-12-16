package com.projectm.game.weapons

import com.projectm.config.GameConfig
import com.projectm.game.World
import com.projectm.game.entities.Projectile
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * 단검 (명세서 8.2): 조준형. 마지막 이동 방향으로 직선 투사체.
 * 여러 발이면 부채꼴, 관통 pierce (최대 명중 = pierce + 1).
 * 공격력·쿨타임·투사체 속도 배율을 받는다.
 */
class Dagger(initialLevel: Int = 1) : Weapon(WeaponId.Dagger, initialLevel) {

    override val maxLevel: Int get() = GameConfig.DAGGER_LEVELS.size

    private var cooldownLeft = 0f

    override fun update(dt: Float, world: World) {
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return

        val stats = world.stats
        val lv = GameConfig.DAGGER_LEVELS[level - 1]
        cooldownLeft = (cooldownLeft + lv.cooldown * stats.cooldownMultiplier).coerceAtLeast(0f)

        val player = world.player
        val baseAngle = atan2(player.lastMoveDir.y, player.lastMoveDir.x)
        val spread = Math.toRadians(GameConfig.DAGGER_SPREAD_DEG.toDouble()).toFloat()
        val center = (lv.count - 1) / 2f
        for (i in 0 until lv.count) {
            val angle = baseAngle + (i - center) * spread
            world.fireProjectile(
                style = Projectile.Style.Blade,
                x = player.position.x,
                y = player.position.y,
                dirX = cos(angle),
                dirY = sin(angle),
                speed = GameConfig.DAGGER_SPEED * stats.projectileSpeedMultiplier,
                lifetime = GameConfig.DAGGER_LIFETIME,
                damage = lv.damage * stats.damageMultiplier,
                maxHits = lv.pierce + 1,
                knockback = GameConfig.DAGGER_KNOCKBACK,
                hitRadius = GameConfig.DAGGER_HIT_RADIUS,
            )
        }
    }
}
