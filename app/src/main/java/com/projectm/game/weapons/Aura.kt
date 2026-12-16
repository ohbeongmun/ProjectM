package com.projectm.game.weapons

import com.projectm.config.GameConfig
import com.projectm.game.World
import com.projectm.game.entities.Enemy

/**
 * 오라 (명세서 8.2): 범위형. 캐릭터 중심 반경 radius 원, tick 초마다 안의 모든 적에게 피해.
 * 범위 배율은 반경에, 쿨타임 배율은 틱 간격에 적용한다.
 */
class Aura(initialLevel: Int = 1) : Weapon(WeaponId.Aura, initialLevel) {

    override val maxLevel: Int get() = GameConfig.AURA_LEVELS.size

    private var tickLeft = 0f
    private val nearby = ArrayList<Enemy>(32)

    /** 지금 반경 (그리기에도 쓴다) */
    fun radius(world: World): Float = GameConfig.AURA_LEVELS[level - 1].radius * world.stats.areaMultiplier

    override fun update(dt: Float, world: World) {
        tickLeft -= dt
        if (tickLeft > 0f) return

        val stats = world.stats
        val lv = GameConfig.AURA_LEVELS[level - 1]
        tickLeft = (tickLeft + lv.tick * stats.cooldownMultiplier).coerceAtLeast(0f)

        val p = world.player.position
        val radius = radius(world)
        val damage = lv.damage * stats.damageMultiplier
        world.queryEnemies(p.x, p.y, radius + world.maxEnemyRadius(), nearby)
        for (i in nearby.indices) {
            val e = nearby[i]
            if (!e.alive) continue
            val reach = radius + e.radius
            if (e.position.dst2(p) > reach * reach) continue
            world.hitEnemy(e, damage, 0f, 0f, GameConfig.AURA_KNOCKBACK)
        }
    }
}
