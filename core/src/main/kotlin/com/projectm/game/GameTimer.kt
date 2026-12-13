package com.projectm.game

/** 판의 생존 시간 (초). Playing 상태에서만 흐른다. */
class GameTimer {

    var elapsed = 0f
        private set

    fun update(dt: Float) {
        elapsed += dt
    }

    /** 테스트용 시간 건너뛰기 (테스트 영역 "시간 +1분"·PC 개발 키 T) */
    fun skip(seconds: Float) {
        elapsed += seconds
    }

    val wholeSeconds: Int get() = elapsed.toInt()
}
