package com.projectm.game.progression

import com.projectm.config.GameConfig
import com.projectm.game.weapons.Weapon
import com.projectm.game.weapons.WeaponId

/**
 * 보유 무기 (명세서 8.1). 무기와 패시브를 합쳐 [GameConfig.SLOT_COUNT] 칸.
 * 얻은 순서대로 보관한다. 패시브는 C3 에서 더한다.
 */
class Inventory {

    val weapons = ArrayList<Weapon>(GameConfig.SLOT_COUNT)

    val usedSlots: Int get() = weapons.size
    val hasFreeSlot: Boolean get() = usedSlots < GameConfig.SLOT_COUNT

    fun weapon(id: WeaponId): Weapon? {
        for (i in weapons.indices) if (weapons[i].id == id) return weapons[i]
        return null
    }

    fun hasWeapon(id: WeaponId): Boolean = weapon(id) != null

    fun addWeapon(id: WeaponId) {
        if (hasWeapon(id) || !hasFreeSlot) return
        weapons.add(Weapon.create(id))
    }

    fun levelUpWeapon(id: WeaponId) {
        weapon(id)?.levelUp()
    }
}
