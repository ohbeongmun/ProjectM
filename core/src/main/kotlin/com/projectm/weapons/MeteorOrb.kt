package com.projectm.weapons

import com.projectm.data.WeaponData
import com.projectm.entities.Projectile
import com.projectm.game.GameWorld

/**
 * 유성 구슬 (명세서 5.4): 유도 구슬 진화. 동시 6발, 명중 시 반경 0.5u 폭발 (본 피해의 50%).
 * 폭발 반경에는 범위 배율을 적용한다 (5.1). 속도·회전·수명은 유도 구슬과 같다.
 */
class MeteorOrb(
    data: WeaponData.HomingOrb,
    private val evolved: WeaponData.MeteorOrb,
) : HomingOrb(data, data.levels.size) {

    override val isEvolved: Boolean get() = true

    override fun params(): WeaponData.OrbLevel = evolved.level

    override fun configure(projectile: Projectile, world: GameWorld) {
        projectile.setExplosion(evolved.explosionRadius * world.stats.areaMultiplier, evolved.explosionRatio)
    }
}
