package com.projectm.game.progression

import com.projectm.game.weapons.WeaponId

/**
 * 레벨업 카드 한 장 (명세서 9.2), 또는 보물상자 보상 (8.5).
 * 진화 카드는 이 커밋 뒤의 진화 커밋에서 종류를 더한다.
 */
class LevelUpChoice private constructor(
    val kind: Kind,
    val weapon: WeaponId?,
    val passive: PassiveId?,
    /** 지금 레벨 (새 항목은 0) */
    val fromLevel: Int,
    val toLevel: Int,
) {
    enum class Kind { WeaponUp, PassiveUp, NewWeapon, NewPassive, Heal }

    companion object {
        fun weaponUp(id: WeaponId, from: Int) = LevelUpChoice(Kind.WeaponUp, id, null, from, from + 1)
        fun passiveUp(id: PassiveId, from: Int) = LevelUpChoice(Kind.PassiveUp, null, id, from, from + 1)
        fun newWeapon(id: WeaponId) = LevelUpChoice(Kind.NewWeapon, id, null, 0, 1)
        fun newPassive(id: PassiveId) = LevelUpChoice(Kind.NewPassive, null, id, 0, 1)
        fun heal() = LevelUpChoice(Kind.Heal, null, null, 0, 0)
    }
}
