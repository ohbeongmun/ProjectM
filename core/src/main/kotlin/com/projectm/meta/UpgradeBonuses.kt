package com.projectm.meta

/**
 * 판을 시작할 때의 영구 강화 효과 (명세서 10.2). 판 중에는 바뀌지 않는다.
 * - attack·cooldown: 패시브와 더해지는 비율 (4.1 합산 규칙)
 * - moveSpeed·pickupRange: 기본값에 곱하는 비율 (0.15 = +15%)
 * - maxHp·armor: 그대로 더하는 값
 */
class UpgradeBonuses(
    val attack: Float = 0f,
    val maxHp: Float = 0f,
    val armor: Float = 0f,
    val moveSpeed: Float = 0f,
    val cooldown: Float = 0f,
    val pickupRange: Float = 0f,
)
