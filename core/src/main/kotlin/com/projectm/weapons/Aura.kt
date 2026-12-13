package com.projectm.weapons

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.Array
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld

/**
 * 오라 (명세서 5.2): 범위형. 캐릭터 중심 반경 radius 원, tick 초마다 안의 모든 적에게 피해.
 * 범위 배율은 반경에, 쿨타임 배율은 틱 간격에 적용한다. 진화 무기 [Sanctuary] 가 이어받는다.
 */
open class Aura(
    protected val data: WeaponData.Aura,
    initialLevel: Int = 1,
) : Weapon(WeaponId.Aura, initialLevel) {

    override val maxLevel: Int get() = data.levels.size

    private var tickLeft = 0f
    protected val nearby = Array<Enemy>(false, 32)

    protected open val baseDamage: Float get() = data.levels[level - 1].damage
    protected open val baseTick: Float get() = data.levels[level - 1].tick
    protected open val baseRadius: Float get() = data.levels[level - 1].radius
    protected open val fillColor: Color get() = FILL

    override fun update(dt: Float, world: GameWorld) {
        tickLeft -= dt
        if (tickLeft > 0f) return

        val stats = world.stats
        tickLeft = (tickLeft + baseTick * stats.cooldownMultiplier).coerceAtLeast(0f)

        val p = world.player.position
        val radius = radius(world)
        val damage = baseDamage * stats.damageMultiplier
        world.queryEnemies(p.x, p.y, radius + world.maxEnemyRadius, nearby)
        for (i in 0 until nearby.size) {
            val e = nearby[i]
            if (!e.alive) continue
            val reach = radius + e.radius
            if (e.position.dst2(p) > reach * reach) continue
            world.hitEnemy(e, damage, 0f, 0f, data.knockback)
        }
    }

    protected fun radius(world: GameWorld): Float = baseRadius * world.stats.areaMultiplier

    override fun drawUnder(shapes: ShapeRenderer, world: GameWorld) {
        val p = world.player.position
        shapes.color = fillColor
        shapes.circle(p.x, p.y, radius(world), 40)
    }

    private companion object {
        // 반투명 노란 원, 항상 표시 (명세서 13장)
        val FILL = Color(1f, 0.9f, 0.3f, 0.16f)
    }
}
