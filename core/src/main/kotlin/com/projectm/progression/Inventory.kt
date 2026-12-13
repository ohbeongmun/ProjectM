package com.projectm.progression

import com.badlogic.gdx.utils.Array
import com.projectm.data.PassiveData
import com.projectm.data.PassiveId
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.weapons.Weapon

/**
 * 보유 무기·패시브 (명세서 5.1). 무기와 패시브를 합쳐 [slotCount]칸.
 * 얻은 순서대로 보관한다 (일시정지 창 슬롯 표시용).
 */
class Inventory(
    val slotCount: Int,
    private val weaponData: WeaponData,
    private val passiveData: PassiveData,
) {
    val weapons = Array<Weapon>(true, slotCount)

    private val passiveLevels = IntArray(PassiveId.entries.size)
    /** 얻은 순서 */
    val passiveOrder = Array<PassiveId>(true, slotCount)

    val usedSlots: Int get() = weapons.size + passiveOrder.size
    val hasFreeSlot: Boolean get() = usedSlots < slotCount

    fun weapon(id: WeaponId): Weapon? {
        for (i in 0 until weapons.size) if (weapons[i].id == id) return weapons[i]
        return null
    }

    fun hasWeapon(id: WeaponId): Boolean = weapon(id) != null

    fun passiveLevel(id: PassiveId): Int = passiveLevels[id.ordinal]

    fun passiveMaxLevel(id: PassiveId): Int = passiveData[id].maxLevel

    fun addWeapon(id: WeaponId) {
        if (hasWeapon(id) || !hasFreeSlot) return
        weapons.add(Weapon.create(id, weaponData))
    }

    fun levelUpWeapon(id: WeaponId) {
        weapon(id)?.levelUp()
    }

    /** 진화 조건: 무기 최대 레벨 + 짝 패시브 보유 (레벨 무관, 명세서 5.4) */
    fun canEvolve(weapon: Weapon): Boolean =
        !weapon.isEvolved && weapon.isMaxLevel && passiveLevel(weaponData.info(weapon.id).pairPassive) > 0

    /** 진화 가능한 무기들을 [out] 에 넣는다 */
    fun evolvable(out: MutableList<Weapon>) {
        out.clear()
        for (i in 0 until weapons.size) if (canEvolve(weapons[i])) out.add(weapons[i])
    }

    /** 같은 칸에서 진화 무기로 바꾼다 */
    fun evolve(id: WeaponId) {
        for (i in 0 until weapons.size) {
            val w = weapons[i]
            if (w.id == id && canEvolve(w)) {
                weapons[i] = Weapon.createEvolved(id, weaponData)
                return
            }
        }
    }

    fun addPassive(id: PassiveId) {
        if (passiveLevel(id) > 0 || !hasFreeSlot) return
        passiveLevels[id.ordinal] = 1
        passiveOrder.add(id)
    }

    fun levelUpPassive(id: PassiveId) {
        val level = passiveLevel(id)
        if (level in 1 until passiveMaxLevel(id)) passiveLevels[id.ordinal] = level + 1
    }
}
