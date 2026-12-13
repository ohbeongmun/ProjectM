package com.projectm.progression

import com.badlogic.gdx.math.RandomXS128
import com.projectm.data.BalanceData
import com.projectm.data.PassiveId
import com.projectm.data.WeaponId
import com.projectm.weapons.Weapon

/**
 * 레벨업 카드 3장 고르기 (명세서 6.2).
 * 1. 진화 조건을 만족한 무기가 있으면 진화 1칸 (확정). 여러 개면 무작위 1개
 * 2. 최대 레벨이 아닌 보유 항목이 있으면 그 레벨업 1칸 (최소 1개 보장)
 * 3. 남은 칸은 가중치 무작위, 같은 후보는 겹치지 않음
 * - 후보가 3개보다 적으면 있는 만큼, 하나도 없으면 "체력 회복" / "소울" 두 장
 * 레벨업 때만 불리므로 목록을 새로 만들어도 괜찮다.
 */
class LevelUp(private val weights: BalanceData.LevelUpWeights, private val random: RandomXS128) {

    private class Candidate(val choice: LevelUpChoice, val weight: Float, val owned: Boolean)

    private val evolvable = ArrayList<Weapon>(4)

    fun roll(inventory: Inventory): List<LevelUpChoice> {
        val result = ArrayList<LevelUpChoice>(CARD_COUNT)
        // 1. 진화 확정 1칸
        inventory.evolvable(evolvable)
        if (evolvable.isNotEmpty()) {
            val w = evolvable[random.nextInt(evolvable.size)]
            result.add(LevelUpChoice.evolve(w.id, w.level))
        }

        val candidates = ArrayList<Candidate>()
        // 보유 항목 레벨업
        for (i in 0 until inventory.weapons.size) {
            val w = inventory.weapons[i]
            if (!w.isMaxLevel) candidates.add(Candidate(LevelUpChoice.weaponUp(w.id, w.level), weights.ownedWeapon, true))
        }
        for (i in 0 until inventory.passiveOrder.size) {
            val id = inventory.passiveOrder[i]
            val level = inventory.passiveLevel(id)
            if (level < inventory.passiveMaxLevel(id)) {
                candidates.add(Candidate(LevelUpChoice.passiveUp(id, level), weights.ownedPassive, true))
            }
        }
        // 새 항목 (빈 슬롯이 있을 때만)
        if (inventory.hasFreeSlot) {
            for (id in WeaponId.entries) {
                if (!inventory.hasWeapon(id)) candidates.add(Candidate(LevelUpChoice.newWeapon(id), weights.newWeapon, false))
            }
            for (id in PassiveId.entries) {
                if (inventory.passiveLevel(id) == 0) {
                    candidates.add(Candidate(LevelUpChoice.newPassive(id), weights.newPassive, false))
                }
            }
        }

        // 2. 보유 항목 레벨업 최소 1개
        val owned = candidates.filter { it.owned }
        if (owned.isNotEmpty()) {
            val pick = owned[random.nextInt(owned.size)]
            result.add(pick.choice)
            candidates.remove(pick)
        }
        // 3. 가중치 무작위
        while (result.size < CARD_COUNT && candidates.isNotEmpty()) {
            val pick = weightedPick(candidates) ?: break
            result.add(pick.choice)
            candidates.remove(pick)
        }

        if (result.isEmpty()) {
            result.add(LevelUpChoice.heal())
            result.add(LevelUpChoice.souls())
            return result
        }
        // 확정 칸이 늘 첫 자리에 오지 않도록 섞는다
        for (i in result.size - 1 downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = result[i]
            result[i] = result[j]
            result[j] = tmp
        }
        return result
    }

    private fun weightedPick(candidates: List<Candidate>): Candidate? {
        var total = 0f
        for (c in candidates) total += c.weight.coerceAtLeast(0f)
        if (total <= 0f) return candidates.firstOrNull()
        var r = random.nextFloat() * total
        for (c in candidates) {
            r -= c.weight.coerceAtLeast(0f)
            if (r <= 0f) return c
        }
        return candidates.last()
    }

    private companion object {
        const val CARD_COUNT = 3
    }
}
