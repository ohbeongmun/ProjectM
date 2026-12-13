package com.projectm.progression

import com.projectm.data.BalanceData
import com.projectm.data.PassiveData
import com.projectm.data.PassiveId
import com.projectm.meta.UpgradeBonuses
import kotlin.math.max

/**
 * 플레이어 최종 능력치 (명세서 4.1 합산 규칙).
 * - 퍼센트 보너스는 같은 능력치끼리 더한 뒤 곱한다: 공격력 = 무기 피해 × (기본 + 패시브% + 영구 강화%)
 * - 쿨타임 = 무기 쿨타임 × (기본 − 패시브% − 영구 강화%), 최소 배율 minCooldownMultiplier
 * - 이동 속도·획득 범위 = 기본 × (1 + 영구 강화%), 최대 체력·방어력 = 기본 + 영구 강화 (10.2)
 * - 레벨업·판 시작 때 [recalculate] 로 다시 계산한다. 영구 강화 [upgrades] 는 판 시작 때 정해진다.
 */
class PlayerStats(
    private val balance: BalanceData,
    private val passives: PassiveData,
    private val upgrades: UpgradeBonuses,
) {

    private val base = balance.player

    var maxHp = base.maxHp
        private set
    var moveSpeed = base.moveSpeed
        private set
    var armor = base.armor
        private set
    var pickupRange = base.pickupRange
        private set

    var damageMultiplier = base.attackMultiplier
        private set
    var cooldownMultiplier = base.cooldownMultiplier
        private set
    var areaMultiplier = base.areaMultiplier
        private set
    var projectileSpeedMultiplier = base.projectileSpeedMultiplier
        private set

    fun recalculate(inventory: Inventory) {
        var attack = upgrades.attack
        var cooldown = upgrades.cooldown
        var area = 0f
        var projectileSpeed = 0f
        for (id in PassiveId.entries) {
            val level = inventory.passiveLevel(id)
            if (level <= 0) continue
            val info = passives[id]
            val bonus = info.perLevel * level
            when (info.stat) {
                PassiveData.Stat.Attack -> attack += bonus
                PassiveData.Stat.Cooldown -> cooldown += bonus
                PassiveData.Stat.Area -> area += bonus
                PassiveData.Stat.ProjectileSpeed -> projectileSpeed += bonus
            }
        }
        damageMultiplier = base.attackMultiplier + attack
        cooldownMultiplier = max(balance.minCooldownMultiplier, base.cooldownMultiplier - cooldown)
        areaMultiplier = base.areaMultiplier + area
        projectileSpeedMultiplier = base.projectileSpeedMultiplier + projectileSpeed

        maxHp = base.maxHp + upgrades.maxHp
        moveSpeed = base.moveSpeed * (1f + upgrades.moveSpeed)
        armor = base.armor + upgrades.armor
        pickupRange = base.pickupRange * (1f + upgrades.pickupRange)
    }
}
