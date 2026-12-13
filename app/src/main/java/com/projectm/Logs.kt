package com.projectm

import android.util.Log

/**
 * 과제 증거용 로그 (명세서 5.3). Logcat 필터: `tag:PM_`. 디버그 APK 에서도 나온다.
 * - [CORO]: 코루틴 시작·완료·취소
 * - [STATE]: 단계 전환, 화면 진입·이탈, 생명주기
 * - [EXP]: 실험 스위치 (C4)
 */
object Logs {
    const val CORO = "PM_CORO"
    const val STATE = "PM_STATE"
    const val EXP = "PM_EXP"

    fun coro(message: String) {
        Log.d(CORO, message)
    }

    fun state(message: String) {
        Log.d(STATE, message)
    }

    fun exp(message: String) {
        Log.d(EXP, message)
    }

    /** 게임 시간 표시용 (소수 첫째 자리). 로그를 남길 때만 부른다 (매 프레임 X) */
    fun time(seconds: Float): String = String.format(java.util.Locale.US, "%.1f", seconds)
}
