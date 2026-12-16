package com.projectm.game.progression

import com.projectm.game.weapons.WeaponId

/**
 * 레벨업 카드 한 장 (명세서 9.2). C2 는 무기 레벨업·새 무기·체력 회복 3종.
 * 패시브·진화 카드는 C3 에서 종류를 더한다.
 */
class LevelUpChoice private constructor(
    val kind: Kind,
    val weapon: WeaponId?,
    /** 지금 레벨 (새 무기는 0) */
    val fromLevel: Int,
    val toLevel: Int,
) {
    enum class Kind { WeaponUp, NewWeapon, Heal }

    companion object {
        fun weaponUp(id: WeaponId, from: Int) = LevelUpChoice(Kind.WeaponUp, id, from, from + 1)
        fun newWeapon(id: WeaponId) = LevelUpChoice(Kind.NewWeapon, id, 0, 1)
        fun heal() = LevelUpChoice(Kind.Heal, null, 0, 0)
    }
}
