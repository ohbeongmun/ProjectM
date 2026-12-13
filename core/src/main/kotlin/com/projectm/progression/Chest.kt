package com.projectm.progression

import com.badlogic.gdx.math.RandomXS128
import com.projectm.weapons.Weapon

/**
 * 보물상자 보상 1개 고르기 (명세서 5.5). 우선순위:
 * 1. 진화 조건을 만족한 무기가 있으면 진화 (여러 개면 무작위 1개)
 * 2. 없으면 보유 무기·패시브 중 최대 레벨이 아닌 것 하나를 무작위로 +1레벨
 * 3. 모두 최대면 소울 (balance.json chest.fallbackSouls)
 * 상자를 열 때만 불리므로 목록을 새로 만들어도 괜찮다.
 */
class Chest(private val random: RandomXS128) {

    private val evolvable = ArrayList<Weapon>(4)

    fun roll(inventory: Inventory): LevelUpChoice {
        inventory.evolvable(evolvable)
        if (evolvable.isNotEmpty()) {
            val w = evolvable[random.nextInt(evolvable.size)]
            return LevelUpChoice.evolve(w.id, w.level)
        }

        val upgrades = ArrayList<LevelUpChoice>()
        for (i in 0 until inventory.weapons.size) {
            val w = inventory.weapons[i]
            if (!w.isMaxLevel) upgrades.add(LevelUpChoice.weaponUp(w.id, w.level))
        }
        for (i in 0 until inventory.passiveOrder.size) {
            val id = inventory.passiveOrder[i]
            val level = inventory.passiveLevel(id)
            if (level < inventory.passiveMaxLevel(id)) upgrades.add(LevelUpChoice.passiveUp(id, level))
        }
        if (upgrades.isNotEmpty()) return upgrades[random.nextInt(upgrades.size)]

        return LevelUpChoice.souls()
    }
}
