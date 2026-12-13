package com.projectm.game

/**
 * 테스트 영역의 토글 (명세서 11.4, 디버그 빌드 전용).
 * ProjectMGame 이 하나 들고 있어서 판이 바뀌어도 유지된다. 저장 파일에는 넣지 않는다 (앱을 끄면 꺼짐).
 */
class DevOptions {
    /** 무적: 어떤 피해도 받지 않는다 */
    var invincible = false

    /** 화면 왼쪽 위에 FPS·적 수 표시 */
    var showStats = false
}
