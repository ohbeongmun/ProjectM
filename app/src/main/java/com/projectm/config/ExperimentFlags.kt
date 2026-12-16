package com.projectm.config

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 실험 A: 게임 루프 방식 */
enum class LoopMode {
    /** 정상: withFrameNanos (화면 프레임에 맞춤) */
    FRAME_NANOS,
    /** 실험: delay(16) 으로 돌리고 dt 는 System.nanoTime() 으로 계산 */
    DELAY16,
}

/** 실험 B: 게임 루프 LaunchedEffect 의 키 */
enum class LoopKey {
    /** 정상: (running, runId) — 단계가 Playing 이 아니게 되면 취소 */
    NORMAL,
    /** 실험: LaunchedEffect(Unit) — 단계 확인 없이 계속 돎 */
    FIXED,
}

/**
 * 실험 스위치 (명세서 6장, 보고서 4장 근거). 디버그 빌드 테스트 패널에서만 바꾼다. 기본값은 모두 "정상".
 * 바꾼 값은 **다음 판부터** 적용한다 (판 시작 때 [com.projectm.game.GameViewModel] 가 복사해 가고 PM_EXP 로 기록).
 * 테스트 패널이 값을 보여 주려고 Compose 상태로 둔다. 게임 로직은 이 객체를 직접 읽지 않는다.
 */
object ExperimentFlags {
    /** A. 루프 방식 */
    var loopMode by mutableStateOf(LoopMode.FRAME_NANOS)
    /** B. 루프 키 */
    var loopKey by mutableStateOf(LoopKey.NORMAL)
    /** C. 루프를 새로 시작할 때 이전 프레임 시각을 버리는가 (정상 true) */
    var resetDtOnStart by mutableStateOf(true)
    /** D. GameScreen 본문에서 frameTick 을 읽는가 (정상 false: Canvas 그리기 람다 안에서만) */
    var tickReadInComposition by mutableStateOf(false)
    /** 1초마다 fps·dt 를 PM_EXP 로 남긴다. 바로 적용된다 (기본 꺼짐) */
    var logFrameStats by mutableStateOf(false)
}

/**
 * 개발 편의 토글 (명세서 14.4). 판이 바뀌어도 유지된다. 디버그 빌드 테스트 패널에서만 바꾼다.
 */
object DevOptions {
    /** 무적: 피격 피해를 받지 않는다 */
    var invincible by mutableStateOf(false)
    /** 화면 왼쪽 위에 FPS·적 수 표시 */
    var showStats by mutableStateOf(false)
}
