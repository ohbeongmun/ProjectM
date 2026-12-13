package com.projectm.telegraph

import com.badlogic.gdx.math.MathUtils

/**
 * 발사 전 발광 (명세서 9장): 대상 그림을 흰색 쪽으로 밝게 깜빡인다.
 * [glow] (0~1)를 대상의 그리기에 넘겨 흰색과 섞는다.
 */
class ChargeTelegraph {

    private var timeLeft = 0f
    private var elapsed = 0f

    val isActive: Boolean get() = timeLeft > 0f

    /** 0 = 원래 색, 1 = 흰색 */
    val glow: Float
        get() = if (!isActive) 0f else MIN_GLOW + (MAX_GLOW - MIN_GLOW) * (0.5f + 0.5f * MathUtils.sin(elapsed * PULSE_SPEED))

    fun start(time: Float) {
        timeLeft = time
        elapsed = 0f
    }

    fun update(dt: Float) {
        if (timeLeft <= 0f) return
        timeLeft -= dt
        elapsed += dt
    }

    fun stop() {
        timeLeft = 0f
    }

    private companion object {
        const val MIN_GLOW = 0.3f
        const val MAX_GLOW = 0.85f
        /** 초당 깜빡임 속도 (라디안). 0.5초에 약 3번 */
        const val PULSE_SPEED = 38f
    }
}
