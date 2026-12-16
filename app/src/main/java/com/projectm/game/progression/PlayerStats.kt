package com.projectm.game.progression

import com.projectm.config.GameConfig

/**
 * 플레이어 최종 능력치 (명세서 7.1 합산 규칙, libGDX판에서 옮김).
 * - 퍼센트 보너스는 같은 능력치끼리 더한 뒤 곱한다: 공격력 = 무기 피해 × (1 + 패시브%)
 * - 쿨타임 = 무기 쿨타임 × (1 − 패시브%), 최소 배율 MIN_COOLDOWN_MULTIPLIER
 * - 레벨업·판 시작 때 [recalculate] 로 다시 계산한다
 */
class PlayerStats {

    var maxHp = GameConfig.PLAYER_MAX_HP
        private set
    var moveSpeed = GameConfig.PLAYER_MOVE_SPEED
        private set
    var armor = GameConfig.PLAYER_ARMOR
        private set
    var pickupRange = GameConfig.PLAYER_PICKUP_RANGE
        private set

    var damageMultiplier = GameConfig.PLAYER_ATTACK_MULTIPLIER
        private set
    var cooldownMultiplier = GameConfig.PLAYER_COOLDOWN_MULTIPLIER
        private set
    var areaMultiplier = GameConfig.PLAYER_AREA_MULTIPLIER
        private set
    var projectileSpeedMultiplier = GameConfig.PLAYER_PROJECTILE_SPEED_MULTIPLIER
        private set

    fun recalculate(inventory: Inventory) {
        var attack = 0f
        var cooldown = 0f
        var area = 0f
        var projectileSpeed = 0f
        for (id in PassiveId.entries) {
            val level = inventory.passiveLevel(id)
            if (level <= 0) continue
            val bonus = id.spec.perLevel * level
            when (id.spec.stat) {
                GameConfig.PassiveStat.Attack -> attack += bonus
                GameConfig.PassiveStat.Cooldown -> cooldown += bonus
                GameConfig.PassiveStat.Area -> area += bonus
                GameConfig.PassiveStat.ProjectileSpeed -> projectileSpeed += bonus
            }
        }
        damageMultiplier = GameConfig.PLAYER_ATTACK_MULTIPLIER + attack
        cooldownMultiplier = maxOf(GameConfig.MIN_COOLDOWN_MULTIPLIER, GameConfig.PLAYER_COOLDOWN_MULTIPLIER - cooldown)
        areaMultiplier = GameConfig.PLAYER_AREA_MULTIPLIER + area
        projectileSpeedMultiplier = GameConfig.PLAYER_PROJECTILE_SPEED_MULTIPLIER + projectileSpeed
    }
}
