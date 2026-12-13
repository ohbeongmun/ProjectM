package com.projectm.weapons

import com.badlogic.gdx.math.MathUtils
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.entities.Projectile
import com.projectm.game.GameWorld

/**
 * 단검 (명세서 5.2): 조준형. 마지막 이동 방향으로 직선 투사체.
 * 여러 발이면 spreadDeg 간격 부채꼴, 관통 pierce (최대 명중 = pierce + 1).
 * 공격력·쿨타임·투사체 속도 배율을 받는다. 진화 무기 [StormDagger] 가 수치만 바꿔 이어받는다.
 */
open class Dagger(
    protected val data: WeaponData.Dagger,
    initialLevel: Int = 1,
) : Weapon(WeaponId.Dagger, initialLevel) {

    override val maxLevel: Int get() = data.levels.size

    private var cooldownLeft = 0f

    /** 지금 레벨의 수치 */
    protected open fun params(): WeaponData.DaggerLevel = data.levels[level - 1]

    override fun update(dt: Float, world: GameWorld) {
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return

        val stats = world.stats
        val lv = params()
        cooldownLeft = (cooldownLeft + lv.cooldown * stats.cooldownMultiplier).coerceAtLeast(0f)

        val player = world.player
        val baseAngle = MathUtils.atan2(player.lastMoveDir.y, player.lastMoveDir.x) * MathUtils.radiansToDegrees
        val center = (lv.count - 1) / 2f
        for (i in 0 until lv.count) {
            val angle = baseAngle + (i - center) * data.spreadDeg
            world.fireProjectile(
                style = Projectile.Style.Blade,
                x = player.position.x,
                y = player.position.y,
                dirX = MathUtils.cosDeg(angle),
                dirY = MathUtils.sinDeg(angle),
                speed = data.projectileSpeed * stats.projectileSpeedMultiplier,
                lifetime = data.lifetime,
                damage = lv.damage * stats.damageMultiplier,
                maxHits = lv.pierce + 1,
                knockback = data.knockback,
                hitRadius = data.hitRadius,
            )
        }
    }
}
