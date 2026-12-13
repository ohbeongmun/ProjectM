package com.projectm.weapons

import com.badlogic.gdx.utils.Array
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.entities.Enemy
import com.projectm.entities.Projectile
import com.projectm.game.GameWorld
import kotlin.math.sqrt

/**
 * 유도 구슬 (명세서 5.2): 자동 타겟형.
 * 화면 안 가장 가까운 적부터 한 발씩 지정해 유도 투사체를 쏜다. 명중하면 소멸.
 * 화면 안에 적이 없으면 쏘지 않고, 적이 보이면 바로 쏜다. 진화 무기 [MeteorOrb] 가 이어받는다.
 */
open class HomingOrb(
    protected val data: WeaponData.HomingOrb,
    initialLevel: Int = 1,
) : Weapon(WeaponId.HomingOrb, initialLevel) {

    override val maxLevel: Int get() = data.levels.size

    /** 지금 레벨의 수치 */
    protected open fun params(): WeaponData.OrbLevel = data.levels[level - 1]

    /** 발사한 구슬에 더할 것 (유성 구슬의 폭발) */
    protected open fun configure(projectile: Projectile, world: GameWorld) = Unit

    private var cooldownLeft = 0f
    private val onScreen = Array<Enemy>(false, 64)

    override fun update(dt: Float, world: GameWorld) {
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return
        cooldownLeft = 0f

        world.enemiesOnScreen(onScreen)
        if (onScreen.size == 0) return // 적이 보일 때까지 대기

        val stats = world.stats
        val lv = params()
        cooldownLeft = lv.cooldown * stats.cooldownMultiplier

        val p = world.player.position
        // 가까운 순서로 정렬 (발사할 때만, 화면 안 적 수만큼)
        onScreen.sort { a, b -> a.position.dst2(p).compareTo(b.position.dst2(p)) }
        for (i in 0 until lv.count) {
            // 적보다 발사 수가 많으면 가까운 적부터 다시 지정
            val target = onScreen[i % onScreen.size]
            var dx = target.position.x - p.x
            var dy = target.position.y - p.y
            val d = sqrt(dx * dx + dy * dy)
            if (d > 0.0001f) {
                dx /= d
                dy /= d
            } else {
                dx = world.player.lastMoveDir.x
                dy = world.player.lastMoveDir.y
            }
            val projectile = world.fireProjectile(
                style = Projectile.Style.Orb,
                x = p.x,
                y = p.y,
                dirX = dx,
                dirY = dy,
                speed = data.projectileSpeed * stats.projectileSpeedMultiplier,
                lifetime = data.lifetime,
                damage = lv.damage * stats.damageMultiplier,
                maxHits = 1,
                knockback = data.knockback,
                hitRadius = data.hitRadius,
            )
            projectile.setHoming(target, data.turnRateDeg)
            configure(projectile, world)
        }
    }
}
