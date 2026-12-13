package com.projectm.weapons

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.game.GameWorld

/**
 * 자동으로 공격하는 무기 (명세서 5.1). 레벨 1~5.
 * 진화 무기(5.4)는 원래 무기의 [id] 와 칸을 그대로 쓰고, 최대 레벨로 시작해 더 오르지 않는다.
 */
abstract class Weapon(val id: WeaponId, initialLevel: Int = 1) {

    var level = initialLevel
        private set

    abstract val maxLevel: Int

    /** 진화 무기면 true */
    open val isEvolved: Boolean get() = false

    val isMaxLevel: Boolean get() = level >= maxLevel

    fun levelUp() {
        if (!isMaxLevel) level++
    }

    /** 쿨타임마다 자동 발사한다. Playing 상태에서만 불린다. */
    abstract fun update(dt: Float, world: GameWorld)

    /** 적 아래에 그리는 것 (오라 범위 등). [shapes]는 Filled 모드 */
    open fun drawUnder(shapes: ShapeRenderer, world: GameWorld) = Unit

    /** 캐릭터 위에 그리는 것 (베기 이펙트 등). [shapes]는 Filled 모드 */
    open fun drawOver(shapes: ShapeRenderer, world: GameWorld) = Unit

    companion object {
        fun create(id: WeaponId, data: WeaponData): Weapon = when (id) {
            WeaponId.Dagger -> Dagger(data.dagger)
            WeaponId.Slash -> Slash(data.slash)
            WeaponId.Aura -> Aura(data.aura)
            WeaponId.HomingOrb -> HomingOrb(data.homingOrb)
        }

        /** [id] 무기의 진화 무기 */
        fun createEvolved(id: WeaponId, data: WeaponData): Weapon = when (id) {
            WeaponId.Dagger -> StormDagger(data.dagger, data.stormDagger)
            WeaponId.Slash -> MoonSlash(data.slash, data.moonSlash)
            WeaponId.Aura -> Sanctuary(data.aura, data.sanctuary)
            WeaponId.HomingOrb -> MeteorOrb(data.homingOrb, data.meteorOrb)
        }
    }
}
