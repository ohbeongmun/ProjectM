package com.projectm.game.progression

import com.projectm.config.GameConfig
import com.projectm.game.weapons.Weapon
import com.projectm.game.weapons.WeaponId

/**
 * 보유 무기·패시브 (명세서 8.1). 무기와 패시브를 합쳐 [GameConfig.SLOT_COUNT] 칸.
 * 얻은 순서대로 보관한다 (일시정지 창 슬롯 표시용).
 */
class Inventory {

    val weapons = ArrayList<Weapon>(GameConfig.SLOT_COUNT)

    private val passiveLevels = IntArray(PassiveId.entries.size)
    /** 얻은 순서 */
    val passiveOrder = ArrayList<PassiveId>(GameConfig.SLOT_COUNT)

    val usedSlots: Int get() = weapons.size + passiveOrder.size
    val hasFreeSlot: Boolean get() = usedSlots < GameConfig.SLOT_COUNT

    fun weapon(id: WeaponId): Weapon? {
        for (i in weapons.indices) if (weapons[i].id == id) return weapons[i]
        return null
    }

    fun hasWeapon(id: WeaponId): Boolean = weapon(id) != null

    fun passiveLevel(id: PassiveId): Int = passiveLevels[id.ordinal]

    fun addWeapon(id: WeaponId) {
        if (hasWeapon(id) || !hasFreeSlot) return
        weapons.add(Weapon.create(id))
    }

    fun levelUpWeapon(id: WeaponId) {
        weapon(id)?.levelUp()
    }

    fun addPassive(id: PassiveId) {
        if (passiveLevel(id) > 0 || !hasFreeSlot) return
        passiveLevels[id.ordinal] = 1
        passiveOrder.add(id)
    }

    fun levelUpPassive(id: PassiveId) {
        val level = passiveLevel(id)
        if (level in 1 until id.spec.maxLevel) passiveLevels[id.ordinal] = level + 1
    }
}
