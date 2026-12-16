package com.projectm.game.weapons

import com.projectm.game.World

/**
 * 자동으로 공격하는 무기 (명세서 8장). 레벨 1~5.
 * 진화 무기(8.4)는 C3 에서 이 클래스를 이어받아 더한다.
 */
abstract class Weapon(val id: WeaponId, initialLevel: Int = 1) {

    var level = initialLevel
        private set

    abstract val maxLevel: Int

    val isMaxLevel: Boolean get() = level >= maxLevel

    fun levelUp() {
        if (!isMaxLevel) level++
    }

    /** 쿨타임마다 자동 발사한다. Playing 단계에서만 불린다 */
    abstract fun update(dt: Float, world: World)

    companion object {
        fun create(id: WeaponId): Weapon = when (id) {
            WeaponId.Dagger -> Dagger()
            WeaponId.Slash -> Slash()
            WeaponId.Aura -> Aura()
            WeaponId.HomingOrb -> HomingOrb()
        }
    }
}
