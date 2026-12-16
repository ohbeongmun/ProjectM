package com.projectm.game.progression

import com.projectm.config.GameConfig
import com.projectm.game.weapons.WeaponId
import kotlin.random.Random

/**
 * 레벨업 카드 3장 고르기 (명세서 9.2).
 * 1. 최대 레벨이 아닌 보유 무기·패시브가 있으면 그 레벨업 1칸 (최소 1개 보장)
 * 2. 남은 칸은 가중치 무작위, 같은 후보는 겹치지 않음 (보유 3 : 새 항목 2)
 * 3. 후보가 3개보다 적으면 있는 만큼, 하나도 없으면 "체력 회복" 한 장
 * 레벨업 때만 불리므로 목록을 새로 만들어도 괜찮다 (매 프레임이 아님).
 */
class LevelUp(private val random: Random) {

    private class Candidate(val choice: LevelUpChoice, val weight: Float, val owned: Boolean)

    fun roll(inventory: Inventory): List<LevelUpChoice> {
        val result = ArrayList<LevelUpChoice>(GameConfig.LEVEL_UP_CARD_COUNT)
        val candidates = ArrayList<Candidate>()

        // 보유 무기 레벨업
        for (i in inventory.weapons.indices) {
            val w = inventory.weapons[i]
            if (!w.isMaxLevel) {
                candidates.add(Candidate(LevelUpChoice.weaponUp(w.id, w.level), GameConfig.WEIGHT_OWNED_WEAPON, true))
            }
        }
        // 보유 패시브 레벨업
        for (i in inventory.passiveOrder.indices) {
            val id = inventory.passiveOrder[i]
            val level = inventory.passiveLevel(id)
            if (level < id.spec.maxLevel) {
                candidates.add(Candidate(LevelUpChoice.passiveUp(id, level), GameConfig.WEIGHT_OWNED_PASSIVE, true))
            }
        }
        // 새 항목 (빈 슬롯이 있을 때만)
        if (inventory.hasFreeSlot) {
            for (id in WeaponId.entries) {
                if (!inventory.hasWeapon(id)) {
                    candidates.add(Candidate(LevelUpChoice.newWeapon(id), GameConfig.WEIGHT_NEW_WEAPON, false))
                }
            }
            for (id in PassiveId.entries) {
                if (inventory.passiveLevel(id) == 0) {
                    candidates.add(Candidate(LevelUpChoice.newPassive(id), GameConfig.WEIGHT_NEW_PASSIVE, false))
                }
            }
        }

        // 1. 보유 항목 레벨업 최소 1개
        val owned = candidates.filter { it.owned }
        if (owned.isNotEmpty()) {
            val pick = owned[random.nextInt(owned.size)]
            result.add(pick.choice)
            candidates.remove(pick)
        }
        // 2. 가중치 무작위
        while (result.size < GameConfig.LEVEL_UP_CARD_COUNT && candidates.isNotEmpty()) {
            val pick = weightedPick(candidates)
            result.add(pick.choice)
            candidates.remove(pick)
        }

        if (result.isEmpty()) {
            result.add(LevelUpChoice.heal())
            return result
        }
        // 보유 항목 카드가 늘 첫 자리에 오지 않도록 섞는다
        result.shuffle(random)
        return result
    }

    private fun weightedPick(candidates: List<Candidate>): Candidate {
        var total = 0f
        for (c in candidates) total += c.weight.coerceAtLeast(0f)
        if (total <= 0f) return candidates.first()
        var r = random.nextFloat() * total
        for (c in candidates) {
            r -= c.weight.coerceAtLeast(0f)
            if (r <= 0f) return c
        }
        return candidates.last()
    }
}
