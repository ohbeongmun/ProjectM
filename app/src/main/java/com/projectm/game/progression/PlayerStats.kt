package com.projectm.game.progression

import com.projectm.config.GameConfig

/**
 * 플레이어 최종 능력치 (명세서 7.1 합산 규칙, libGDX판에서 옮김).
 * - 퍼센트 보너스는 같은 능력치끼리 더한 뒤 곱한다: 공격력 = 무기 피해 × (1 + 패시브%)
 * - 쿨타임 = 무기 쿨타임 × (1 − 패시브%), 최소 배율 MIN_COOLDOWN_MULTIPLIER
 * - 레벨업·판 시작 때 [recalculate] 로 다시 계산한다
 * C2: 패시브가 아직 없어 기본값 그대로. 패시브 4종은 C3 에서 더한다.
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

    fun recalculate() {
        val attack = 0f
        val cooldown = 0f
        val area = 0f
        val projectileSpeed = 0f
        damageMultiplier = GameConfig.PLAYER_ATTACK_MULTIPLIER + attack
        cooldownMultiplier = maxOf(GameConfig.MIN_COOLDOWN_MULTIPLIER, GameConfig.PLAYER_COOLDOWN_MULTIPLIER - cooldown)
        areaMultiplier = GameConfig.PLAYER_AREA_MULTIPLIER + area
        projectileSpeedMultiplier = GameConfig.PLAYER_PROJECTILE_SPEED_MULTIPLIER + projectileSpeed
    }
}
