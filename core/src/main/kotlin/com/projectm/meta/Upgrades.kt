package com.projectm.meta

import com.projectm.data.UpgradeData
import com.projectm.data.UpgradeId

/**
 * 영구 강화 구매 규칙 (명세서 10.2).
 * - 비용은 모든 강화 공통: 다음 단계의 costs 값
 * - 소울이 부족하거나 최대 단계면 살 수 없다. 초기화(환불) 없음
 * 사고 나면 [save] 로 바로 저장한다.
 */
class Upgrades(
    val data: UpgradeData,
    private val saveData: SaveData,
    private val save: () -> Unit,
) {
    fun level(id: UpgradeId): Int = saveData.upgradeLevel(id)

    fun isMaxLevel(id: UpgradeId): Boolean = level(id) >= data.maxLevel

    /** 다음 단계 비용. 최대 단계면 0 */
    fun nextCost(id: UpgradeId): Int = if (isMaxLevel(id)) 0 else data.costs[level(id)]

    fun canBuy(id: UpgradeId): Boolean = !isMaxLevel(id) && saveData.souls >= nextCost(id)

    /** 사면 true */
    fun buy(id: UpgradeId): Boolean {
        if (!canBuy(id)) return false
        saveData.souls -= nextCost(id)
        saveData.upgradeLevels[id.ordinal]++
        save()
        return true
    }

    /** 단계 [level] 에서의 누적 효과 (0.15 = 15%, 또는 더하는 값) */
    fun totalAt(id: UpgradeId, level: Int): Float = data[id].perLevel * level

    /** 지금 단계의 강화 효과를 한 판 동안 쓸 값으로 */
    fun bonuses(): UpgradeBonuses = UpgradeBonuses(
        attack = totalAt(UpgradeId.Attack, level(UpgradeId.Attack)),
        maxHp = totalAt(UpgradeId.MaxHp, level(UpgradeId.MaxHp)),
        armor = totalAt(UpgradeId.Armor, level(UpgradeId.Armor)),
        moveSpeed = totalAt(UpgradeId.MoveSpeed, level(UpgradeId.MoveSpeed)),
        cooldown = totalAt(UpgradeId.Cooldown, level(UpgradeId.Cooldown)),
        pickupRange = totalAt(UpgradeId.PickupRange, level(UpgradeId.PickupRange)),
    )
}
