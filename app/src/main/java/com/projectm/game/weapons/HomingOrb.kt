package com.projectm.game.weapons

import com.projectm.config.GameConfig
import com.projectm.game.World
import com.projectm.game.entities.Enemy
import com.projectm.game.entities.Projectile
import kotlin.math.sqrt

/**
 * 유도 구슬 (명세서 8.2): 자동 타겟형.
 * 화면 안 가장 가까운 적부터 한 발씩 지정해 유도 투사체를 쏜다. 명중하면 소멸.
 * 화면 안에 적이 없으면 쏘지 않고, 적이 보이면 바로 쏜다.
 */
class HomingOrb(initialLevel: Int = 1) : Weapon(WeaponId.HomingOrb, initialLevel) {

    override val maxLevel: Int get() = GameConfig.ORB_LEVELS.size

    private var cooldownLeft = 0f
    private val onScreen = ArrayList<Enemy>(64)
    private var sortOriginX = 0f
    private var sortOriginY = 0f

    /** 정렬 기준(발사 위치에서 가까운 순). 람다를 매번 만들지 않도록 한 번만 만든다 */
    private val byDistance = Comparator<Enemy> { a, b ->
        a.position.dst2(sortOriginX, sortOriginY).compareTo(b.position.dst2(sortOriginX, sortOriginY))
    }

    override fun update(dt: Float, world: World) {
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return
        cooldownLeft = 0f

        world.enemiesOnScreen(onScreen)
        if (onScreen.isEmpty()) return // 적이 보일 때까지 대기

        val stats = world.stats
        val lv = GameConfig.ORB_LEVELS[level - 1]
        cooldownLeft = lv.cooldown * stats.cooldownMultiplier

        val p = world.player.position
        sortOriginX = p.x
        sortOriginY = p.y
        onScreen.sortWith(byDistance)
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
                speed = GameConfig.ORB_SPEED * stats.projectileSpeedMultiplier,
                lifetime = GameConfig.ORB_LIFETIME,
                damage = lv.damage * stats.damageMultiplier,
                maxHits = 1,
                knockback = GameConfig.ORB_KNOCKBACK,
                hitRadius = GameConfig.ORB_HIT_RADIUS,
            )
            projectile.setHoming(target, GameConfig.ORB_TURN_RATE_DEG)
        }
    }
}
