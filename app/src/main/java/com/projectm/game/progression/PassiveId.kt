package com.projectm.game.progression

import com.projectm.config.GameConfig

/** 패시브 스킬 4종 (명세서 8.3). 수치는 GameConfig 에 있다 */
enum class PassiveId(val spec: GameConfig.PassiveSpec) {
    /** 공격력 +10% (짝: 베기) */
    Might(GameConfig.PASSIVE_MIGHT),
    /** 투사체 속도 +10% (짝: 단검) */
    Swiftness(GameConfig.PASSIVE_SWIFTNESS),
    /** 공격 범위 +10% (짝: 오라) */
    Expansion(GameConfig.PASSIVE_EXPANSION),
    /** 쿨타임 −8% (짝: 유도 구슬) */
    Haste(GameConfig.PASSIVE_HASTE),
}
