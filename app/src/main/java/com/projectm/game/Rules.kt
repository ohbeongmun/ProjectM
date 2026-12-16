package com.projectm.game

/**
 * 승패 판정 (명세서 3.2, libGDX판에서 옮김).
 * - 프레임 끝에서 한 번만 판정한다
 * - 같은 프레임에 승리와 패배가 겹치면 승리
 * - 결과가 한 번 정해지면 이후의 승패 신호는 무시한다
 */
class Rules {

    enum class Outcome { Victory, Defeat }

    var outcome: Outcome? = null
        private set

    val isDecided: Boolean get() = outcome != null

    /** 승리 = 보스 처치(C3), 패배 = 체력 0 또는 보스 제한 시간 초과(C3). 같은 프레임이면 승리 우선 */
    fun evaluate(victory: Boolean, defeat: Boolean) {
        if (isDecided) return
        outcome = when {
            victory -> Outcome.Victory
            defeat -> Outcome.Defeat
            else -> null
        }
    }

    /** 일시정지 창의 "나가기" → 패배 (3.2) */
    fun forceDefeat() {
        if (!isDecided) outcome = Outcome.Defeat
    }
}
