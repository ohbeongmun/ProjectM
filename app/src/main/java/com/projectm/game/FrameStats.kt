package com.projectm.game

/**
 * 1초 동안의 프레임 수와 dt 를 모아 한 번에 알려 주는 도구 (명세서 6장 logFrameStats).
 * 게임 루프가 매 프레임 [add] 를 부르고, 1초가 차면 [flush] 로 결과를 받는다. 매 프레임 새 객체를 만들지 않는다.
 */
class FrameStats {

    private var frames = 0
    private var dtSum = 0f
    private var dtMax = 0f
    private var elapsed = 0f

    var fps = 0f
        private set
    var dtAvgMs = 0f
        private set
    var dtMaxMs = 0f
        private set

    /** [rawDt]: 상한을 씌우기 전 실제 프레임 간격(초). 1초가 지났으면 true 를 돌려주고 fps·dt 값을 갱신한다 */
    fun add(rawDt: Float): Boolean {
        frames++
        dtSum += rawDt
        if (rawDt > dtMax) dtMax = rawDt
        elapsed += rawDt
        if (elapsed < WINDOW_SECONDS) return false
        fps = frames / elapsed
        dtAvgMs = dtSum / frames * MS
        dtMaxMs = dtMax * MS
        frames = 0
        dtSum = 0f
        dtMax = 0f
        elapsed = 0f
        return true
    }

    private companion object {
        const val WINDOW_SECONDS = 1f
        const val MS = 1000f
    }
}
