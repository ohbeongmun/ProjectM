package com.projectm.config

/**
 * 모든 밸런스·조작 수치 (명세서 1장 3번). 다른 파일에는 숫자를 직접 쓰지 않는다.
 * 값은 사용자가 요청할 때만 바꾼다 (16장). 단위: 거리 u, 시간 초, 화면 크기 dp.
 * 색은 0xAARRGGBB (게임 로직이 Compose 를 import 하지 않도록 숫자로 둔다).
 */
object GameConfig {

    // ---- 맵·카메라 (2장, 10.1) ----
    const val MAP_WIDTH = 40f
    const val MAP_HEIGHT = 40f
    /** 화면에 보이는 세로 길이. 가로는 화면 비율에 따름 */
    const val CAMERA_VIEW_HEIGHT = 11.25f

    // ---- 시간 (2장) ----
    /** 게임 루프 한 프레임 시간 상한 (1/30초) */
    const val MAX_FRAME_DT = 1f / 30f

    // ---- 플레이어 (7.1, 7.2) ----
    const val PLAYER_MOVE_SPEED = 2.0f
    const val PLAYER_RADIUS = 0.3f
    /** 조이스틱 반경 (dp). 방향만 쓰고 항상 최고 속도 */
    const val JOYSTICK_RADIUS_DP = 60f
    /** 중심에서 이 안쪽은 멈춤 (dp) */
    const val JOYSTICK_DEAD_ZONE_DP = 10f

    // ---- 캐릭터 (7.5, 15장) ----
    const val ASSASSIN_COLOR = 0xFFFFFFFF
    const val WIZARD_COLOR = 0xFF8FD8FF

    // ---- 바닥 (10.6) ----
    const val FLOOR_COLOR = 0xFF2E3A32
    const val GRID_COLOR = 0x1FFFFFFF
    const val EDGE_COLOR = 0xFF1C241F
    const val GRID_SPACING = 2f
    const val EDGE_WIDTH = 1f

    // ---- 코루틴 (5장) ----
    /** 카운트다운 시작 숫자 (3 → 2 → 1) */
    const val COUNTDOWN_FROM = 3
    const val COUNTDOWN_STEP_MS = 1000L

    // ---- UI (2장) ----
    /** 누르는 것의 최소 크기 (dp) */
    const val MIN_TOUCH_DP = 48f
}
