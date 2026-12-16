package com.projectm.game.progression

import com.projectm.config.GameConfig

/** 레벨과 경험치 (명세서 9.1). 레벨 n → n+1 필요 경험치 = EXP_START + EXP_STEP × (n − 1) */
class Experience {

    var level = 1
        private set
    var exp = 0
        private set

    val required: Int get() = GameConfig.EXP_START + GameConfig.EXP_STEP * (level - 1)

    /** 다음 레벨까지 진행도 0~1 (HUD 경험치 바) */
    val progress: Float get() = if (required <= 0) 1f else (exp.toFloat() / required).coerceIn(0f, 1f)

    /** 경험치를 더하고, 오른 레벨 수를 돌려준다 (한 번에 여러 레벨 가능) */
    fun add(amount: Int): Int {
        exp += amount
        var gained = 0
        while (required > 0 && exp >= required) {
            exp -= required
            level++
            gained++
        }
        return gained
    }
}
