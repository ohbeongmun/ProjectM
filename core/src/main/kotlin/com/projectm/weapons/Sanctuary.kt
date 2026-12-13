package com.projectm.weapons

import com.projectm.data.WeaponData
import com.projectm.game.GameWorld

/**
 * 성역 (명세서 5.4): 오라 진화. 반경 = Lv5 오라 반경 × radiusMultiplier(2), 범위 안 적 이동 속도 −slow(30%).
 * 감속은 매 프레임 범위 안 적에게 짧게 다시 걸어서, 범위를 벗어나면 곧 풀린다.
 */
class Sanctuary(
    data: WeaponData.Aura,
    private val evolved: WeaponData.Sanctuary,
) : Aura(data, data.levels.size) {

    override val isEvolved: Boolean get() = true

    override val baseDamage: Float get() = evolved.damage
    override val baseTick: Float get() = evolved.tick
    override val baseRadius: Float get() = data.levels[data.levels.size - 1].radius * evolved.radiusMultiplier

    override fun update(dt: Float, world: GameWorld) {
        val p = world.player.position
        val radius = radius(world)
        val multiplier = 1f - evolved.slow
        world.queryEnemies(p.x, p.y, radius + world.maxEnemyRadius, nearby)
        for (i in 0 until nearby.size) {
            val e = nearby[i]
            if (!e.alive) continue
            val reach = radius + e.radius
            if (e.position.dst2(p) <= reach * reach) e.applySlow(multiplier, SLOW_REFRESH)
        }
        super.update(dt, world)
    }

    private companion object {
        /** 감속을 다시 걸어 주는 시간. 범위를 벗어나면 이 시간 뒤 풀린다 */
        const val SLOW_REFRESH = 0.1f
    }
}
