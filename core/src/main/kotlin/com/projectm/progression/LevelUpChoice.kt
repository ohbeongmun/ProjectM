package com.projectm.progression

import com.projectm.data.PassiveId
import com.projectm.data.WeaponId

/** 레벨업 카드 한 장 (명세서 6.2), 또는 보물상자 보상 (5.5). */
class LevelUpChoice private constructor(
    val kind: Kind,
    val weapon: WeaponId?,
    val passive: PassiveId?,
    /** 지금 레벨 (신규는 0) */
    val fromLevel: Int,
    val toLevel: Int,
) {
    enum class Kind { Evolve, WeaponUp, PassiveUp, NewWeapon, NewPassive, Heal, Souls }

    companion object {
        fun evolve(id: WeaponId, level: Int) = LevelUpChoice(Kind.Evolve, id, null, level, level)
        fun weaponUp(id: WeaponId, from: Int) = LevelUpChoice(Kind.WeaponUp, id, null, from, from + 1)
        fun passiveUp(id: PassiveId, from: Int) = LevelUpChoice(Kind.PassiveUp, null, id, from, from + 1)
        fun newWeapon(id: WeaponId) = LevelUpChoice(Kind.NewWeapon, id, null, 0, 1)
        fun newPassive(id: PassiveId) = LevelUpChoice(Kind.NewPassive, null, id, 0, 1)
        fun heal() = LevelUpChoice(Kind.Heal, null, null, 0, 0)
        fun souls() = LevelUpChoice(Kind.Souls, null, null, 0, 0)
    }
}
